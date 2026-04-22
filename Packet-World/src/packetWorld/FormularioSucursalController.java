package packetWorld;

import packetWorld.dominio.SucursalImp;
import packetWorld.dto.Respuesta;
import packetWorld.pojo.Sucursal;
import packetWorld.utilidad.Utilidades;
import java.io.IOException;
import java.net.URL;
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

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioSucursalController implements Initializable {
    
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfCodU;
    @FXML
    private ComboBox<String> cbEstatus;
    @FXML
    private TextField tfEdo;
    @FXML
    private TextField tfCiudad;
    @FXML
    private TextField tfCP;
    @FXML
    private TextField tfCol;
    @FXML
    private TextField tfNum;
    @FXML
    private TextField tfCalle;
    
    private ObservableList<String> estatus;
    private Sucursal sucursalEdicion;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarEstatus();
    } 
    
    public void inicializarDatos(Sucursal sucursal) {
        this.sucursalEdicion = sucursal;

        if (sucursal != null) {
            tfNombre.setText(sucursal.getNombre());
            tfCodU.setText(sucursal.getCodigo());
            tfCalle.setText(sucursal.getCalle());
            tfNum.setText(sucursal.getNumero());
            tfCol.setText(sucursal.getColonia());
            tfCP.setText(sucursal.getCodigoPostal());
            tfCiudad.setText(sucursal.getCiudad());
            tfEdo.setText(sucursal.getEstado());

            cbEstatus.getSelectionModel().select(
                sucursal.getIdEstatus() == 1 ? "Activa" : "Inactiva");
            
            tfCodU.setDisable(true);
            cbEstatus.setDisable(true); 
        }
    }
    
    @FXML
    private void clicBtnGuardar(ActionEvent event) throws IOException {
        if (sonCamposValidos()) {
            Sucursal sucursal = new Sucursal();
            sucursal.setNombre(tfNombre.getText());
            sucursal.setCodigo(tfCodU.getText());
            sucursal.setCalle(tfCalle.getText());
            sucursal.setNumero(tfNum.getText());
            sucursal.setColonia(tfCol.getText());
            sucursal.setCodigoPostal(tfCP.getText());
            sucursal.setCiudad(tfCiudad.getText());
            sucursal.setEstado(tfEdo.getText());
            
            String estatusSeleccionado = cbEstatus.getSelectionModel().getSelectedItem();
            sucursal.setIdEstatus(estatusSeleccionado.equals("Activa") ? 1 : 0);

            if (sucursalEdicion == null) {
                registrarSucursal(sucursal);
            } else {
                sucursal.setIdSucursal(sucursalEdicion.getIdSucursal());
                editarSucursal(sucursal);
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private void cargarEstatus() {
        estatus = FXCollections.observableArrayList();
        estatus.add("ACTIVA");
        estatus.add("DADA_DE_BAJA");
        cbEstatus.setItems(estatus);
    }

    private boolean sonCamposValidos() {
        if (tfNombre.getText().isEmpty() || tfCodU.getText().isEmpty() || tfCalle.getText().isEmpty()
                || tfNum.getText().isEmpty() || tfCol.getText().isEmpty() || tfCP.getText().isEmpty()
                || tfCiudad.getText().isEmpty() || tfEdo.getText().isEmpty()) {

            Utilidades.mostrarAlertaSimple("Campos obligatorios", "Por favor completa todos los campos.",
                Alert.AlertType.WARNING);
            return false;
        }

        if (cbEstatus.getSelectionModel().getSelectedItem() == null) {
            Utilidades.mostrarAlertaSimple("Estatus no seleccionado", "Selecciona un estatus.",
                Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void registrarSucursal(Sucursal sucursal) throws IOException {
        Respuesta respuesta = SucursalImp.registrar(sucursal);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Sucursal registrada", "La sucursal fue registrada correctamente.",
                Alert.AlertType.INFORMATION);
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al registrar", respuesta.getMensaje(),
                Alert.AlertType.ERROR);
        }
    }

    private void editarSucursal(Sucursal sucursal) throws IOException {
        Respuesta respuesta = SucursalImp.editar(sucursal);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Sucursal modificada", "La sucursal fue modificada correctamente.",
                Alert.AlertType.INFORMATION);
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al modificar", respuesta.getMensaje(),
                Alert.AlertType.ERROR);
        }
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
}