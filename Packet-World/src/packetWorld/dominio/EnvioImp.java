package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Colaborador;
import packetWorld.pojo.Envio;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 *
 * @author cocoq
 */
public class EnvioImp {
    public static Respuesta registrar(Envio envio) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "envio/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(envio);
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
                    respuesta.setMensaje("Datos del envío inválidos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar el envío.");
            }
        }
        return respuesta;
    }

    public static Respuesta editar(Envio envio) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "envio/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(envio);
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
                    respuesta.setMensaje("Datos del envío inválidos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar el envío.");
            }
        }
        return respuesta;
    }

    public static HashMap<String, Object> consultarPorGuia(String numeroGuia) {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "envio/consultar/" + numeroGuia;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Envio envio = gson.fromJson(respuestaAPI.getContenido(), Envio.class);
            respuesta.put("error", false);
            respuesta.put("envio", envio);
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
                    respuesta.put("mensaje", "No se pudo obtener la información del envío.");
            }
        }
        return respuesta;
    }

    public static Respuesta actualizarEstatus(int idEnvio, int idEstatus, int idColaborador) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "envio/actualizar-estatus/" + idEnvio + "/" + idEstatus + "/" + idColaborador;
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, "", Constantes.CONTENT_TEXT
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
                    respuesta.setMensaje("Datos inválidos para actualizar estatus.");
                    break;
                default:
                    respuesta.setMensaje("Error al actualizar el estatus del envío.");
            }
        }
        return respuesta;
    }

    public static Respuesta recalcularCosto(int idEnvio) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "envio/recalcular-costo/" + idEnvio;

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, "", Constantes.CONTENT_TEXT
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
                    respuesta.setMensaje("No se pudo recalcular el costo.");
                    break;
                default:
                    respuesta.setMensaje("Error al recalcular el costo del envío.");
            }
        }
        return respuesta;
    }

    public static HashMap<String, Object> obtenerConductoresDisponibles() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "envio/obtener-conductores-disponibles";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Colaborador>>() {}.getType();
            List<Colaborador> lista = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("conductores", lista);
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
                    respuesta.put("mensaje", "No se pudo obtener la lista de conductores.");
            }
        }
        return respuesta;
    }

    public static Respuesta asignarConductor(int idEnvio, int idConductor) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "envio/asignar-conductor/" + idEnvio + "/" + idConductor;

        RespuestaHTTP respuestaAPI = ConexionAPI.peticionBody(
                URL, Constantes.METODO_PUT, "", Constantes.CONTENT_TEXT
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
                    respuesta.setMensaje("No se pudo asignar el conductor al envío.");
                    break;
                default:
                    respuesta.setMensaje("Error al asignar conductor.");
            }
        }
        return respuesta;
    }
    
    public static HashMap<String, Object> obtenerTodas() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "envio/obtener-todos";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);

        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Envio>>() {
            }.getType();
            List<Envio> lista = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put(Constantes.KEY_LISTA, lista);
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
                    respuesta.put("mensaje", "No se pudieron obtener los envíos.");
            }
        }
        return respuesta;
    }
    
}
