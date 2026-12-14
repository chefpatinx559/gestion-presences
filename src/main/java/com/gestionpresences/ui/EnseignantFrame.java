package com.gestionpresences.ui;

import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.enseignant.AppelPanel;
import com.gestionpresences.ui.enseignant.HistoriquePanel;

import javax.swing.*;
import java.awt.*;

public class EnseignantFrame extends JFrame {

    public EnseignantFrame(Utilisateur utilisateur, ServiceFactory sf) {
        setTitle("Enseignant - " + utilisateur.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Faire l'appel", new AppelPanel(utilisateur, sf));
        tabbedPane.addTab("Historique", new HistoriquePanel(utilisateur, sf));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDeconnexion = new JButton("Deconnexion");
        btnDeconnexion.addActionListener(e -> {
            dispose();
            new LoginFrame(sf.getAuthService(), sf).setVisible(true);
        });
        topPanel.add(new JLabel("Connecte : " + utilisateur.getFullName() + " (Enseignant)"));
        topPanel.add(btnDeconnexion);

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}
