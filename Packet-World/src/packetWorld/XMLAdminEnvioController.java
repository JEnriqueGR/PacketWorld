package packetWorld;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import packetWorld.dominio.CatalogoImp;
import packetWorld.dominio.EnvioImp;
import packetWorld.dto.Respuesta;
import packetWorld.interfaz.INotificador;
import packetWorld.pojo.Colaborador;
import packetWorld.pojo.Envio;
import packetWorld.pojo.EstatusEnvio;
import packetWorld.utilidad.Constantes;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class XMLAdminEnvioController implements Initializable, INotificador {

    @FXML
    private TableView<Envio> TabProf;
    @FXML
    private TableColumn<Envio, String> colApt;
    @FXML
    private TableColumn<Envio, String> colAmat;
    @FXML
    private TableColumn<Envio, String> colNumGuia;
    @FXML
    private TableColumn<Envio, String> colNomCl;
    @FXML
    private TableColumn<Envio, String> colDirEnv;
    @FXML
    private TableColumn<Envio, String> colEstatus;
    @FXML
    private ComboBox<EstatusEnvio> cbActEstatus;

    private ObservableList<Envio> envios;
    private ObservableList<EstatusEnvio> estatusList;
    private ObservableList<Colaborador> conductoresList;
    @FXML
    private ComboBox<Colaborador> cbConductor;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTabla();
        cargarEstatus();
        cargarConductores();
        cargarInformacionEnvios();
        configurarComboEstatusListener();
        configurarComboConductorListener();
    }

    @FXML
    private void ClickIDRegistrar(ActionEvent event) {
        irFormulario(null);
    }

    @FXML
    private void ClickIDActualizar(ActionEvent event) {
        Envio envio = TabProf.getSelectionModel().getSelectedItem();
        if (envio != null) {
            irFormulario(envio);
        } else {
            Utilidades.mostrarAlertaSimple("Seleccionar envío",
                    "Debes seleccionar un envío para editar",
                    Alert.AlertType.WARNING);
        }
    }

    private void configurarTabla() {
        colNumGuia.setCellValueFactory(new PropertyValueFactory<>("numeroGuia"));
        colApt.setCellValueFactory(new PropertyValueFactory<>("destiApellidoPaterno"));
        colAmat.setCellValueFactory(new PropertyValueFactory<>("destiApellidoMaterno"));
        colNomCl.setCellValueFactory(cellData -> {
            Envio e = cellData.getValue();
            return new SimpleStringProperty(String.valueOf(e.getDestiNomb()));
        });

        //direccion completa
        colDirEnv.setCellValueFactory(cellData -> {
            Envio e = cellData.getValue();
            String direccion = e.getCalle() + " #" + e.getNumero() + ", " + e.getColonia()
                    + ", CP " + (e.getCodigoPostal() != null ? e.getCodigoPostal() : "") + ", "
                    + e.getCiudad() + ", " + e.getEstado();
            return new SimpleStringProperty(direccion);
        });
        
        colEstatus.setCellValueFactory(cellData -> {
            Envio e = cellData.getValue();
            String est = String.valueOf(e.getIdEstatus());
            return new SimpleStringProperty(est);
        });
    }

    private void cargarInformacionEnvios() {
        HashMap<String, Object> respuesta = EnvioImp.obtenerTodas();
        boolean error = (boolean) respuesta.get("error");
        
        if (!error) {
            List<Envio> enviosAPI = (List<Envio>) respuesta.get(Constantes.KEY_LISTA);
            envios = FXCollections.observableArrayList();
            envios.addAll(enviosAPI);
            TabProf.setItems(envios);
        } else {
            Utilidades.mostrarAlertaSimple("Error al cargar",
                    "" + respuesta.get("mensaje"),Alert.AlertType.ERROR);
        }
    }

    private void irFormulario(Envio envio) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FormularioEnvios.fxml"));
            Parent vista = loader.load();
            FormularioEnviosController controlador = loader.getController();
            controlador.inicializarDatos(envio, this);

            Stage escenario = new Stage();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Formulario Envío");
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarEstatus() {
        try {
            HashMap<String, Object> respuesta = CatalogoImp.obtenerEstatusEnvio();
            boolean error = (boolean) respuesta.get(Constantes.KEY_ERROR);
            if (!error) {
                List<EstatusEnvio> lista = (List<EstatusEnvio>) respuesta.get(Constantes.KEY_LISTA);
                estatusList = FXCollections.observableArrayList();
                estatusList.addAll(lista);
                cbActEstatus.setItems(estatusList);
            } else {
                Utilidades.mostrarAlertaSimple("Error al cargar estatus",
                        respuesta.get(Constantes.KEY_MENSAJE).toString(),
                        Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple("Error",
                    "Ocurrió un error al cargar estatus de envíos.", Alert.AlertType.ERROR);
        }
        //deshabilitar hasta que se seleccione un envío
        cbActEstatus.setDisable(true);
    }

    private void configurarComboEstatusListener() {
        //cuando se selecciona un envio habilitar el combo
        TabProf.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            cbActEstatus.getSelectionModel().clearSelection();
            cbActEstatus.setDisable(newSel == null);
        });
        
        //confirmación y llamar al backend
        cbActEstatus.setOnAction(evt -> {
            Envio envioSeleccionado = TabProf.getSelectionModel().getSelectedItem();
            EstatusEnvio estSeleccionado = cbActEstatus.getSelectionModel().getSelectedItem();
            if (envioSeleccionado == null) {
                Utilidades.mostrarAlertaSimple("Selecciona un envío", "Primero selecciona un envío en la tabla.", Alert.AlertType.WARNING);
                cbActEstatus.getSelectionModel().clearSelection();
                return;
            }
            if (estSeleccionado == null) return;
            
            boolean confirmar = Utilidades.mostrarAlertaConfirmacion("Confirmar cambio",
                    "¿Deseas cambiar el estatus del envío " + envioSeleccionado.getNumeroGuia()
                            + " a '" + estSeleccionado.getEstatus() + "'?");
            if (!confirmar) {
                cbActEstatus.getSelectionModel().clearSelection();
                return;
            }
            
            try {
                Respuesta r = EnvioImp.actualizarEstatus(envioSeleccionado.getIdEnvio(),
                        estSeleccionado.getIdEstatus(), 0);
                if (!r.isError()) {
                    Utilidades.mostrarAlertaSimple("Estatus actualizado", r.getMensaje(), Alert.AlertType.INFORMATION);
                    cargarInformacionEnvios();
                } else {
                    Utilidades.mostrarAlertaSimple("Error al actualizar", r.getMensaje(), Alert.AlertType.ERROR);
                }
            } catch (Exception e) {
                e.printStackTrace();
                Utilidades.mostrarAlertaSimple("Error", "No se pudo actualizar el estatus", Alert.AlertType.ERROR);
            } finally {
                cbActEstatus.getSelectionModel().clearSelection();
            }
        });
    }
    
    private void cargarConductores() {
        try {
            HashMap<String, Object> respuesta = CatalogoImp.obtenerConductores();
            boolean error = (boolean) respuesta.get(Constantes.KEY_ERROR);

            if (!error) {
                List<Colaborador> lista
                        = (List<Colaborador>) respuesta.get(Constantes.KEY_LISTA);

                conductoresList = FXCollections.observableArrayList();
                conductoresList.addAll(lista);

                cbConductor.setItems(conductoresList);
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Error al cargar conductores",
                        respuesta.get(Constantes.KEY_MENSAJE).toString(),
                        Alert.AlertType.ERROR
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    "Ocurrió un error al cargar los conductores.",
                    Alert.AlertType.ERROR
            );
        }

        // deshabilitar hasta que se seleccione un envío
        cbConductor.setDisable(true);
    }
    
    private void configurarComboConductorListener() {
        // habilitar cuando se seleccione un envío
        TabProf.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    cbConductor.getSelectionModel().clearSelection();
                    cbConductor.setDisable(newSel == null);
                }
        );
        // asignar conductor
        cbConductor.setOnAction(evt -> {
            Envio envioSeleccionado = TabProf.getSelectionModel().getSelectedItem();
            Colaborador conductorSeleccionado = cbConductor.getSelectionModel().getSelectedItem();
            
            if (envioSeleccionado == null) {
                Utilidades.mostrarAlertaSimple(
                        "Selecciona un envío",
                        "Primero selecciona un envío en la tabla.",
                        Alert.AlertType.WARNING
                );
                cbConductor.getSelectionModel().clearSelection();
                return;
            }
            if (conductorSeleccionado == null) {
                return;
            }
            boolean confirmar = Utilidades.mostrarAlertaConfirmacion(
                    "Confirmar asignación",
                    "¿Deseas asignar el envío "
                    + envioSeleccionado.getNumeroGuia()
                    + " al conductor "
                    + conductorSeleccionado.getNombre() + " "
                    + conductorSeleccionado.getApellidoPaterno()
                    + "?"
            );
            if (!confirmar) {
                cbConductor.getSelectionModel().clearSelection();
                return;
            }
            try {
                Respuesta r = EnvioImp.asignarConductor(
                        envioSeleccionado.getIdEnvio(),
                        conductorSeleccionado.getIdColaborador()
                );
                if (!r.isError()) {
                    Utilidades.mostrarAlertaSimple(
                            "Conductor asignado",
                            r.getMensaje(),
                            Alert.AlertType.INFORMATION
                    );
                    cargarInformacionEnvios();
                } else {
                    Utilidades.mostrarAlertaSimple(
                            "Error al asignar",
                            r.getMensaje(),
                            Alert.AlertType.ERROR
                    );
                }
            } catch (Exception e) {
                e.printStackTrace();
                Utilidades.mostrarAlertaSimple(
                        "Error",
                        "No se pudo asignar el conductor.",
                        Alert.AlertType.ERROR
                );
            } finally {
                javafx.application.Platform.runLater(() -> {
                    cbConductor.getSelectionModel().clearSelection();
                });
            }
        });
    }

    @Override
    public void notificarOperacionExitosa(String operacion, String nombre) {
        cargarInformacionEnvios();
    }
}
