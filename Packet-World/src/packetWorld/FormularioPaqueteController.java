package packetWorld;

import packetWorld.dto.Respuesta;
import packetWorld.utilidad.Utilidades;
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
import packetWorld.dominio.PaqueteImp;
import packetWorld.pojo.Envio;
import packetWorld.pojo.Paquete;
import packetWorld.utilidad.Constantes;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioPaqueteController implements Initializable {

    @FXML
    private TextField tfDescripcion;
    @FXML
    private TextField tfPeso;
    @FXML
    private TextField tfAlto;
    @FXML
    private TextField tfAncho;
    @FXML
    private TextField tfProf;
    @FXML
    private ComboBox<Envio> cbNumGuia;
    
    private ObservableList<Envio> envios;
    private Paquete paqueteEdicion;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarEnvios();
    }    
    
    public void inicializarDatos(Paquete paquete) {
        this.paqueteEdicion = paquete;
        if (paquete != null) {
            tfDescripcion.setText(paquete.getDescripcion());
            tfPeso.setText(String.valueOf(paquete.getPeso()));
            tfAlto.setText(String.valueOf(paquete.getAlto()));
            tfAncho.setText(String.valueOf(paquete.getAncho()));
            tfProf.setText(String.valueOf(paquete.getProfundidad()));
            cbNumGuia.getItems().forEach(envio -> {
                if (envio.getIdEnvio() == paquete.getIdEnvio()) {
                    cbNumGuia.getSelectionModel().select(envio);
                }
            });
            
            cbNumGuia.setDisable(true);
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent event) throws IOException {
        if (sonCamposValidos()) {
            Paquete paquete = new Paquete();
            paquete.setDescripcion(tfDescripcion.getText());
            paquete.setPeso(Double.parseDouble(tfPeso.getText()));
            paquete.setAlto(Double.parseDouble(tfAlto.getText()));
            paquete.setAncho(Double.parseDouble(tfAncho.getText()));
            paquete.setProfundidad(Double.parseDouble(tfProf.getText()));
            
            Envio envioSeleccionado = cbNumGuia.getSelectionModel().getSelectedItem();
            paquete.setIdEnvio(envioSeleccionado.getIdEnvio());
            
            if (paqueteEdicion == null) {
                registrarPaquete(paquete);
            } else {
                paquete.setIdPaquete(paqueteEdicion.getIdPaquete());
                editarPaquete(paquete);
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private void cargarEnvios() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerPorGuia();
        boolean error = (boolean) respuesta.get(Constantes.KEY_ERROR);
        
        if (!error) {
            List<Envio> lista = (List<Envio>) respuesta.get(Constantes.KEY_LISTA);
            envios = FXCollections.observableArrayList(lista);
            cbNumGuia.setItems(envios);
            cbNumGuia.setConverter(new javafx.util.StringConverter<Envio>() {
                @Override
                public String toString(Envio envio) {
                    return envio != null ? envio.getNumeroGuia() : "";
                }
                
                @Override
                public Envio fromString(String string) {
                    return null;
                }
            });
            
        } else {
            Utilidades.mostrarAlertaSimple("Error",
                    "" + respuesta.get(Constantes.KEY_MENSAJE),
                    Alert.AlertType.ERROR);
        }
    }

    private boolean sonCamposValidos() {
        if (tfDescripcion.getText().isEmpty() || tfPeso.getText().isEmpty()
                || tfAlto.getText().isEmpty() || tfAncho.getText().isEmpty()
                || tfProf.getText().isEmpty()) {

            Utilidades.mostrarAlertaSimple("Campos obligatorios",
                    "Por favor completa todos los campos.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (cbNumGuia.getSelectionModel().getSelectedItem() == null) {
            Utilidades.mostrarAlertaSimple("Guía no seleccionada",
                    "Debes seleccionar un número de guía.",
                    Alert.AlertType.WARNING);
            return false;
        }
        
        try {
            Double.parseDouble(tfPeso.getText());
            Double.parseDouble(tfAlto.getText());
            Double.parseDouble(tfAncho.getText());
            Double.parseDouble(tfProf.getText());
        } catch (NumberFormatException e) {
            Utilidades.mostrarAlertaSimple("Formato inválido",
                    "Peso y dimensiones deben ser valores numéricos.",
                    Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void registrarPaquete(Paquete paquete) throws IOException {
        Respuesta respuesta = PaqueteImp.registrar(paquete);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Paquete registrado",
                    "El paquete fue registrado correctamente.",
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al registrar",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR);
        }
    }

    private void editarPaquete(Paquete paquete) throws IOException {
        Respuesta respuesta = PaqueteImp.editar(paquete);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Paquete modificado",
                    "El paquete fue modificado correctamente.",
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al modificar",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR);
        }
    }

    private void cerrarVentana() {
        ((Stage) tfDescripcion.getScene().getWindow()).close();
    }
}
