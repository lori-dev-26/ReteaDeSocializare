package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;
import javafx.stage.Window;

public final class MessageAlert {

    private MessageAlert() {
    }

    public static void showMessage(Window owner, Alert.AlertType type, String header, String text) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setHeaderText(header);
        alert.setContentText(text);
        potrivesteMarimea(alert);
        alert.showAndWait();
    }

    public static void showErrorMessage(Window owner, String text) {
        showMessage(owner, Alert.AlertType.ERROR, "Eroare", text);
    }

    public static boolean confirm(Window owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setHeaderText(header);
        alert.setContentText(text);
        potrivesteMarimea(alert);
        return alert.showAndWait().filter(buton -> buton == ButtonType.OK).isPresent();
    }

    private static void potrivesteMarimea(Alert alert) {
        alert.getDialogPane().setPrefWidth(460);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    }
}