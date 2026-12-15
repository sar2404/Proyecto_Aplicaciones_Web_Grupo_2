/* -----------------------------------------------------------------------
   FoodOrder - Script SQL definitivo (Avance 2)
   Crea la base de datos, el usuario, las 8 tablas y los datos de prueba.
   Se ejecuta completo en MySQL Workbench con una conexion administradora.
   ATENCION: borra la base foodorder si ya existe.
   ----------------------------------------------------------------------- */

/*Se elimina la base y el usuario si ya existen, para poder repetir el script*/
DROP SCHEMA IF EXISTS foodorder;
DROP USER IF EXISTS 'usuario_foodorder'@'localhost';

/*Se crea la base de datos del proyecto*/
CREATE SCHEMA foodorder;

/*Se crea el usuario del proyecto*/
CREATE USER 'usuario_foodorder'@'localhost'
IDENTIFIED BY 'Foodorder_Clave1.';

/*Se asignan los permisos al usuario*/
GRANT ALL PRIVILEGES ON foodorder.*
TO 'usuario_foodorder'@'localhost';
FLUSH PRIVILEGES;

/*Se utiliza la base de datos del proyecto*/
USE foodorder;

/* ---------------------------------------------------------------------
   TABLAS DE SEGURIDAD (usuario, rol, usuario_rol, ruta)
   --------------------------------------------------------------------- */

/*1. Usuarios del sistema. El correo es el nombre de usuario para el login*/
CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

/*2. Roles de seguridad*/
CREATE TABLE rol (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    rol VARCHAR(20) NOT NULL UNIQUE
);

/*3. Tabla intermedia: un usuario tiene muchos roles y un rol muchos usuarios*/
CREATE TABLE usuario_rol (
    id_usuario INT NOT NULL,
    id_rol INT NOT NULL,
    PRIMARY KEY (id_usuario, id_rol),
    FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario),
    FOREIGN KEY (id_rol)
        REFERENCES rol(id_rol)
);

/*4. Rutas del sistema y el rol que necesitan. Las carga SecurityConfig*/
CREATE TABLE ruta (
    id_ruta INT AUTO_INCREMENT PRIMARY KEY,
    ruta VARCHAR(255) NOT NULL,
    id_rol INT NULL,
    requiere_rol BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (id_rol)
        REFERENCES rol(id_rol)
);

/* ---------------------------------------------------------------------
   TABLAS DEL MENU (categoria, producto)
   --------------------------------------------------------------------- */

/*5. Categorias del menu*/
CREATE TABLE categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255)
);

/*6. Productos del menu*/
CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    imagen VARCHAR(1024),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    id_categoria INT NOT NULL,
    FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria)
);

/* ---------------------------------------------------------------------
   TABLAS TRANSACCIONALES (pedido, detalle_pedido)
   --------------------------------------------------------------------- */

/*7. Encabezado del pedido*/
CREATE TABLE pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    id_usuario INT NOT NULL,
    FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
);

/*8. Lineas del pedido. Un producto aparece una sola vez por pedido*/
CREATE TABLE detalle_pedido (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    subtotal DECIMAL(10,2) NOT NULL,
    UNIQUE (id_pedido, id_producto),
    FOREIGN KEY (id_pedido)
        REFERENCES pedido(id_pedido),
    FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto)
);

/* -----------------------------------------------------------------------
   DATOS DE PRUEBA
   ----------------------------------------------------------------------- */

/*Roles*/
INSERT INTO rol (id_rol, rol) VALUES
(1, 'ADMINISTRADOR'),
(2, 'COCINA'),
(3, 'CLIENTE');

/*Usuarios ficticios. Las claves estan en el README:
  cliente@foodorder.test / Cliente_Prueba1
  admin@foodorder.test   / Admin_Prueba1
  cocina@foodorder.test  / Cocina_Prueba1
  inactivo@foodorder.test / Cliente_Prueba1 (no puede entrar, activo = FALSE)*/
INSERT INTO usuario (id_usuario, nombre, correo, contrasena, activo) VALUES
(1, 'Cliente Prueba', 'cliente@foodorder.test', '$2a$10$/p5uqZKw7vV5nrevu3egIeHbOgvjNWxcgI.PxrqQsHrTstXBaX4Y2', TRUE),
(2, 'Administrador Prueba', 'admin@foodorder.test', '$2a$10$QYL4IV4EVOhPdqjmWwQ26..jbd9UBJ8A0Icz6o8SafKBaGNwU/kAS', TRUE),
(3, 'Cocina Prueba', 'cocina@foodorder.test', '$2a$10$vk.PyTEK/rP7VA2nl3XlHuJeL1u.Orjf/tTOIhA6jYeFfwFu0ixhi', TRUE),
(4, 'Cliente Inactivo', 'inactivo@foodorder.test', '$2a$10$/p5uqZKw7vV5nrevu3egIeHbOgvjNWxcgI.PxrqQsHrTstXBaX4Y2', FALSE);

/*Roles de cada usuario. Igual que en clase, los roles se acumulan:
  el administrador tambien es cocina y cliente, la cocina tambien es cliente*/
INSERT INTO usuario_rol (id_usuario, id_rol) VALUES
(1, 3),
(2, 1), (2, 2), (2, 3),
(3, 2), (3, 3),
(4, 3);

/*Rutas publicas (requiere_rol = FALSE)*/
INSERT INTO ruta (ruta, id_rol, requiere_rol) VALUES
('/', NULL, FALSE),
('/login', NULL, FALSE),
('/registro/**', NULL, FALSE),
('/acceso_denegado', NULL, FALSE),
('/error', NULL, FALSE),
('/webjars/**', NULL, FALSE),
('/css/**', NULL, FALSE),
('/js/**', NULL, FALSE);

/*Rutas que requieren un rol*/
INSERT INTO ruta (ruta, id_rol, requiere_rol) VALUES
('/panel', 1, TRUE),
('/producto/**', 1, TRUE),
('/categoria/**', 1, TRUE),
('/usuario/**', 1, TRUE),
('/pedido/listado', 1, TRUE),
('/pedido/cocina', 2, TRUE),
('/pedido/estado', 2, TRUE),
('/carrito/**', 3, TRUE),
('/pedido/historial', 3, TRUE),
('/pedido/detalle/**', 3, TRUE);

/*Categorias del menu*/
INSERT INTO categoria (id_categoria, nombre, descripcion) VALUES
(1, 'Platos fuertes', 'Comidas principales del restaurante'),
(2, 'Bebidas', 'Refrescos naturales y bebidas calientes'),
(3, 'Postres', 'Opciones dulces para cerrar la comida');

/*Productos del menu. El ultimo esta desactivado para probar la regla RN03*/
INSERT INTO producto (id_producto, nombre, descripcion, precio, imagen, estado, id_categoria) VALUES
(1, 'Casado de pollo', 'Arroz, frijoles, ensalada, platano maduro y pollo a la plancha', 4500.00, NULL, TRUE, 1),
(2, 'Arroz con camarones', 'Arroz salteado con camarones y vegetales', 6200.00, NULL, TRUE, 1),
(3, 'Refresco de cas', 'Refresco natural en agua', 1500.00, NULL, TRUE, 2),
(4, 'Cafe chorreado', 'Cafe costarricense recien chorreado', 1200.00, NULL, TRUE, 2),
(5, 'Tres leches', 'Porcion de queque tres leches', 2300.00, NULL, TRUE, 3),
(6, 'Olla de carne', 'Disponible solo los fines de semana', 5500.00, NULL, FALSE, 1);

/*Pedidos de ejemplo del cliente, para tener historial desde el inicio*/
INSERT INTO pedido (id_pedido, total, estado, id_usuario) VALUES
(1, 7500.00, 'Entregado', 1),
(2, 6200.00, 'Pendiente', 1);

INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, subtotal) VALUES
(1, 1, 1, 4500.00),
(1, 3, 2, 3000.00),
(2, 2, 1, 6200.00);
