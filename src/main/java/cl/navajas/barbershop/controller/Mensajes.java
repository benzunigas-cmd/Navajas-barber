package cl.navajas.barbershop.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Ventanas de mensajes que comparten los controladores.
 */
public class Mensajes {

    public static void error(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto, ButtonType.OK);
        alerta.setHeaderText("Revisa lo siguiente");
        alerta.showAndWait();
    }

    public static boolean confirmar(String texto) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText("Confirmar");
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
