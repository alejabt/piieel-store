# PiiEEL Store

Tienda en línea y panel de gestión de PiiEEL, emprendimiento de uniformes médicos y profesionales.
*Elegancia en cada hilo.*

Proyecto final de **Desarrollo de Software III** · Universidad del Valle, sede Tuluá<br>
**Autora:** María Alejandra Bernal (código 1913234-3743) · **Docente:** Mg(c). Juan Pablo Pinillos Reina

- **Tienda:** catálogo con filtros, ficha con selector de color, tela y talla, pedidos por encargo y carrito que termina en WhatsApp.
- **Panel:** ventas, inventario, pedidos, clientes, pagos, caja, enlaces para TikTok e Instagram y usuarios.

## Contenido

- [Arquitectura](#arquitectura)
- [Patrones](#patrones)
- [Modelo de datos](#modelo-de-datos)
- [API REST](#api-rest)
- [Seguridad](#seguridad)
- [Cómo ejecutarlo](#cómo-ejecutarlo)
- [Direcciones para probar](#direcciones-para-probar)
- [Demostración del Circuit Breaker](#demostración-del-circuit-breaker)
- [Pruebas](#pruebas)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Capturas](#capturas)
- [Implementaciones futuras](#implementaciones-futuras)
- [Documentación](#documentación)

## Arquitectura

```mermaid
flowchart LR
    N([Navegador]) --> W[web :8090]
    W --> G[gateway :8080]
    G --> U[usuarios :8081] --> DU[(db_usuarios)]
    G --> C[catalogo :8082] --> DC[(db_catalogo)]
    G --> V[ventas :8083] --> DV[(db_ventas)]
    V -- OpenFeign + Circuit Breaker --> C
    E{{eureka :8761}}
    G -. descubre .-> E
    U -. se registra .-> E
    C -. se registra .-> E
    V -. se registra .-> E
```

Cada servicio corre en su propio contenedor. Los servicios se encuentran entre sí por medio de Eureka (por nombre, no por dirección IP), y MySQL tiene una base de datos independiente para cada uno.

| Servicio | Puerto | Publicado | Qué hace |
| --- | --- | --- | --- |
| web | 8090 | sí | Tienda y panel con Thymeleaf; todo lo pide al gateway |
| gateway-service | 8080 | sí | Punto de entrada único; valida el JWT y los permisos |
| eureka-server | 8761 | solo para pruebas | Registro de servicios |
| usuarios-service | 8081 | solo para pruebas | Usuarios e inicio de sesión · base `db_usuarios` |
| catalogo-service | 8082 | solo para pruebas | Productos, tallas, inventario, fotos y enlaces · base `db_catalogo` |
| ventas-service | 8083 | solo para pruebas | Pedidos, clientes, pagos, caja y reportes · base `db_ventas` |
| mysql | 3308 | solo para pruebas | MySQL 8.4 con una base de datos por servicio |

Tecnologías: Java 21, Spring Boot 3.5, Spring Cloud 2025.0 (Gateway, Eureka, OpenFeign), Resilience4j, Spring Data JPA, Spring Security, JWT, Thymeleaf, Bootstrap 5, MySQL 8.4, Swagger, JUnit 5, Docker y Docker Compose.

## Patrones

| Patrón | Dónde está |
| --- | --- |
| API Gateway | `gateway-service`: una sola entrada, con las rutas y los permisos por rol en `ReglasAcceso` |
| Service Discovery | `eureka-server`: los servicios se llaman por su nombre, no por su dirección |
| DTO + Service + Repository | Cada servicio se divide en controller → service → repository; los controladores reciben y devuelven DTO, nunca entidades |
| Database per Service | Cada servicio tiene su propia base; ventas guarda una copia del nombre y el precio de la prenda vendida |
| Circuit Breaker | `ventas-service` usa Resilience4j al llamar a catálogo: si está caído responde 503 y se recupera solo |

## Modelo de datos

Las cuatro tablas que pide el enunciado están en `catalogo-service`:

| Tabla | Entidad | Relaciones |
| --- | --- | --- |
| A (principal) | `producto` | Modelo de uniforme; pertenece a una `linea` |
| B (principal) | `talla` | Tallas XXS a XXL |
| C (FK a A y B) | `variante` | Prenda del inventario (color, tela, precio, stock). FK a `producto` y dos FK a `talla` (blusa y pantalón) |
| D (FK a A) | `enlace_campana` | Enlace corto para TikTok o Instagram que cuenta clics. FK a `producto` |

Otras tablas: `linea` e `imagen_producto` (catálogo); `cliente`, `pedido`, `detalle_pedido`, `pago` y `movimiento_caja` (ventas); `usuario` (usuarios).

Las tablas se crean con JPA. `db/init.sql` crea las tres bases y los datos iniciales se cargan desde `db/productos.csv`, `db/inventario.csv` y `db/fotos.csv`.

## API REST

Todo se consume por el gateway (`http://localhost:8080`). La lectura del catálogo es pública; lo demás exige token y rol.

| Recurso | Ruta base | CRUD |
| --- | --- | --- |
| Productos (A) | `/api/catalogo/productos` | Completo, más subir y borrar fotos |
| Tallas (B) | `/api/catalogo/tallas` | Completo |
| Variantes (C) | `/api/catalogo/variantes` | Completo, más ajuste de stock |
| Enlaces (D) | `/api/catalogo/enlaces` | Completo, más redirección `/r/{codigo}` |
| Líneas | `/api/catalogo/lineas` | Completo |
| Pedidos | `/api/ventas/pedidos` | Completo, más cambio de estado y pagos |
| Clientes | `/api/ventas/clientes` | Sin borrar (tienen pedidos y saldo a favor) |
| Caja y reportes | `/api/ventas/caja`, `/api/ventas/reportes` | Movimientos y resumen |
| Usuarios | `/api/usuarios/usuarios`, `/api/usuarios/auth/login` | Completo |

La documentación completa de cada servicio está en Swagger (ver abajo).

## Seguridad

- Inicio de sesión con JWT (8 horas) y contraseñas cifradas con BCrypt.
- Roles **ADMIN** y **VENDEDOR**; el gateway revisa los permisos de cada ruta.
- La cuenta se bloquea 15 minutos después de 5 intentos fallidos.
- El navegador solo recibe una cookie HttpOnly y los formularios tienen protección CSRF.
- Las rutas internas (reservar y liberar stock) están bloqueadas desde afuera.

## Cómo ejecutarlo

Requisitos: Docker Desktop abierto y los puertos 8080 y 8090 libres. En una terminal:

```powershell
git clone https://github.com/alejabt/piieel-store.git
cd piieel-store
docker compose up --build
```

No hace falta crear ningún archivo antes: cada clave tiene un valor de prueba por defecto.

La primera vez tarda varios minutos porque descarga las imágenes y compila cada servicio. Cuando termine, espera cerca de un minuto a que los servicios se registren en Eureka.

El catálogo arranca con los datos reales de PiiEEL que están en `db/`: 22 modelos, 105 unidades y 81 fotos.

**Opcional: cambiar las claves.** Copia `.env.example` como `.env` (`copy .env.example .env`) y cambia los valores. Si el archivo `.env` existe, sus valores reemplazan a los de prueba. Hazlo antes de usar la tienda de verdad. El `.env` no se sube a GitHub.

Para apagar todo: `Ctrl + C` y luego `docker compose down`. Los datos y las fotos se conservan. Para empezar desde cero (borra los datos): `docker compose down -v`.

## Direcciones para probar

| Qué | Dirección |
| --- | --- |
| Tienda | http://localhost:8090 |
| Panel | http://localhost:8090/admin |
| Productos por el gateway | http://localhost:8080/api/catalogo/productos |
| Con filtros | http://localhost:8080/api/catalogo/productos?linea=Premium&talla=M |

**Administrador de prueba** (el que se crea por defecto): `admin@piieel.co` / `PiiEEL-prueba-2026`

### Eureka, Swagger y MySQL

Sus puertos están cerrados. Para abrirlos, quita el `#` a las líneas marcadas con "solo para pruebas" en `docker-compose.yml` y ejecuta `docker compose up -d`.

- Eureka: http://localhost:8761 (deben aparecer gateway, usuarios, catálogo y ventas)
- Swagger: http://localhost:8081/swagger-ui.html, http://localhost:8082/swagger-ui.html y http://localhost:8083/swagger-ui.html
- MySQL: `localhost:3308`

## Demostración del Circuit Breaker

```powershell
docker stop piieel-catalogo    # crear un pedido responde 503 "intente más tarde"
docker start piieel-catalogo   # el sistema se recupera solo
```

## Pruebas

Pruebas unitarias con JUnit 5 y Mockito: carga de datos iniciales, bloqueo de cuenta, permisos por ruta y rol, reglas de los pedidos y colores de la tienda. Para correrlas desde la carpeta del proyecto (requiere Java 21 y Maven):

```powershell
mvn test
```

Además, el flujo completo se probó de punta a punta: pedido desde el celular, registro del pago en el panel e ingreso en la caja.

## Estructura del proyecto

```
piieel-store/
├── eureka-server/       Registro de servicios
├── gateway-service/     API Gateway y seguridad
├── usuarios-service/    Usuarios e inicio de sesión
├── catalogo-service/    Productos, tallas, inventario, fotos y enlaces
├── ventas-service/      Pedidos, clientes, pagos, caja y reportes
├── web/                 Tienda y panel (Thymeleaf)
├── db/                  init.sql y datos iniciales en CSV
├── docs/                Capturas y avance por fases
├── docker-compose.yml
└── .env.example
```

## Capturas

**Contenedores en ejecución** (`docker compose ps`)

![Contenedores de Docker](docs/guia/15-docker-contenedores.png)

**Servicios registrados en Eureka**

![Eureka](docs/guia/16-eureka.png)

**Tienda y panel** (vista de celular)

| Ficha de producto | Panel | Inventario | Pedidos |
| --- | --- | --- | --- |
| <img src="docs/guia/14-tienda-producto.png" width="180"> | <img src="docs/guia/02-inicio.png" width="180"> | <img src="docs/guia/06-inventario.png" width="180"> | <img src="docs/guia/07-pedidos.png" width="180"> |

| Nuevo producto | Registrar pago | Caja | Enlaces |
| --- | --- | --- | --- |
| <img src="docs/guia/03-nuevo-producto.png" width="180"> | <img src="docs/guia/08-registrar-pago.png" width="180"> | <img src="docs/guia/12-caja.png" width="180"> | <img src="docs/guia/13-enlaces.png" width="180"> |

## Implementaciones futuras

- **Servidor en la nube (Oracle Cloud)** con dominio propio y HTTPS, para que la tienda funcione las 24 horas.
- **Pago en línea por PSE (Wompi):** PSE, tarjeta, Nequi y Botón Bancolombia, con el pago registrado solo en el pedido y la caja.
- **RabbitMQ:** que ventas publique eventos ("pedido separado", "pedido cancelado") y catálogo actualice el stock aunque haya estado caído.
- **CQRS:** separar en ventas lo que registra (pedidos y pagos) de lo que consulta (reportes, caja y panel).

## Documentación

En [docs/AVANCE.md](docs/AVANCE.md) está lo hecho en cada fase, cómo probarlo, las decisiones tomadas y lo que falta.
