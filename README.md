# Franchise API

API REST para la gestión de franquicias, sucursales y productos desarrollada con Spring Boot.

## Características

- ✅ Gestión completa de franquicias
- ✅ Administración de sucursales por franquicia
- ✅ Control de inventario de productos
- ✅ **Actualización específica de nombres** (nuevo)
- ✅ Sistema de caché con Spring Cache
- ✅ Validación de datos con Bean Validation
- ✅ Persistencia con MySQL y JPA/Hibernate
- ✅ Reducción de código boilerplate con Lombok
- ✅ **Logging profesional** con SLF4J
- ✅ **Documentación API con Swagger/OpenAPI**
- ✅ **Infraestructura como Código con Terraform**

## Tecnologías

- **Java 21**
- **Spring Boot 3.3.0**
- **Spring Data JPA**
- **Spring Cache (Caffeine)**
- **Spring Boot Validation**
- **MySQL 8.0**
- **Lombok**
- **SLF4J + Logback**
- **Maven**
- **Terraform**
- **AWS RDS**
- **Docker**

## Configuración

### Base de Datos

Crear la base de datos MySQL:

```sql
CREATE DATABASE franchise_db;
```

### Variables de Entorno

Configurar en `application.yml`:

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
- `PATCH /api/franchises/{id}/name` - **Actualizar solo el nombre** (nuevo)
- `DELETE /api/franchises/{id}` - Eliminar franquicia

### Sucursales

- `POST /api/branches` - Crear nueva sucursal
- `GET /api/branches` - Listar todas las sucursales
- `GET /api/branches/{id}` - Obtener sucursal por ID
- `GET /api/branches/franchise/{franchiseId}` - Listar sucursales por franquicia
- `PUT /api/branches/{id}` - Actualizar sucursal
- `PATCH /api/branches/{id}/name` - **Actualizar solo el nombre** (nuevo)
- `DELETE /api/branches/{id}` - Eliminar sucursal

### Productos

- `POST /api/products` - Crear nuevo producto
- `GET /api/products/{id}` - Obtener producto por ID
- `GET /api/products/branch/{branchId}` - Listar productos por sucursal
- `GET /api/products/franchise/{franchiseId}` - Listar productos por franquicia
- `PUT /api/products/{id}/stock` - Actualizar stock de producto
- `PATCH /api/products/{id}/name` - **Actualizar solo el nombre** (nuevo)
- `DELETE /api/products/{id}` - Eliminar producto
- `GET /api/products/franchise/{franchiseId}/max-stock` - Productos con mayor stock por sucursal

## Ejecución

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Ejemplos de Uso

### Actualización de Nombres (Nuevos Endpoints)

#### Actualizar nombre de franquicia
```bash
curl -X PATCH http://localhost:8080/api/franchises/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonalds Actualizado"}'
```

#### Actualizar nombre de sucursal
```bash
curl -X PATCH http://localhost:8080/api/branches/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Sucursal Centro Actualizada"}'
```

#### Actualizar nombre de producto
```bash
curl -X PATCH http://localhost:8080/api/products/1/name \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac Actualizado"}'
```

### Validaciones

Los endpoints de actualización de nombres incluyen las siguientes validaciones:

- **Nombre obligatorio**: No puede estar vacío
- **Longitud**: Entre 2 y 100 caracteres
- **Unicidad**: 
  - Franquicias: Nombre único globalmente
  - Sucursales: Nombre único por franquicia
  - Productos: Nombre único por sucursal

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

El cache se invalida automáticamente cuando se realizan operaciones de escritura, incluyendo:
- Creación, actualización y eliminación de entidades
- **Actualización de nombres** (nuevos endpoints PATCH)

## Logging

El sistema incluye logging profesional con SLF4J:

- **INFO**: Operaciones exitosas y solicitudes HTTP
- **DEBUG**: Detalles de consultas y respuestas
- **ERROR**: Errores y excepciones con contexto completo
- **Trazabilidad**: Logs de entrada y salida para debugging

### Ejemplo de logs:
```
INFO  - Solicitud PATCH para actualizar nombre de franquicia ID: 1 a: McDonalds Actualizado
INFO  - Actualizando nombre de franquicia con ID: 1 a: McDonalds Actualizado
INFO  - Nombre de franquicia actualizado exitosamente: McDonalds -> McDonalds Actualizado (ID: 1)
INFO  - Nombre de franquicia actualizado exitosamente con ID: 1
```

## 🏗️ Infraestructura como Código

El proyecto incluye infraestructura como código con **Terraform** para aprovisionar la persistencia de datos en AWS.

### Características de la Infraestructura

- **AWS RDS MySQL** con alta disponibilidad
- **VPC** con subnets públicas y privadas
- **Security Groups** configurados para seguridad
- **CloudWatch** para monitoreo y alertas
- **Backups automáticos** con retención configurable
- **Performance Insights** habilitado
- **Parámetros optimizados** para MySQL

### Despliegue Rápido

```bash
# 1. Configurar variables
cd terraform
cp terraform.tfvars.example terraform.tfvars
# Editar terraform.tfvars con tus valores

# 2. Desplegar infraestructura
./deploy.sh

# 3. Configurar aplicación
./info.sh --env > ../.env
# Editar .env con la contraseña de la base de datos
```

### Gestión de Infraestructura

```bash
# Ver información completa
./info.sh

# Solo información de base de datos
./info.sh --database

# Variables de entorno para la aplicación
./info.sh --env

# Destruir infraestructura
./destroy.sh
```

### Costos Estimados

- **Desarrollo**: ~$65-70/mes
- **Producción**: Optimizable con instancias reservadas

📖 **Documentación completa**: [terraform/README.md](terraform/README.md)

## Pruebas

El proyecto incluye un conjunto completo de pruebas unitarias:

### Cobertura de Pruebas
- **62 pruebas** en total
- **100% de cobertura** en los nuevos endpoints
- **Pruebas de servicios**: Validación de lógica de negocio
- **Pruebas de controladores**: Validación de endpoints REST
- **Pruebas de integración**: Verificación de flujos completos

### Ejecutar Pruebas
```bash
./mvnw test
```

### Nuevas Pruebas Implementadas
- ✅ **12 pruebas** para métodos `updateName` en servicios
- ✅ **9 pruebas** para endpoints PATCH de actualización de nombres
- ✅ Casos de éxito, validaciones y manejo de errores
- ✅ Verificación de respuestas JSON y códigos de estado HTTP