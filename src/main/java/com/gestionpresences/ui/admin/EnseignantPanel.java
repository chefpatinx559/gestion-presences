package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Profil;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EnseignantPanel extends JPanel {

    private final ServiceFactory sf;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Enseignant> enseignants;

    public EnseignantPanel(ServiceFactory sf) {
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Login", "Nom", "Prénom", "Email", "Téléphone"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");
        btnPanel.add(btnAjouter);
        btnPanel.add(btnModifier);
        btnPanel.add(btnSupprimer);
        btnPanel.add(btnActualiser);
        add(btnPanel, BorderLayout.SOUTH);

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnActualiser.addActionListener(e -> charger());

        charger();
    }

    private void charger() {
        tableModel.setRowCount(0);
        enseignants = sf.getEnseignantService().findAll();
        for (Enseignant e : enseignants) {
            tableModel.addRow(new Object[]{e.getId(), e.getLogin(), e.getNom(), e.getPrenom(), e.getEmail(), e.getTelephone()});
        }
    }

    private void ajouter() {
        JTextField loginField = new JTextField();
        JTextField nomField = new JTextField();
        JTextField prenomField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField telephoneField = new JTextField();
        JPasswordField mdpField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Login :")); panel.add(loginField);
        panel.add(new JLabel("Mot de passe :")); panel.add(mdpField);
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Prénom :")); panel.add(prenomField);
        panel.add(new JLabel("Email :")); panel.add(emailField);
        panel.add(new JLabel("Téléphone :")); panel.add(telephoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ajouter un enseignant", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (loginField.getText().trim().isEmpty() || nomField.getText().trim().isEmpty()
                    || prenomField.getText().trim().isEmpty() || mdpField.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "Login, nom, prénom et mot de passe sont obligatoires.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Enseignant e = new Enseignant();
            e.setLogin(loginField.getText().trim());
            e.setNom(nomField.getText().trim());
            e.setPrenom(prenomField.getText().trim());
            e.setEmail(emailField.getText().trim());
            e.setTelephone(telephoneField.getText().trim());
            e.setProfil(Profil.ENSEIGNANT);
            boolean ok = UiUtils.executer(this, () -> sf.getEnseignantService().creerEnseignant(e, new String(mdpField.getPassword())));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Enseignant ajouté avec succès.");
        }
    }

    private void modifier() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un enseignant."); return; }

        Enseignant e = enseignants.get(row);
        JTextField loginField = new JTextField(e.getLogin());
        JTextField nomField = new JTextField(e.getNom());
        JTextField prenomField = new JTextField(e.getPrenom());
        JTextField emailField = new JTextField(e.getEmail());
        JTextField telephoneField = new JTextField(e.getTelephone());

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Login :")); panel.add(loginField);
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Prénom :")); panel.add(prenomField);
        panel.add(new JLabel("Email :")); panel.add(emailField);
        panel.add(new JLabel("Téléphone :")); panel.add(telephoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Modifier l'enseignant", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            e.setLogin(loginField.getText().trim());
            e.setNom(nomField.getText().trim());
            e.setPrenom(prenomField.getText().trim());
            e.setEmail(emailField.getText().trim());
            e.setTelephone(telephoneField.getText().trim());
            boolean ok = UiUtils.executer(this, () -> sf.getEnseignantService().mettreAJour(e));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Enseignant modifié avec succès.");
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un enseignant."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cet enseignant ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = UiUtils.executer(this, () -> sf.getEnseignantService().supprimer(enseignants.get(row).getId()));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Enseignant supprimé.");
        }
    }
}
