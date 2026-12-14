package com.gestionpresences.service;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class ExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] exportPDF(FichePresence fiche) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Title
            Paragraph title = new Paragraph("FICHE DE PRÉSENCE")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("Établissement d'Enseignement Supérieur")
                    .setTextAlignment(TextAlignment.CENTER).setFontSize(12));
            document.add(new Paragraph(" "));

            // Info section
            document.add(new Paragraph("Date / Heure : " + fiche.getDateHeure().format(DATE_FORMAT)).setBold());
            document.add(new Paragraph("Enseignant : " + fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom()));
            document.add(new Paragraph("Classe : " + fiche.getClasseNom()));
            document.add(new Paragraph("Matière : " + fiche.getMatiereNom()));
            document.add(new Paragraph(" "));

            // Table
            Table table = new Table(UnitValue.createPercentArray(new float[]{10, 25, 25, 20, 20}))
                    .useAllAvailableWidth();

            // Headers
            table.addHeaderCell(new Cell().add(new Paragraph("N°").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Nom").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Prénom").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Matricule").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Statut").setBold()));

            int i = 1;
            for (LignePresence ligne : fiche.getLignesPresence()) {
                table.addCell(new Cell().add(new Paragraph(String.valueOf(i++))));
                table.addCell(new Cell().add(new Paragraph(ligne.getEtudiantNom())));
                table.addCell(new Cell().add(new Paragraph(ligne.getEtudiantPrenom())));
                table.addCell(new Cell().add(new Paragraph(ligne.getNumeroMatricule())));

                Cell statusCell = new Cell().add(new Paragraph(ligne.getStatut().name()));
                if (ligne.getStatut() == StatutPresence.PRESENT) {
                    statusCell.setBackgroundColor(ColorConstants.GREEN);
                } else {
                    statusCell.setBackgroundColor(ColorConstants.RED);
                }
                table.addCell(statusCell);
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total présents : " + fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants())
                    .setBold());

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    public byte[] exportExcel(FichePresence fiche) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Fiche de présence");

            // Title style
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Green style
            CellStyle greenStyle = workbook.createCellStyle();
            greenStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Red style
            CellStyle redStyle = workbook.createCellStyle();
            redStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Row 0: Title
            Row row0 = sheet.createRow(0);
            org.apache.poi.ss.usermodel.Cell cell0 = row0.createCell(0);
            cell0.setCellValue("FICHE DE PRÉSENCE");
            cell0.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Row 2-5: Info
            sheet.createRow(2).createCell(0).setCellValue("Date / Heure : " + fiche.getDateHeure().format(DATE_FORMAT));
            sheet.createRow(3).createCell(0).setCellValue("Enseignant : " + fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom());
            sheet.createRow(4).createCell(0).setCellValue("Classe : " + fiche.getClasseNom());
            sheet.createRow(5).createCell(0).setCellValue("Matière : " + fiche.getMatiereNom());

            // Row 7: Headers
            Row headerRow = sheet.createRow(7);
            String[] headers = {"N°", "Nom", "Prénom", "N° Matricule", "Statut"};
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = 8;
            int num = 1;
            for (LignePresence ligne : fiche.getLignesPresence()) {
                Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(num++);
                dataRow.createCell(1).setCellValue(ligne.getEtudiantNom());
                dataRow.createCell(2).setCellValue(ligne.getEtudiantPrenom());
                dataRow.createCell(3).setCellValue(ligne.getNumeroMatricule());

                org.apache.poi.ss.usermodel.Cell statusCell = dataRow.createCell(4);
                statusCell.setCellValue(ligne.getStatut().name());
                if (ligne.getStatut() == StatutPresence.PRESENT) {
                    statusCell.setCellStyle(greenStyle);
                } else {
                    statusCell.setCellStyle(redStyle);
                }
            }

            // Total row
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.createCell(0).setCellValue("Total présents : " + fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants());

            // Auto-size columns
            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            workbook.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du fichier Excel", e);
        }
    }
}
