package cl.duoc.BrumaAustral;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BrumaAustralApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(BrumaAustralApplication.class.getResource("/cl.duoc.BrumaAustral/vista-principal.fxml"));
        Scene scene = new Scene(fxmlLoader.load());//, 320, 240);
        stage.sizeToScene();
        stage.setTitle("Bruma Austral");
        stage.setScene(scene);
        stage.show();
    }
}
