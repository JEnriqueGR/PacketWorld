/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package packetWorld;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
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
public class MotivoBajaUnidadController implements Initializable {

    @FXML
    private TextField tfBaja;
    
    private Unidad unidad;
    private INotificador observador;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    public void inicializarDatos(Unidad unidad, INotificador observador) {
        this.unidad = unidad;
        this.observador = observador;
    }

    @FXML
    private void clicBtnConfirmar(ActionEvent event) throws IOException {
        String motivo = tfBaja.getText().trim();

        if (motivo.isEmpty()) {
            Utilidades.mostrarAlertaSimple(
                    "Motivo requerido",
                    "Debes escribir el motivo de la baja",
                    Alert.AlertType.WARNING
            );
            return;
        }

        Respuesta respuesta = UnidadImp.darDeBaja(
                unidad.getIdUnidad(),
                motivo
        );

        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple(
                    "Unidad dada de baja",
                    "La unidad fue dada de baja correctamente",
                    Alert.AlertType.INFORMATION
            );

            if (observador != null) {
                observador.notificarOperacionExitosa(
                        "Baja",
                        unidad.getVin()
                );
            }

            cerrarVentana();
        } else {
            Utilidades.mostrarAlertaSimple(
                    "Error",
                    respuesta.getMensaje(),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void clicBtnCancelar(ActionEvent event) {
        cerrarVentana();
    }
    
    private void cerrarVentana() {
        ((Stage) tfBaja.getScene().getWindow()).close();
    }
}
