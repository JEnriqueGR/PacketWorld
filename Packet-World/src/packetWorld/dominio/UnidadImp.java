package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Unidad;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class UnidadImp {
    
    public static HashMap<String, Object> buscar(String criterio) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "unidad/buscar/" + criterio;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Unidad>>() {}.getType();
            List<Unidad> unidades = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("unidades", unidades);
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
                    respuesta.put("mensaje",
                            "No se pudo obtener la información de las unidades.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta registrar(Unidad unidad) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "unidad/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(unidad);
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_POST, parametrosJSON, Constantes.CONTENT_JSON
        );
        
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
                    respuesta.setMensaje("Datos de la unidad inválidos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar la unidad.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta editar(Unidad unidad) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "unidad/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(unidad);
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_POST, parametrosJSON, Constantes.CONTENT_JSON
        );
        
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
                    respuesta.setMensaje("Datos de la unidad inválidos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar la unidad.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta darDeBaja(int idUnidad, String motivo) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "unidad/dar-baja/" + idUnidad;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, motivo, Constantes.CONTENT_TEXT);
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
                    respuesta.setMensaje("Debe indicar un motivo de baja.");
                    break;
                default:
                    respuesta.setMensaje("Error al dar de baja la unidad.");
            }
        }
        return respuesta;
    }
    
    public static HashMap<String, Object> obtenerTodas() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "unidad/obtener-todas";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Unidad>>() {}.getType();
            List<Unidad> unidades = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("unidades", unidades);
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
                    respuesta.put("mensaje",
                            "No se pudo obtener la información de las unidades.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta asignarUnidad(int idUnidad, int idConductor) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "unidad/asignar/" + idUnidad + "/" + idConductor;

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, "", Constantes.CONTENT_TEXT);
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
                    respuesta.setMensaje("No se pudo asignar la unidad al conductor.");
                    break;
                default:
                    respuesta.setMensaje("Error al asignar la unidad.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta liberarUnidad(int idUnidad) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "unidad/liberar/" + idUnidad;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, "", Constantes.CONTENT_TEXT);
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
                    respuesta.setMensaje("No se pudo liberar la unidad.");
                    break;
                default:
                    respuesta.setMensaje("Error al liberar la unidad.");
            }
        }
        return respuesta;
    }
}
