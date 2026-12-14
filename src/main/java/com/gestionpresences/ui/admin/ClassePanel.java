package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClassePanel extends JPanel {

    private final ServiceFactory sf;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Classe> classes;

    public ClassePanel(ServiceFactory sf) {
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Nom", "Niveau"}, 0) {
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
        classes = sf.getClasseService().findAll();
        for (Classe c : classes) {
            tableModel.addRow(new Object[]{c.getId(), c.getNom(), c.getNiveau()});
        }
    }

    private void ajouter() {
        JTextField nomField = new JTextField();
        JTextField niveauField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Niveau :")); panel.add(niveauField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ajouter une classe", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (nomField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom est obligatoire.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Classe c = new Classe();
            c.setNom(nomField.getText().trim());
            c.setNiveau(niveauField.getText().trim());
            boolean ok = UiUtils.executer(this, () -> sf.getClasseService().creer(c));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Classe ajoutée avec succès.");
        }
    }

    private void modifier() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une classe."); return; }

        Classe c = classes.get(row);
        JTextField nomField = new JTextField(c.getNom());
        JTextField niveauField = new JTextField(c.getNiveau());
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Niveau :")); panel.add(niveauField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Modifier la classe", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            c.setNom(nomField.getText().trim());
            c.setNiveau(niveauField.getText().trim());
            boolean ok = UiUtils.executer(this, () -> sf.getClasseService().mettreAJour(c));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Classe modifiée avec succès.");
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une classe."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cette classe ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = UiUtils.executer(this, () -> sf.getClasseService().supprimer(classes.get(row).getId()));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Classe supprimée.");
        }
    }
}
