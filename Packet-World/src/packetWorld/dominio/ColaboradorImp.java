package packetWorld.dominio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import packetWorld.conexion.ConexionAPI;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Colaborador;
import packetWorld.pojo.RespuestaHTTP;
import packetWorld.utilidad.Constantes;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class ColaboradorImp {
    
    public static HashMap<String, Object> obtenerTodos() {
        HashMap<String, Object> respuesta = new LinkedHashMap<>();
        String URL = Constantes.URL_WS + "colaborador/obtener-todos";
        RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
        if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Colaborador>>() {}.getType();
            List<Colaborador> colaboradores = gson.fromJson(respuestaAPI.getContenido(), tipoLista);
            respuesta.put("error", false);
            respuesta.put("colaboradores", colaboradores);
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
                            "No se pudo obtener la información de colaboradores.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta registrar(Colaborador colaborador) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "colaborador/registrar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(colaborador);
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
                    respuesta.setMensaje("Datos del colaborador incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al registrar colaborador.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta editar(Colaborador colaborador) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "colaborador/editar";
        Gson gson = new Gson();
        String parametrosJSON = gson.toJson(colaborador);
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
                    respuesta.setMensaje("Datos del colaborador incorrectos.");
                    break;
                default:
                    respuesta.setMensaje("Error al editar colaborador.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta eliminar(int idColaborador) throws IOException {
        Respuesta respuesta = new Respuesta();
        String URL = Constantes.URL_WS + "colaborador/eliminar/" + idColaborador;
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
                    respuesta.setMensaje("Error al eliminar colaborador.");
            }
        }
        return respuesta;
    }
    
    public static Respuesta subirFoto(int idColaborador, byte[] foto) throws IOException {
        Respuesta respuesta = new Respuesta();
        String urlStr = Constantes.URL_WS + "colaborador/subir-foto/" + idColaborador;
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/octet-stream");
        //envia la imagen
        try (OutputStream os = conn.getOutputStream()) {
            os.write(foto);
        }
        int codigo = conn.getResponseCode();
        //lee respuesta del servidor
        InputStream is = (codigo == HttpURLConnection.HTTP_OK)
                ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea);
            }
        }
        if (codigo == HttpURLConnection.HTTP_OK) {
            Gson gson = new Gson();
            respuesta = gson.fromJson(sb.toString(), Respuesta.class);
        } else {
            respuesta.setError(true);
            respuesta.setMensaje("Error al subir la foto del colaborador");
        }
        conn.disconnect();
        return respuesta;
    }
    
    public static Colaborador obtenerFoto(int idColaborador) {
        Colaborador colaborador = null;
        try {
            String URL = Constantes.URL_WS + "colaborador/obtener-foto/" + idColaborador;
            RespuestaHTTP respuestaAPI = ConexionAPI.peticionGET(URL);
            if (respuestaAPI.getCodigo() == HttpURLConnection.HTTP_OK) {
                Gson gson = new Gson();
                colaborador = gson.fromJson(respuestaAPI.getContenido(), Colaborador.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return colaborador;
    }
    
}
