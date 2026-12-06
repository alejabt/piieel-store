# Avance de PiiEEL Store

## Fase 2 · Esqueleto de microservicios ✅

Eureka, gateway, tres servicios y MySQL con Docker Compose.

## Fase 3 · Catálogo ✅

**Hecho**

- Entidades `linea`, `producto` (A), `talla` (B), `variante` (C, con FK a producto y dos a talla), `enlace_campana` (D, con FK a producto) e `imagen_producto`.
- CRUD de productos, líneas, tallas, variantes y enlaces; filtros del catálogo; subida de fotos al volumen `fotos`; stock bajo; reservar y liberar stock; enlaces cortos `/r/{codigo}` que cuentan clics.
- Errores con un único formato JSON (400, 404, 409...) y documentación en Swagger.
- Carga del inventario de enero de 2026: 19 productos, 71 variantes, 76 unidades. Solo se carga si la tabla está vacía.
- Pruebas unitarias del lector del CSV (`LectorInventarioTest`).

**Cómo probarlo**

- Swagger: http://localhost:8082/swagger-ui.html
- Productos por el gateway: http://localhost:8080/api/catalogo/productos
- Con filtros: http://localhost:8080/api/catalogo/productos?linea=Premium&talla=M&orden=precio_desc

**Decisiones propias**

- **Un estilo en color y en blanco son dos productos.** La línea está en `producto`, y estilos como Coral Vital, Renova, Lyra y Clásico aparecen tanto en "Color" (Esencial) como en "Blancos" (Luz de Vida).
- **El color se deduce de la descripción** ("Jogger verde oliva" → Verde oliva), porque hace falta para agrupar las fotos. La descripción completa se conserva. La variante de Esplendor XS "Polo bota ancha" no dice el color: quedó como **"Por confirmar"**.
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
- Claves en `.env` (no se sube); `.env.example` con valores de muestra.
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
