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
import javafx.stage.Stage;
import packetWorld.dominio.ColaboradorImp;
import packetWorld.dominio.UnidadImp;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Colaborador;
import packetWorld.pojo.Unidad;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class AsociarUnidadesController implements Initializable {

    @FXML
    private ComboBox<Unidad> cbUnidad;
    @FXML
    private ComboBox<Colaborador> cbConductor;
    
    private ObservableList<Unidad> unidades;
    private ObservableList<Colaborador> colaboradores;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarUnidades();
        cargarColaboradores();
    }   
    
    private void cargarUnidades() {
        HashMap<String, Object> respuesta = UnidadImp.obtenerTodas();
        if (!(boolean) respuesta.get("error")) {
            List<Unidad> lista = (List<Unidad>) respuesta.get("unidades");
            unidades = FXCollections.observableArrayList(lista);
            cbUnidad.setItems(unidades);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    respuesta.get("mensaje").toString(),
                    Alert.AlertType.ERROR
            );
            cerrarVentana();
        }
    }
    
    private void cargarColaboradores() {
        HashMap<String, Object> respuesta = ColaboradorImp.obtenerTodos();
        if (!(boolean) respuesta.get("error")) {
            List<Colaborador> lista = (List<Colaborador>) respuesta.get("colaboradores");
            colaboradores = FXCollections.observableArrayList(lista);
            cbConductor.setItems(colaboradores);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    respuesta.get("mensaje").toString(),
                    Alert.AlertType.ERROR
            );
            cerrarVentana();
        }
    }
    
    @FXML
    private void clicBtnGuardar(ActionEvent event) {
        Unidad unidad = cbUnidad.getSelectionModel().getSelectedItem();
        Colaborador colaborador = cbConductor.getSelectionModel().getSelectedItem();

        if (unidad == null || colaborador == null) {
            Utilidades.mostrarAlertaSimple(
                    "Datos incompletos",
                    "Debes seleccionar una unidad y un colaborador.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        try {
            Respuesta respuesta = UnidadImp.asignarUnidad(
                    unidad.getIdUnidad(),
                    colaborador.getIdColaborador()
            );

            if (!respuesta.isError()) {
                Utilidades.mostrarAlertaSimple(
                        "Asignación exitosa",
                        respuesta.getMensaje(),
                        Alert.AlertType.INFORMATION
                );
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Error",
                        respuesta.getMensaje(),
                        Alert.AlertType.ERROR
                );
            }
        } catch (IOException e) {
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    "No se pudo conectar con el servidor.",
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) cbUnidad.getScene().getWindow()).close();
    }
    
}
