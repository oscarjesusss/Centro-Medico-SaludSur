package cl.saludsur;

import cl.saludsur.controller.MainController;
import cl.saludsur.dao.AtencionDAOImpl;
import cl.saludsur.dao.PacienteDAOImpl;
import cl.saludsur.repository.SaludSurRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        SaludSurRepository repositorio = new SaludSurRepository(new AtencionDAOImpl(), new PacienteDAOImpl());

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/saludsur/view/main-view.fxml"));
        cargador.setControllerFactory(tipo -> new MainController(repositorio));

        Scene escena = new Scene(cargador.load(), 1050, 620);
        escenario.setTitle("SaludSur - Registro de atenciones");
        escenario.setMinWidth(900);
        escenario.setMinHeight(480);
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
