package cl.saludsur.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public final class Dialogos {

    private static final String HOJA_ESTILOS = "/cl/saludsur/css/saludsur.css";

    private Dialogos() {
    }

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", mensaje);
    }

    public static void advertencia(String mensaje) {
        mostrar(Alert.AlertType.WARNING, "Atención", mensaje);
    }

    public static void informacion(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Información", mensaje);
    }

    public static boolean confirmar(String mensaje, String textoAceptar) {
        ButtonType aceptar = new ButtonType(textoAceptar, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, aceptar, cancelar);
        alerta.setTitle("Confirmación");
        alerta.setHeaderText(null);
        aplicarEstilos(alerta);
        return alerta.showAndWait().filter(boton -> boton == aceptar).isPresent();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        aplicarEstilos(alerta);
        alerta.showAndWait();
    }

    private static void aplicarEstilos(Alert alerta) {
        alerta.getDialogPane().getStylesheets().add(Dialogos.class.getResource(HOJA_ESTILOS).toExternalForm());
    }
}
