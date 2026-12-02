package csam.appweb.fullstack.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import csam.appweb.fullstack.utils.Syso;
import jakarta.servlet.http.HttpServletRequest;

///Notacion @CrossOrigin
 // 
 // Indica que orígenes (de URL) se quieren admitir en el controller. 
 // Al usar * se permiten peticiones desde cualquier URL
 //

//@CrossOrigin(origins = "*", allowedHeaders = "*", exposedHeaders = "*", 
//methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE,
//		RequestMethod.HEAD})*/
//@CrossOrigin(origins = "*") 
@Controller
public class UsuarioWebController {
	
	Syso sys = new Syso();

	/*
	///-----------------------------------------------------------------------------------///
	// SOLUCION CON WebServerFactoryCustomizer<ConfigurableServletWebServerFactory>
	///-----------------------------------------------------------------------------------///
	// VISTAS DE PAGINAS WEB

	
	// >> LOGIN
	
	///// Para "@GetMapping(value ="/foo")" es igual 
	 // == @RequestMapping(path="/foo", method = RequestMethod.GET)
	 // 
	 // @return [String] La ruta de la página de inicio
	 // ///
	@RequestMapping(path = {"/"}, method = RequestMethod.GET) 
	public String login() {
		///
		 // archivo: login.html
		 // ruta: resources/static
		 // metodo: UsuarioWebController.getUsuarioByCredenciales(UsuarioCredenciales)
		 ///
		return "login";
	}
		
	
	// Método que redirecciona a la página de inicio (la raíz) cuando se accede a la URL "/login"
	/// NOTA:
	 // En Spring Boot, los archivos ubicados en "src/main/resources/static" 
	 // se renderizan (sirven) directamente como si ese fue la raíz de la aplicación. 
	 // 
	 // Es decir, que si tienes un archivo login.html en dicha carpeta (resources/static/), 
	 // la URL correcta para acceder a él es "/login.html".
	 // ///
	@RequestMapping(value="/login")
	public String loginRedirect() {
		///
		 // archivo: login.html
		 // ruta: resources/static
		 // 
		 // metodo: UsuarioWebController.getUsuarioByCredenciales(UsuarioCredenciales)
		 ///
		 // return "redirect:/"; // o también "forward:/" si prefieres un forward explícito 
		return "redirect:/login.html";// "redirect:/"
	}
	
	///-----------------------------------------------------------------------------------///	
	// >> /sitio/home
	
	/////
	 // Representa un GetMapping( "/sitio/home" ) 
	 // ///
	@GetMapping(value = "/home") // @GetMapping	(value) == @RequestMapping(path="/foo").
	public String home(HttpServletRequest request) {
		///
		 // archivo: home.html
		 // ruta: resources/static
		 // metodo: UsuarioWebController.home()
		 ///
		
		sys.show_ServletReq_Headers(request, "home", true);
		return "redirect:/sitio/home.html";
	}
	
	/////
	 // Representa un GetMapping( "/sitio/home" ) 
	 // ///
	@GetMapping(value = "/dashboard") // @GetMapping	(value) == @RequestMapping(path="/foo").
	public String sitio_home(HttpServletRequest request) {
		///
		 // archivo: home.html
		 // ruta: resources/static/sitio
		 // metodo: UsuarioWebController.sitio_home()
		 ///
		
		sys.show_ServletReq_Headers(request, "sitio_home", true);		
		return "sitio/home";
	}
	
	///-----------------------------------------------------------------------------------///
	// >> /sitio/gestion-usuarios
	
	// Para "@GetMapping" es igual a:: (value) == @RequestMapping(path="/foo", method = RequestMethod.GET)	
	@RequestMapping(path = {"/sitio/gestion-usuarios"}) 
	public String gestion_usuarios() {
		///
		 // archivo: gestion-usuarios.html
		 // ruta: resources/static/sitio
		 // metodo: UsuarioWebController.gestion_usuarios()
		 ///
		//return "sitio/gestion-usuarios";
		return "gestion-usuarios";
		
	}
	
	///-----------------------------------------------------------------------------------///
	// >> /sitio/tablero
	
	// Para "@GetMapping" es igual a:: (value) == @RequestMapping(path="/foo", method = RequestMethod.GET)	
	@RequestMapping(path = {"/sitio/tablero", "/tablero1"}) 
	public String tablero_usuarios() {
		///
		 // archivo: login.html
		 // ruta: resources/static/sitio
		 // metodo: UsuarioWebController.tablero()
		 ///
		//return "sitio/tablero";
		return "tablero";
	}
	
	/// PRUEBA - EXPERIMENTO
	 // Probando la "REIDRECCION" con "redirect:" desde el server
	 // ///
	@GetMapping({"/sitio/tabla", "/tablero2"})
	public String redirectToTablero() {
		//return "redirect:/sitio/tablero";			   
		return "redirect:/tablero1";			   
	}
	
	
	// VISTAS DE PAGINAS WEB
	///-----------------------------------------------------------------------------------///
	// PRUEBA - EXPERIMENTO

	/// 
	 // Probando la "Cargar y devolver contenido HTML desde archivos" 
	 // a tráves de la CARGA en "ClassPathResource" 
	 // a tráves de la DEVOLUCION a tráves de String(byte[] ( FileCopyUtils ) )
	 // desde el server
	 // 
	 // RESULTADO
	 // No sirve con "src/main/resources/templates/sitio/tablero.html" porque:
	 // java.io.FileNotFoundException: class path resource
	 //  [src/main/resources/templates/sitio/tablero.html] cannot be opened because it does not exist
	 //  
	 //  Ni con la ruta relativa "templates/sitio/tablero.html"
	 //  [THYMELEAF][http-nio-9010-exec-8] Exception processing template
	 //  template might not exist or might not be accessible by any of the configured Template Resolvers
	 //  
	 //  org.thymeleaf.exceptions.TemplateInputException: Error resolving template [<!DOCTYPE html>
	 //  template might not exist or might not be accessible by any of the configured Template Resolvers
	 //  
	 //  Servlet.service() for servlet [dispatcherServlet] in context with path [] 
	 //  threw exception 
	 //  [Request processing failed: org.thymeleaf.exceptions.TemplateInputException: 
	 //  	Error resolving template [<!DOCTYPE html>
	 // ///
	@Deprecated
	@GetMapping({"/tablero3", "/sitio/tablero3"})
	public String loadHomePage() {
		Resource resource = new ClassPathResource("templates/sitio/tablero.html");
		try {
			InputStream inputStream = resource.getInputStream();
			byte[] byteData = FileCopyUtils.copyToByteArray(inputStream);
			String content = new String(byteData, StandardCharsets.UTF_8);
			return content;
		} catch (IOException e) {
			e.printStackTrace();
			
			//Si sucede un error, retorna hacia "Home"
			//return sitio_home();
			return null;
		}	    
	}
	*/

	///-----------------------------------------------------------------------------------///
	//SOLUCION CON ErrorViewResolver
	///-----------------------------------------------------------------------------------///
	/*
	- Decide que vista va a utilizar para un error dado un codigo HTTP Status
	
	EXPLICACION:
	-Eliminar todos los que buscan algún archivo con su extensión (incluso .html) ya que al
	identificar la extensión lo busca como archivo estático en /static/

	-Las vistas HTML de home, gestion-usuario y tablero están dentro de "sitio/". AL buscar
	solo el nombre de esas págs está buscando en la raíz, no sabe que están dentro de "sitio/x-vista".
	No puede adviniar en dónde están las cosas.
	
	*/
	///-----------------------------------------------------------------------------------///
	// VISTAS DE PAGINAS WEB

	
	// >> LOGIN
	@RequestMapping(path = {"/", "/login", "/login.html"}) 
	public String login() {
		///
		 // archivo: login.html
		 // ruta: resources/templates
		 // metodo: UsuarioWebController.getUsuarioByCredenciales(UsuarioCredenciales)
		 ///
		return "login";
	}
	
	///-----------------------------------------------------------------------------------///	
	// >> /sitio/home
	
	@RequestMapping(path = {"/sitio/home", "/sitio/home.html", "/home", "/dashboard",
		"/sitio"}) 
	public String home(HttpServletRequest request) {
		///
		 // archivo: home.html
		 // ruta: resources/templates
		 // metodo: UsuarioWebController.home()
		 ///
		
		sys.show_ServletReq_Full(request, "home", true);
		//return "redirect:/sitio/home.html";
		return "sitio/home";
	}
	
	///-----------------------------------------------------------------------------------///
	// >> /sitio/gestion-usuarios
		
	@RequestMapping(path = {"/sitio/gestion-usuarios", "/sitio/gestion-usuarios.html", "/gestor",
			"/sitio/gestor", "/gestion"}) 
	public String gestion_usuarios(HttpServletRequest request) {
		///
		 // archivo: gestion-usuarios.html
		 // ruta: resources/templates/sitio
		 // metodo: UsuarioWebController.gestion_usuarios()
		 //
		sys.show_ServletReq_Full(request, "gestion", true);
		return "sitio/gestion-usuarios";
		
	}
	
	///-----------------------------------------------------------------------------------///
	// >> /sitio/tablero
	
	// Para "@GetMapping" es igual a:: (value) == @RequestMapping(path="/foo", method = RequestMethod.GET)	
	@RequestMapping(path = {"/sitio/tablero", "/sitio/tablero.html", "/tabla",
			"/tablero1", "/sitio/tabla", "/tablero2"}) 
	public String tablero_usuarios() {
		///
		 // archivo: login.html
		 // ruta: resources/templates/sitio
		 // metodo: UsuarioWebController.tablero()
		 //
		return "sitio/tablero";
	}
		
	// VISTAS DE PAGINAS WEB
	///-----------------------------------------------------------------------------------///
}
