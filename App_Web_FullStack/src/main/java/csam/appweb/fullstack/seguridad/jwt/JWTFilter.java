package csam.appweb.fullstack.seguridad.jwt;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import csam.appweb.fullstack.utils.Syso;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(value = Ordered.HIGHEST_PRECEDENCE + 1)
public class JWTFilter extends OncePerRequestFilter {
		
	//static Logger log = LoggerFactory.getLogger(JWTFilter.class);

	@Autowired
	public JWTUtil jwtUtil; 
		
	@Autowired
	private RequestMappingHandlerMapping visualizadorPath;
	
	private final AntPathMatcher matcher = new AntPathMatcher();
		
	private final List<String> LISTA_ELEMENTOS_DESCARTADOS = List.of(
		//URLs
		"/", "/login", "/login.html", "/getUser",  //"/token",
		//"/sitio/**",
				
		//"/redireccion/**",
		
		//Carpetas de Recursos Estaticos
		"/asset/**", "/errores/**", "/js/**",
		"/.well-known/**", // ====>> /.well-known/appspecific/com.chrome.devtools.json 
		"/h2-console/**",
		
		//extensiones de archivos
		"/**/*.js",
		"/**/*.jpg", "/**/*.jpeg",
		"/**/*.json", "/**/*.css",
		"/**/*.png", "/**/*.gif",
		"/**/*.woff", "/**/*.woff2",
		"/**/*.ttf", "/**/*.ico"
	);
	
	//@Autowired
	//public static Syso sys = new Syso(log);
	public static Syso sys = new Syso();
	//----------------------------------------------------------------------------------------------
	//METODOS
	
	/**
	 * Filtra URLs existentes. Busca que exista ese recurso (URL) registrado en el BackEnd.<br>
	 * Si existe => TRUE; Si NO existe => FALSE
	 * 
	 * @param request {@code HttpServlerRequest} [Inyectado por Spring]
	 * @return {@link boolean}
	 */
	private boolean buscarSiURL_Existe(HttpServletRequest request) {		
		sys.showLogMetodo("\n\n===>>> JWTFilter.buscarSiURL_Existe() ===", true);
		
		try {
			/*Obj que busca que exista ese recurso (URL) registrado en el BackEnd, 
			 *es decir, en sus endpoints*/
			sys.show_ServletReq_Metodo(request, "buscarSiURL_Existe", true);			
			
			HandlerExecutionChain chain = visualizadorPath.getHandler(request);
			boolean existe = (chain != null) ? true : false;
			
			sys.showLog(true, false, "=> JWTFilter.buscarSiURL_Existe() : " + existe);
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.buscarSiURL_Existe() === true", true);
			return existe;
			
		} catch (Exception e) {
			sys.showExcepMetodo(e, true);
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.buscarSiURL_Existe() === false", true);
			return false;
		}
	}
	
	/*
	 * Lógica del filtro (excluir URLs y recursos estaticos)
	 * @param request {@code HttpServlerRequest} [Inyectado por Spring]
	 * @throws ServletException
	 */	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
		sys.showLogMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);
		
		String path = request.getServletPath();
		sys.show_ServletReq_Metodo(request, "shouldNotFilter()", true);
		
		/*// Sepa que hace -> Añade esta condición PRIMERO
        /*if (request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) != null) {
            return true;
        }*/
		
		/* Indicamos que el filtro IGNORE si el método HTTP es un OPTIONS
		-> que sería una solicitud PREFLIGHT */
		if(request.getMethod().equalsIgnoreCase("OPTIONS") ) {
			sys.showLog(true, true, "Peticion viene de un Method: OPTIONS");			
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);			
			return true;
		}
		
		//Indicamos que el filtro se IGNORE las peticiones tipo ERROR, FORWARD 		
		if(request.getDispatcherType() == DispatcherType.ERROR || 
			request.getDispatcherType() == DispatcherType.FORWARD) {
			
			if(request.getDispatcherType() == DispatcherType.ERROR) {				
				sys.showLog(true, true, "Peticion viene de un DispatcherType de ERROR.");
			}else {
				sys.showLog(true, true, "Peticion viene de un DispatcherType de FORWARD.");			
			}

			sys.showLogOutMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);			
			return true;
		}				
		
		//Busqueda en una lista de URLs predeterminadas que deben descartarse...
		boolean encontrado =
			LISTA_ELEMENTOS_DESCARTADOS.stream()
				.anyMatch(str -> {
					//Si encuentra quién encaja, se acaba el stream
					if( matcher.match(str, path) ) {
						sys.showLog(true, false, "Ruta encontrada: " +path + " concide con" + str + ", se saltará el JWTFilter.doFilterInternal()");
						return true;
					}
					//Con esto se ignora la comparación en turno y sigue con la siguiente
					return false;
				}
			);
		
		//... y si corresponde, entonces se salta el filtro JWTFilter
		if(encontrado){
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);
			return true;
		}
		System.out.println("No hay ruta predeterminada localizada por ignorar...");
				
		/* Por último, busca si la URL existe entre los endpoints:
		 * 
		 * -> Si la ruta NO EXISTE => 
		 * 		Ignorará el JWTFilter para dejar que
		 * 		PagsErrorConfiguration maneje el 404.
		 * 
		 * -> Si la ruta SI existe => Continua
		 * */
        if (!buscarSiURL_Existe(request)) {
        	sys.showLog(true,false, "La URL de " + path + " no existe, "+
        		"PagsErrorConfiguration.class manejará esta situación.");
        	sys.showLogOutMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);
            return true;
        }
        
		sys.showLog(true, false, "La ruta existe, por lo que si se debe aplicar el JWTFilter.",
			"=> JWTFilter.shouldNotFilter() determina que SÍ se debe aplicar filtro.");
		sys.showLogOutMetodo("\n\n===>>> JWTFilter.shouldNotFilter ===", true);
        return false;
	}
	

	/*
	 *  Lógica del filtro (validar JWT)
	 * @param request {@code HttpServlerRequest} [Inyectado por Spring]
	 * @throws ServletException, IOException
	 */	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		sys.showLogMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);				
		sys.show_ServletReq_Metodo(request, "doFilterInternal", true);
		
		//Recuperar del token el header de Authentication
			//Usando directamente el HEADER
		//String auth = request.getHeader(JWTUtil.HEADER_AUTH);
			//Usando una Cookie
		String auth = JWTUtil.obtenerTokenDelCookie(request, JWTUtil.COOKIE_TOKEN);
		if(auth == null ) {
			sys.showLog( true, true,"Auth es objeto nulo");
		}
		else if( auth.isBlank()) {			
			sys.showLog( true, true, "Auth esta vacio");
		}
		else if( "null".equals(auth)) {			
			sys.showLog( true, true, "Auth es literalmente 'null'");
		}
		else {
			sys.showLog( true, true, auth +" tiene una long de: " + auth.length());			
		}
	
		//Validar que exista Header "authorization"
		if(auth == null || auth.isBlank()
			|| "null".equalsIgnoreCase(auth.trim())) {			
			sys.showLog( true, true, "=> ERROR: token vacio");
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);	
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No hay token; No hay permisos");
			return;
		}
				
		//Validar que empiece con "Bearer "
		if(!auth.startsWith(JWTUtil.PREFIJO_TOKEN)) {
			sys.showLog( true, true,"ERROR: token sin prefijo");
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);	
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No empieza por 'Bearer '");
			return;
		}
		
		//Validar que sea un JWT válido 
		if (!JWTUtil.validateToken(auth)) {
			sys.showLog( true, true,"ERROR: token no valido");
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No es un token válido");
			return;
		}
		
		//Validar que no ha expirado
		Date ahora = new Date();		//
		Date expToken = (Date) JWTUtil.getElement(auth, JWTUtil.HEADER_EXPIRATION);
		
		//Valida que si tenga una fecha
		if( expToken == null){
			sys.showLog( true, true,"ERROR: token sin fecha de expiracion disponible");
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token ya expirado");
			return;
		}
		/* Valida que no este expirada 
		 * (que no sea haya pasado (menor) de tiempo respecto a ahora)
		*/
		else if( ahora.after(expToken)){
			sys.showLog( true, true,"ERROR: token expirado");
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expirado");
			return;
		}

		
		//SI NO hubo problemas antes,
		//Continúa con la cadena de filtros
		sys.showLogOutMetodo("\n\n===>>> JWTFilter.doFilterInternal() ===", true);
		filterChain.doFilter(request, response);
	}

}
