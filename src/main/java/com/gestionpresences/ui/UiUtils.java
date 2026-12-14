package com.gestionpresences.ui;

import com.gestionpresences.service.MetierException;

import javax.swing.*;
import java.awt.*;

public final class UiUtils {

    private UiUtils() {}

    /**
     * Execute une action et affiche un message clair en cas d'erreur.
     * @return true si l'action a reussi
     */
    public static boolean executer(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (MetierException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Opération impossible", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            afficherErreurInattendue(parent, e);
        }
        return false;
    }

    public static void afficherErreurInattendue(Component parent, Throwable e) {
        JOptionPane.showMessageDialog(parent,
                "Une erreur inattendue est survenue :\n" + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
