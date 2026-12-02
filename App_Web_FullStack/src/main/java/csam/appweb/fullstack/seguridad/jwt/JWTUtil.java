package csam.appweb.fullstack.seguridad.jwt;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import csam.appweb.fullstack.utils.Syso;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTUtil {
	
	public static int minutos;
	private static long DURACION_TOKEN ;
	
	@Value("${token.minutos}")
	public  void setMinutos(int mins) {
		minutos = mins;
		DURACION_TOKEN = minutos * 60 * 1000L;
	}
	
	/*private static final long DURACION_TOKEN 
		//minutos x seg x milseg
		= 3 * 60 * 1000L;*/ 
		
	
	private static final String SECRET_KEY = "Llave de prueba para el test del JWT";	
	private static final String EDITOR_TOKEN = "TOKENIZADOR";
	
	public static final String PREFIJO_TOKEN = "Bearer ";
	private static final String PREFIJO_TOKEN_2 = "Bearer_";//No usado, alternativa al PREFIJO_TOKEN

	public static final String HEADER_AUTH = "authorization";
	public static final String HEADER_USUARIO = "sub";
	public static final String HEADER_AUDIENCIA = "aud";
	public static final String HEADER_EMISOR = "iss";
	public static final String HEADER_FEC_CREACION = "iat";
	public static final String HEADER_EXPIRATION = "exp";
	public static final String HEADER_NO_USARSE_ANTES_DE = "nbf";

	public static final String COOKIE_TOKEN = "AUTHORIZATION";
	public static final String COOKIE_DOS_TEST = "SECOND";
	
	//Podría usarse con obtenerFechasDelToken(String) pero viola lógica del negocio
	private static Date FECHA_CREACION = new Date();	
	private static Date FECHA_EXPIRACION = new Date();
	
	static {		
		
	}
	
	//private static final Logger log = LoggerFactory.getLogger(JWTUtil.class);
	
	//@Autowired
	//public static Syso sys = new Syso(log);
	public static Syso sys = new Syso();	
	
	/**
	 * 	Método static para crear un token de sesión
	 * @param username El usuario dueño del token
	 * @return {@code String} el token
	 */
	public static String generarToken(String username) {
		sys.showLogMetodo("\n===>>> JWTUtil.generarToken() ===", true);
		sys.showLog2(
			sys.text(
				"La duracion del token: " + minutos,
				"La duracion del DURACION_TOKEN es: " + DURACION_TOKEN
			), 
			true, Syso.COLOR_3
		);
		
		//#TEST
		//Solo para test de agregar Claims con un Map
		Map<String, Object> mapOfClaims = new HashMap<String, Object> (); 
		mapOfClaims.put("Map1", "Valor A");
		mapOfClaims.put("Map1", 100L);
		mapOfClaims.put("Map2", "VALOR MAYUS");
		
		sys.showLog(true,false,"La fecha de creacion es: " + new Date());
		
		//Creacion del token
		String token = Jwts //Clase que crea JWT 
			.builder()//Devuelve un JwtBuilder para configurar el JWT
			
			.setSubject(username)
			.setAudience("YO") //Audiencia del Token
			.setIssuedAt(new Date()) //Fecha de creacion 
			.setExpiration(new Date(System.currentTimeMillis() + DURACION_TOKEN)) // Fecha de expiracion
			.setNotBefore(null) //Un JWT obtenido antes de este timestamp NO-sería usado.
			.setIssuer(EDITOR_TOKEN)//Editor del token
			
			//#TEST
			//Claims personalizados con claim()
			.claim("claim1", "valor 1")
			.claim("claim1", "valor 2")
			.claim("claim2", "valor 3")
			
			//#TEST
			//Claims personalizados con Map
			.addClaims(mapOfClaims)
			
			//.signWith(Key, SignatureAlgorithm)
				//Keys.hmacShaKeyFor: Generador de una SecretKey usando un algoritmo HMAC-SHA y basandose en un array de byte.
				//SignatureAlgorithm: Algoritmo usado para cifrar
			.signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
			
			//Serializa el JWT y lo retorna como String.
			.compact(); 
				
		//#TEST
		//Solo para probar la expiraacion del token
		Date [] fechas = obtenerFechasDelToken(token);
		
		FECHA_CREACION = fechas[0];
		FECHA_EXPIRACION = fechas[1];
		/****/
		
		//JdbcUserDetailsManager jdbcDetails=new JdbcUserDetailsManager(datasource());
		token = PREFIJO_TOKEN.concat(token);
		sys.showLogOutMetodo("\n===>>> JWTUtil.generarToken() ===", true);
		return token;
	}
	
	//#TEST
	/**
	 * Método de prueba para recuperar las fechas de inicio y fin de vigencia del token
	 * @param token [String]
	 * @return {@code Date}[]
	 */
	private static Date [] obtenerFechasDelToken(String token) {		
		sys.showLogMetodo("\n===>>> JWTUtil.obtenerFechasDelToken() ===", true);		
		
		Date [] arr = new Date[2];
		
		Claims cl = Jwts
			.parserBuilder()
			.setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))				
			.build()
			.parseClaimsJws(token)
			.getBody();
		
		//Fecha de creacion
		arr[0] = cl.getIssuedAt();
		
		//Fecha de expiracion
		arr[1] = cl.getExpiration();
		
		sys.showLogOutMetodo("\n===>>> JWTUtil.obtenerFechasDelToken() ===", true);
		return arr;
	}
	
	/**
	 * Recupera la colección de Credenciales (Claims) del Payload (cuerpo del JWT)
	 * pertenecientes al token.
	 * @param token [String]
	 * @return {@link Claims}
	 */
	private static Claims getClaims(String token) {		
		sys.showLogMetodoStatic("\n===>>> JWTUtil.getClaims() ===", true);
		sys.showLog( true, false, "valor token entrante: " + token);
		
		try {
			
			if (token == null || token.isBlank()) {
				sys.showLog( true, false, "=== JWTUtil.getClaims(): token vacio o nulo ");
				
				sys.showLogOutMetodoStatic("\n===>>> JWTUtil.getClaims() === El token es nulo o vacio: " + token, true);
				return null;
			}
						
			//Quitar prefije Bearer
			token = StringUtils.replace(token, PREFIJO_TOKEN, "");
			//System.out.println("token sin prefijo: " + token);
			
			//Credenciales (Claims) del Payload (cuerpo del JWT)
			Claims credenciales = null;
			
			credenciales = (Claims) Jwts
				.parserBuilder()
				//.setSigningKey(SECRET_KEY.getBytes())
				.setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))				
				.build()
				.parseClaimsJws(token)
				//Con getBody() sacamos las credenciales (Claims) del Payload
				.getBody();
			
			sys.showLogOutMetodoStatic("\n===>>> JWTUtil.getClaims() ===", true);
			return credenciales;
		} 
		catch(ExpiredJwtException e){			
			sys.showLogMetodoStatic("\n=== JWTUtil.getClaims():ExpiredJwtException ===", true);
			
			sys.showLog( true, false,"=== EL TOKEN YA EXPIRÓ SU VIGENCIA ===");
			
			Claims claims = e.getClaims();
		
			sys.showLog(true, true, ".getClaims():ExpiredJwtException ===> Fecha de Creacion: " + claims.getIssuedAt() ,
				".getClaims():ExpiredJwtException ===> Fecha de Expiracion: " + claims.getExpiration() );
			
			Long uI = new Date().toInstant().toEpochMilli();
			long fechaEvento = obtenerFechaDelMensajeDeError(e.getMessage());
			sys.showLog(true, true,
				".getClaims():ExpiredJwtException ===> Aprox. Cant. Milisec que duro el crasheo: " + (fechaEvento - claims.getExpiration().toInstant().toEpochMilli() ),
				".getClaims():ExpiredJwtException ===> Cant. Milisec del crasheo: " + ( uI.longValue() - claims.getExpiration().toInstant().toEpochMilli() ) );
			
			sys.showLogOutMetodoStatic("=== JWTUtil.getClaims():ERROR ===", true);			
			sys.showExcepMetodoStatic(e, true);
			return null;
		}
		catch(IllegalArgumentException | JwtException j) {
			sys.showLogOutMetodoStatic("=== JWTUtil.getClaims():ERROR ===", true);			
			sys.showExcepMetodoStatic(j, true);
			return null;
		}
	}
	
	/**
	 * Comprueba si se pueden recuperar las Credenciales (Claims) del Payload (cuerpo del JWT)
	 * del token, y por ende, si es un token válido.
	 * @param token [String]
	 * @return {@link boolean}
	 */
	public static boolean validateToken(String token) {		
		sys.showLogMetodo("\n\n===>>> JWTFilter.validateToken() ===", false);

		if (getClaims(token) != null) {
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.validateToken() === VALIDADO", false);
			return true;
		} else {
			sys.showLogOutMetodo("\n\n===>>> JWTFilter.validateToken() === INVALIDO", false);
			return false;
		}		
	}
	
	/**
	 * Obtiene un elemnto de la colección de las credenciales (Claims) del Payload (cuerpo del JWT)
	 * del token.
	 *  
	 * @param token [String] 
	 * @param element [String] Elemento a buscar
	 * @return Un {@link String} o un {@link Date}
	 */
	public final static Object getElement(String token, String element) {		
		sys.showLogMetodoStatic("\n\n===>>> JWTUtil.getElement() ===", true);
		
		System.out.println("=> JWTUtil.getElement() : buscando '"+ element + "' en el token ===");
		Claims claims  = getClaims(token);
		
		if (claims == null) {
			sys.showLogOutMetodoStatic("\n\n===>>> JWTUtil.getElement() ===" + "Claims son NULOS", true);
			return null;
		}
		
		String texto = null;
		Date fecha = new Date();
		
		switch(element) {
			case "sub":
			case "username":
				texto = (String) claims.getSubject();
				break;
			case "aud":
			case "audiencia":
				texto = (String) claims.getAudience();
				break;
			case "iss":
			case "editor_token":
				texto = (String) claims.getAudience();
				break;
			case "iat":
			case "fecha_creacion":
				fecha = (Date) claims.getIssuedAt();
				break;
			case "exp":
			case "fecha_expiracion":
				fecha = (Date) claims.getExpiration();
				break;
			case "nbf":
			case "no_usarse_antes_de":
				fecha = (Date) claims.getNotBefore();
				break;
			default:
				texto = String.valueOf( claims.getOrDefault(element, "No existe") );
				break;
		}
		
		/*Se puede retornar usando la opción del operador ternario
		 * o usando la opción del if*/
		//Object valor = null;
		//valor = (texto != null) ? texto : fecha;
		if (texto != null) {
			sys.showLogOutMetodoStatic("\n\n=== JWTUtil.getElement() === '"+element+"' es texto: " + texto,  true);
			return texto;
		}
		sys.showLogOutMetodoStatic("\n\n=== JWTUtil.getElement() === '"+element+"' es fecha: " + fecha,  true);
		return fecha;
	}
	
	//#TEST
	/**
	 * Método de prueba para ver el tiempo en milisegundos en el que hubo una excepción
	 * según el printStackTrace() de la excepción.
	 * @param message
	 * @return {@link long}
	 */
	private static long obtenerFechaDelMensajeDeError(String message) {				
		sys.showLogMetodoStatic("\n\n=== JWTUtil.obtenerFechaDelMensajeDeError() ===", true);
		
		// Patrón para extraer la fecha/hora del tiempo actual
		Pattern pattern = Pattern.compile("Current time: (\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z)");
        Matcher matcher = pattern.matcher(message);

        if (matcher.find()) {
            String currentTimeString = matcher.group(1);
            Instant currentTime = Instant.parse(currentTimeString);
           
            // Convertir a zona horaria GMT-6 (America/Belize es GMT-6 sin horario de verano)
            ZonedDateTime zonedDateTime = currentTime.atZone(ZoneId.of("America/Mexico_City"));
            
            // Parsear el instante en UTC (Z indica Zulu time, o GMT)
            //long millis = currentTime.toEpochMilli();            
            long millis = zonedDateTime.toInstant().toEpochMilli();            
            
            
            System.out.println("Fecha y hora extraída (ZonedDateTime): " + zonedDateTime);
            System.out.println("Fecha y hora extraída (String): " + currentTimeString);
            System.out.println("Fecha y hora extraída (Instant): " + currentTime);
            System.out.println("Fecha en milisegundos: " + millis);
            
            sys.showLogOutMetodoStatic("\n\n=== JWTUtil.obtenerFechaDelMensajeDeError() ===", true);
            return millis;
        } else {
            System.out.println("No se pudo encontrar la hora actual en el mensaje.");
            sys.showLogOutMetodoStatic("\n\n=== JWTUtil.obtenerFechaDelMensajeDeError() ===", true);
            return -1;
        }
	}	

	
	/**
	 * 	Método static para agregar un token de sesión
	 *  dentro de una cookie
	 * @param token El token del usuario
	 * @return {@link String} La cookie
	 */
	//public static String generarCookie(String clave, String valor) {
	@SuppressWarnings("null")
	public static ResponseCookie generarCookie(@NonNull String clave, @NonNull String valor) {
		sys.showLogMetodo("\n===>>> JWTUtil.generarCookie() ===", true);
		//String resul  = "";
		ResponseCookie cookie  = null;
		
		/*
		 * 
		 * NOTAS:
		 * ==>> CORS (frontend) separado
		 * 
		 * Si el frontend está en un dominio o puerto diferente (por ejemplo, 
		 * React o Angular en localhost:4200), se debe habilitar:
		 *  
		 * -> setAllowCredentials(true) en tu configuración de CORS
		 * -> usar .sameSite("None") 
		 * -> usar junto con .secure(true) [junto con sameStie("None")].
		 * -->>  usar .sameSite("None") junto con .secure(true).
		 * 
		 * ==>>secure(boolean)
		 * 
		 * En pruebas SIN HTTPS se cambia de:
		 * -> secure(true) a secure(false)
		 * de lo contrario, el navegador rechazará guardar las cookies*/
		
		valor = valor.replace(" ", "_");
		//valor = valor.replace(PREFIJO_TOKEN, PREFIJO_TOKEN.trim()+"_");
		
		cookie = ResponseCookie.from(clave, valor)
			.httpOnly(true)
			.secure(false) //Cookie solo enviada por HTTPS
			.path("/")
			//.maxAge(Duration.ofMinutes(3))
			.maxAge(190L)// accepting a value in seconds.
			.sameSite("Lax")//Antes "None" pero no se puede "none"+secure(false)
			.build();
		
		sys.showLogOutMetodo("\n===>>> JWTUtil.generarCookie() ===", true);
		return cookie;
	}
	
	public static String obtenerTokenDelCookie(HttpServletRequest request, String clave) {
		sys.showLogMetodo("\n===>>> JWTUtil.obtenerTokenDelCookie() ===", true);
		String encontrado = "";
		
		Cookie[] cookies = request.getCookies();
		
		if (cookies != null) {
			for (Cookie coo : cookies) {
				
				//showLog2(Object[] nom, boolean mostrar, String color); 
				sys.showLog2(
					sys.text(
						"cookie-Name: '" + coo.getName() +"' - '" + 
						"value: '" + coo.getValue() + "'" 
					), 
					true, Syso.AMARILLO
				);
				
				if (JWTUtil.COOKIE_TOKEN.equals(coo.getName())) {
					encontrado = coo.getValue().replaceFirst("_", " ");
					//encontrado = coo.getValue().replaceFirst(PREFIJO_TOKEN.trim()+"_", PREFIJO_TOKEN);
					sys.showLog2(
						sys.text("El cookie es: '"+encontrado+"'"), 
						true, Syso.COLOR_1
					);
					sys.showLogOutMetodo("\n===>>> JWTUtil.obtenerTokenDelCookie() ===", true);
					//return coo.getValue();
					return encontrado;
				}
			}
		}
		sys.showLogOutMetodo("\n===>>> JWTUtil.obtenerTokenDelCookie() ===", true);
		return null;		
	}
	
	/**
	 * 	Método static para agregar un token de sesión
	 *  dentro de una cookie y agregarla directamente al
	 *  ResponseEntity
	 * @param token El token del usuario
	 * @return {@link String} La cookie
	 */
	public static void generarCookie(@NonNull String clave, String valor, HttpServletResponse response) {
		ResponseCookie rc = generarCookie(clave, valor);
		response.addHeader(HttpHeaders.SET_COOKIE, rc.toString());
		/*
		Map<String, List<String>> mapHeaders = sys.obtenerHeaders(response);
		sys.showMapToStringAsJSON(mapHeaders, Syso.AMARILLO);
		*/
		sys.showHeadersAsJSON(response, Syso.CIAN);
		sys.showLogOutMetodo("\n===>>> JWTUtil.generarCookie() ===", true);
		
		//sys.showLog2(sys.text("", null, null, ""), false, false);
		
		return;
	}
}
