# Franchise API

API REST para la gestión de franquicias, sucursales y productos desarrollada con Spring Boot.

## Características

- ✅ Gestión completa de franquicias
- ✅ Administración de sucursales por franquicia
- ✅ Control de inventario de productos
- ✅ Sistema de caché con Spring Cache
- ✅ Validación de datos con Bean Validation
- ✅ Persistencia con MySQL y JPA/Hibernate
- ✅ Reducción de código boilerplate con Lombok

## Tecnologías

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Cache (Caffeine)**
- **MySQL 8.0**
- **Lombok**
- **Maven**

## Configuración

### Base de Datos

Crear la base de datos MySQL:

```sql
CREATE DATABASE franchise_db;
```

### Variables de Entorno

Configurar en `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/franchise_db
spring.datasource.username=root
spring.datasource.password=tu_password
```

## Endpoints

### Franquicias

- `POST /api/franchises` - Crear nueva franquicia
- `GET /api/franchises` - Listar todas las franquicias
- `GET /api/franchises/{id}` - Obtener franquicia por ID
- `PUT /api/franchises/{id}` - Actualizar franquicia
- `DELETE /api/franchises/{id}` - Eliminar franquicia

### Sucursales

- `POST /api/branches` - Crear nueva sucursal
- `GET /api/branches` - Listar todas las sucursales
- `GET /api/branches/{id}` - Obtener sucursal por ID
- `GET /api/branches/franchise/{franchiseId}` - Listar sucursales por franquicia
- `PUT /api/branches/{id}` - Actualizar sucursal
- `DELETE /api/branches/{id}` - Eliminar sucursal

### Productos

- `POST /api/products` - Crear nuevo producto
- `GET /api/products/{id}` - Obtener producto por ID
- `GET /api/products/branch/{branchId}` - Listar productos por sucursal
- `GET /api/products/franchise/{franchiseId}` - Listar productos por franquicia
- `PUT /api/products/{id}/stock` - Actualizar stock de producto
- `DELETE /api/products/{id}` - Eliminar producto
- `GET /api/products/franchise/{franchiseId}/max-stock` - Productos con mayor stock por sucursal

## Ejecución

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Estructura del Proyecto

```
src/main/java/com/nequi/franchise/
├── controller/     # Controladores REST
├── service/        # Lógica de negocio
├── repository/     # Acceso a datos
├── model/          # Entidades JPA
└── dto/            # Objetos de transferencia
```

## Cache

El sistema implementa cache automático para:
- Consultas de franquicias
- Consultas de sucursales por franquicia
- Consultas de productos
- Productos con mayor stock por franquicia

El cache se invalida automáticamente cuando se realizan operaciones de escritura.