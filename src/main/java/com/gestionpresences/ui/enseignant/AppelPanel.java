package com.gestionpresences.ui.enseignant;

import com.gestionpresences.dto.LigneAppelDTO;
import com.gestionpresences.model.*;
import com.gestionpresences.ui.ServiceFactory;
import com.gestionpresences.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AppelPanel extends JPanel {

    private final Utilisateur enseignant;
    private final ServiceFactory sf;
    private JComboBox<Classe> classeCombo;
    private JComboBox<Matiere> matiereCombo;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<LigneAppelDTO> lignesAppel = new ArrayList<>();

    public AppelPanel(Utilisateur enseignant, ServiceFactory sf) {
        this.enseignant = enseignant;
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: selection panel
        JPanel selectPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        selectPanel.setBorder(BorderFactory.createTitledBorder("Selection"));

        classeCombo = new JComboBox<>();
        matiereCombo = new JComboBox<>();

        selectPanel.add(new JLabel("Classe :")); selectPanel.add(classeCombo);
        selectPanel.add(new JLabel("Matiere :")); selectPanel.add(matiereCombo);

        add(selectPanel, BorderLayout.NORTH);

        // Center: student table
        tableModel = new DefaultTableModel(new String[]{"Matricule", "Nom", "Prenom", "Present"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col == 3; }
            @Override public Class<?> getColumnClass(int col) { return col == 3 ? Boolean.class : String.class; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: validate button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnValider = new JButton("Valider l'appel");
        btnValider.setBackground(new Color(39, 174, 96));
        btnValider.setForeground(Color.WHITE);
        btnPanel.add(btnValider);
        add(btnPanel, BorderLayout.SOUTH);

        // Load classes for this teacher
        List<Classe> classes = sf.getClasseMatiereService().getClassesByEnseignant(enseignant.getId());
        for (Classe c : classes) classeCombo.addItem(c);

        classeCombo.addActionListener(e -> onClasseChange());
        matiereCombo.addActionListener(e -> onMatiereChange());
        btnValider.addActionListener(e -> validerAppel());

        if (!classes.isEmpty()) {
            classeCombo.setSelectedIndex(0);
        }
    }

    private void onClasseChange() {
        matiereCombo.removeAllItems();
        tableModel.setRowCount(0);
        lignesAppel.clear();

        Classe selected = (Classe) classeCombo.getSelectedItem();
        if (selected == null) return;

        List<Matiere> matieres = sf.getClasseMatiereService().getMatieresByEnseignantAndClasse(enseignant.getId(), selected.getId());
        for (Matiere m : matieres) matiereCombo.addItem(m);
    }

    private void onMatiereChange() {
        tableModel.setRowCount(0);
        lignesAppel.clear();

        Classe selectedClasse = (Classe) classeCombo.getSelectedItem();
        if (selectedClasse == null) return;

        List<Etudiant> etudiants = sf.getEtudiantService().getEtudiantsByClasse(selectedClasse.getId());
        for (Etudiant e : etudiants) {
            LigneAppelDTO dto = new LigneAppelDTO(e.getId(), e.getNom(), e.getPrenom(), e.getNumeroMatricule());
            lignesAppel.add(dto);
            tableModel.addRow(new Object[]{e.getNumeroMatricule(), e.getNom(), e.getPrenom(), false});
        }
    }

    private void validerAppel() {
        Classe selectedClasse = (Classe) classeCombo.getSelectedItem();
        Matiere selectedMatiere = (Matiere) matiereCombo.getSelectedItem();

        if (selectedClasse == null || selectedMatiere == null) {
            JOptionPane.showMessageDialog(this, "Selectionnez une classe et une matiere.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (lignesAppel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun etudiant a lister.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Update present status from table checkboxes
        for (int i = 0; i < lignesAppel.size(); i++) {
            Boolean present = (Boolean) tableModel.getValueAt(i, 3);
            lignesAppel.get(i).setPresent(present != null && present);
        }

        ClasseMatiere cm = sf.getClasseMatiereService().findByClasseAndMatiere(selectedClasse.getId(), selectedMatiere.getId());
        if (cm == null) {
            JOptionPane.showMessageDialog(this, "Affectation introuvable.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!UiUtils.executer(this, () -> sf.getFichePresenceService().enregistrerFiche(cm, enseignant, lignesAppel))) {
            return;
        }

        long presents = lignesAppel.stream().filter(LigneAppelDTO::isPresent).count();
        JOptionPane.showMessageDialog(this,
                "Appel enregistre avec succes !\nPresents : " + presents + " / " + lignesAppel.size(),
                "Succes", JOptionPane.INFORMATION_MESSAGE);

        // Reset
        tableModel.setRowCount(0);
        lignesAppel.clear();
        onMatiereChange();
    }
}
