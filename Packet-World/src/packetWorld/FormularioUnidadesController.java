package packetWorld;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import packetWorld.dominio.CatalogoImp;
import packetWorld.dominio.UnidadImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.TipoUnidad;
import packetWorld.pojo.Unidad;
import packetWorld.utilidad.Constantes;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioUnidadesController implements Initializable {

    @FXML
    private TextField tfMarca;
    @FXML
    private TextField tfModelo;
    @FXML
    private TextField tfA;
    @FXML
    private TextField tfVIN;
    @FXML
    private ComboBox<TipoUnidad> cbTUnidad;
    
    private ObservableList<TipoUnidad> tipos;
    private Unidad unidadEdicion;
    private INotificador observador;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarTiposUnidad();
    }    
    
    public void inicializarDatos(Unidad unidadEdicion, INotificador observador) {
        this.unidadEdicion = unidadEdicion;
        this.observador = observador;

        if (unidadEdicion != null) {
            tfMarca.setText(unidadEdicion.getMarca());
            tfModelo.setText(unidadEdicion.getModelo());
            tfA.setText(String.valueOf(unidadEdicion.getAnio()));
            tfVIN.setText(unidadEdicion.getVin());
            // No permitir editar el VIN según requisitos
            tfVIN.setDisable(true);

            int pos = obtenerPosicionTipo(unidadEdicion.getIdTipoUnidad());
            if (pos >= 0) {
                cbTUnidad.getSelectionModel().select(pos);
            }
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent event)throws IOException {
        if (sonCamposValidos()) {
            Unidad unidad = new Unidad();
            unidad.setMarca(tfMarca.getText());
            unidad.setModelo(tfModelo.getText());
            // Parse year
            int anio = Integer.parseInt(tfA.getText().trim());
            unidad.setAnio(anio);

            // VIN: if estamos creando, tomamos el texto; si estamos editando, mantener el existente
            if (unidadEdicion == null) {
                unidad.setVin(tfVIN.getText().trim());
            } else {
                unidad.setVin(unidadEdicion.getVin());
                unidad.setIdUnidad(unidadEdicion.getIdUnidad());
            }

            TipoUnidad tipoSeleccion = cbTUnidad.getSelectionModel().getSelectedItem();
            unidad.setIdTipoUnidad(tipoSeleccion.getIdTipoUnidad());

            if (unidadEdicion == null) {
                registrarUnidad(unidad);
            } else {
                editarUnidad(unidad);
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private void cargarTiposUnidad() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerTiposUnidad();
        boolean error = (boolean) respuesta.get(Constantes.KEY_ERROR);
        if (!error) {
            List<TipoUnidad> lista = (List<TipoUnidad>) respuesta.get(Constantes.KEY_LISTA);
            tipos = FXCollections.observableArrayList();
            tipos.addAll(lista);
            cbTUnidad.setItems(tipos);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar tipos",
                    respuesta.get(Constantes.KEY_MENSAJE).toString(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }
    
    private boolean sonCamposValidos() {
        String marca = tfMarca.getText().trim();
        String modelo = tfModelo.getText().trim();
        String anioTxt = tfA.getText().trim();
        String vin = tfVIN.getText().trim();
        TipoUnidad tipo = cbTUnidad.getSelectionModel().getSelectedItem();

        if (marca.isEmpty() || modelo.isEmpty() || anioTxt.isEmpty() || (unidadEdicion == null && vin.isEmpty())) {
            Utilidades.mostrarAlertaSimple("Campos vacíos",
                    "Por favor completa todos los campos obligatorios.",
                    Alert.AlertType.WARNING);
            return false;
        }
        
        //validar que tenga 4 caracteres
        if (unidadEdicion == null && vin.length() < 4) {
            Utilidades.mostrarAlertaSimple("VIN inválido",
                    "El VIN debe tener al menos 4 caracteres.",
                    Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }
    
    private void registrarUnidad(Unidad unidad) throws IOException {
        Respuesta respuesta = UnidadImp.registrar(unidad);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Unidad registrada",
                    "La unidad fue registrada correctamente.",
                    Alert.AlertType.INFORMATION);
            if (observador != null) observador.notificarOperacionExitosa("Registro", unidad.getMarca() + " " + unidad.getModelo());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al registrar", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }
    
    private void editarUnidad(Unidad unidad) throws IOException {
        Respuesta respuesta = UnidadImp.editar(unidad);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Unidad modificada",
                    "La unidad fue modificada correctamente.",
                    Alert.AlertType.INFORMATION);
            if (observador != null) observador.notificarOperacionExitosa("Modificación", unidad.getMarca() + " " + unidad.getModelo());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al modificar", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }

    private int obtenerPosicionTipo(int idTipo) {
        if (tipos == null) return -1;
        for (int i = 0; i < tipos.size(); i++) {
            if (tipos.get(i).getIdTipoUnidad().intValue() == idTipo) {
                return i;
            }
        }
        return -1;
    }

    private void cerrarVentana() {
        ((Stage) tfMarca.getScene().getWindow()).close();
    }
}
