-- Script de inicialización de la base de datos
-- Este script se ejecuta automáticamente cuando se crea el contenedor de MySQL

-- Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS franchise_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE franchise_db;

-- Crear usuario específico para la aplicación (si no existe)
CREATE USER IF NOT EXISTS 'franchise_user'@'%' IDENTIFIED BY 'franchise_password';

-- Otorgar permisos al usuario
GRANT ALL PRIVILEGES ON franchise_db.* TO 'franchise_user'@'%';

-- Aplicar los cambios
FLUSH PRIVILEGES;

-- Configuraciones adicionales para MySQL
SET GLOBAL sql_mode = 'STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO';
SET GLOBAL max_connections = 200;
