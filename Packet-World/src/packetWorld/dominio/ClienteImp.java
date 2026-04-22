package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Cliente;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class ClienteImp {
    
    public static HashMap<String, Object> obtenerTodos() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "cliente/obtener-todos";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Cliente>>() {}.getType();
            List<Cliente> clientes = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("clientes", clientes);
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
                            "No se pudo obtener la información de clientes.");
            }
        }
        return respuesta;
    }
    
    public static HashMap<String, Object> buscar(String valorBusqueda) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "cliente/buscar/" + valorBusqueda;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Cliente>>() {}.getType();
            List<Cliente> clientes = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("clientes", clientes);
        } else {
            respuesta.put("error", true);
            respuesta.put("mensaje", "Error al buscar clientes");
        }
        return respuesta;
    }
    
    public static Respuesta registrar(Cliente cliente) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "cliente/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(cliente);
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
                    respuesta.setMensaje("Datos del cliente incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar cliente.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta editar(Cliente cliente) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "cliente/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(cliente);
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, "POST", parametrosJSON, Constantes.CONTENT_JSON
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
                    respuesta.setMensaje("Datos del cliente incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar cliente.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta eliminar(int idCliente) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "cliente/eliminar/" + idCliente;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionSinBody(URL, Constantes.METODO_DELETE);
        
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
                    respuesta.setMensaje("Campos en formato incorrecto, "
                            + "por favor verifica toda la información enviada.");
                    break;
                default:
                    respuesta.setMensaje("Error al eliminar cliente.");
            }
        }
        return respuesta;
    }
}
