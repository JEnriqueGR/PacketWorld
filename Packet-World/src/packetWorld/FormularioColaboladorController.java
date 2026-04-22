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
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import packetWorld.dominio.CatalogoImp;
import packetWorld.dominio.ColaboradorImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Colaborador;
import packetWorld.pojo.Rol;
import packetWorld.pojo.Sucursal;
import packetWorld.utilidad.Constantes;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioColaboladorController implements Initializable {

    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApPaterno;
    @FXML
    private TextField tfApMaterno;
    @FXML
    private TextField tfPassword;
    @FXML
    private ComboBox<Rol> cbRol;
    @FXML
    private TextField tfCURP;
    @FXML
    private TextField tfEmail;
    @FXML
    private TextField tfNoPer;
    @FXML
    private ComboBox<Sucursal> cbSucursal;
    @FXML
    private TextField tfNoLic;
    @FXML
    private ImageView ivFoto;
    
    private ObservableList<Rol> roles;
    private ObservableList<Sucursal> sucursales;
    private Colaborador colaboradorEdicion;
    private INotificador observador;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarRoles();
        cargarSucursales();
    }    
    
    public void inicializarDatos(Colaborador colaborador, INotificador observador) {
        this.colaboradorEdicion = colaborador;
        this.observador = observador;
        
        if (colaborador != null) {
            tfNombre.setText(colaborador.getNombre());
            tfApPaterno.setText(colaborador.getApellidoPaterno());
            tfApMaterno.setText(colaborador.getApellidoMaterno());
            tfCURP.setText(colaborador.getCurp());
            tfEmail.setText(colaborador.getCorreo());
            tfNoPer.setText(colaborador.getNoPersonal());
            tfNoLic.setText(colaborador.getNumeroLicencia());

            tfPassword.setVisible(false);
            
            tfNoPer.setDisable(true);
            cbRol.setDisable(true);

            int posRol = obtenerPosicionRol(colaborador.getIdRol());
            cbRol.getSelectionModel().select(posRol);

            int posSuc = obtenerPosicionSucursal(colaborador.getIdSucursal());
            cbSucursal.getSelectionModel().select(posSuc);
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent event) throws IOException {
        if (sonCamposValidos()) {
            Colaborador colaborador = new Colaborador();
            colaborador.setNombre(tfNombre.getText());
            colaborador.setApellidoPaterno(tfApPaterno.getText());
            colaborador.setApellidoMaterno(tfApMaterno.getText());
            colaborador.setCurp(tfCURP.getText());
            colaborador.setCorreo(tfEmail.getText());
            colaborador.setNumeroLicencia(tfNoLic.getText());

            if (colaboradorEdicion == null) {
                colaborador.setNoPersonal(tfNoPer.getText());
                colaborador.setPassword(tfPassword.getText()); 
                Rol rol = cbRol.getSelectionModel().getSelectedItem();
                colaborador.setIdRol(rol.getIdRol());
                Sucursal sucursal = cbSucursal.getSelectionModel().getSelectedItem();
                colaborador.setIdSucursal(sucursal.getIdSucursal());
                registrarColaborador(colaborador);
            } else {
                colaborador.setIdColaborador(colaboradorEdicion.getIdColaborador());
                colaborador.setNoPersonal(colaboradorEdicion.getNoPersonal());
                colaborador.setIdRol(colaboradorEdicion.getIdRol());
                Sucursal sucursal = cbSucursal.getSelectionModel().getSelectedItem();
                colaborador.setIdSucursal(sucursal.getIdSucursal());
                editarColaborador(colaborador);
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    private void clickSeleccionar(ActionEvent event) {
        
    }
    
    private void cargarRoles() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerRolesSistema();
        if (!(boolean) respuesta.get(Constantes.KEY_ERROR)) {
            List<Rol> lista = (List<Rol>) respuesta.get(Constantes.KEY_LISTA);
            roles = FXCollections.observableArrayList();
            roles.addAll(lista);
            cbRol.setItems(roles);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar roles",
                    respuesta.get(Constantes.KEY_MENSAJE).toString(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void cargarSucursales() {
        HashMap<String, Object> respuesta = CatalogoImp.obtenerSucursales();
        if (!(boolean) respuesta.get(Constantes.KEY_ERROR)) {
            List<Sucursal> lista = (List<Sucursal>) respuesta.get(Constantes.KEY_LISTA);
            sucursales = FXCollections.observableArrayList();
            sucursales.addAll(lista);
            cbSucursal.setItems(sucursales);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar sucursales",
                    respuesta.get(Constantes.KEY_MENSAJE).toString(),
                    Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private boolean sonCamposValidos() {
        String nombre = tfNombre.getText();
        String apPaterno = tfApPaterno.getText();
        String apMaterno = tfApMaterno.getText();
        String curp = tfCURP.getText();
        String email = tfEmail.getText();
        String noPersonal = tfNoPer.getText();
        Rol rol = cbRol.getSelectionModel().getSelectedItem();
        Sucursal sucursal = cbSucursal.getSelectionModel().getSelectedItem();
        
        if (nombre.isEmpty() || apPaterno.isEmpty() || apMaterno.isEmpty() || curp.isEmpty() || email.isEmpty() || noPersonal.isEmpty()) {
            Utilidades.mostrarAlertaSimple("Campos vacíos",
                    "Por favor completa todos los campos obligatorios.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (rol == null) {
            Utilidades.mostrarAlertaSimple("Rol no seleccionado",
                    "Debes seleccionar un rol.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (sucursal == null) {
            Utilidades.mostrarAlertaSimple("Sucursal no seleccionada",
                    "Debes seleccionar una sucursal.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (colaboradorEdicion == null && tfPassword.getText().isEmpty()) {
            Utilidades.mostrarAlertaSimple("Contraseña requerida",
                    "Debes ingresar una contraseña.",
                    Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }
    
    private void registrarColaborador(Colaborador colaborador) throws IOException {
        Respuesta respuesta = ColaboradorImp.registrar(colaborador);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Colaborador registrado",
                    "El colaborador " + colaborador.getNombre() + " fue registrado correctamente",
                    Alert.AlertType.INFORMATION);
            observador.notificarOperacionExitosa("Registro", colaborador.getNombre());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple("Error al registrar", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }

    private void editarColaborador(Colaborador colaborador) throws IOException {
        Respuesta respuesta = ColaboradorImp.editar(colaborador);
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple(
                    "Colaborador modificado",
                    "La información fue actualizada correctamente",
                    Alert.AlertType.INFORMATION
            );
            observador.notificarOperacionExitosa("Modificación", colaborador.getNombre());
            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error al modificar",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR
            );
        }
    }

    private int obtenerPosicionRol(int idRol) {
        for (int i = 0; i < roles.size(); i++) {
            if (roles.get(i).getIdRol() == idRol) {
                return i;
            }
        }
        return -1;
    }

    private int obtenerPosicionSucursal(int idSucursal) {
        for (int i = 0; i < sucursales.size(); i++) {
            if (sucursales.get(i).getIdSucursal() == idSucursal) {
                return i;
            }
        }
        return -1;
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
    
}
