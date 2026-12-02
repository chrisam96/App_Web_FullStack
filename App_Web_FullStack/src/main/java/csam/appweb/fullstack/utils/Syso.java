package csam.appweb.fullstack.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class Syso {

	private static org.slf4j.Logger  log;
	private static java.util.logging.Logger logJak;


	// Códigos de colores ANSI
    public static final String RESET = "\u001B[0m";
    public static final String ROJO = "\u001B[31m";
    public static final String VERDE = "\u001B[32m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String AZUL = "\u001B[34m";
    public static final String MORADO = "\u001B[35m";
    public static final String CIAN = "\u001B[36m";
    
    public static final String COLOR_1 = "\u001B[40m";
    public static final String COLOR_2 = "\u001B[41m";
    public static final String COLOR_3 = "\u001B[42m";
    public static final String COLOR_4 = "\u001B[43m";
    public static final String COLOR_5 = "\u001B[44m";
    public static final String COLOR_6 = "\u001B[45m";
    public static final String COLOR_7 = "\u001B[46m";
    public static final String COLOR_8 = "\u001B[47m";
    
    
	
	public Syso() {
		
	}
	
	public Syso(org.slf4j.Logger ext) {
		this.log = ext;
	}
	
	public Syso(java.util.logging.Logger ext) {
		this.logJak = ext;
	}
	
	public Syso(org.slf4j.Logger ext, java.util.logging.Logger extJak) {
		this.log = ext;
		this.logJak = extJak;
	}
	
	//----------------------------------------------------------------------------------------------------------------------------
	//SHOW INICIO Y FIN DE LOGS DE METODOS
	public void showLogMetodo(String nom, boolean mostrar) {
		if (mostrar) {
			if(log != null) {
				log.info(nom
					.replaceAll(">", "")
					.replaceAll("=", "")
					.replaceAll("\n", "")
				);
			}
			System.out.println("\n\n"+nom);
		}
	}
	
	public static void showLogMetodoStatic(String nom, boolean mostrar) {
		if (mostrar) {
			if(log != null) {
				log.info(nom
					.replaceAll(">", "")
					.replaceAll("=", "")
					.replaceAll("\n", "")
				);
			}
			System.out.println("\n"+nom);
		}
	}
	
	public void showLogOutMetodo(String nom, boolean mostrar) {
		if (mostrar) {
			
			System.out.println("<<<=== SALIENDO de: "+ 
				( nom
					.replaceAll(">", "")
					.replaceAll("=", "")
					.replaceAll("\n", "") 
				)
				+ " ==="
			);
			if(log != null) {
				log.info(nom.replaceAll("<", "").replaceAll("\n", ""));
			}
		}
	}
	
	public static void showLogOutMetodoStatic(String nom, boolean mostrar) {
		if (mostrar) {
			
			System.out.println("<<<=== SALIENDO de: "+ 
				( nom
					.replaceAll(">", "")
					.replaceAll("=", "")
					.replaceAll("\n", "") 
				)
				+ " ==="
			);
			if(log != null) {
				log.info(nom.replaceAll("<", "").replaceAll("\n", ""));
			}
		}
	}
	
	public void showExcepMetodo(Throwable e, boolean mostrar) {
		if (mostrar) {
			System.out.println("ERROR durante " + new Date().toString() + "\n Descripcion:\n" + e.getMessage() + "\n");
			if(log != null) {
				log.warn(e.getMessage());				
			}
			e.printStackTrace();
		}
	}
	
	public static void showExcepMetodoStatic(Throwable e, boolean mostrar) {
		if (mostrar) {			
			System.out.println("ERROR durante " + new Date().toString() + "\n Descripcion:\n" + e.getMessage() + "\n");
			if(log != null) {
				log.warn(e.getMessage());				
			}
			e.printStackTrace();
		}
	}
	
	public void show_ServletReq_Full(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {
			String path = (request.getServletPath() != null ) ? request.getServletPath() : "null";
			String metodo = (request.getMethod() != null ) ? request.getMethod() : "null";
			String tipoDispatcher = (request.getDispatcherType().name() != null ) ? 
				request.getDispatcherType().name()  : "null";
			String statusCode = (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) != null)
					? String.valueOf( request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) )
					: "null";
			String headers = (request.getHeaderNames()  != null ) 
					? Arrays.toString(
						Collections.list(request.getHeaderNames()).toArray(new String[0])
					) 
					: "null";
			
			showLog(mostrar, false, 
				"=> " + met0 + ":",
				"metodo='" + metodo + "' , URL(path)='" + path + "' , DispatcherType='" + tipoDispatcher + "'",
				"headers=" + headers,
				"status-Code='" + statusCode + "'",
				"Full URL: '" + request.getRequestURL().toString()+ "'",
				null,
				"CAMPOS DEL ERROR",
				"Método o Recurso original del error: '" + request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) + "'", 
				"Status Code del error: '" + request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) + "'",
				"Mnesaje error: '" + request.getAttribute(RequestDispatcher.ERROR_MESSAGE) + "'",
				"Tipo de Excepcion del error: '" + request.getAttribute(RequestDispatcher.ERROR_EXCEPTION_TYPE) + "'", 
				"Excepcion del error: '" + request.getAttribute(RequestDispatcher.ERROR_EXCEPTION) + "'",
				"Servlet name del error: '" + request.getAttribute(RequestDispatcher.ERROR_SERVLET_NAME) + "'",
				null,
				"CAMPOS DEL FORWARD",
				"Método o Recurso original del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) + "'", 
				"Context Path del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_CONTEXT_PATH) + "'",
				"Path Info del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_PATH_INFO) + "'",
				"Servlet Path del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_SERVLET_PATH) + "'", 
				"¿Mapping? del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_MAPPING) + "'",
				"¿Query String? del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING) + "'",
				null,
				"CAMPOS DEL INCLUDE",
				"Método o Recurso original del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_REQUEST_URI) + "'", 
				"Context Path del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_CONTEXT_PATH) + "'",
				"Path Info del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_PATH_INFO) + "'",
				"Servlet Path del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_SERVLET_PATH) + "'", 
				"¿Mapping? del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_MAPPING) + "'",
				"¿Query String? del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_QUERY_STRING) + "'" 
								
			);
		}
	}

	
	
	public static void show_ServletReq_Full_Static(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {
			String path = (request.getServletPath() != null ) ? request.getServletPath() : "null";
			String metodo = (request.getMethod() != null ) ? request.getMethod() : "null";
			String tipoDispatcher = (request.getDispatcherType().name() != null ) ? 
				request.getDispatcherType().name()  : "null";
			String statusCode = (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) != null)
					? String.valueOf( request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) )
					: "null";
			String headers = (request.getHeaderNames()  != null ) ?
				Arrays.toString(
					Collections.list(request.getHeaderNames()).toArray(new String[0])
				) : "null";
			/*System.out.println("=> " + met0 + ":"
				+ "\nmetodo='" + metodo + "' , URL(path)='" + path + "' , DispatcherType='" + tipoDispatcher + "'"
				+ "\nheaders='" + headers
				+ "\nFull URL: '" + request.getRequestURL().toString()+ "'");*/	
			showLogStatic(mostrar, false, 
				"=> " + met0 + ":",
				"metodo='" + metodo + "' , URL(path)='" + path + "' , DispatcherType='" + tipoDispatcher + "'",
				"headers=" + headers,
				"status-Code='" + statusCode + "'",
				"Full URL: '" + request.getRequestURL().toString()+ "'",
				null,
				"CAMPOS DEL ERROR",
				"Método o Recurso original del error: '" + request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) + "'", 
				"Status Code del error: '" + request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) + "'",
				"Mensaje error: '" + request.getAttribute(RequestDispatcher.ERROR_MESSAGE) + "'",
				"Tipo de Excepcion del error: '" + request.getAttribute(RequestDispatcher.ERROR_EXCEPTION_TYPE) + "'", 
				"Excepcion del error: '" + request.getAttribute(RequestDispatcher.ERROR_EXCEPTION) + "'",
				"Servlet name del error: '" + request.getAttribute(RequestDispatcher.ERROR_SERVLET_NAME) + "'",
				null,
				"CAMPOS DEL FORWARD",
				"Método o Recurso original del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) + "'", 
				"Context Path del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_CONTEXT_PATH) + "'",
				"Path Info del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_PATH_INFO) + "'",
				"Servlet Path del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_SERVLET_PATH) + "'", 
				"¿Mapping? del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_MAPPING) + "'",
				"¿Query String? del forward: '" + request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING) + "'",
				null,
				"CAMPOS DEL INCLUDE",
				"Método o Recurso original del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_REQUEST_URI) + "'", 
				"Context Path del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_CONTEXT_PATH) + "'",
				"Path Info del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_PATH_INFO) + "'",
				"Servlet Path del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_SERVLET_PATH) + "'", 
				"¿Mapping? del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_MAPPING) + "'",
				"¿Query String? del INCLUDE: '" + request.getAttribute(RequestDispatcher.INCLUDE_QUERY_STRING) + "'" 
				
			);
		}
	}
	
	

	public void show_ServletReq_Metodo(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {
			String path = (request.getServletPath() != null ) ? request.getServletPath() : "null";
			String metodo = (request.getMethod() != null ) ? request.getMethod() : "null";
			String tipoDispatcher = (request.getDispatcherType().name() != null ) ? 
				request.getDispatcherType().name()  : "null";
			String headers = (request.getHeaderNames()  != null ) 
				? Arrays.toString(
					Collections.list(request.getHeaderNames()).toArray(new String[0])
				) 
				: "null";
			String statusCode = (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) != null)
					? String.valueOf( request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) )
					: "null";
			showLog(mostrar, false, 
				"=> " + met0 + ":",
				"metodo='" + metodo + "' , URL(path)='" + path + "' , DispatcherType='" + tipoDispatcher + "'",
				"headers=" + headers,
				"status-Code='" + statusCode + "'",
				"Full URL: '" + request.getRequestURL().toString()+ "'"
								
			);
		}
	}
	
	public static void show_ServletReq_Static(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {
			String path = (request.getServletPath() != null ) ? request.getServletPath() : "null";
			String metodo = (request.getMethod() != null ) ? request.getMethod() : "null";
			String tipoDispatcher = (request.getDispatcherType().name() != null ) ? 
					request.getDispatcherType().name()  : "null";
			String headers = (request.getHeaderNames()  != null ) 
				? Arrays.toString(
					Collections.list(request.getHeaderNames()).toArray(new String[0])
				) 
				: "null";
			String statusCode = (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) != null)
				? String.valueOf( request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) )
				: "null";
			showLogStatic(mostrar, false, 
				"=> " + met0 + ":",
				"metodo='" + metodo + "' , URL(path)='" + path + "' , DispatcherType='" + tipoDispatcher + "'",
				"headers=" + headers,
				"status-Code='" + statusCode + "'",
				"Full URL: '" + request.getRequestURL().toString()+ "'"
			);
		}
	}

	public void show_ServletReq_Headers(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {			
			String headers = (request.getHeaderNames()  != null ) ?
				Arrays.toString(
					Collections.list(request.getHeaderNames()).toArray(new String[0])
				) : "null";
			showLog(mostrar, false, 
				"=> " + met0 + ":",			
				"headers='" + headers,
				"Full URL: '" + request.getRequestURL().toString()+ "'"
								
			);
		}
	}
	
	public static void show_ServletReq_Headers_Static(HttpServletRequest request, String met0, boolean mostrar) {
		if (mostrar) {			
			String headers = (request.getHeaderNames()  != null ) 
				? Arrays.toString(
					Collections.list(request.getHeaderNames()).toArray(new String[0])
				) 
				: "null";
			showLogStatic(mostrar, false, 
				"=> " + met0 + "():",				
				"headers='" + headers,
				"Full URL: '" + request.getRequestURL().toString()+ "'"						
			);
		}
	}
	
	public void showLog(boolean mostrar, boolean drama, Object ... nom) {
		//Construcción del mensaje a imprimir
		String msj = "";
		StringBuilder sb = new StringBuilder();

		for (Object str : nom) {			
			if(str != null) {
				sb = sb.append(str).append("\n");
			}else {
				sb = sb.append("\n");				
			}
		}

		msj = sb.substring(0, sb.length() - 1);

		//Impresión
		if (mostrar) {
			if(drama) {
				if(log != null) {
					log.error(msj);
				}
				System.err.println("\n"+msj);
			}
			else {
				if(log != null) {
					//log.warn(nom);
					log.warn(msj);
				}
				System.out.println("\n"+msj);
			}
		}
	}
	
	public static void showLogStatic(boolean mostrar, boolean drama, Object ... nom ) {
		//Construcción del mensaje a imprimir
		String msj = "";
		StringBuilder sb = new StringBuilder();

		for (Object str : nom) {
			if(str != null) {
				sb = sb.append(str).append("\n");
			}else {
				sb = sb.append("\n");				
			}
		}
		
		msj = sb.substring(0, sb.length() - 1);

		//Impresión
		if (mostrar) {
			if(drama) {
				if(log != null) {					
					log.error(msj);
				}
				System.err.println("\n"+msj);
			}
			else {
				if(log != null) {
					log.warn(msj);
				}
				System.out.println("\n"+msj);
			}
		}
	}
	
	
	public void showLog3(Object ... nom) {
		showLog(true, false, nom);
	}
	
	public static void showLog3Static(Object ... nom) {
		showLogStatic(true, false, nom);
	}
	
	public Object[] text(Object ... nom) {
		return nom;
	}
	
	public static Object[] textStatic(Object ... nom) {
		return nom;
	}
	
	public static Object[] textS(Object ... nom) {
		return textStatic(nom);
		//return nom;
	}
	
	

	
	public void showLog(boolean mostrar, String color, Object ... nom) {
		//Construcción del mensaje a imprimir
		String msj = "";
		StringBuilder sb = new StringBuilder();

		for (Object str : nom) {			
			if(str != null) {
				sb = sb.append(str).append("\n");
			}else {
				sb = sb.append("\n");				
			}
		}

		msj = sb.substring(0, sb.length() - 1);

		//Impresión
		if (mostrar) {
			if(log != null) {
				//log.warn(nom);
				log.warn(msj);
			}
			//System.out.println(color+"\n"+msj);
			System.out.println("\n"+color+msj);
		}
	}
	

	public void showLog2(Object[] nom, boolean mostrar, boolean drama) {		
		showLog(mostrar, drama, text(nom));
	}
	
	public void showLog2(Object[] nom, boolean mostrar, String color) {		
		if (color == null) {
			color = "";
		}
		showLog(mostrar, color, text(nom));
	}
	
	public static void showLog2Static(Object[] nom, boolean mostrar, boolean drama) {		
		//showLogStatic(mostrar, drama, textStatic(nom));
		showLogStatic(mostrar, drama, textS(nom));
	}
	
	public void showMapToStringAsJSON(Map<String, ?> map, String color) {
		
		if (color == null) {
			color = "";
		}
		/* 
		//Desajustado de la primera linea de cada Value
		String headersToString = map.entrySet().stream()
				.map( e -> e.getKey() + ":\n" + String.join("\n", ""+e.getValue() ) )
				.collect(Collectors.joining("\n") )
				
				.replace("[", "[\n    ")//4 espacios reemplaza a \t
				.replace("]", "\n]")
				.replace(",", "\n    ");
				
		showLog2(headersToString);
		*/
			
		try {
			String headersToString2 = new ObjectMapper()
						.writeValueAsString(map);
			showLog3(null, null, 
				color +
				headersToString2
				.replace("],\"", "]\n\"")
				
				.replace("{", "{\n")
				.replace("}", "\n}")
				
				.replace("[", "[\n    ")//4 espacios reemplaza a \t
				.replace("]", "\n]")
				
				.replace(",", ",\n    ")
			);
		} catch (JsonProcessingException e1) { 
			e1.printStackTrace();
		}
	}
	
	public static void showMapToStringAsJSON_Static(Map<String, ?> map, String color) {
		
		if (color == null) {
			color = CIAN;
		}
		/* 
		//Desajustado de la primera linea de cada Value
		String headersToString = map.entrySet().stream()
				.map( e -> e.getKey() + ":\n" + String.join("\n", ""+e.getValue() ) )
				.collect(Collectors.joining("\n") )
				
				.replace("[", "[\n    ")//4 espacios reemplaza a \t
				.replace("]", "\n]")
				.replace(",", "\n    ");
				
		showLog2(headersToString);
		 */
		
		try {
			String headersToString2 = new ObjectMapper()
					.writeValueAsString(map);
			showLog3Static(null, null, 
					color +
					headersToString2
					.replace("],\"", "]\n\"")
					
					.replace("{", "{\n")
					.replace("}", "\n}")
					
					.replace("[", "[\n    ")//4 espacios reemplaza a \t
					.replace("]", "\n]")
					
					.replace(",", ",\n    ")
					);
		} catch (JsonProcessingException e1) { 
			e1.printStackTrace();
		}
	}
	
	public Map<String, List<String>> obtenerHeaders(HttpServletResponse response) {
	    return response.getHeaderNames().stream()
	            //.distinct() // Evita duplicados si el contenedor devuelve nombres repetidos
	            .collect(Collectors.toMap(
	                    Function.identity(),
	                    headerName -> new ArrayList<>(response.getHeaders(headerName))
	            ));
	}
	
	public static Map<String, List<String>> obtenerHeadersStatic(HttpServletResponse response) {
		return response.getHeaderNames().stream()
				//.distinct() // Evita duplicados si el contenedor devuelve nombres repetidos
				.collect(Collectors.toMap(
						Function.identity(),
						headerName -> new ArrayList<>(response.getHeaders(headerName))
						));
	}
	
	public void showHeadersAsJSON(HttpServletResponse response, String color) {
		Map<String, List<String>> map = obtenerHeaders(response);
		showMapToStringAsJSON(map, color);
	}
	
	public static void showHeadersAsJSON_Static(HttpServletResponse response, String color) {
		Map<String, List<String>> map = obtenerHeadersStatic(response);
		showMapToStringAsJSON_Static(map, color);
	}
	
	
	//GETTERS AND SETTERS

	public void setLog(org.slf4j.Logger ext){
		this.log = ext;
	}
}
