package com.gestionpresences.ui;

import com.gestionpresences.model.Profil;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.service.*;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final ServiceFactory serviceFactory;
    private JTextField loginField;
    private JPasswordField passwordField;

    public LoginFrame(AuthService authService, ServiceFactory serviceFactory) {
        this.authService = authService;
        this.serviceFactory = serviceFactory;
        initUI();
    }

    private void initUI() {
        setTitle("Gestion des Présences - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Gestion des Présences", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Login :"), gbc);

        loginField = new JTextField(20);
        gbc.gridx = 1;
        mainPanel.add(loginField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Mot de passe :"), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        JButton btnConnexion = new JButton("Se connecter");
        btnConnexion.setBackground(new Color(39, 174, 96));
        btnConnexion.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        mainPanel.add(btnConnexion, gbc);

        btnConnexion.addActionListener(e -> login());
        // Entree dans n'importe quel champ declenche la connexion
        getRootPane().setDefaultButton(btnConnexion);

        add(mainPanel);
    }

    private void login() {
        String login = loginField.getText().trim();
        String mdp = new String(passwordField.getPassword());

        if (login.isEmpty() || mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Utilisateur u = authService.authentifier(login, mdp);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Login ou mot de passe incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();
        if (u.getProfil() == Profil.ADMIN) {
            new AdminFrame(u, serviceFactory).setVisible(true);
        } else {
            new EnseignantFrame(u, serviceFactory).setVisible(true);
        }
    }
}
