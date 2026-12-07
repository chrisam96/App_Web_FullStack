# APP FULLSTACK: Java  17/Spring Boot 3 + JS Vanilla/JQuery/Bootstrap 5
Aplicación web FullStack de aquitectura híbrida (MVC y REST) de administración de usuarios (CRUD) con autenticación mediante JWT por Cookies con resilencia (manejo de errores de autenticación y navegación).

Esta aplicación es autocontenida en un solo artefacto, es decir, en un solo .jar y configurada con una base de datos en H2 pero preparada para PosgreSQL y MySQL.


#java #spring #spring-boot #h2 #posgresql #mysql #spring-data-jpa #spring-mvc #spring-rest-api #controller #ajax #javascript #js #controller #rest-controller #jwt #jwt-filter #dispatch-servlet #cookie #thymeleaf

## Requisitos previos
Para su correcta ejecución de esta aplicación se debe tener con:
- JDK o JRE del Java 17 instalado.


## Ejecución
Para su ejecución, se debe contar con:
- Un archivo de las propiedades de entorno en formato .properties o .env

Una vez con el archivo dentro del mismo directorio de la aplicación web, se debe abrir la consola o terminal del sistema operativo y de acuerdo al formato del archivo de propiedades ejecutar:

.properties:

``` sh
java -jar backend-usuario-1.jar --spring.config.additional-location=file:./env.properties
```
.env:

``` sh
java -jar <app-name>.jar --spring.config.import=file:./<archivo>.env[.properties]
``` 

Donde `<archivo>` es el nombre de su archivo de propiedades.

Más detalles en el documento "Instrucciones de ejecución" en la carpeta ``"Ejecutables"``.

## Arquitectura

La aplicación al ser hibrída intregra 2 arquitecturas que esta compuestas por:

- **MVC**
    - _**Modelo**_: Esta subdividido en varias capas que manejan los endpoints de la _API REST_, servicio (lógica de negocio), datos y filtros
    - _**Vista**_: Las vistas en HTML (que integran _JS_ y _CSS_) se comunican con el back mediante _AJAX_ y son gestionadas por Thymeleaf en el backend
    - _**Controlador**_: Las rutas de navegación para las vistas se resuelven en _UsuarioWebController_ y para los errores en _PagsErrorController_.

- **REST**
    - El proveedor (y procesador) de datos es mediante _UsuarioRESTController_.java ofreciendo endpoints para el login, operaciones _CRUD_ y filtros de información al estar intercambiando _JSON_ (con el FrontEnd).

Mediante ``DispatcherServlet`` de Spring Web centraliza las peticiones y las dirige a UsuarioWebController (vistas gestionadas por el motor de **_Thymeleaf_**) y UsuarioRESTController (datos **_JSON_**) además de pasar por los filtros de intercepción, autorización y de cadena de responsabilidades.

## Tecnologías implementadas

Backend:  

- Java 17
- Spring boot 3
- Spring Data JPA
- Spring MVC
- Thymeleaf  (Motor de plantillas web)
- Spring Rest API  
- Controller (Para el renderizado de las vistas)
- REST-Controller (Para los endpoints)
- JSON Web Token (JWT)
- Cookies
- JWT Filter

FrontEnd:  

- Javascript
- JQuery
- Bootstrap 5
- AJAX

Empaquetado  

- Docker (para empaquetar la app)

Conexión a BD  

- PosgreSQL (configuración preparada)
- MySQL (configuración preparada)
- H2


## Caracterisitcas

La aplicación FullStack esta compuesta por FrontEnd y Backend las cuales integran las tecnologías y responsabilidades de:

### FrontEnd

Para la parte visual con la que interactúa el usuario elegí: 

- **JavaScript Vanilla**: Para manejar la lógica e interactividad de las páginas web con un enfoque más purista sin tener que apegarse a un framework concreto. 
- **Boostrap 5**: Para manejar el CSS de forma sencilla.
- **JQuery**: Librería que permite simplificar las llamadas de métodos del Javascript e identificación de componentes HTML.
- **HTML5**: Siendo el estándar del maquetado de las páginas web.
 
### BackEnd

Para el manejo de la lógica de negocio del lado del servidor se empleo:

- **Java 17**
- **Spring Boot 3**

Para la construcción de la aplicación, esto permite hacer la app tanto **MVC** como una **API REST**.

Con dichas tecnologías, en el backend se dividió las responsabilidades en:

- **Controllers**: Siendo el puente de entrada de datos, donde **_UsuarioWebController_** se encargá de las vistas por renderizar, **_UsuarioRESTController_** se encargá del intercambio de datos estructurados (y su procesamiento) en formato _JSON_.
- **Capa de Servicio**: La interfaz **_UsuarioService_** y su implementación **_UsuarioServiceImpl_** aislan la lógica de negocio (validación de credenciales, fecha de vigencia, estatus, obtención del _JWT_ y su integración en una _Cookie_ y cifrado de la contraseña con _hash SHA-256_ + _Base64_, así como las llamadas correspondientes a la capa de Persisitencia).
- **Persistencia**: Para las operaciones empleadas por el DAO, ejecutadas mediante Spring Data JPA, las clases **_UsuarioDAO_** / **_UsuarioDAOImpl_** encapsulan las operaciones de persistencia, siendo que esta última emplea _CriteriaBuilder_ (y _EntityManager_ para el Contexto de Persistencia[ _PersistenceContext_ ]) para consultas dinámicas.
- **Entidad**: Es el ente que representa la tabla de la base de datos en el back
- **DTO**: Transporta únicamente login y pass en las peticiones de autenticación sin acoplar ni exponer todos los campos de la entidad **_Usuario_**
- **Filtro de Intercepción de las peticiones**: La clase **_JWTFilter_** se encarga de recibir las peticiones (del _DispatcherServlet_)
- **Configuración CORS**: Este mecanismo de seguridad preparado para permitir o restringir peticiones HTTP de un servidor (o front) de otro dominio diferente esta programado para filtrar por _métodos HTTP, permitir la entrada y salida de ciertos Headers, permitir las credenciales mediante Cookies y permitir las peticiones ciertos origenes (IP + puerto autorizados)_.
- **Generación de JWT y Cookies**: Mediante este filtro que se ejecuta por cada petición realizada al Backend, se verifica la autenticidad del _JWT_, su contenido y vigencia. El _JWT_ esta empaquetado dentro de una Cookie programada para solo leerse mediante Http (_HttpOnly_) y solo permitirse enviar/recibirse si son del mismo dominio _(same-Site: Lax)_.
- **Inyección de dependencias**: Usando las anotaciones que viven dentro del contenedor de Spring ( **_Spring Context_** ), se aprovechan las facilidades y preconfiguraciones que brindan cada una de ellas. Entre las amptaciones usadas están _@Autowired, @Service, @Repository, @Component, @Configuration y @Bean_.

## Creditos
Yo, Christian Agüeros

## Pantallas

### Pantalla de Bienvenida
![alt text](App_Web_FullStack/imgs_readme/image-11.png)

### Home
![alt text](App_Web_FullStack/imgs_readme/image-12.png)

### Tablero de Usuarios

![alt text](App_Web_FullStack/imgs_readme/image-13.png)
![alt text](App_Web_FullStack/imgs_readme/image-14.png)

### Gestion de usuarios (separado por funciones)
![sc_gestor_registrar](App_Web_FullStack/imgs_readme/image-3.png)
&nbsp;
![sc_gestor_modificar](App_Web_FullStack/imgs_readme/image-4.png)
&nbsp;
![sc__gestor_eliminar](App_Web_FullStack/imgs_readme/image-5.png)

### Pantalla de error: 401 - Sin autorzación
![sc_error_401](App_Web_FullStack/imgs_readme/image-6.png)

### Pantalla de error: 403 - Sin permisos
![sc_error_403](App_Web_FullStack/imgs_readme/image-7.png)

### Pantalla de error: 404 - Página no encontrada
![sc_error_404](App_Web_FullStack/imgs_readme/image-8.png)

### Pantalla de error: 405 - Método HTTP No soportada
![sc_error_405](App_Web_FullStack/imgs_readme/image-9.png)

### Pantalla de error: 500 - Error del Servidor (Error génerico)
![sc_error_500](App_Web_FullStack/imgs_readme/image-10.png)
