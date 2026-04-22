package packetWorld.utilidad;

public class Constantes {
    
    public static final int ERROR_MALFORMED_URL = 1001;
    public static final int ERROR_PETICION = 1002;
    public static final String URL_WS = "http://localhost:8080/APIRestPW/api/";
    
    public static final String METODO_POST = "POST";
    public static final String METODO_PUT = "PUT";
    public static final String METODO_DELETE = "DELETE";
    public static final String CONTENT_FORM = "application/x-www-form-urlencoded";
    public static final String CONTENT_JSON = "application/json";
    public static final String CONTENT_OCTET = "application/octet-stream";
    public static final String CONTENT_TEXT = "text/plain";
    public static final String MSJ_ERROR_URL = "Lo sentimos hubo un error al conectar con el servicio";
    public static final String MSJ_ERROR_PETICION ="Lo sentimos hubo un error al leer la información";
    
    public static final String KEY_ERROR = "error";
    public static final String KEY_MENSAJE = "mensaje";
    public static final String KEY_LISTA = "lista_valores";
    
}
