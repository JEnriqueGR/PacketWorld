package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Sucursal;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class SucursalImp {
    
    public static HashMap<String, Object> obtenerTodas() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "sucursal/obtener-todas";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Sucursal>>() {}.getType();
            List<Sucursal> sucursales = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("sucursales", sucursales);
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
                            "No se pudo obtener la información de sucursales.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta registrar(Sucursal sucursal) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "sucursal/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(sucursal);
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
                    respuesta.setMensaje("Datos de la sucursal incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar la sucursal.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta editar(Sucursal sucursal) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "sucursal/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(sucursal);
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
                    respuesta.setMensaje("Datos de la sucursal incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar la sucursal.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta darDeBaja(int idSucursal) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "sucursal/dar-baja/" + idSucursal;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionSinBody(URL, Constantes.METODO_PUT);
        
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
                default:
                    respuesta.setMensaje("Error al dar de baja la sucursal.");
            }
        }
        return respuesta;
    }
}
