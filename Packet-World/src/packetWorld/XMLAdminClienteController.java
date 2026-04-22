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
import packetWorld.dominio.ClienteImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Cliente;
import packetWorld.utilidad.Utilidades;

public class XMLAdminClienteController implements Initializable, INotificador {

    @FXML
    private TextField tfBuscar;
    @FXML
    private TableView<Cliente> TabProf;
    @FXML
    private TableColumn colTel;
    @FXML
    private TableColumn colNom;
    @FXML
    private TableColumn colApt;
    @FXML
    private TableColumn colAmat;
    @FXML
    private TableColumn<Cliente, String> colDir;
    @FXML
    private TableColumn colEmail;
    private ObservableList<Cliente> clientes;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        configurarTabla();
        cargarInformacionClientes();
        
        tfBuscar.setOnAction(e -> buscarPorNombre());
    }   
    
    private void buscarPorNombre() {
        String texto = tfBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            // Si no hay texto, mostrar todos
            TabProf.setItems(clientes);
            return;
        }

        ObservableList<Cliente> filtrados = FXCollections.observableArrayList();

        for (Cliente c : clientes) {
            String nombreCompleto = (c.getNombre() + " "
                    + c.getApellidoPaterno() + " "
                    + c.getApellidoMaterno()).toLowerCase();
            if (nombreCompleto.contains(texto)) {
                filtrados.add(c);
            }
        }

        TabProf.setItems(filtrados);
    }
    
    private void configurarTabla() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApt.setCellValueFactory(new PropertyValueFactory<>("apellidoPaterno"));
        colAmat.setCellValueFactory(new PropertyValueFactory<>("apellidoMaterno"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDir.setCellValueFactory(cellData -> {
            Cliente c = cellData.getValue();
            String direccion = c.getCalle() + " #" + c.getNumero()
                    + ", " + c.getColonia() + ", CP " + c.getCodigoPostal()
                    + ", " + c.getCiudad() + ", " + c.getEstado();
            return new javafx.beans.property.SimpleStringProperty(direccion);
        });
        colEmail.setCellValueFactory(new PropertyValueFactory<>("correo"));
    }
    
    private void cargarInformacionClientes() {
        HashMap<String, Object> respuesta = ClienteImp.obtenerTodos();
        boolean error = (boolean) respuesta.get("error");
        if (!error) {
            List<Cliente> clientesAPI = (List<Cliente>) respuesta.get("clientes");
            clientes = FXCollections.observableArrayList();
            clientes.addAll(clientesAPI);
            TabProf.setItems(clientes);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar",
                    "" + respuesta.get("mensaje"), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void ClickIDRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void ClickIDEditar(ActionEvent event) {
        Cliente cliente = TabProf.getSelectionModel().getSelectedItem();
        if (cliente != null) {
            irFormulario(cliente);
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Seleccionar cliente",
                    "Debes seleccionar un cliente para editar",
                    Alert.AlertType.WARNING
            );
        }
    }

    @FXML
    private void ClickEliminar(ActionEvent event) throws IOException {
        Cliente cliente = TabProf.getSelectionModel().getSelectedItem();
        if (cliente != null) {
            boolean confirmacion = Utilidades.mostrarAlertaConfirmacion(
                    "Eliminar cliente",
                    "¿Seguro de eliminar a " + cliente.getNombre() + "?\nEsta acción no se puede deshacer."
            );
            if (confirmacion) {
                eliminarCliente(cliente);
            }
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Seleccionar cliente",
                    "Debes seleccionar un cliente para eliminar",
                    Alert.AlertType.WARNING
            );
        }
    }
    
    private void eliminarCliente(Cliente cliente) throws IOException {
        Respuesta respuesta = ClienteImp.eliminar(cliente.getIdCliente());
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple(
                    "Cliente eliminado",
                    "El cliente fue eliminado correctamente",
                    Alert.AlertType.INFORMATION
            );
            cargarInformacionClientes();
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error al eliminar",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR
            );
        }
    }
    
    private void irFormulario(Cliente cliente) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("FormularioCliente.fxml")
            );
            Parent vista = cargador.load();

            FormularioClienteController controlador = cargador.getController();
            controlador.inicializarDatos(cliente);

            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Formulario Cliente");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

            // refrescar tabla al cerrar
            cargarInformacionClientes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void notificarOperacionExitosa(String operacion, String nombre) {
        System.err.println("Operacion: "+operacion+", nombre: "+nombre);
        cargarInformacionClientes();
    }
    
}
