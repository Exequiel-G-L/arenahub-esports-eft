package cl.arenahub;

import cl.arenahub.controller.MainController;
import cl.arenahub.dao.JugadorDAO;
import cl.arenahub.dao.TorneoDAO;
import cl.arenahub.dao.impl.JugadorDAOImpl;
import cl.arenahub.dao.impl.TorneoDAOImpl;
import cl.arenahub.repository.JugadorRepository;
import cl.arenahub.repository.TorneoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApp extends Application {
    @Override
    public void start(Stage escenarioPrincipal) throws IOException {
        JugadorDAO jugadorDAO = new JugadorDAOImpl();
        TorneoDAO torneoDAO = new TorneoDAOImpl();
        JugadorRepository jugadorRepository = new JugadorRepository(jugadorDAO);
        TorneoRepository torneoRepository = new TorneoRepository(torneoDAO);

        URL vista = MainApp.class.getResource("/view/MainView.fxml");
        URL estilos = MainApp.class.getResource("/css/styles.css");
        if (vista == null || estilos == null) {
            throw new IllegalStateException("No se encontraron /view/MainView.fxml o /css/styles.css en los recursos.");
        }

        FXMLLoader cargador = new FXMLLoader(vista);
        cargador.setControllerFactory(tipo -> new MainController(torneoRepository, jugadorRepository));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz, 1180, 700);
        escena.getStylesheets().add(estilos.toExternalForm());

        escenarioPrincipal.setTitle("ArenaHub Esports - Gestión de Torneos");
        escenarioPrincipal.setMinWidth(1000);
        escenarioPrincipal.setMinHeight(600);
        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.show();
    }
}
