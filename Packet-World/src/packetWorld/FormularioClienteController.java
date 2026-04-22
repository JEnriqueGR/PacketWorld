package packetWorld;

import java.io.IOException;
import javafx.stage.Stage;
import packetWorld.pojo.Cliente;
import packetWorld.utilidad.Utilidades;
import packetWorld.dto.Respuesta;
import packetWorld.dominio.ClienteImp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FormularioClienteController implements Initializable {
    
    @FXML
    private TextField tfNombre;
    @FXML
    private TextField tfApPaterno;
    @FXML
    private TextField tfApMaterno;
    @FXML
    private TextField tfTelefono;
    @FXML
    private TextField tfEmail;
    @FXML
    private TextField tfCalle;
    @FXML
    private TextField tfNum;
    @FXML
    private TextField tfCol;
    @FXML
    private TextField tfCP;
    @FXML
    private TextField tfCiudad;
    @FXML
    private TextField tfEdo;
    
    private Cliente clienteEdicion;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
    
    public void inicializarDatos(Cliente clienteEdicion) {
        this.clienteEdicion = clienteEdicion;

        if (clienteEdicion != null) {
            tfNombre.setText(clienteEdicion.getNombre());
            tfApPaterno.setText(clienteEdicion.getApellidoPaterno());
            tfApMaterno.setText(clienteEdicion.getApellidoMaterno());

            tfCalle.setText(clienteEdicion.getCalle());
            tfNum.setText(clienteEdicion.getNumero());
            tfCol.setText(clienteEdicion.getColonia());
            tfCP.setText(clienteEdicion.getCodigoPostal());
            tfCiudad.setText(clienteEdicion.getCiudad());
            tfEdo.setText(clienteEdicion.getEstado());

            tfTelefono.setText(clienteEdicion.getTelefono());
            tfEmail.setText(clienteEdicion.getCorreo());
        }
    }

    @FXML
    private void clicBtnGuardar(ActionEvent event) throws IOException {
        if (sonCamposValidos()) {
            Cliente cliente = new Cliente();
            cliente.setNombre(tfNombre.getText());
            cliente.setApellidoPaterno(tfApPaterno.getText());
            cliente.setApellidoMaterno(tfApMaterno.getText());

            cliente.setCalle(tfCalle.getText());
            cliente.setNumero(tfNum.getText());
            cliente.setColonia(tfCol.getText());
            cliente.setCodigoPostal(tfCP.getText());
            cliente.setCiudad(tfCiudad.getText());
            cliente.setEstado(tfEdo.getText());

            cliente.setTelefono(tfTelefono.getText());
            cliente.setCorreo(tfEmail.getText());

            if (clienteEdicion == null) {
                registrarCliente(cliente);
            } else {
                cliente.setIdCliente(clienteEdicion.getIdCliente());
                editarCliente(cliente);
            }
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private boolean sonCamposValidos() {
        String nombre = tfNombre.getText();
        String apPaterno = tfApPaterno.getText();
        String apMaterno = tfApMaterno.getText();
        String calle = tfCalle.getText();
        String numero = tfNum.getText();
        String colonia = tfCol.getText();
        String codigoPostal = tfCP.getText();
        String ciudad = tfCiudad.getText();
        String estado = tfEdo.getText();
        String telefono = tfTelefono.getText();
        String correo = tfEmail.getText();

        if (nombre.isEmpty() || apPaterno.isEmpty() || apMaterno.isEmpty()
                || calle.isEmpty() || numero.isEmpty() || colonia.isEmpty()
                || codigoPostal.isEmpty() || ciudad.isEmpty() || estado.isEmpty()
                || telefono.isEmpty() || correo.isEmpty()) {
            
            Utilidades.mostrarAlertaSimple(
                    "Campos vacíos",
                    "Por favor completa todos los campos del formulario.",
                    Alert.AlertType.WARNING
            );
            return false;
        }

        if (!correo.contains("@")) {
            Utilidades.mostrarAlertaSimple(
                    "Correo inválido",
                    "Ingresa un correo electrónico válido.",
                    Alert.AlertType.WARNING
            );
            return false;
        }

        return true;
    }
    
    private void registrarCliente(Cliente cliente) {
        try {
            Respuesta respuesta = ClienteImp.registrar(cliente);

            if (!respuesta.isError()) {
                Utilidades.mostrarAlertaSimple(
                        "Cliente registrado",
                        "El cliente se registró correctamente.",
                        Alert.AlertType.INFORMATION
                );
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Error al registrar",
                        respuesta.getMensaje(),
                        Alert.AlertType.ERROR
                );
            }

        } catch (Exception e) {
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    "No fue posible conectar con el servicio.",
                    Alert.AlertType.ERROR
            );
        }
    }
    
    private void editarCliente(Cliente cliente) throws IOException {
            Respuesta respuesta = ClienteImp.editar(cliente);
            if (!respuesta.isError()) {
                Utilidades.mostrarAlertaSimple( "Cliente modificado", "La información del cliente se actualizó correctamente.",
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple("Error al modificar",
                        respuesta.getMensaje(), Alert.AlertType.ERROR);
            }
    }

    private void cerrarVentana() {
        ((Stage) tfNombre.getScene().getWindow()).close();
    }
}