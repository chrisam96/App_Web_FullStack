package csam.appweb.fullstack.configuration;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import csam.appweb.fullstack.utils.Syso;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

/*

///-----------------------------------------------------------------------------------///
// SOLUCION CON WebServerFactoryCustomizer<ConfigurableServletWebServerFactory>
///-----------------------------------------------------------------------------------///

@Configuration
public class PagsErrorConfiguration {

	//private final static Logger log = LoggerFactory.getLogger(PagsErrorConfiguration.class);

	//@Autowired
	//public static Syso sys = new Syso(log);
	public static Syso sys = new Syso();
	
	@Bean
	public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> webServerFactoryCustomizer() {
		return factory -> {
			//sys.showLog(true, false, "=== Registrando páginas de error personalizadas ===");
			
			ErrorPage error401 = new ErrorPage(HttpStatus.UNAUTHORIZED, "/errores/sinAutorizacion.html");
			ErrorPage error403 = new ErrorPage(HttpStatus.FORBIDDEN, "/errores/sinPermisos.html");
			ErrorPage error404 = new ErrorPage(HttpStatus.NOT_FOUND, "/errores/paginaNoEncontrada.html");
			ErrorPage error405 = new ErrorPage(HttpStatus.METHOD_NOT_ALLOWED, "/errores/excepBackMetodoNoSoportado.html");
			ErrorPage error500 = new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/errores/error.html");
			
			factory.addErrorPages(error404, error401, error403, error500, error405);
		};
	}
}*/

/*----------------------------------------------------------------------------------------------------------------*/

///-----------------------------------------------------------------------------------///
//SOLUCION CON implements ErrorViewResolver
///-----------------------------------------------------------------------------------///
/*
- Decide que vista va a utilizar para un error dado un codigo HTTP Status pero no
permite recibir 
- Requiere Thymeleaf
- Requiere implements ErrorViewResolver y @Complement
- NO REQUIERE de @RequestMapping ni derivados
- En el application.properties se debe:

	- Eliminar ->  spring.mvc.view.suffix=.html
	
	- Agregar -> Ruta del controlador de errores de acuerdo a su version:
	
		# Spring Boot 2.x	
		spring.web.error.path=/errores
		
		# Spring Boot 3.x
		server.error.path=/errores
		
		# Spring Boot 4.x
		spring.web.error.path=/errores
	    
	- Agregar -> Thymeleaf
	
		spring.thymeleaf.prefix=classpath:/templates/
		spring.thymeleaf.suffix=.html

NOTA:
	Los dos valores de Thymeleaf son predeterminados, así que puedes omitirlos
	si no necesitas modificarlos.

- Implementa el método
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

EXPLICACION DE ESTA IMPLEMENTACION:
-Eliminar todos los que buscan algún archivo con su extensión (incluso .html) ya que al
identificar la extensión lo busca como archivo estático en /static/

-Las vistas HTML de home, gestion-usuario y tablero están dentro de "sitio/". AL buscar
solo el nombre de esas págs está buscando en la raíz, no sabe que están dentro de "sitio/x-vista".
No puede adviniar en dónde están las cosas.

*/
/*
@Configuration
public class PagsErrorConfiguration implements ErrorViewResolver{

	//private final static Logger log = LoggerFactory.getLogger(PagsErrorConfiguration.class);

	//@Autowired
	//public static Syso sys = new Syso(log);
	public static Syso sys = new Syso();

	@Override
	@RequestMapping("/errores") // -->> Esto no es necesario para el ErrorViewResolver
	public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
		
		sys.showLogMetodo("===>>> PagsErrorConfiguration.resolverErrorView ===", true);
		sys.show_ServletReq_Metodo(request, "PagsErrorConfiguration.resolverErrorView",	true);
		
		sys.showLog(true, false, 
			"Codigo de HTTP Status: " + request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE),
			"Mensaje: " + request.getAttribute(RequestDispatcher.ERROR_MESSAGE)
		);
		String msj = "Mensaje: " + request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
		
		//Agrega el mensaje de JWTFilter.sendError() aquí
		Map<String, Object> customModel = new HashMap<>(model);
		customModel.put("mensaje", msj);
		
		//Asiigna la Pag. Web (Vista) a renderizar.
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
				vista = "errores/excepBackMetodoNoSoportado";
				break;
			case 500:	
			default:
				vista = "errores/error";
				break;
		}
		
		sys.showLogOutMetodo("=== PagsErrorConfiguration.resolverErrorView ===", true);
		//return new ModelAndView(vista, model, status);
		return new ModelAndView(vista, customModel, status);
	}
}
*/


/*----------------------------------------------------------------------------------------------------------------*/

///-----------------------------------------------------------------------------------///
//SOLUCION CON UN PERSONALIZADO @Controller implements ErrorController
///-----------------------------------------------------------------------------------///
/*
Decide que vista va a renderizar para un error dado un codigo HTTP Status pero no
permite recibir

## ¿Por qué implementamos ErrorController?

Porque Spring Boot utiliza esta interfaz como indicador de que existe un 
controlador propio encargado de gestionar los errores.

Al detectar tu implementación como bean, la configuración automática deja de 
registrar su BasicErrorController predeterminado. Así evitas tener dos 
controladores compitiendo por la misma ruta.

---

La diferencia fundamental es esta:
- ErrorViewResolver: decide qué vista utilizar para un error.
- @Controller personalizado: recibe la petición de error y tú decides cómo 
	gestionarla completamente.
	
Si buscas mayor personalización, el segundo mecanismo te proporciona más 
control.

--- 

NOTA:

=> Usa @Controller, no @RestController, porque se quiere resolver vistas y 
no devolver cadenas de texto (tales com JSON. XML, etc) como respuesta.

=> Usa @RequestMapping sin especificar method para evitar restringir esos 
métodos de controlador a GET y HEAD.

CONSIDERACIONES
 
- Requiere Thymeleaf
- Requiere implements ErrorController y @Controller 
- PERMITE de @RequestMapping ni derivados
- En el application.properties se debe:

	- Eliminar ->  spring.mvc.view.suffix=.html
	
	- Agregar -> Ruta del controlador de errores de acuerdo a su version:
	
		# Spring Boot 2.x	
		spring.web.error.path=/errores
		
		# Spring Boot 3.x
		server.error.path=/errores
		
		# Spring Boot 4.x
		spring.web.error.path=/errores
	    
	- Agregar -> Thymeleaf
	
		spring.thymeleaf.prefix=classpath:/templates/
		spring.thymeleaf.suffix=.html

NOTA:
	Los dos valores de Thymeleaf son predeterminados, así que puedes omitirlos
	si no necesitas modificarlos.

- Permite crear un método controlador personalizado 
para gestionar los errores entrantes, a tráves de  un método 
que devuelva un ModelAndView.

- HttpStatus es un enum sin constructor vacío. Ese parámetro solo funciona 
en ErrorViewResolver.resolveErrorView(...)

@RequestMapping("${app.prop.path}")
public ModelAndView gestionarError(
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

EXPLICACION DE ESTA IMPLEMENTACION:
-Eliminar todos los que buscan algún archivo con su extensión (incluso .html) ya que al
identificar la extensión lo busca como archivo estático en /static/

-Las vistas HTML de home, gestion-usuario y tablero están dentro de "sitio/". AL buscar
solo el nombre de esas págs está buscando en la raíz, no sabe que están dentro de "sitio/x-vista".
No puede adviniar en dónde están las cosas.

 */

/* 
- Al no especificar 'method' en @RequestMapping, 
acepta GET, POST, PUT, DELETE, etc.
- Usa la misma ruta que definiste en: server.error.path 
*/
@Controller
//@RequestMapping("${server.error.path}")
public class PagsErrorConfiguration implements ErrorController{
	
	//private final static Logger log = LoggerFactory.getLogger(PagsErrorConfiguration.class);
	
	//@Autowired
	//public static Syso sys = new Syso(log);
	public static Syso sys = new Syso();
		
    //@RequestMapping("${server.error.path:/error}")
	//@RequestMapping( produces = "text/html") //-->> en caso de no usar Thymeleaf 

	/* NOTAS:
	
	- Con produces = "text/html", gestionarError() solo responde cuando el cliente envía Accept: text/html 
	(navegación directa en el navegador) => no para peticiones AJAX/REST que pidan JSON.
	
	- HttpStatus es un enum sin constructor vacío. Ese parámetro solo funciona dentro de 
	ErrorViewResolver.resolveErrorView(...) [ es decir, implements ErrorViewResolver]
	*/
	//@RequestMapping(path= {"${server.error.path}"}, produces = "text/html") 
	@RequestMapping(path= {"${server.error.path}"})
    public ModelAndView gestionarError(
    	    HttpServletRequest request,
    	    //HttpStatus status,
    	    //Map<String, Object> model
    	    Model model
    ) 
    {    		
		sys.showLogMetodo("===>>> PagsErrorConfiguration.gestionarError ===", true);
		sys.show_ServletReq_Full(request, "PagsErrorConfiguration.gestionarError", true);
		
		sys.showLog(true, true, 
			"Codigo de HTTP Status: " + request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE),
			"Mensaje: " + request.getAttribute(RequestDispatcher.ERROR_MESSAGE)
		);
						
    	/*----------------------------------------------------------------------------*/
    	
        // 1. Obtener el código de estado HTTP que originó el sendError()
        Object codigo = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        //(Opcional) Obtiene el mensaje de error enviado en el sendError(401, "Token expirado")
        String mensajeError = "Error: " + request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        
        int statusCode = codigo != null ? (Integer) codigo : 500;
        
        // Map personalizado			   
        //Map<String, Object> customModel = new HashMap<>(model); 
        //customModel.put("mensaje-error", mensajeError);
        //customModel.put("status-code-error", status.toString());
        model.addAttribute("mensaje-error", mensajeError);
        model.addAttribute("status-code-error", statusCode);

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
                vista = "errores/excepBackMetodoNoSoportado";
                break;

			// Vista genérica por defecto para cualquier otro código de error
            case 500:
            default:
                vista = "errores/error";
                break;
        }

        // Crear la respuesta MVC
        //ModelAndView resultado = new ModelAndView(vista);        
        // -> (Incluyendo el model [de atributos] en el constructor)      
        ModelAndView resultado = new ModelAndView(vista, model.asMap());  
        
        //Integrar los atributos extra del model (sin usar el constructor)
        //resultado.addAllObjects(model.asMap());        
        //resultado.addAllObjects(customModel);        
        
        // Conservar el código HTTP original
        resultado.setStatus(HttpStatusCode.valueOf(statusCode));
        
        sys.showLog(true, false, "Atributos-extra: " + resultado.getModel().toString() );
        return resultado;
    }
	
	//401
	@RequestMapping(path= {"/errores/sinAutorizacion","/errores/sinAutorizacion.html"})
	public String showErrorSinAutorizacion( 	    
		HttpServletRequest request,
	    HttpStatus status,
	    Model model
	) {
		return "errores/sinAutorizacion";
	}
	
	//403
	@RequestMapping(path= {"/errores/sinPermisos","/errores/sinPermisos.html"})
	public String showErrorSinPermisos( 	    
		HttpServletRequest request,
		HttpStatus status,
		Model model
	) {
		return "errores/sinPermisos";
	}
	
	//404
	@RequestMapping(path= {"/errores/paginaNoEncontrada","/errores/paginaNoEncontrada.html"})
	public String showErrorPaginaNoEncontrada( 	    
			HttpServletRequest request,
			HttpStatus status,
			Model model
			) {
		return "errores/paginaNoEncontrada";
	}
	
	//405
	@RequestMapping(path= {"/errores/excepBackMetodoNoSoportado","/errores/excepBackMetodoNoSoportado.html",
			"errores/metodoNoSoportado","errores/metodoNoSoportado.html"})
	public String showErrorExcepMetodoHTTPNoSoportado( 	    
			HttpServletRequest request,
			HttpStatus status,
			Model model
			) {
		return "errores/excepBackMetodoNoSoportado";
	}
	
	//500
	@RequestMapping(path= { "/errores/error", "/errores/error.html"})
	public String showErrorErrorGenerico( 	    
			HttpServletRequest request,
			HttpStatus status,
			Model model
			) {
		return "errores/error";
	}

}


	/*
	//bean para que Spring no oculte el 404 como un "no matching handler"
	//@Bean //Antes
	//@Order(Ordered.HIGHEST_PRECEDENCE + 1)
	public ErrorAttributes errorAttributes() {
		return new DefaultErrorAttributes(){
			
			@Override
			public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options){
				return super.getErrorAttributes(webRequest, options.including(ErrorAttributeOptions.Include.MESSAGE));
			}
		};
	}
	
	//@Bean //Antes
    public ErrorViewResolver errorViewResolver() {
        return (request, status, model) -> {
            // Resuelve las vistas de error directamente desde classpath
            if (status == HttpStatus.NOT_FOUND) {
                return new ModelAndView("/errores/paginaNoEncontrada.html", model);
            } else if (status == HttpStatus.UNAUTHORIZED) {
                return new ModelAndView("/errores/sinAutorizacion.html", model);
            } else if (status == HttpStatus.FORBIDDEN) {
                return new ModelAndView("/errores/sinPermisos.html", model);
            } else if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
                return new ModelAndView("/errores/error.html", model);
            }
            return null;
        };
    }
    */
