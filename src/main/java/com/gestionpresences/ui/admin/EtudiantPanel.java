package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.Etudiant;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EtudiantPanel extends JPanel {

    private final ServiceFactory sf;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Etudiant> etudiants;

    public EtudiantPanel(ServiceFactory sf) {
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Nom", "Prénom", "Matricule", "Classe"}, 0) {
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
        etudiants = sf.getEtudiantService().findAll();
        for (Etudiant e : etudiants) {
            tableModel.addRow(new Object[]{
                e.getId(), e.getNom(), e.getPrenom(), e.getNumeroMatricule(),
                e.getClasse() != null ? e.getClasse().getNom() : ""
            });
        }
    }

    private void ajouter() {
        JTextField nomField = new JTextField();
        JTextField prenomField = new JTextField();
        JTextField matriculeField = new JTextField();
        JComboBox<Classe> classeCombo = new JComboBox<>();
        classeCombo.addItem(null);
        for (Classe c : sf.getClasseService().findAll()) classeCombo.addItem(c);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Prénom :")); panel.add(prenomField);
        panel.add(new JLabel("Matricule :")); panel.add(matriculeField);
        panel.add(new JLabel("Classe :")); panel.add(classeCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ajouter un étudiant", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty() || matriculeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Etudiant e = new Etudiant();
            e.setNom(nomField.getText().trim());
            e.setPrenom(prenomField.getText().trim());
            e.setNumeroMatricule(matriculeField.getText().trim());
            Classe selectedClasse = (Classe) classeCombo.getSelectedItem();
            if (selectedClasse != null) e.setClasse(selectedClasse);
            boolean ok = UiUtils.executer(this, () -> sf.getEtudiantService().creerEtudiant(e));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Étudiant ajouté avec succès.");
        }
    }

    private void modifier() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant."); return; }

        Etudiant e = etudiants.get(row);
        JTextField nomField = new JTextField(e.getNom());
        JTextField prenomField = new JTextField(e.getPrenom());
        JTextField matriculeField = new JTextField(e.getNumeroMatricule());
        JComboBox<Classe> classeCombo = new JComboBox<>();
        classeCombo.addItem(null);
        List<Classe> classes = sf.getClasseService().findAll();
        for (Classe c : classes) {
            classeCombo.addItem(c);
            if (e.getClasseId() != null && e.getClasseId().equals(c.getId())) classeCombo.setSelectedItem(c);
        }

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Prénom :")); panel.add(prenomField);
        panel.add(new JLabel("Matricule :")); panel.add(matriculeField);
        panel.add(new JLabel("Classe :")); panel.add(classeCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Modifier l'étudiant", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            e.setNom(nomField.getText().trim());
            e.setPrenom(prenomField.getText().trim());
            e.setNumeroMatricule(matriculeField.getText().trim());
            Classe selectedClasse = (Classe) classeCombo.getSelectedItem();
            if (selectedClasse != null) e.setClasse(selectedClasse);
            else { e.setClasse(null); e.setClasseId(null); }
            boolean ok = UiUtils.executer(this, () -> sf.getEtudiantService().mettreAJour(e));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Étudiant modifié avec succès.");
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cet étudiant ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = UiUtils.executer(this, () -> sf.getEtudiantService().supprimer(etudiants.get(row).getId()));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Étudiant supprimé.");
        }
    }
}
