package packetWorld;

import java.io.IOException;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
/**
 *
 * @author cocoq
 */
public class PacketWorldFX extends Application {
    
    public void start(Stage primaryStage) {
        // TODO (TO-DO)
        //llamar a mi escena stage -> stage
        try{
            Parent vista = FXMLLoader.load(getClass().getResource("InicioSesion.fxml")); //fxml es un cargador de objetos de memoria
            Scene escenaInicioSesion = new Scene(vista);
            primaryStage.setScene(escenaInicioSesion);
            primaryStage.setTitle("Principal");
            primaryStage.show();
        }catch(IOException ex){
            ex.printStackTrace();
        }
        
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
