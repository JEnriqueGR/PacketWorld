package packetWorld;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ResourceBundle;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import packetWorld.dominio.ColaboradorImp;
import packetWorld.dto.Respuesta;
import packetWorld.utilidad.Utilidades;

/**
 * FXML Controller class
 *
 * @author cocoq
 */
public class FXMLSeleccionFotografiaController implements Initializable {

    @FXML
    private ImageView ivFoto;
    private int idColaborador;
    private File foto;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }  
    
    public void inicializarDatos(int idColaborador){
        this.idColaborador = idColaborador;
    }

    @FXML
    private void clickSeleccionar(ActionEvent event) {
        FileChooser dialogoFoto = new FileChooser();
        dialogoFoto.setTitle("Selecciona una foto de perfil");
        FileChooser.ExtensionFilter filtroImg = 
                new FileChooser.ExtensionFilter("Archivos de imagen (.jpg,.png)", "*.jpg", "*.png");
        dialogoFoto.getExtensionFilters().add(filtroImg);
        foto = dialogoFoto.showOpenDialog(ivFoto.getScene().getWindow());
        if(foto != null){
            mostrarFoto(foto);
        }
    }

    @FXML
    private void clickSubir(ActionEvent event) {
         if (foto == null) {
            Utilidades.mostrarAlertaSimple("Seleccionar foto", "Debes seleccionar una foto antes de subirla", javafx.scene.control.Alert.AlertType.WARNING);
            return;
        }

        try {
            byte[] contenido = Files.readAllBytes(foto.toPath());
            Respuesta respuesta = ColaboradorImp.subirFoto(idColaborador, contenido);

            if (!respuesta.isError()) {
                Utilidades.mostrarAlertaSimple("Foto subida", respuesta.getMensaje(), javafx.scene.control.Alert.AlertType.INFORMATION);
                // cerrar ventana
                ((Stage) ivFoto.getScene().getWindow()).close();
            } else {
                Utilidades.mostrarAlertaSimple("Error al subir", respuesta.getMensaje(), javafx.scene.control.Alert.AlertType.ERROR);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            Utilidades.mostrarAlertaSimple("Error", "No fue posible conectar con el servicio o leer la imagen.", javafx.scene.control.Alert.AlertType.ERROR);
        }
    }
    
    private void mostrarFoto(File archivoFoto){
        try{
            BufferedImage bifferImg = ImageIO.read(archivoFoto);
            Image imagen = SwingFXUtils.toFXImage(bifferImg, null);
            ivFoto.setImage(imagen);
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
