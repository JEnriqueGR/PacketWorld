package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Paquete;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;

/**
 *
 * @author cocoq
 */
public class PaqueteImp {
    public static Respuesta registrar(Paquete paquete) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "paquete/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(paquete);
        
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(URL, Constantes.METODO_POST,
                parametrosJSON, Constantes.CONTENT_JSON);
        
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            respuesta = gson.fromJson(respuestaAPI.getContenido(), Respuesta.class);
        } else {
            respuesta.setError(true);
            switch (respuestaAPI.getCodigo()) {
                case Constantes.ERROR_MALFORMED_URL:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_URL);
                    break;
                case Constantes.ERROR_PETICION:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_PETICION);
                    break;
                case HttpURLConnection.HTTP_BAD_REQUEST:
                    respuesta.setMensaje("Datos del paquete incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar paquete.");
            }
        }
        return respuesta;
    }

    public static Respuesta editar(Paquete paquete) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "paquete/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(paquete);

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(URL, Constantes.METODO_POST,
                parametrosJSON, Constantes.CONTENT_JSON);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            respuesta = gson.fromJson(respuestaAPI.getContenido(), Respuesta.class);
        } else {
            respuesta.setError(true);
            switch (respuestaAPI.getCodigo()) {
                case Constantes.ERROR_MALFORMED_URL:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_URL);
                    break;
                case Constantes.ERROR_PETICION:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_PETICION);
                    break;
                case HttpURLConnection.HTTP_BAD_REQUEST:
                    respuesta.setMensaje("Datos del paquete incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar paquete.");
            }
        }
        return respuesta;
    }

    public static HashMap<String, Object> consultarPorEnvio(int idEnvio) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "paquete/consultar-por-envio/" + idEnvio;

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Paquete>>() {}.getType();
            List<Paquete> paquetes = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("paquetes", paquetes);
        } else {
            respuesta.put("error", true);
            switch (respuestaAPI.getCodigo()) {
                case Constantes.ERROR_MALFORMED_URL:
                    respuesta.put("mensaje", Constantes.MSJ_ERROR_URL);
                    break;
                case Constantes.ERROR_PETICION:
                    respuesta.put("mensaje", Constantes.MSJ_ERROR_PETICION);
                    break;
                default:
                    respuesta.put("mensaje", "Error al consultar paquetes del envío.");
            }
        }
        return respuesta;
    }

    public static Respuesta eliminar(int idPaquete) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "paquete/eliminar/" + idPaquete;

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionSinBody(
                URL,
                Constantes.METODO_PUT
        );

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            respuesta = gson.fromJson(respuestaAPI.getContenido(), Respuesta.class);
        } else {
            respuesta.setError(true);
            switch (respuestaAPI.getCodigo()) {
                case Constantes.ERROR_MALFORMED_URL:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_URL);
                    break;
                case Constantes.ERROR_PETICION:
                    respuesta.setMensaje(Constantes.MSJ_ERROR_PETICION);
                    break;
                case HttpURLConnection.HTTP_BAD_REQUEST:
                    respuesta.setMensaje("No se pudo eliminar el paquete.");
                    break;
                default:
                    respuesta.setMensaje("Error al eliminar paquete.");
            }
        }
        return respuesta;
    }
    
    public static HashMap<String, Object> obtenerTodos() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "paquete/obtener-todos";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Paquete>>() {
            }.getType();
            List<Paquete> paquetes = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("paquetes", paquetes);
        } else {
            respuesta.put("error", true);
            switch (respuestaAPI.getCodigo()) {
                case Constantes.ERROR_MALFORMED_URL:
                    respuesta.put("mensaje", Constantes.MSJ_ERROR_URL);
                    break;
                case Constantes.ERROR_PETICION:
                    respuesta.put("mensaje", Constantes.MSJ_ERROR_PETICION);
                    break;
                default:
                    respuesta.put("mensaje", "No se pudo obtener la información de paquetes.");
            }
        }
        return respuesta;
    }
}
