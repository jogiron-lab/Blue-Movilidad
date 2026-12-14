package cl.duoc.bluemovilidad;

import cl.duoc.bluemovilidad.controller.MainController;
import cl.duoc.bluemovilidad.dao.BusDAO;
import cl.duoc.bluemovilidad.dao.BusDAOMySQL;
import cl.duoc.bluemovilidad.dao.ViajeDAO;
import cl.duoc.bluemovilidad.dao.ViajeDAOMySQL;
import cl.duoc.bluemovilidad.repository.BlueMovilidadRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Punto de entrada JavaFX de la aplicación Blue Movilidad.
 * Inyecta los DAO concretos en el repositorio y vincula el controlador principal.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        ViajeDAO viajeDAO = new ViajeDAOMySQL();
        BusDAO busDAO = new BusDAOMySQL();
        BlueMovilidadRepository repository = new BlueMovilidadRepository(viajeDAO, busDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/bluemovilidad/view/main-view.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.inicializarConRepositorio(repository);

        Scene scene = new Scene(root, 1060, 620);
        primaryStage.setTitle("Blue Movilidad - Terminal de Buses");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(920);
        primaryStage.setMinHeight(560);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

