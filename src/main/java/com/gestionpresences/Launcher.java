package com.gestionpresences;

/**
 * Point d'entree du jar. Il ne doit pas heriter de javafx.application.Application :
 * sinon Java refuse de demarrer quand JavaFX est sur le classpath
 * ("JavaFX runtime components are missing").
 */
public class Launcher {

    public static void main(String[] args) {
        App.main(args);
    }
}
