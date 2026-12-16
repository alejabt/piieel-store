# PiiEEL Store

Tienda en línea y panel de gestión de PiiEEL, emprendimiento de uniformes médicos y profesionales.
*Elegancia en cada hilo.*

Proyecto final de Desarrollo de Software III (Univalle), hecho con arquitectura de microservicios.

- **Tienda:** catálogo con filtros, ficha con selector de color, tela y talla, pedidos por encargo y carrito que termina en WhatsApp.
- **Panel:** ventas, inventario, pedidos, clientes, pagos, caja, enlaces para TikTok e Instagram y usuarios.

## Arquitectura

```mermaid
flowchart LR
    N([Navegador]) --> W[web :8090]
    W --> G[gateway :8080]
    G --> U[usuarios :8081] --> DU[(db_usuarios)]
    G --> C[catalogo :8082] --> DC[(db_catalogo)]
    G --> V[ventas :8083] --> DV[(db_ventas)]
    V -- OpenFeign --> C
```

Los servicios se encuentran entre sí por medio de Eureka.

| Servicio | Puerto | Publicado | Qué hace |
| --- | --- | --- | --- |
| web | 8090 | sí | Tienda y panel con Thymeleaf; todo lo pide al gateway |
| gateway-service | 8080 | sí | Punto de entrada único; valida el JWT y los permisos |
| eureka-server | 8761 | solo para pruebas | Registro de servicios |
| usuarios-service | 8081 | solo para pruebas | Usuarios e inicio de sesión · base `db_usuarios` |
| catalogo-service | 8082 | solo para pruebas | Productos, tallas, inventario, fotos y enlaces · base `db_catalogo` |
| ventas-service | 8083 | solo para pruebas | Pedidos, clientes, pagos, caja y reportes · base `db_ventas` |
| mysql | 3308 | solo para pruebas | MySQL 8.4 con una base de datos por servicio |

Tecnologías: Java 21, Spring Boot 3.5, Spring Cloud 2025.0, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, MySQL 8.4 y Docker.

## Patrones

| Patrón | Dónde está |
| --- | --- |
| API Gateway | `gateway-service`: una sola entrada, con las rutas y los permisos por rol en `ReglasAcceso` |
| Service Discovery | `eureka-server`: los servicios se llaman por su nombre, no por su dirección |
| DTO | Los controladores reciben y devuelven DTO, nunca entidades |
| Database per Service | Cada servicio tiene su propia base; ventas guarda una copia del nombre y el precio de la prenda vendida |
| Circuit Breaker | `ventas-service` usa Resilience4j al llamar a catálogo: si está caído responde 503 y se recupera solo |

## Cómo ejecutarlo

Requisito: Docker Desktop abierto. En una terminal, dentro de la carpeta del proyecto:

```powershell
docker compose up --build
```

No hace falta crear ningún archivo antes: cada clave tiene un valor de prueba por defecto.

La primera vez tarda varios minutos porque descarga las imágenes y compila cada servicio. Cuando termine, espera cerca de un minuto a que los servicios se registren en Eureka.

El catálogo arranca con los datos reales de PiiEEL que están en `db/`: 21 modelos, 105 unidades y 81 fotos.

**Opcional: cambiar las claves.** Copia `.env.example` como `.env` (`copy .env.example .env`) y cambia los valores. Si el archivo `.env` existe, sus valores reemplazan a los de prueba. Hazlo antes de usar la tienda de verdad. El `.env` no se sube a GitHub.

Para apagar todo: `Ctrl + C` y luego `docker compose down`. Los datos y las fotos se conservan.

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

## Capturas

Pendientes: inicio, ficha de producto, carrito, panel, inventario y Eureka.

## Más detalles

En [docs/AVANCE.md](docs/AVANCE.md) está lo hecho en cada fase, cómo probarlo, las decisiones tomadas y lo que falta.
