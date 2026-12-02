# CONSDIERACIONES



## DIFERENCIA DE USO ENTER @Controller y @RestController

Puedes combinar ambos tipos de controladores en el mismo proyecto:

- @RestController: endpoints que responden JSON.
- @Controller: endpoints que responden vistas HTML.



## @Controller y @RequestMapping

Hay dos detalles importantes:
1. Utilizo @Controller, no @RestController, porque quiero resolver vistas
	y no devolver cadenas de texto como respuesta.
2. Utilizo @RequestMapping sin especificar method. Esto evita restringir 
	esos métodos de controlador a GET y HEAD.
	
Con esta alternativa, en un entorno Servlet en el que el despacho de error 
conserve el método original, un POST también podrá ser atendido por el 
controlador.

Esto requiere un mecanismo de resolución de vistas como Thymeleaf.



## ¿Cómo recibir ese null en Spring MVC?

@RequestBody(required = false) UsuarioCredenciales datos) 

Por defecto, @RequestBody tiene required = true.Si el convertidor JSON 
devuelve null y el parámetro es obligatorio, Spring puede interpretar que 
falta el cuerpo de la petición y lanzar HttpMessageNotReadableException.

Con required = false, permites que el parámetro reciba null. La documentación 
de Spring especifica expresamente este comportamiento.



## SOBRE PAGINAS ESTATICAS Y LOS METODOS HTTP QUE ACEPTAN

A diferencia de las páginas estáticas puras que solo responden a 
peticiones GET y HEAD (provocando un error 405 Method Not Allowed 
cuando sendError() hace un forward interno de una petición POST, 
PUT o DELETE), un controlador de Spring puede recibir cualquier 
método HTTP y devolver la vista HTML que tú decidas con el nombre 
personalizado que prefieras

Spring MVC utiliza normalmente ResourceHttpRequestHandler para servir 
recursos estáticos. Este manejador está configurado para aceptar GET y 
HEAD, y gestiona OPTIONS de forma especial.



## DIFERENCIA ENTRE contentType y dataType 

Hay una diferencia entre estas dos propiedades:
- contentType: indica al backend qué formato estás enviando.
- dataType: indica a jQuery qué formato esperas recibir.
Como data ya es una cadena JSON, no necesitas establecer processData: false.



## setStatus() y sendError()

sendError() establece el estado de error y activa el mecanismo de gestión 
de errores si corresponde. Además, limpia el buffer de la respuesta.
/*-----------------------------------------------------------------------------------*/





# SOBRE Thymeleaf

Thymeleaf es un motor de plantillas que Spring Boot puede integrar 
automáticamente con Spring MVC.



## ¿Es obligatorio utilizar Thymeleaf?
No. Spring MVC dispone de la abstracción View y de los ViewResolver, 
por lo que puedes incorporar distintos mecanismos de presentación.



## ¿ES OBLIGATORIO USAR ETIQUETAS Thymeleaf?

Thymeleaf no te obliga a modificar tu HTML. Puedes escribir HTML 
convencional, con sus etiquetas habituales 
(html, head, body, div, p, script, etc.). 

Las propiedades y atributos th:* son opcionales: solamente los necesitas 
cuando quieres incorporar funcionalidades de Thymeleaf, como mostrar 
variables del backend, iterar colecciones o generar enlaces dinámicos.



## CONSIDERACION DE SU USO

-> No necesitas Spring Security para utilizar Thymeleaf.
-> Se debe usar la cabecera de etiqueta por debajo del <html>:
	<html xmlns:th="http://www.thymeleaf.org">
-> Se debe eliminar la propiedad de spring.mvc.view.suffix=.html
	del application.properties



## AGREGAR DEPENDENCIA

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>

NOTA:
Al utilizar el parent de Spring Boot o su BOM, no necesitas especificar 
manualmente la versión.



## SOBRE EL application.properties

Eliminar:
	spring.mvc.view.suffix=.html
	
Agregar:
		
# Ruta del controlador de errores
	# Spring Boot 2.x	
	spring.web.error.path=/errores
	
	# Spring Boot 3.x
	server.error.path=/errores
	
	# Spring Boot 4.x
	spring.web.error.path=/errores

# Thymeleaf
	spring.thymeleaf.prefix=classpath:/templates/
	spring.thymeleaf.suffix=.html

NOTA:
	Los dos valores de Thymeleaf son predeterminados, así que puedes omitirlos
	si no necesitas modificarlos.


## ESTRUCTURA DE RECURSOS AL IMPLEMENTARLO

Observa que las páginas están dentro de templates, no de static.

src/
 └── main/
     └── resources/
         ├── templates/
         │   └── errores/
         │       ├── sinAutorizacion.html
         │       ├── sinPermisos.html
         │       ├── paginaNoEncontrada.html
         │       ├── metodoNoSoportado.html
         │       └── error.html
         │
         └── static/
             ├── css/
             ├── js/
             └── asset/

La diferencia consta de:

|Directorio			|Función|
---
|templates			|Contiene vistas que procesará Thymeleaf.				|
|static	 			|Contiene recursos que Spring Boot entrega directamente.|




## FLUJO DE TRABAJO DE THYMELEAF

Puedes crear controladores MVC normales:

``` java
@Controller
public class SitioController {

    @GetMapping("/sitio/gestion-usuarios")
    public String gestionUsuarios() {

        return "sitio/gestion-usuarios";
    }
}
```

Cuando el controlador retorna:

``` java
return "sitio/gestion-usuarios";
```

Thymeleaf resuelve:

``` html
templates/sitio/gestion-usuarios.html
```



## ¿Hay conflicto entre Thymeleaf y el Controlador personalizado?

No hay ningún conflicto; al contrario, son la combinación ideal porque:
• Sin Thymeleaf (Archivos estáticos en /static): Spring MVC trata los .html 
estáticos como recursos manejados por ResourceHttpRequestHandler, el cual 
está programado estrictamente para rechazar peticiones que no sean GET o HEAD. 

Además, en un @Controller normal, devolver "sinAutorizacion" sin Thymeleaf 
provocaría un bucle infinito de error 404 porque Spring buscaría un archivo JSP.

• Con Thymeleaf: Thymeleaf toma el String que devuelve tu @Controller 
(por ejemplo, "errores/sinAutorizacion"), busca el archivo sinAutorizacion.html 
en resources/templates/, lo procesa en el servidor (permitiéndote incluso 
mostrar datos dinámicos como el mensaje del error del JWT) y devuelve el HTML 
final al navegador sin importar si la petición original fue un POST o un GET.



## Alternativas más relevantes son:

|Tecnología		|Uso					|
---
|Thymeleaf		|Plantillas HTML dinámicas
|FreeMarker		|Plantillas dinámicas
|Mustache		|Plantillas con sintaxis sencilla
|JSP			|Vistas Java Server Pages
|Implementación propia de View	|Renderizado personalizado



¿Puedo eliminar WebServerFactoryCustomizer?
Sí. Puedes eliminar completamente tu clase PagsErrorConfiguration 
si solamente la utilizabas para registrar las páginas de error.




/*-----------------------------------------------------------------------------------*/
# SOBRE prefijos y sujfos EN EL application.properties



## ¿Qué hacer con spring.mvc.view.suffix=.html?

Debes eliminarlo o comentarlo (poniendo un # al inicio), 
especialmente si vas a usar Thymeleaf o plantillas HTML.

• Por qué: Thymeleaf tiene su propio motor de resolución de vistas 
	(ThymeleafViewResolver) que ya añade el sufijo .html automáticamente 
	y busca los archivos dentro de src/main/resources/templates/.
	
• El problema: Si dejas spring.mvc.view.suffix=.html activo, Spring 
	intentará configurar un InternalResourceViewResolver (pensado 
	originalmente para archivos JSP) que buscará tus páginas en otra 
	ruta o entrará en conflicto al resolver los nombres de tus vistas.

En resumen:

- si NO USAS Thymeleaf ->  
	Puedes usar spring.mvc.view.suffix=.html (aunque es el valor por defecto)
	
- si SI USAS Thymeleaf ->  
	Debes eliminar spring.mvc.view.suffix=.html para evitar conflictos y
	bucles de redirección



## Las application.properties que se usan CON Thymeleaf son:
	
Eliminar:
	spring.mvc.view.suffix=.html
	
Agregar:
		
	# Spring Boot 2.x
	error.path=/errores #(o la ruta personalizada)
	
	# Spring Boot 3.x
	server.error.path=/errores
	
	# Spring Boot 4.x
	spring.web.error.path=/errores

	# Thymeleaf
	spring.thymeleaf.prefix=classpath:/templates/
	spring.thymeleaf.suffix=.html
	
Los dos valores de Thymeleaf son predeterminados, así que puedes omitirlos 
si no necesitas modificarlos.


/*-----------------------------------------------------------------------------------*/ 
# SOBRE setEstatus() y setError(HttpServletResponse.Enum)

sendError() establece el estado de error y activa el mecanismo de gestión 
de errores si corresponde. Además, limpia el buffer de la respuesta.

setError() ya incluye el parámetro de HttpServletResponse.Enum 






/*-----------------------------------------------------------------------------------*/

# SOBRE EL @Controller Y EL  @RestController
# SOBRE VALORES QUE ENVIA Y RECIBE EN EL AJAX
# SOBRE sessionStorage.setItem("", value) Y Cookies

/*-----------------------------------------------------------------------------------*/
# CONFIGURACION CON AJAX EN js 
	Y JAVA CON WebServerFactoryCustomizer  
	
Esta combinación ES INFLEXIBLE y no permite maniobrar mucho con la ruta 
de los errores.

En donde se asocian los nombres de las plantillas indivdualmente con los 
código HTTP 


REQUIERE:

-> crear un bean (sin @Order) de tipo: 
	WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> 
		webServerFactoryCustomizer()

@Bean
public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> webServerFactoryCustomizer() {
	return factory -> {
		//log.info("=== Registrando páginas de error personalizadas ===");
		
		ErrorPage error401 = new ErrorPage(HttpStatus.UNAUTHORIZED, "/errores/sinAutorizacion.html");
		ErrorPage error403 = new ErrorPage(HttpStatus.FORBIDDEN, "/errores/sinPermisos.html");
		ErrorPage error404 = new ErrorPage(HttpStatus.NOT_FOUND, "/errores/paginaNoEncontrada.html");
		ErrorPage error405 = new ErrorPage(HttpStatus.METHOD_NOT_ALLOWED, "/errores/excepBackMetodoNoSoportado.html");
		ErrorPage error500 = new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/errores/error.html");
		
		factory.addErrorPages(error404, error401, error403, error500, error405);
	};
}





/*-----------------------------------------------------------------------------------*/	
# CONFIGURACIONES CON UN
#		@Component implements ErrorViewResolver
	
NOTA:
==>> REQUIERE Thymeleaf 
==>> NO REQUIERE de @RequestMapping ni derivados
==>> REQUIERE implements ErrorViewResolver y @Component  
	
Decide que vista va a utilizar para un error dado un codigo HTTP Status pero no
permite recibir. 

Esta combinación permite personalizar tanto la ruta del controlador de errores 
como los nombres de las plantillas, sin que se tenga que registrar 
individualmente cada código HTTP mediante WebServerFactoryCustomizer.

==>> Para implementarlo se debe sobreescribir el método de 
 
@Override
public ModelAndView resolveErrorView(
    HttpServletRequest request,
    HttpStatus status,
    Map<String, Object> model
) 

En esta implementación:
- status: contiene el código de error.
- model: contiene los atributos que Spring Boot recopiló sobre el error.
- vista: determina qué plantilla se debe renderizar. Es decir, que pág web (HTML)
- El constructor de ModelAndView recibe también el status para conservarlo 
en la respuesta.


==>> En el application.properties:

Agregar:
		
	# Spring Boot 2.x	
	spring.web.error.path=/errores
	
	# Spring Boot 3.x
	server.error.path=/errores
	
	# Spring Boot 4.x
	spring.web.error.path=/errores

	# Thymeleaf
	spring.thymeleaf.prefix=classpath:/templates/
	spring.thymeleaf.suffix=.html


``` java
@Component
public class PaginasErrorResolver implements ErrorViewResolver {

    @Override
    public ModelAndView resolveErrorView(
            HttpServletRequest request,
            HttpStatus status,
            Map<String, Object> model) {

        String vista;

        switch (status.value()) {

            case 401:
                vista = "errores/sinAutorizacion";
                break;

            case 403:
                vista = "errores/sinPermisos";
                break;

            case 404:
                vista = "errores/paginaNoEncontrada";
                break;

            case 405:
                vista = "errores/metodoNoSoportado";
                break;

            case 500:
                vista = "errores/error";
                break;

            default:
                vista = "errores/error";
                break;
        }

        return new ModelAndView(vista, model, status);
    }
}
```





# CONFIGURACIONES A TRAVES DE UN 
#		@Controller implements ErrorController
		
NOTA:
==>> REQUIERE THYMELEAF 
==>> REQUIERE USAR @RequestMapping ni derivados 
==>> REQUIERE implements ErrorController y @Controller  
	
Esta combinación permite personalizar tanto la ruta del controlador de errores 
como los nombres de las plantillas, sin tener que registrar 
individualmente cada código HTTP mediante WebServerFactoryCustomizer.

La diferencia fundamental es esta:
- ErrorViewResolver: decide qué vista utilizar para un error.
- @Controller personalizado: recibe la petición de error y tú decides cómo 
	gestionarla completamente.
	
Si buscas mayor personalización, el segundo mecanismo te proporciona más 
control.

NOTA:

	=> Usa @Controller, no @RestController, porque se quiere resolver vistas y no devolver cadenas de texto (tales com JSON. XML, etc) como respuesta.

	=> Usa @RequestMapping sin especificar method para evitar restringir esos métodos de controlador a GET y HEAD.

==>> En el application.properties:

Agregar:
		
	# Spring Boot 2.x	
	error.path=/errores
	
	# Spring Boot 3.x
	server.error.path=/errores
	
	# Spring Boot 4.x
	spring.web.error.path=/errores

	# Thymeleaf
	spring.thymeleaf.prefix=classpath:/templates/
	spring.thymeleaf.suffix=.html


``` java
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;


/* 
	Al no especificar 'method' en @RequestMapping, 
	acepta GET, POST, PUT, DELETE, etc.
	Usa la misma ruta que definiste en: server.error.path 
*/
@Controller
@RequestMapping("${server.error.path:/errores}")
public class ErroresController implements ErrorController {

    //@RequestMapping(produces = "text/html") //-->> en caso de no usar Thymeleaf 
    //@RequestMapping("${server.error.path:/error}")
    @RequestMapping
    public ModelAndView gestionarError(HttpServletRequest request) 
    {

        // 1. Obtener el código de estado HTTP que originó el sendError()
        Object codigo = request.getAttribute(
            RequestDispatcher.ERROR_STATUS_CODE
        );
        
        // Opcional: Obtener un mensaje de error si lo enviaste en sendError(401, "Token expirado")
        Object mensajeError = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        model.addAttribute("mensaje", mensajeError);

        int statusCode = (codigo instanceof Integer) && codigo != null
                ? (Integer) codigo
                : 500;

        // Seleccionar la vista correspondiente
        String vista;

		// 2. Mapear cada código a tu nombre de archivo HTML personalizado
        switch (statusCode) {

            case 401:
                vista = "errores/sinAutorizacion";
                break;

            case 403:
                vista = "errores/sinPermisos";
                break;

            case 404:
                vista = "errores/paginaNoEncontrada";
                break;

            case 405:
                vista = "errores/metodoNoSoportado";
                break;

			// Vista genérica por defecto para cualquier otro código de error
            case 500:
            default:
                vista = "errores/error";
                break;
        }

        // Crear la respuesta MVC
        ModelAndView resultado = new ModelAndView(vista);

        // Conservar el código HTTP original
        resultado.setStatus(
            HttpStatusCode.valueOf(statusCode)
        );

        return resultado;
    }
}

```

## ¿Por qué implementamos ErrorController?

Porque Spring Boot utiliza esta interfaz como indicador de que existe un 
controlador propio encargado de gestionar los errores.

Al detectar tu implementación como bean, la configuración automática deja de 
registrar su BasicErrorController predeterminado. Así evitas tener dos 
controladores compitiendo por la misma ruta.



## ¿Por qué utilizamos RequestDispatcher.ERROR_STATUS_CODE?

Porque cuando el servidor realiza un despacho de error, Servlet proporciona 
atributos especiales en la petición original.

Entre ellos:

|Atributo			|Información|
---
|ERROR_STATUS_CODE	|Código HTTP del error			|
|ERROR_REQUEST_URI	|URI que originó el error		|
|ERROR_MESSAGE		|Mensaje asociado al error		|
|ERROR_EXCEPTION	|Excepción asociada, si existe	|

Así no necesitas crear un método diferente para cada código HTTP.



## EN CASO DE NO USAR Thymeleaf

Podrías devolver directamente el contenido HTML:

@Controller
@RequestMapping("/errores")
public class ErroresController implements ErrorController {

    @RequestMapping(produces = "text/html")
    @ResponseBody
    public ResponseEntity<String> gestionarError(
            HttpServletRequest request) {

        Object codigo = request.getAttribute(
            RequestDispatcher.ERROR_STATUS_CODE
        );

        int status = (codigo instanceof Integer)
                ? (Integer) codigo
                : 500;

        String html;

        switch (status) {

            case 401:
                html = "<h1>401 - Sin autorización</h1>";
                break;

            case 403:
                html = "<h1>403 - Sin permisos</h1>";
                break;

            case 404:
                html = "<h1>404 - Página no encontrada</h1>";
                break;

            default:
                html = "<h1>Error interno</h1>";
                break;
        }

        return ResponseEntity
                .status(status)
                .header("Content-Type", "text/html;charset=UTF-8")
                .body(html);
    }
}