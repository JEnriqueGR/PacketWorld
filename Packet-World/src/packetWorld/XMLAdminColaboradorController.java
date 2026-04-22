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
import packetWorld.dominio.ColaboradorImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Colaborador;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class XMLAdminColaboradorController implements Initializable, INotificador {

    @FXML
    private TextField tfBuscar;
    @FXML
    private TableView<Colaborador> TabProf;
    @FXML
    private TableColumn colNoP;
    @FXML
    private TableColumn colNom;
    @FXML
    private TableColumn colApt;
    @FXML
    private TableColumn colAmat;
    @FXML
    private TableColumn colRol;
    @FXML
    private TableColumn colSucursal;
    private ObservableList<Colaborador> colaboradores;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        configurarTabla();
        cargarInformacionColaboradores();
        
        tfBuscar.setOnAction(e -> buscarPorNoPersonal());
    }    
    
    private void buscarPorNoPersonal() {
        String texto = tfBuscar.getText().trim();
        if (texto.isEmpty()) {
            //si está vacío muesta todos otra vez
            TabProf.setItems(colaboradores);
            return;
        }
        ObservableList<Colaborador> filtrados = FXCollections.observableArrayList();
        for (Colaborador c : colaboradores) {
            if (c.getNoPersonal() != null
                    && c.getNoPersonal().toLowerCase().contains(texto.toLowerCase())) {
                filtrados.add(c);
            }
        }
        TabProf.setItems(filtrados);
    }
    
    private void configurarTabla() {
        colNom.setCellValueFactory(new PropertyValueFactory("nombre"));
        colApt.setCellValueFactory(new PropertyValueFactory("apellidoPaterno"));
        colAmat.setCellValueFactory(new PropertyValueFactory("apellidoMaterno"));
        colNoP.setCellValueFactory(new PropertyValueFactory("noPersonal"));
        colRol.setCellValueFactory(new PropertyValueFactory("idRol"));
        colSucursal.setCellValueFactory(new PropertyValueFactory("idSucursal"));
    }
    
    private void cargarInformacionColaboradores() {
        HashMap<String, Object> respuesta = ColaboradorImp.obtenerTodos();
        boolean esError = (boolean) respuesta.get("error");
        if (!esError) {
            List<Colaborador> colaboradoresAPI = (List<Colaborador>) respuesta.get("colaboradores");
            colaboradores = FXCollections.observableArrayList();
            colaboradores.addAll(colaboradoresAPI);
            TabProf.setItems(colaboradores);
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
        Colaborador colaborador = TabProf.getSelectionModel().getSelectedItem();
        if (colaborador != null) {
            irFormulario(colaborador);
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar colaborador", "Para editar",Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void ClickEliminar(ActionEvent event) throws IOException {
        Colaborador colaborador = TabProf.getSelectionModel().getSelectedItem();
        if (colaborador != null) {
            boolean confirmacion = Utilidades.mostrarAlertaConfirmacion("Eliminar colaborador",
                    "¿Seguro de eliminar a " + colaborador.getNombre()
                    +"\n eliminar la informacion ya no será recuperada");
            if (confirmacion) {
                eliminarColaborador(colaborador);
            }
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar colaborador",
                    "Debes seleccionar un colaborador para eliminar",
                    Alert.AlertType.WARNING);
        }
    }
    
    private void eliminarColaborador(Colaborador colaborador) throws IOException {
        Respuesta respuesta = ColaboradorImp.eliminar(colaborador.getIdColaborador());
        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Colaborador eliminado",
                    "El colaborador fue eliminado correctamente",
                    Alert.AlertType.INFORMATION);
            cargarInformacionColaboradores();
        } else {
            Utilidades.mostrarAlertaSimple("Error al eliminar", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }
    
    private void irFormulario(Colaborador colaborador) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("FormularioColabolador.fxml"));
            Parent vista = cargador.load();
            FormularioColaboladorController controlador = cargador.getController();
            controlador.inicializarDatos(colaborador, this);
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Formulario Colaborador");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void notificarOperacionExitosa(String operacion, String nombre) {
        System.err.println("Operacion: "+operacion+", nombre: "+nombre);
        cargarInformacionColaboradores();
    }

    @FXML
    private void ClickIrSeleccionFoto(ActionEvent event) {
        Colaborador colaborador = TabProf.getSelectionModel().getSelectedItem();
        if(colaborador != null){
            irSeleccionFoto(colaborador);
        }else{
            Utilidades.mostrarAlertaSimple("Seleccionar un colaborador", "Necesitas seleccionar un colaborador para subir una foto :/ ", Alert.AlertType.WARNING);
        }
    }
    
    private void irSeleccionFoto(Colaborador colaborador){
        try{
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("FXMLSeleccionFotografia.fxml"));
            Parent vista = cargador.load();
            FXMLSeleccionFotografiaController controlador = cargador.getController();
            controlador.inicializarDatos(colaborador.getIdColaborador());
            Scene escena = new Scene(vista);
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Seleccion Foto Colaborador");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
