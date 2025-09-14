-- Datos de ejemplo para la base de datos
-- Este script se ejecuta después del script de inicialización

USE franchise_db;

-- Crear las tablas si no existen (para evitar errores si Hibernate no las ha creado aún)
CREATE TABLE IF NOT EXISTS franchises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    created_at DATETIME(6),
    updated_at DATETIME(6)
);

CREATE TABLE IF NOT EXISTS branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone_number VARCHAR(20),
    franchise_id BIGINT,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    FOREIGN KEY (franchise_id) REFERENCES franchises(id)
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(10,2),
    stock INT,
    branch_id BIGINT,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    FOREIGN KEY (branch_id) REFERENCES branches(id)
);

-- Insertar franquicias de ejemplo (usando IDs altos para evitar conflictos)
INSERT IGNORE INTO franchises (id, name, description, created_at, updated_at) VALUES
(100, 'McDonalds', 'Cadena de restaurantes de comida rápida', NOW(), NOW()),
(101, 'KFC', 'Cadena de restaurantes de pollo frito', NOW(), NOW()),
(102, 'Subway', 'Cadena de restaurantes de sándwiches', NOW(), NOW()),
(103, 'Burger King', 'Cadena de hamburguesas', NOW(), NOW()),
(104, 'Pizza Hut', 'Cadena de pizzerías', NOW(), NOW());

-- Insertar sucursales de ejemplo
INSERT IGNORE INTO branches (id, name, address, phone_number, franchise_id, created_at, updated_at) VALUES
(100, 'McDonalds Centro', 'Calle 100 #15-20', '3001234567', 100, NOW(), NOW()),
(101, 'McDonalds Norte', 'Carrera 15 #93-47', '3001234568', 100, NOW(), NOW()),
(102, 'McDonalds Sur', 'Calle 80 #10-50', '3001234569', 100, NOW(), NOW()),
(103, 'KFC Chapinero', 'Calle 53 #13-10', '3001234570', 101, NOW(), NOW()),
(104, 'KFC Zona Rosa', 'Carrera 11 #82-71', '3001234571', 101, NOW(), NOW()),
(105, 'Subway Centro', 'Calle 19 #3-10', '3001234572', 102, NOW(), NOW()),
(106, 'Subway Norte', 'Carrera 7 #120-50', '3001234573', 102, NOW(), NOW()),
(107, 'Burger King Plaza', 'Calle 85 #11-30', '3001234574', 103, NOW(), NOW()),
(108, 'Pizza Hut Express', 'Calle 72 #11-20', '3001234575', 104, NOW(), NOW());

-- Insertar productos de ejemplo
INSERT IGNORE INTO products (id, name, description, price, stock, branch_id, created_at, updated_at) VALUES
(100, 'Big Mac', 'Hamburguesa con doble carne', 15.99, 75, 100, NOW(), NOW()),
(101, 'McNuggets', 'Nuggets de pollo (6 piezas)', 12.50, 50, 100, NOW(), NOW()),
(102, 'Papas Fritas', 'Papas fritas grandes', 8.99, 100, 100, NOW(), NOW()),
(103, 'Big Mac', 'Hamburguesa con doble carne', 15.99, 60, 101, NOW(), NOW()),
(104, 'McFlurry', 'Helado con Oreo', 9.99, 30, 101, NOW(), NOW()),
(105, 'Cuarto de Libra', 'Hamburguesa con queso', 13.99, 45, 101, NOW(), NOW()),
(106, 'McNuggets', 'Nuggets de pollo (10 piezas)', 18.50, 40, 102, NOW(), NOW()),
(107, 'Pollo Original', 'Pollo frito original (3 piezas)', 18.99, 40, 103, NOW(), NOW()),
(108, 'Papas KFC', 'Papas fritas estilo KFC', 7.99, 80, 103, NOW(), NOW()),
(109, 'Alitas Picantes', 'Alitas de pollo picantes (6 piezas)', 16.99, 35, 103, NOW(), NOW()),
(110, 'Pollo Original', 'Pollo frito original (2 piezas)', 14.99, 50, 104, NOW(), NOW()),
(111, 'Subway Club', 'Sándwich Club con 3 carnes', 14.99, 25, 105, NOW(), NOW()),
(112, 'Subway Veggie', 'Sándwich vegetariano', 11.99, 35, 105, NOW(), NOW()),
(113, 'Subway BMT', 'Sándwich con pepperoni, salami y jamón', 13.99, 30, 105, NOW(), NOW()),
(114, 'Subway Club', 'Sándwich Club con 3 carnes', 14.99, 20, 106, NOW(), NOW()),
(115, 'Subway Italiano', 'Sándwich con pepperoni y salami', 12.99, 25, 106, NOW(), NOW()),
(116, 'Whopper', 'Hamburguesa con carne, lechuga, tomate', 16.99, 40, 107, NOW(), NOW()),
(117, 'Whopper Jr', 'Hamburguesa pequeña', 12.99, 60, 107, NOW(), NOW()),
(118, 'Pizza Margherita', 'Pizza con tomate, mozzarella y albahaca', 18.99, 15, 108, NOW(), NOW()),
(119, 'Pizza Pepperoni', 'Pizza con pepperoni y queso', 20.99, 12, 108, NOW(), NOW());
