package cl.navajas.barbershop;

import cl.navajas.barbershop.controller.Mensajes;
import cl.navajas.barbershop.controller.PrincipalController;
import cl.navajas.barbershop.dao.ClienteDAOSQLite;
import cl.navajas.barbershop.dao.ConexionBD;
import cl.navajas.barbershop.dao.ServicioDAOSQLite;
import cl.navajas.barbershop.exception.PersistenciaException;
import cl.navajas.barbershop.repository.ServicioRepository;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("view/principal.fxml"));
        Parent raiz = cargador.load();

        ventana.setTitle("Navajas barbershop - Registro diario");
        ventana.getIcons().add(new Image(getClass().getResourceAsStream("view/img/pole.png")));
        ventana.setScene(new Scene(raiz, 1100, 660));
        ventana.setMinWidth(1000);
        ventana.setMinHeight(600);
        ventana.show();

        try {
            ConexionBD.crearTablas();
        } catch (PersistenciaException e) {
            Mensajes.error(e.getMessage());
        }

        // Aquí (y solo aquí) se eligen las implementaciones concretas
        ServicioRepository repository = new ServicioRepository(new ServicioDAOSQLite(), new ClienteDAOSQLite());
        PrincipalController controlador = cargador.getController();
        controlador.iniciar(repository);
    }
}
