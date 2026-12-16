# Avance de PiiEEL Store

Las fases 2 a 6 están terminadas y probadas con Docker. Lo que falta y lo que hay que confirmar está [al final](#qué-falta).

> Para abrir Swagger (8081, 8082, 8083), Eureka (8761) o MySQL (3308) hay que quitar el `#` a sus puertos en `docker-compose.yml`. Desde la fase 6 solo se publican 8080 y 8090.

## Fase 2 · Esqueleto de microservicios ✅

Eureka, gateway, tres servicios y MySQL con Docker Compose.

## Fase 3 · Catálogo ✅

**Hecho**

- Entidades `linea`, `producto` (A), `talla` (B), `variante` (C, con FK a producto y dos a talla), `enlace_campana` (D, con FK a producto) e `imagen_producto`.
- CRUD de productos, líneas, tallas, variantes y enlaces; filtros del catálogo; subida de fotos al volumen `fotos`; stock bajo; reservar y liberar stock; enlaces cortos `/r/{codigo}` que cuentan clics.
- Errores con un único formato JSON (400, 404, 409...) y documentación en Swagger.
- Carga inicial desde `db/` (ver [Datos reales](#datos-reales-inventario-y-catálogo-2026-)). Solo se carga si la tabla está vacía.
- Pruebas unitarias de la carga (`DatosInicialesTest`).

**Cómo probarlo**

- Swagger: http://localhost:8082/swagger-ui.html
- Productos por el gateway: http://localhost:8080/api/catalogo/productos
- Con filtros: http://localhost:8080/api/catalogo/productos?linea=Premium&talla=M&orden=precio_desc

**Decisiones propias**

- **Un estilo en color y en blanco son dos productos.** La línea está en `producto`, y estilos como Coral Vital, Renova, Lyra y Clásico aparecen tanto en "Color" (Esencial) como en "Blancos" (Luz de Vida).
- Una blusa suelta no lleva talla de pantalón y un pantalón suelto no lleva talla de blusa: esas dos FK admiten vacío.
- `precio_desde` se recalcula solo al cambiar las variantes, con el conjunto más barato.
- Borrar un producto que ya tiene variantes solo lo desactiva; si no tiene, lo borra.
- La ficha pública no muestra costo, origen ni stock mínimo; esos datos solo salen en `/variantes`.
- Endpoints agregados: `PATCH /variantes/{id}/stock` (botones − y + del inventario), `GET /variantes/{id}/encargo?talla=` (cotiza una talla que no existe en inventario) y `DELETE /productos/{id}/imagenes/{imagenId}`.
- Un enlace de campaña desactivado lleva al catálogo en vez de mostrar un error, y no suma clic.

## Fase 4 · Usuarios y seguridad ✅

**Hecho**

- Entidad `usuario` con contraseña BCrypt, login con JWT HS256 de 8 horas y bloqueo de 15 minutos al quinto intento fallido.
- CRUD de usuarios solo para ADMIN. El primer ADMIN se crea al arrancar con `ADMIN_EMAIL` y `ADMIN_PASSWORD`.
- El gateway valida el token en cada petición: 401 sin token, 403 sin permiso. `reservar` y `liberar` quedan bloqueadas desde afuera, incluso para la administradora.
- Claves en `.env` (no se sube); `.env.example` con valores de muestra. Si no hay `.env`, `docker-compose.yml` usa esos mismos valores de prueba, así que basta con `docker compose up --build`.
- Pruebas unitarias del bloqueo de cuenta y de las reglas de acceso.

**Cómo probarlo** (PowerShell)

```powershell
$login = Invoke-RestMethod http://localhost:8080/api/usuarios/auth/login -Method Post -ContentType application/json -Body '{"email":"admin@piieel.co","password":"PiiEEL-prueba-2026"}'
Invoke-RestMethod http://localhost:8080/api/usuarios/usuarios -Headers @{ Authorization = "Bearer $($login.token)" }
```

**Decisiones propias**

- **Permisos del VENDEDOR:** puede ver el catálogo, ajustar stock y manejar pedidos, pagos y clientes. No puede borrar nada, editar productos, ver la caja ni los reportes, ni administrar usuarios. Está todo en `ReglasAcceso` del gateway.
- El gateway le pasa a cada servicio el correo y el rol en las cabeceras `X-Usuario-Email` y `X-Usuario-Rol`, y borra las que lleguen de afuera.
- El gateway rechaza rutas con `..`, `;`, `%` o `//`, porque permitirían disfrazar una ruta protegida como pública.
- Siempre debe quedar al menos un administrador activo.
- Si se desactiva un usuario, su token sigue sirviendo hasta que venza (máximo 8 horas).

## Fase 5 · Ventas ✅

**Hecho**

- Entidades `cliente`, `pedido`, `detalle_pedido`, `pago` y `movimiento_caja`.
- Los pedidos toman precio, costo y stock del catálogo con OpenFeign. Si falta stock, quedan como ENCARGO.
- Circuit breaker con Resilience4j: si catálogo está caído, ventas responde 503 "intente más tarde" y se recupera solo. El panel sigue funcionando, sin la lista de stock bajo.
- Estados, abono mínimo del 50 %, reserva de stock, 30 días para recoger, cancelación con saldo a favor, caja y reportes.
- Al crear el pedido se devuelve el enlace de WhatsApp con el resumen.
- Pruebas unitarias de las reglas de negocio (`PedidoServiceImplTest`).

**Cómo probarlo**

- Swagger: http://localhost:8083/swagger-ui.html
- Circuit breaker: `docker stop piieel-catalogo`, crear un pedido (responde 503) y luego `docker start piieel-catalogo`.

**Decisiones propias**

- **El pago mueve el estado.** El primer abono debe ser de al menos la mitad y pasa el pedido a SEPARADO; el que completa el total lo pasa a PAGADO. El stock se descuenta en ese momento, no al crear el pedido.
- **PAGADO puede pasar directo a ENTREGADO**, para cuando la clienta recoge el uniforme y no hay envío.
- Solo se puede cancelar antes de enviar.
- **Pagar con saldo a favor no crea movimiento de caja**: ese dinero ya había entrado con el pedido cancelado y se contaría dos veces.
- **Una venta cuenta el día en que se termina de pagar.** Los separados no suman en "ventas" hasta completar el pago, pero sus abonos sí aparecen en la caja.
- La ganancia solo resta los costos conocidos; el panel avisa cuántas prendas vendidas no tienen costo registrado. Hoy no lo tienen las blusas sueltas ni los encargos en una talla que no está en el inventario.
- Se puede encargar una talla que no existe en el inventario. Se cobra el precio más alto de ese mismo modelo, color y tela, porque algunas tallas están rebajadas.
- Columnas agregadas: en `pedido`, `modalidad` (separar o completo), `ciudad_envio` y `direccion_envio`; en `detalle_pedido`, `descripcion` y `por_encargo`.
- Los descuentos adicionales y el valor del bordado solo los puede poner el personal. Un pedido hecho desde la tienda tampoco cambia los datos de una clienta ya registrada.
- Un pedido con pagos no se puede eliminar, solo cancelar.

## Fase 6 · Web ✅

**Hecho**

- Módulo `web` (8090) con Thymeleaf y Bootstrap 5. No tiene base de datos: todo lo pide al gateway con `RestClient`.
- Tienda: inicio, catálogo con filtros, ficha con selector de color, tela, modelo y talla, carrito en sesión, pedido por WhatsApp y guía de tallas.
- Panel con menú inferior en el celular: inicio, productos con fotos por color, inventario con − y +, pedidos, venta manual, clientes, caja, enlaces y usuarios.
- El JWT se guarda en la sesión del servidor; el navegador solo recibe una cookie HttpOnly. CSRF activo en todos los formularios.
- Solo se publican los puertos 8080 y 8090.

**Cómo probarlo**

1. En http://localhost:8090 abre un uniforme, elige talla, agrégalo al carrito y envía el pedido. Se abre WhatsApp con el resumen.
2. En http://localhost:8090/admin entra con el administrador de prueba (`admin@piieel.co` / `PiiEEL-prueba-2026`) o con el del `.env`, si lo creaste.
3. En Pedidos, abre el que creaste, registra la mitad (pasa a Separado) y luego el resto (pasa a Pagado). El inventario y la caja cambian solos.
4. Crea un usuario con rol de vendedora y entra con él: no ve caja, productos, enlaces ni usuarios.

**Decisiones propias**

- **Si un color no tiene foto, la tienda muestra un dibujo del uniforme en ese color**, con un aviso. Al subir la primera foto, el dibujo desaparece.
- La ficha tiene un selector más, "Modelo", porque un mismo color puede venir en jogger, bota recta o solo blusa.
- Las tallas sin stock se ven con línea punteada y se piden por encargo, incluso las que nunca han estado en el inventario.
- El pedido se guarda al tocar "Enviar pedido por WhatsApp", aunque la persona no llegue a enviar el mensaje. Queda como Pendiente y no descuenta inventario.
- Si la vendedora intenta abrir una sección que no le corresponde, vuelve a Pedidos.
- La sesión del panel dura lo mismo que el token: 8 horas. Al reiniciar el contenedor `web` se cierran las sesiones y se vacían los carritos.

## Datos reales: inventario y catálogo 2026 ✅

**Hecho**

- Inventario completo del PDF: 22 productos, 97 variantes y **105 unidades**, revisadas contra los subtotales de cada sección. El CSV anterior tenía 76: le faltaban toda la talla M (25), dos Lyra rojas en L, Imperium S y Lumina S.
- Del catálogo: 81 fotos por color, precios, descuentos del 5 %, descripciones, logo, guía de tallas, Instagram, los dos celulares y "envíos nacionales gratis".
- Los datos están en `db/productos.csv`, `db/inventario.csv` y `db/fotos.csv`, con las fotos en `db/fotos/`. La columna `nota` de `inventario.csv` explica cada diferencia entre los dos PDF y `precio_inventario` conserva el valor original.
- Para volver a cargarlos hay que borrar los datos: `docker compose down -v` (**borra también pedidos, clientes y caja**) y luego `docker compose up --build`.

**Decisiones propias**

- **Precios:** manda el catálogo, que es lo que ve la clienta. Lo que no sale en el catálogo usa el precio del inventario, sin descuento.
- **El descuento se puede quitar por prenda** (columna `aplica_descuento` de `variante`), porque dentro de Clásico y Azur hay prendas de Medellín sin descuento.
- **Nombres:** cuando los PDF no coinciden, manda el catálogo.

| En el inventario | En la tienda | Por qué |
| --- | --- | --- |
| Rosado estilo nuevo, sin nombre (XS) | Francia | Lo confirmó la dueña |
| Francia, rosado (S y M) | Lumina | Mismo color y mismas tallas. Falta confirmarlo |
| Jogger verde, Ímpetu XS | Ímpetu verde petróleo | Es el único verde del catálogo, en XS y M |
| Negro jogger premium S, "Coral Vita" | Esencia Vital Premium | Mismo color, tela y talla |
| Negro polo premium M, "Esplendor" | Signature negro | Mismo color, tela y talla |
| Mandarino combinado con negro, "Nova" | Brisa | Es la blusa combinada de la foto |
| Clásico blanco con líneas negras, "Medellín" | Clásico cruzado | Así se llama en el catálogo |

- Las páginas 6 y 7 del inventario son notas de abonos con el nombre de una persona: no se cargaron.
- Los PDF no se suben a GitHub: el catálogo pesa 108 MB y el límite es 100 MB.

## Respuestas de la dueña ✅

- **Descuento:** el precio del catálogo es antes del 5 %, y solo lo llevan los productos que el catálogo marca con "5 % DTO". El precio final se redondea a la centena más cercana: $189.900 → $180.400 y $189.000 → $179.600. Se calcula solo en `Precios` (catálogo); la tienda, el carrito y ventas usan ese valor.
- **Costos:** $80.000 los conjuntos propios (89 variantes) y $95.000 los de reventa de Medellín (6). Las 2 blusas sueltas quedan sin costo. Están en la columna `costo` de `inventario.csv`.
- **Talla XXS:** se vende al precio del catálogo.
- **Esplendor XS, polo bota ancha:** es verde oliva. Conserva el precio del inventario ($170.000, sin descuento).
- **Francia:** así se llama el uniforme rosado nuevo que estaba sin nombre. La carga anterior lo había unido a Lumina; ahora es un producto aparte, con su única prenda (XS). Como no sale con ese nombre en el catálogo, usa el precio del inventario ($170.000, sin descuento) y no tiene foto.
- **WhatsApp de pedidos:** 573028219417 (`WHATSAPP_NUMERO` en `.env`).

**Cómo se probó:** con Docker y una base de datos nueva, un pedido de cinco prendas dio el mismo total ($739.900) en el carrito, en ventas y en el mensaje de WhatsApp. Al pagarlo, el panel mostró ventas por $739.900 y ganancia por $404.900, con aviso de una prenda sin costo (la blusa).

## Qué falta

**Confirmar con la dueña**

- **Francia o Lumina:** el inventario llama "Francia" a dos uniformes rosados (S y M) que en la tienda están como Lumina. ¿Son Lumina o son el modelo nuevo Francia? Mientras tanto, Lumina no se toca. Ojo: el catálogo publica Lumina en XS, S y M, y la XS es la que pasó a Francia.
- **Precio de Esplendor verde oliva XS:** está en $170.000, pero el mismo uniforme en M cuesta $189.900 menos el 5 % ($180.400). ¿Se deja así?
- **Inventario:** sigue pendiente; la dueña lo va a actualizar. El archivo actual se llama "octubre 16 2026", pero adentro dice "enero 10-2026". Si es de enero, las unidades pueden haber cambiado.
- **Nombres de la tabla de Datos reales**, sobre todo los tres premium.
- **Brisa, página 46 del catálogo ($249.000):** tiene la misma foto que Nova ($239.000). Se cargó solo como Nova.
- **Guía de tallas:** la cintura del pantalón dice 72 cm tanto en L como en XL. Puede ser un error del catálogo.
- **Costos que faltan:** las blusas sueltas y los encargos en otra talla. Los conjuntos premium quedaron en $80.000, igual que los demás propios: ¿es correcto?

**Por hacer**

- Fotos que no están en el catálogo: Azur azul claro, Clásico rosado con gris y negro con gris, Dulce Esencia gris con azul, Francia, Lyra azul y mandarino, Nova con gris y Redondo.
- Antes de publicar en internet: crear el `.env` con claves propias (las de prueba están a la vista en GitHub), poner https, agregar `COOKIE_SEGURA: "true"` al servicio `web` en `docker-compose.yml` y cambiar `TIENDA_URL` y `ENLACES_URL` por las direcciones públicas.
- Programar copias de seguridad de la base de datos y de las fotos.
- El formulario de pedidos es público y no tiene límite de envíos ni captcha: alguien podría llenar la lista con pedidos falsos. No afectarían el inventario ni la caja.
