package com.gestionpresences.ui.enseignant;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.Utilisateur;
import com.gestionpresences.ui.ServiceFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoriquePanel extends JPanel {

    private final Utilisateur enseignant;
    private final ServiceFactory sf;
    private DefaultTableModel ficheTableModel;
    private JTable ficheTable;
    private DefaultTableModel detailTableModel;
    private List<FichePresence> fiches;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public HistoriquePanel(Utilisateur enseignant, ServiceFactory sf) {
        this.enseignant = enseignant;
        this.sf = sf;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Split pane: fiches list top, detail bottom
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Top: fiches table
        ficheTableModel = new DefaultTableModel(new String[]{"ID", "Date/Heure", "Classe", "Matière", "Présents", "Total"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        ficheTable = new JTable(ficheTableModel);
        ficheTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ficheTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) afficherDetail();
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Fiches de présence"));
        topPanel.add(new JScrollPane(ficheTable), BorderLayout.CENTER);
        splitPane.setTopComponent(topPanel);

        // Bottom: detail table
        detailTableModel = new DefaultTableModel(new String[]{"N.", "Nom", "Prénom", "Matricule", "Statut"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable detailTable = new JTable(detailTableModel);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Détail de la fiche"));
        bottomPanel.add(new JScrollPane(detailTable), BorderLayout.CENTER);
        splitPane.setBottomComponent(bottomPanel);

        add(splitPane, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPDF = new JButton("Exporter PDF");
        JButton btnExcel = new JButton("Exporter Excel");
        JButton btnActualiser = new JButton("Actualiser");
        btnPanel.add(btnPDF);
        btnPanel.add(btnExcel);
        btnPanel.add(btnActualiser);
        add(btnPanel, BorderLayout.SOUTH);

        btnPDF.addActionListener(e -> exporterPDF());
        btnExcel.addActionListener(e -> exporterExcel());
        btnActualiser.addActionListener(e -> charger());

        charger();
    }

    private void charger() {
        ficheTableModel.setRowCount(0);
        detailTableModel.setRowCount(0);
        fiches = sf.getFichePresenceService().getFichesByEnseignant(enseignant.getId());
        for (FichePresence f : fiches) {
            ficheTableModel.addRow(new Object[]{
                f.getId(),
                f.getDateHeure().format(DATE_FORMAT),
                f.getClasseNom(),
                f.getMatiereNom(),
                f.getNombrePresents(),
                f.getTotalEtudiants()
            });
        }
    }

    private void afficherDetail() {
        detailTableModel.setRowCount(0);
        int row = ficheTable.getSelectedRow();
        if (row < 0) return;

        FichePresence fiche = sf.getFichePresenceService().getFicheDetail(fiches.get(row).getId());
        if (fiche == null) return;

        int i = 1;
        for (LignePresence l : fiche.getLignesPresence()) {
            detailTableModel.addRow(new Object[]{
                i++, l.getEtudiantNom(), l.getEtudiantPrenom(), l.getNumeroMatricule(), l.getStatut().getLibelle()
            });
        }
    }

    private void exporterPDF() {
        int row = ficheTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une fiche."); return; }

        FichePresence fiche = sf.getFichePresenceService().getFicheDetail(fiches.get(row).getId());
        if (fiche == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("fiche_presence_" + fiche.getId() + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                byte[] data = sf.getExportService().exportPDF(fiche);
                try (FileOutputStream fos = new FileOutputStream(chooser.getSelectedFile())) {
                    fos.write(data);
                }
                JOptionPane.showMessageDialog(this, "PDF exporté avec succès !");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exporterExcel() {
        int row = ficheTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une fiche."); return; }

        FichePresence fiche = sf.getFichePresenceService().getFicheDetail(fiches.get(row).getId());
        if (fiche == null) return;

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("fiche_presence_" + fiche.getId() + ".xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                byte[] data = sf.getExportService().exportExcel(fiche);
                try (FileOutputStream fos = new FileOutputStream(chooser.getSelectedFile())) {
                    fos.write(data);
                }
                JOptionPane.showMessageDialog(this, "Excel exporté avec succès !");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
