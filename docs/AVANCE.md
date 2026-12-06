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
