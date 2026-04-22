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
import packetWorld.dominio.UnidadImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Unidad;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class XMLAdminUnidadesController implements Initializable, INotificador {

    @FXML
    private TableView<Unidad> TabProf;
    @FXML
    private TableColumn colVIN;
    @FXML
    private TableColumn colMod;
    @FXML
    private TableColumn colMarca;
    @FXML
    private TableColumn colA;
    @FXML
    private TableColumn colTU;
    @FXML
    private TableColumn colNII;
    
    private ObservableList<Unidad> unidades;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        configurarTabla();
        cargarInformacionUnidades();
    }    

    @FXML
    private void ClickIDRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void ClickIDEditar(ActionEvent event) {
        Unidad unidad = TabProf.getSelectionModel().getSelectedItem();
        if (unidad != null) {
            irFormulario(unidad);
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar unidad",
                    "Debes seleccionar una unidad para editar",Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void ClickEliminar(ActionEvent event) throws IOException {
        Unidad unidad = TabProf.getSelectionModel().getSelectedItem();
        if (unidad != null) {
            irMotivoBaja(unidad);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Seleccionar unidad",
                    "Debes seleccionar una unidad para dar de baja",
                    Alert.AlertType.WARNING
            );
        }
    }
    
    private void irMotivoBaja(Unidad unidad) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("MotivoBajaUnidad.fxml")
            );
            Parent vista = loader.load();

            MotivoBajaUnidadController controlador = loader.getController();
            controlador.inicializarDatos(unidad, this);

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Motivo de baja de unidad");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    "No se pudo abrir la ventana de motivo de baja",
                    Alert.AlertType.ERROR
            );
        }
    }
    
    private void configurarTabla() {
        colVIN.setCellValueFactory(new PropertyValueFactory<>("vin"));
        colMod.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colA.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colTU.setCellValueFactory(new PropertyValueFactory<>("idTipoUnidad"));
        colNII.setCellValueFactory(new PropertyValueFactory<>("numIdenInter"));
    }
    
    private void cargarInformacionUnidades() {
        HashMap<String, Object> respuesta = UnidadImp.obtenerTodas();
        boolean error = (boolean) respuesta.get("error");

        if (!error) {
            List<Unidad> lista = (List<Unidad>) respuesta.get("unidades");
            unidades = FXCollections.observableArrayList();
            unidades.addAll(lista);
            TabProf.setItems(unidades);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar",
                    "" + respuesta.get("mensaje"), Alert.AlertType.ERROR);
        }
    }
    
    private void irFormulario(Unidad unidad) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FormularioUnidades.fxml"));
            Parent vista = loader.load();
            FormularioUnidadesController controlador = loader.getController();
            controlador.inicializarDatos(unidad, this);

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Formulario Unidad");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void notificarOperacionExitosa(String operacion, String nombre) {
        cargarInformacionUnidades();
    }

    @FXML
    private void ClickAsociar(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("AsociarUnidades.fxml")
            );
            Parent vista = loader.load();
            AsociarUnidadesController controlador = loader.getController();

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Asociar unidad a colaborador");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            cargarInformacionUnidades();

        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple("Error", "No se pudo abrir la ventana de asociación de unidades",
                    Alert.AlertType.ERROR);
        }
    }
    
}
