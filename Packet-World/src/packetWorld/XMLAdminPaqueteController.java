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
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import packetWorld.dominio.PaqueteImp;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Paquete;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class XMLAdminPaqueteController implements Initializable {
    @FXML
    private TableView<Paquete> TabProf;
    @FXML
    private TableColumn<Paquete, Integer> colId;
    @FXML
    private TableColumn<Paquete, Double> colPeso;
    @FXML
    private TableColumn<Paquete, Double> colAlto;
    @FXML
    private TableColumn<Paquete, Double> colAncho;
    @FXML
    private TableColumn<Paquete, Double> colProfundidad;
    @FXML
    private TableColumn<Paquete, String> colDescripcion;

    private ObservableList<Paquete> paquetes;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTabla();
        cargarInformacionPaquetes();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idPaquete"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
        colAlto.setCellValueFactory(new PropertyValueFactory<>("alto"));
        colAncho.setCellValueFactory(new PropertyValueFactory<>("ancho"));
        colProfundidad.setCellValueFactory(new PropertyValueFactory<>("profundidad"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
    }

    private void cargarInformacionPaquetes() {
        HashMap<String, Object> respuesta = PaqueteImp.obtenerTodos();
        boolean error = (boolean) respuesta.get("error");
        if (!error) {
            List<Paquete> paquetesAPI = (List<Paquete>) respuesta.get("paquetes");
            paquetes = FXCollections.observableArrayList();
            paquetes.addAll(paquetesAPI);
            TabProf.setItems(paquetes);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error al cargar",
                    "" + respuesta.get("mensaje"),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void ClickIDRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void ClickIDEditar(ActionEvent event) {
        Paquete paquete = TabProf.getSelectionModel().getSelectedItem();
        if (paquete != null) {
            irFormulario(paquete);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Seleccionar paquete",
                    "Debes seleccionar un paquete para editar",
                    Alert.AlertType.WARNING
            );
        }
    }

    @FXML
    private void ClickEliminar(ActionEvent event) throws IOException {
        Paquete paquete = TabProf.getSelectionModel().getSelectedItem();
        if (paquete != null) {
            boolean confirmacion = Utilidades.mostrarAlertaConfirmacion(
                    "Eliminar paquete",
                    "¿Seguro de eliminar el paquete seleccionado?\nEsta acción no se puede deshacer."
            );
            if (confirmacion) {
                eliminarPaquete(paquete);
            }
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Seleccionar paquete",
                    "Debes seleccionar un paquete para eliminar",
                    Alert.AlertType.WARNING
            );
        }
    }

    private void eliminarPaquete(Paquete paquete) throws IOException {
        Respuesta respuesta = PaqueteImp.eliminar(paquete.getIdPaquete());
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple(
                    "Paquete eliminado",
                    "El paquete fue eliminado correctamente",
                    Alert.AlertType.INFORMATION
            );
            cargarInformacionPaquetes();
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error al eliminar",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR
            );
        }
    }

    private void irFormulario(Paquete paquete) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("FormularioPaquete.fxml")
            );
            Parent vista = cargador.load();

            FormularioPaqueteController controlador = cargador.getController();
            controlador.inicializarDatos(paquete);

            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Formulario Paquete");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

            cargarInformacionPaquetes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
