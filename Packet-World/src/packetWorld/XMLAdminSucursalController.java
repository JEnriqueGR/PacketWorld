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
import packetWorld.dominio.SucursalImp;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Sucursal;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class XMLAdminSucursalController implements Initializable {

    @FXML
    private TableView<Sucursal> TabProf;
    @FXML
    private TableColumn colNom;
    @FXML
    private TableColumn colEstatus;
    @FXML
    private TableColumn<Sucursal, String> colDir;
    
    private ObservableList<Sucursal> sucursales;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTabla();
        cargarInformacionSucursales();
    }    
    
    private void configurarTabla() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEstatus.setCellValueFactory(new PropertyValueFactory<>("idEstatus"));
        colDir.setCellValueFactory(cellData -> {
            Sucursal c = cellData.getValue();
            String direccion = c.getCalle() + " #" + c.getNumero()
                    + ", " + c.getColonia() + ", CP " + c.getCodigoPostal()
                    + ", " + c.getCiudad() + ", " + c.getEstado();
            return new javafx.beans.property.SimpleStringProperty(direccion);
        });
    }
    
    private void cargarInformacionSucursales() {
        HashMap<String, Object> respuesta = SucursalImp.obtenerTodas();
        boolean error = (boolean) respuesta.get("error");
        if (!error) {
            List<Sucursal> lista = (List<Sucursal>) respuesta.get("sucursales");
            sucursales = FXCollections.observableArrayList();
            sucursales.addAll(lista);
            TabProf.setItems(sucursales);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar",
                    respuesta.get("mensaje").toString(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void ClickIDRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void ClickIDEditar(ActionEvent event) {
        Sucursal sucursal = TabProf.getSelectionModel().getSelectedItem();
        if (sucursal != null) {
            irFormulario(sucursal);
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar sucursal",
                    "Debes seleccionar una sucursal para editar", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void ClickEliminar(ActionEvent event) throws IOException {
        Sucursal sucursal = TabProf.getSelectionModel().getSelectedItem();
        if (sucursal != null) {
            boolean confirmacion = Utilidades.mostrarAlertaConfirmacion("Dar de baja sucursal",
                    "¿Seguro de dar de baja la sucursal " + sucursal.getNombre() +"?"
                            + "\nEsta acción no se puede deshacer.");
            if (confirmacion) {
                eliminarSucursal(sucursal);
            }
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar sucursal",
                    "Debes seleccionar una sucursal para eliminar",
                    Alert.AlertType.WARNING);
        }
    }
    
    private void eliminarSucursal(Sucursal sucursal) throws IOException {
        Respuesta respuesta = SucursalImp.darDeBaja(sucursal.getIdSucursal());
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Sucursal dada de baja",
                    "La sucursal fue dada de baja correctamente",
                    Alert.AlertType.INFORMATION);
            cargarInformacionSucursales();
        } else {
            Utilidades.mostrarAlertaSimple("Error al eliminar", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }
    
    private void irFormulario(Sucursal sucursal) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("FormularioSucursal.fxml"));
            Parent vista = cargador.load();
            FormularioSucursalController controlador = cargador.getController();
            controlador.inicializarDatos(sucursal);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Formulario Sucursal");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            cargarInformacionSucursales();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
}
