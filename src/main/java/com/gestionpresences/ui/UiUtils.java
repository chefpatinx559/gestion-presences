package com.gestionpresences.ui;

import atlantafx.base.controls.Notification;
import atlantafx.base.theme.Styles;
import com.gestionpresences.service.MetierException;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;
import javafx.util.Duration;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

public final class UiUtils {

    public static final String CSS = UiUtils.class.getResource("/css/style.css").toExternalForm();

    private static Window fenetrePrincipale;
    private static StackPane zoneNotifications;

    private UiUtils() {}

    static void setFenetrePrincipale(Window fenetre) {
        fenetrePrincipale = fenetre;
    }

    static void setZoneNotifications(StackPane zone) {
        zoneNotifications = zone;
    }

    /**
     * Execute une action et affiche un message clair en cas d'erreur.
     * @return true si l'action a reussi
     */
    public static boolean executer(Runnable action) {
        try {
            action.run();
            return true;
        } catch (MetierException e) {
            avertir(e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            erreurInattendue(e);
        }
        return false;
    }

    /** Petite notification de succes en haut a droite, qui disparait seule. */
    public static void succes(String message) {
        if (zoneNotifications == null) {
            info(message);
            return;
        }
        zoneNotifications.getChildren().removeIf(Notification.class::isInstance);

        Notification notification = new Notification(message, new FontIcon(Feather.CHECK_CIRCLE));
        notification.getStyleClass().addAll(Styles.SUCCESS, Styles.ELEVATED_1);
        notification.setPrefWidth(360);
        notification.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(notification, Pos.TOP_RIGHT);
        StackPane.setMargin(notification, new Insets(18, 22, 0, 0));
        notification.setOnClose(e -> zoneNotifications.getChildren().remove(notification));
        zoneNotifications.getChildren().add(notification);

        PauseTransition attente = new PauseTransition(Duration.seconds(3));
        attente.setOnFinished(e -> {
            FadeTransition fondu = new FadeTransition(Duration.millis(300), notification);
            fondu.setToValue(0);
            fondu.setOnFinished(f -> zoneNotifications.getChildren().remove(notification));
            fondu.play();
        });
        attente.play();
    }

    public static void info(String message) {
        alerte(Alert.AlertType.INFORMATION, "Information", message);
    }

    public static void avertir(String message) {
        alerte(Alert.AlertType.WARNING, "Opération impossible", message);
    }

    public static void erreurInattendue(Throwable e) {
        alerte(Alert.AlertType.ERROR, "Erreur", "Une erreur inattendue est survenue :\n" + e.getMessage());
    }

    public static boolean confirmer(String question) {
        Alert alert = creer(Alert.AlertType.CONFIRMATION, "Confirmation", question);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Applique la feuille de style de l'application a une boite de dialogue et la centre sur la fenetre. */
    public static void styliser(Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().add(CSS);
        if (fenetrePrincipale != null && fenetrePrincipale.isShowing()) dialog.initOwner(fenetrePrincipale);
    }

    private static void alerte(Alert.AlertType type, String titre, String message) {
        creer(type, titre, message).showAndWait();
    }

    private static Alert creer(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        styliser(alert);
        return alert;
    }
}
