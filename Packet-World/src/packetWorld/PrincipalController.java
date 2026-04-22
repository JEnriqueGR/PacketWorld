package packetWorld;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Base64;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import packetWorld.dominio.ColaboradorImp;
import packetWorld.pojo.Colaborador;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class PrincipalController implements Initializable {

    @FXML
    private Button BntAdmClie;
    @FXML
    private Label lbRol;
    @FXML
    private Label lbNoPersonal;
    @FXML
    private Label lbNombreCompleto;
    @FXML
    private Button BntAdmCol;
    @FXML
    private Button BntAdmUni;
    @FXML
    private Button BntAdmSuc;
    private Colaborador colaboradorLogueado;
    @FXML
    private Button BntCrrSe;
    @FXML
    private Button BntAdmEnv;
    @FXML
    private Button BntAdmPaquetes;
    @FXML
    private ImageView ivFoto;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    public void inicializarDatos(Colaborador colaborador) {
        this.colaboradorLogueado = colaborador;

        if (colaborador != null) {
            lbNombreCompleto.setText(colaborador.getNombre() + " " + colaborador.getApellidoPaterno() + " " + colaborador.getApellidoMaterno());
            lbNoPersonal.setText(colaborador.getNoPersonal());
            lbRol.setText("Rol ID: " + colaborador.getIdRol());
            cargarFotoColaborador();
        } else {
            lbNombreCompleto.setText("Error al cargar datos");
            lbNoPersonal.setText("-");
            lbRol.setText("-");
        }
    }
    
    private void cargarFotoColaborador() {
        if (colaboradorLogueado == null) {
            return;
        }
        try {
            Colaborador colabConFoto = ColaboradorImp.obtenerFoto(colaboradorLogueado.getIdColaborador());
            if (colabConFoto != null
                    && colabConFoto.getFotoBase64() != null
                    && !colabConFoto.getFotoBase64().isEmpty()) {
                //limpia base64 para evitar cualquier salto de linea
                String base64Limpio = colabConFoto.getFotoBase64().replaceAll("\\s+", "");
                byte[] imagenBytes = Base64.getDecoder().decode(base64Limpio);
                
                Image imagen = new Image(new ByteArrayInputStream(imagenBytes));
                
                ivFoto.setImage(imagen);
            } else {
                ivFoto.setImage(null);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar la foto");
            e.printStackTrace();
            ivFoto.setImage(null);
        }
    }
    
    private void abrirVentana(String fxml, String titulo) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(fxml));
            Scene escena = new Scene(vista);

            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle(titulo);
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickIrAdminColaboradores(ActionEvent event) {
        try{
            Parent vista = FXMLLoader.load( getClass().getResource("XMLAdminColabolador.fxml") );
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Colaboradores");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void clickIrAdminClientes(ActionEvent event) {
        try{
            Parent vista = FXMLLoader.load( getClass().getResource("XMLAdminCliente.fxml") );
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Clientes");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void clickIrAdminUnidades(ActionEvent event) {
        try{
            Parent vista = FXMLLoader.load( getClass().getResource("XMLAdminUnidades.fxml") );
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Unidades");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void clickIrAdminSucursales(ActionEvent event) {
        try{
            Parent vista = FXMLLoader.load( getClass().getResource("XMLAdminSucursal.fxml") );
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Sucursales");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void clickCerrarSesion(ActionEvent event) {
        try {
            Parent vistaLogin = FXMLLoader.load(getClass().getResource("InicioSesion.fxml"));
            Scene escenaInicioSesion = new Scene(vistaLogin);
            
            Stage stPrimaryStage = (Stage) ( (Button) event.getSource() ).getScene().getWindow();
            
            stPrimaryStage.setScene(escenaInicioSesion);
            stPrimaryStage.show();
                        
        } catch (IOException ex) {
            Logger.getLogger(PrincipalController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @FXML
    private void clickIrAdminEnvios(ActionEvent event) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource("XMLAdminEnvio.fxml"));
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Envíos");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickIrAdminPaquetes(ActionEvent event) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource("XMLAdminPaquete.fxml"));
            Scene escena = new Scene(vista);
            
            Stage escenario = new Stage();
            escenario.setScene(escena);
            escenario.setTitle("Administrador de Paquetes");
            // Stage 1 queda debajo de Stage 2, esto no permite que el Stage 1 se ponga encima de Stage 2
            escenario.initModality(Modality.APPLICATION_MODAL);
            escenario.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
