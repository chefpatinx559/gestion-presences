package com.gestionpresences.ui.admin;

import com.gestionpresences.model.Classe;
import com.gestionpresences.model.ClasseMatiere;
import com.gestionpresences.model.Enseignant;
import com.gestionpresences.model.Matiere;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AffectationPanel extends JPanel {

    private final ServiceFactory sf;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<ClasseMatiere> affectations;

    private JComboBox<Classe> classeCombo;
    private JComboBox<Matiere> matiereCombo;
    private JComboBox<Enseignant> enseignantCombo;

    public AffectationPanel(ServiceFactory sf) {
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Affecter une matière"));

        classeCombo = new JComboBox<>();
        matiereCombo = new JComboBox<>();
        enseignantCombo = new JComboBox<>();

        formPanel.add(new JLabel("Classe :")); formPanel.add(classeCombo);
        formPanel.add(new JLabel("Matière :")); formPanel.add(matiereCombo);
        formPanel.add(new JLabel("Enseignant :")); formPanel.add(enseignantCombo);

        JButton btnAffecter = new JButton("Affecter");
        btnAffecter.setBackground(new Color(39, 174, 96));
        btnAffecter.setForeground(Color.WHITE);
        formPanel.add(new JLabel()); formPanel.add(btnAffecter);

        add(formPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Classe", "Matière", "Enseignant"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");
        btnPanel.add(btnSupprimer);
        btnPanel.add(btnActualiser);
        add(btnPanel, BorderLayout.SOUTH);

        btnAffecter.addActionListener(e -> affecter());
        btnSupprimer.addActionListener(e -> supprimer());
        btnActualiser.addActionListener(e -> charger());

        charger();
    }

    private void charger() {
        classeCombo.removeAllItems();
        for (Classe c : sf.getClasseService().findAll()) classeCombo.addItem(c);

        matiereCombo.removeAllItems();
        for (Matiere m : sf.getMatiereService().findAll()) matiereCombo.addItem(m);

        enseignantCombo.removeAllItems();
        for (Enseignant e : sf.getEnseignantService().findAll()) enseignantCombo.addItem(e);

        tableModel.setRowCount(0);
        affectations = sf.getClasseMatiereService().findAll();
        for (ClasseMatiere cm : affectations) {
            tableModel.addRow(new Object[]{
                cm.getId(),
                cm.getClasse().getNom(),
                cm.getMatiere().getNom(),
                cm.getEnseignant().getFullName()
            });
        }
    }

    private void affecter() {
        Classe classe = (Classe) classeCombo.getSelectedItem();
        Matiere matiere = (Matiere) matiereCombo.getSelectedItem();
        Enseignant enseignant = (Enseignant) enseignantCombo.getSelectedItem();

        if (classe == null || matiere == null || enseignant == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une classe, une matière et un enseignant.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = UiUtils.executer(this, () -> sf.getClasseMatiereService().affecter(classe.getId(), matiere.getId(), enseignant.getId()));
        charger();
        if (ok) JOptionPane.showMessageDialog(this, "Affectation enregistrée avec succès.");
    }

    private void supprimer() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une affectation."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cette affectation ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = UiUtils.executer(this, () -> sf.getClasseMatiereService().supprimerAffectation(affectations.get(row).getId()));
            charger();
            if (ok) JOptionPane.showMessageDialog(this, "Affectation supprimée.");
        }
    }
}
