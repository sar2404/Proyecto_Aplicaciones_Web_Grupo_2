# FoodOrder
Proyecto del curso de desarrollo de aplicaciones web.
## Descripción

FoodOrder plantea como propuesta la realización de un sistema web orientado a la gestión y realización de pedidos para un restaurante.
El proyecto busca digitalizar el proceso de consulta del menú, selección de productos, generación de pedidos y seguimiento de las órdenes mediante una plataforma web.
El sistema estará dirigido principalmente a tres tipos de usuarios: clientes, administradores y encargados de cocina.

## Objetivo

Diseñar y desarrollar FoodOrder, un sistema web de pedidos para restaurante que permita gestionar el menú, registrar pedidos y consultar su estado mediante una plataforma centralizada. 

## Integrantes

- Santiago Alfaro Rodríguez
- Sofía Camacho Farfán
- Jennifer Calderón Cordero
- Esteban Bernardo Padilla Monge

## Tecnologías

- Java 21
- Spring Boot
- Spring Security
- HTML5
- CSS
- Thymeleaf
- Bootstrap
- Hibernate / JPA
- MySQL
- OpenPDF
- Git
- GitHub

## Estado actual

### Avance anterior

- Configuración de Maven con Java 21 y conexión a MySQL.
- Entidades Categoria, Producto, Usuario, Pedido y DetallePedido con sus relaciones JPA.
- Repositorios, servicios, controladores y vistas Thymeleaf con Bootstrap para productos, categorías, usuarios, carrito y pedidos.
- Plantilla con fragmentos de encabezado y pie de página.
- Archivo messages.properties para los textos de pantalla.

### Avance 3

Base de datos y arquitectura:

- Script único sql/foodorder_definitivo.sql con 8 tablas relacionadas por llaves primarias y foráneas: usuario, rol, usuario_rol, ruta, categoria, producto, pedido y detalle_pedido.
- Nuevas entidades Rol y Ruta. Usuario se relaciona con Rol mediante la tabla usuario_rol.
- Consultas derivadas, consulta JPQL (productos por categoría) y consulta SQL nativa (total vendido).
- Diagrama de la base de datos en docs/diagrama_bd.png.

Seguridad y transacciones:

- Inicio y cierre de sesión con Spring Security y contraseñas cifradas con BCrypt.
- Roles ADMINISTRADOR, COCINA y CLIENTE. Los roles se acumulan: el administrador también tiene los permisos de cocina y cliente, y cocina también los de cliente.
- Las rutas permitidas para cada rol se leen de la tabla ruta.
- Página de acceso denegado cuando un usuario entra a una ruta que no le corresponde.
- Los usuarios inactivos no pueden iniciar sesión.
- Carrito en sesión con modificación de cantidades.
- Confirmación del pedido con @Transactional: se guardan el pedido y sus detalles en una sola transacción.

Se verificó la compilación, el arranque, el inicio de sesión de cada rol, las restricciones de rutas y el registro de pedidos en MySQL.

### Idiomas y celular

La pagina ya se puede ver en espanol y en ingles. Se cambia con el boton del mundo que sale en el menu. Tambien cambian los avisos, los estados del pedido y los roles. Los platos y las categorias vienen de la base, entonces esos se quedan en espanol.

Los textos estan en messages_es.properties y messages_en.properties. Si se agrega uno nuevo hay que ponerlo en los dos y tambien en messages.properties.

En celular las tablas se mueven hacia los lados y nada se sale de la pantalla. Todas las paginas quedaron con el mismo color naranja.

Las capturas estan en docs/capturas.

### Investigacion adicional

Investigamos OpenPDF, una libreria gratuita de Java para crear archivos PDF. No se vio en el curso. La usamos para el comprobante del pedido.

Desde el detalle del pedido el cliente baja su comprobante con los productos, las cantidades y el total. Le sirve para guardarlo o imprimirlo, y sale en el idioma que tenga puesto. Cada cliente solo puede bajar los suyos.

La libreria se agrego en el pom.xml. El PDF se arma en ComprobanteService y PedidoController lo manda como descarga. Para eso usamos ResponseEntity, porque el navegador recibe un archivo y no una pagina.

### Historias de usuario

- Implementadas: HU01, HU02, HU03, HU04, HU05, HU07, HU08, HU09, HU10, HU11, HU12, HU13, HU14, HU15, HU16, HU17, HU18, HU19 y HU20.
- Pendiente: HU06.

Las imágenes de los productos se registran por URL. La fecha del pedido se genera automáticamente en MySQL.

## Ejecución

### Requisitos

- JDK 21.
- MySQL Server 8 y MySQL Workbench.
- Apache NetBeans con soporte para proyectos Maven.
- Conexión a internet para descargar las dependencias durante la primera compilación.

### Configuración de la base de datos

1. Iniciar MySQL Server.
2. Abrir MySQL Workbench con una conexión administradora.
3. Abrir el archivo sql/foodorder_definitivo.sql ubicado en la raíz del repositorio.
4. Ejecutar el script completo.

El script crea la base de datos foodorder, el usuario usuario_foodorder, las 8 tablas y los datos de prueba.

Atención: el script borra la base foodorder y el usuario usuario_foodorder si ya existen, por lo que se pierden los datos que se hayan agregado.

Los archivos sql/creaTabla.sql y sql/datosPrueba.sql corresponden al avance anterior y ya no deben ejecutarse, porque no incluyen las tablas de seguridad.

### Usuarios de prueba

Son usuarios ficticios creados por sql/foodorder_definitivo.sql:

| Rol | Correo | Contraseña |
|---|---|---|
| Cliente | cliente@foodorder.test | Cliente_Prueba1 |
| Administrador | admin@foodorder.test | Admin_Prueba1 |
| Cocina | cocina@foodorder.test | Cocina_Prueba1 |
| Cliente inactivo (no puede entrar) | inactivo@foodorder.test | Cliente_Prueba1 |

### Configuración de la aplicación

El archivo foodorder/src/main/resources/application.properties contiene la conexión local:

- Servidor: localhost.
- Puerto de MySQL: 3306.
- Base de datos: foodorder.
- Usuario: usuario_foodorder.
- Contraseña: la definida en sql/foodorder_definitivo.sql.

### Arranque desde NetBeans

1. Abrir el proyecto ubicado en la carpeta foodorder.
2. Seleccionar JDK 21 como plataforma Java.
3. Mantener MySQL Server encendido.
4. Ejecutar Clean and Build y comprobar que termine con BUILD SUCCESS.
5. Ejecutar Run.
6. Esperar el mensaje Started FoodorderApplication.
7. Abrir http://localhost/ en el navegador.

La aplicación utiliza el puerto 80, que debe estar disponible.

La página inicial muestra el menú con los productos disponibles y permite filtrarlos por categoría.

## Acuerdo preliminar de trabajo por ramas

Para mantener un desarrollo organizado y permitir identificar los aportes realizados por cada integrante, se establece inicialmente el siguiente flujo de trabajo:

- `main`: será la rama principal y contendrá las versiones estables e integradas del proyecto.
- `feature/nombre-funcionalidad`: se utilizará para desarrollar nuevas funcionalidades.
- `fix/nombre-correccion`: se utilizará para realizar correcciones específicas.

Ejemplos de nombres de ramas que podrían utilizarse durante el desarrollo:

- `feature/autenticacion-roles`
- `feature/menu-productos`
- `feature/carrito-compras`

El objetivo de esta sección es que cada integrante trabajará en una rama asociada a la funcionalidad o tarea que tenga asignada.
Cuando una funcionalidad esté lista, se realizará un Pull Request hacia `main`. Antes de integrar los cambios, al menos otro integrante del equipo deberá revisarlos.
Los conflictos u observaciones encontrados durante la revisión deberán resolverse antes de realizar la integración a la rama principal.
Los commits deberán ser descriptivos y representar cambios concretos realizados durante el desarrollo.
Este acuerdo es preliminar y podrá ajustarse conforme avance el proyecto.
