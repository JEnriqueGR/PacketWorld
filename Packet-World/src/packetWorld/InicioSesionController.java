package packetWorld;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import packetWorld.dominio.InicioSesionImp;
import packetWorld.dto.RespuestaInicioSesion;
import packetWorld.pojo.Colaborador;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class InicioSesionController implements Initializable {

    @FXML
    private PasswordField Contra;
    @FXML
    private TextField NoPersonal;
    @FXML
    private Label labelNP;
    @FXML
    private Label labelContra;
    private Colaborador colaborador;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void clickiniciarsesion(ActionEvent event) throws IOException {
        String noPersonal = NoPersonal.getText();
        String password = Contra.getText();

        if (sonCamposValidos(noPersonal, password)) {
            validarCredenciales(noPersonal, password);
        }
    }
    
    private boolean sonCamposValidos(String noPersonal, String password) {
        boolean valido = true;
        labelNP.setText("");
        labelContra.setText("");
        if (noPersonal.isEmpty()) {
            valido = false;
            labelNP.setText("No. de personal requerido");
        }
        if (password.isEmpty()) {
            valido = false;
            labelContra.setText("Contraseña requerida");
        }
        return valido;
    }
    
    private void validarCredenciales(String noPersonal, String password) throws IOException {
        RespuestaInicioSesion respuesta = InicioSesionImp.verificarCredenciales(noPersonal, password);

        if (!respuesta.isError()) {
            Utilidades.mostrarAlertaSimple("Credenciales correctas", 
                    "Bienvenido(a) "+respuesta.getColaborador().getNombre()+", al sistema de control de Packet-World", Alert.AlertType.INFORMATION);
            irPantallaPrincipal(respuesta.getColaborador());
            
        } else {
            Utilidades.mostrarAlertaSimple("Error de autenticación", respuesta.getMensaje(), Alert.AlertType.ERROR);
        }
    }
    
    private void irPantallaPrincipal(Colaborador colaborador) {
        try{
            
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("Principal.fxml"));
            Parent vista = cargador.load();
            PrincipalController controlador = cargador.getController();
            controlador.inicializarDatos(colaborador);
            Scene Principal = new Scene(vista);
            
            Stage primaryStage = (Stage) NoPersonal.getScene().getWindow();
            primaryStage.setScene(Principal);
            primaryStage.setTitle("Principal");
            primaryStage.show();

        } 
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
