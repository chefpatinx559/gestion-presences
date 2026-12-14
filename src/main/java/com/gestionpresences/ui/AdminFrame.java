package com.gestionpresences.ui;

import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.admin.*;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {

    public AdminFrame(Utilisateur utilisateur, ServiceFactory sf) {
        setTitle("Administration - " + utilisateur.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Etudiants", new EtudiantPanel(sf));
        tabbedPane.addTab("Classes", new ClassePanel(sf));
        tabbedPane.addTab("Matieres", new MatierePanel(sf));
        tabbedPane.addTab("Enseignants", new EnseignantPanel(sf));
        tabbedPane.addTab("Affectations", new AffectationPanel(sf));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDeconnexion = new JButton("Deconnexion");
        btnDeconnexion.addActionListener(e -> {
            dispose();
            new LoginFrame(sf.getAuthService(), sf).setVisible(true);
        });
        topPanel.add(new JLabel("Connecte : " + utilisateur.getFullName() + " (Admin)"));
        topPanel.add(btnDeconnexion);

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}
