package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Matiere;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MatierePanel extends JPanel {

    private final ServiceFactory sf;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Matiere> matieres;

    public MatierePanel(ServiceFactory sf) {
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{"ID", "Nom", "Code"}, 0) {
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
        matieres = sf.getMatiereService().findAll();
        for (Matiere m : matieres) {
            tableModel.addRow(new Object[]{m.getId(), m.getNom(), m.getCode()});
        }
    }

    private void ajouter() {
        JTextField nomField = new JTextField();
        JTextField codeField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Code :")); panel.add(codeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Ajouter une matière", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (nomField.getText().trim().isEmpty() || codeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Matiere m = new Matiere();
            m.setNom(nomField.getText().trim());
            m.setCode(codeField.getText().trim());
            boolean ok = UiUtils.executer(this, () -> sf.getMatiereService().creer(m));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Matière ajoutée avec succès.");
        }
    }

    private void modifier() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une matière."); return; }

        Matiere m = matieres.get(row);
        JTextField nomField = new JTextField(m.getNom());
        JTextField codeField = new JTextField(m.getCode());
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Nom :")); panel.add(nomField);
        panel.add(new JLabel("Code :")); panel.add(codeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Modifier la matière", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            m.setNom(nomField.getText().trim());
            m.setCode(codeField.getText().trim());
            boolean ok = UiUtils.executer(this, () -> sf.getMatiereService().mettreAJour(m));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Matière modifiée avec succès.");
        }
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une matière."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cette matière ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = UiUtils.executer(this, () -> sf.getMatiereService().supprimer(matieres.get(row).getId()));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Matière supprimée.");
        }
    }
}
