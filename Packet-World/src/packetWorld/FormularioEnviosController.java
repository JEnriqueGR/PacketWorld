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
import packetWorld.dominio.ClienteImp;
import packetWorld.dominio.EnvioImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Cliente;
import packetWorld.pojo.Envio;
import packetWorld.pojo.Sucursal;
import packetWorld.utilidad.Constantes;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioEnviosController implements Initializable {

    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApPaterno;
    @FXML
    private TextField tfApMaterno;
    @FXML
    private ComboBox<Cliente> cbCliente;
    @FXML
    private ComboBox<Sucursal> cbSucursal;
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
    
    private ObservableList<Cliente> clientes;
    private ObservableList<Sucursal> sucursales;
    private Envio envioEdicion;
    private INotificador observador;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        cargarClientes();
        cargarSucursales();
    }    
    
    public void inicializarDatos(Envio envio, INotificador observador) {
        this.envioEdicion = envio;
        this.observador = observador;

        if (envio != null) {
            tfNombre.setText(envio.getDestiNomb());
            tfApPaterno.setText(envio.getDestiApellidoPaterno());
            tfApMaterno.setText(envio.getDestiApellidoMaterno());
            tfCalle.setText(envio.getCalle());
            tfNum.setText(envio.getNumero());
            tfCol.setText(envio.getColonia());
            tfCP.setText(envio.getCodigoPostal());
            tfCiudad.setText(envio.getCiudad());
            tfEdo.setText(envio.getEstado());
            
            if (clientes != null) {
                for (int i = 0; i < clientes.size(); i++) {
                    if (clientes.get(i).getIdCliente() == envio.getIdCliente()) {
                        cbCliente.getSelectionModel().select(i);
                        break;
                    }
                }
            }
            
            if (sucursales != null) {
                for (int i = 0; i < sucursales.size(); i++) {
                    if (sucursales.get(i).getIdSucursal() == envio.getIdSucursalOrigen()) {
                        cbSucursal.getSelectionModel().select(i);
                        break;
                    }
                }
            }
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent event) throws IOException {
        if (sonCamposValidos()) {
            Envio envio = new Envio();
            envio.setDestiNomb(tfNombre.getText().trim());
            envio.setDestiApellidoPaterno(tfApPaterno.getText().trim());
            envio.setDestiApellidoMaterno(tfApMaterno.getText().trim());

            Cliente clienteSeleccionado = cbCliente.getSelectionModel().getSelectedItem();
            envio.setIdCliente(clienteSeleccionado.getIdCliente());

            Sucursal sucSeleccionada = cbSucursal.getSelectionModel().getSelectedItem();
            envio.setIdSucursalOrigen(sucSeleccionada.getIdSucursal());

            envio.setCalle(tfCalle.getText().trim());
            envio.setNumero(tfNum.getText().trim());
            envio.setColonia(tfCol.getText().trim());
            envio.setCodigoPostal(tfCP.getText().trim());
            envio.setCiudad(tfCiudad.getText().trim());
            envio.setEstado(tfEdo.getText().trim());
            envio.setCostoTotal(0);

            if (envioEdicion == null) {
                Respuesta respuesta = EnvioImp.registrar(envio);
                if (!respuesta.isError()) {
                    Utilidades.mostrarAlertaSimple("Envío registrado",
                            "El envío fue registrado correctamente",
                            Alert.AlertType.INFORMATION);
                    if (observador != null)
                        observador.notificarOperacionExitosa("Registro", envio.getDestiNomb());
                    cerrarVentana();
                } else {
                    Utilidades.mostrarAlertaSimple("Error al registrar", respuesta.getMensaje(),
                            Alert.AlertType.ERROR);
                }
            } else {
                envio.setIdEnvio(envioEdicion.getIdEnvio());
                Respuesta respuesta = EnvioImp.editar(envio);
                if (!respuesta.isError()) {
                    Utilidades.mostrarAlertaSimple("Envío modificado",
                            "El envío fue modificado correctamente",
                            Alert.AlertType.INFORMATION);
                    if (observador != null)
                        observador.notificarOperacionExitosa("Modificación", envio.getDestiNomb());
                    cerrarVentana();
                } else {
                    Utilidades.mostrarAlertaSimple("Error al modificar", respuesta.getMensaje(),
                            Alert.AlertType.ERROR);
                }
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private void cargarClientes() {
        try {
            HashMap<String, Object> respuesta = ClienteImp.obtenerTodos();
            boolean error = false;
            if (respuesta.containsKey("error")) {
                error = (boolean) respuesta.get("error");
            } else if (respuesta.containsKey(Constantes.KEY_ERROR)) {
                error = (boolean) respuesta.get(Constantes.KEY_ERROR);
            }

            if (!error) {
                List<Cliente> lista = null;
                if (respuesta.containsKey("clientes")) {
                    lista = (List<Cliente>) respuesta.get("clientes");
                } else if (respuesta.containsKey(Constantes.KEY_LISTA)) {
                    lista = (List<Cliente>) respuesta.get(Constantes.KEY_LISTA);
                }

                clientes = FXCollections.observableArrayList();
                if (lista != null) clientes.addAll(lista);
                cbCliente.setItems(clientes);
            } else {
                Object msg = respuesta.get("mensaje") != null ? respuesta.get("mensaje") : respuesta.get(Constantes.KEY_MENSAJE);
                Utilidades.mostrarAlertaSimple("Error al cargar clientes",
                        msg != null ? msg.toString() : "Error desconocido",
                        Alert.AlertType.ERROR);
                cerrarVentana();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple("Error",
                    "Ocurrió un error al cargar clientes.", Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private void cargarSucursales() {
        try {
            HashMap<String, Object> respuesta = CatalogoImp.obtenerSucursales();
            boolean error = (boolean) respuesta.get(Constantes.KEY_ERROR);
            if (!error) {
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
        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple("Error",
                    "Ocurrió un error al cargar sucursales.", Alert.AlertType.ERROR);
            cerrarVentana();
        }
    }

    private boolean sonCamposValidos() {
        if (tfNombre.getText().trim().isEmpty() || tfApPaterno.getText().trim().isEmpty()
                || tfCalle.getText().trim().isEmpty() || tfNum.getText().trim().isEmpty()
                || tfCol.getText().trim().isEmpty() || tfCP.getText().trim().isEmpty()
                || tfCiudad.getText().trim().isEmpty() || tfEdo.getText().trim().isEmpty()) {

            Utilidades.mostrarAlertaSimple("Campos obligatorios",
                    "Por favor completa todos los campos de dirección y nombre del destinatario.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (cbCliente.getSelectionModel().getSelectedItem() == null) {
            Utilidades.mostrarAlertaSimple("Cliente no seleccionado",
                    "Debes seleccionar un cliente.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (cbSucursal.getSelectionModel().getSelectedItem() == null) {
            Utilidades.mostrarAlertaSimple("Sucursal no seleccionada",
                    "Debes seleccionar la sucursal de origen.",
                    Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
    
}
