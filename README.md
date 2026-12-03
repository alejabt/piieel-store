# PiiEEL Store

Tienda y gestión de ventas, inventario y caja de PiiEEL, emprendimiento de uniformes médicos y profesionales.
Proyecto final de Desarrollo de Software III (Univalle) con arquitectura de microservicios.

## Arquitectura

| Servicio | Puerto | Qué hace |
| --- | --- | --- |
| eureka-server | 8761 | Registro de servicios (Service Discovery) |
| gateway-service | 8080 | Punto de entrada único (API Gateway) |
| usuarios-service | 8081 | Usuarios y autenticación · base `db_usuarios` |
| catalogo-service | 8082 | Productos, tallas, inventario y enlaces de redes · base `db_catalogo` |
| ventas-service | 8083 | Pedidos, clientes, pagos y caja · base `db_ventas` |
| mysql | 3308 | MySQL 8.4 con una base de datos por servicio |

Tecnologías: Java 21, Spring Boot 3.5, Spring Cloud 2025.0 (Gateway + Eureka), Spring Data JPA, MySQL, Docker.

## Cómo ejecutarlo

Requisito: Docker Desktop abierto.

```bash
docker compose up --build
```

La primera vez tarda varios minutos porque descarga las imágenes y compila cada servicio.

## Cómo comprobar que funciona

- Eureka: http://localhost:8761 (deben aparecer los 4 servicios registrados)
- Usuarios a través del gateway: http://localhost:8080/api/usuarios/hola
- Catálogo a través del gateway: http://localhost:8080/api/catalogo/hola
- Ventas a través del gateway: http://localhost:8080/api/ventas/hola

Para apagar todo: `Ctrl + C` y luego `docker compose down`.
