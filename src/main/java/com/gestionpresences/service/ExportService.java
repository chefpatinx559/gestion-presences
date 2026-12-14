package com.gestionpresences.service;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

public class ExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] exportPDF(FichePresence fiche) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 11, Font.NORMAL);

            Paragraph title = new Paragraph("FICHE DE PRÉSENCE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subTitle = new Paragraph("Établissement d'Enseignement Supérieur", normalFont);
            subTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(subTitle);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Date / Heure : " + fiche.getDateHeure().format(DATE_FORMAT), headerFont));
            document.add(new Paragraph("Enseignant : " + fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom(), normalFont));
            document.add(new Paragraph("Classe : " + fiche.getClasseNom(), normalFont));
            document.add(new Paragraph("Matière : " + fiche.getMatiereNom(), normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{10, 25, 25, 20, 20});
            table.setWidthPercentage(100);

            String[] headers = {"N.", "Nom", "Prénom", "Matricule", "Statut"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(200, 200, 200));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            int i = 1;
            for (LignePresence ligne : fiche.getLignesPresence()) {
                table.addCell(new PdfPCell(new Phrase(String.valueOf(i++), normalFont)));
                table.addCell(new PdfPCell(new Phrase(ligne.getEtudiantNom(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(ligne.getEtudiantPrenom(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(ligne.getNumeroMatricule(), normalFont)));

                PdfPCell statusCell = new PdfPCell(new Phrase(ligne.getStatut().getLibelle(), normalFont));
                if (ligne.getStatut() == StatutPresence.PRESENT) {
                    statusCell.setBackgroundColor(new Color(144, 238, 144));
                } else {
                    statusCell.setBackgroundColor(new Color(255, 99, 71));
                }
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(statusCell);
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total présents : " + fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants(), headerFont));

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

            CellStyle titleStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFontPoi = workbook.createFont();
            headerFontPoi.setBold(true);
            headerStyle.setFont(headerFontPoi);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle greenStyle = workbook.createCellStyle();
            greenStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle redStyle = workbook.createCellStyle();
            redStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            org.apache.poi.ss.usermodel.Row row0 = sheet.createRow(0);
            org.apache.poi.ss.usermodel.Cell cell0 = row0.createCell(0);
            cell0.setCellValue("FICHE DE PRÉSENCE");
            cell0.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            sheet.createRow(2).createCell(0).setCellValue("Date / Heure : " + fiche.getDateHeure().format(DATE_FORMAT));
            sheet.createRow(3).createCell(0).setCellValue("Enseignant : " + fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom());
            sheet.createRow(4).createCell(0).setCellValue("Classe : " + fiche.getClasseNom());
            sheet.createRow(5).createCell(0).setCellValue("Matière : " + fiche.getMatiereNom());

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(7);
            String[] headersExcel = {"N.", "Nom", "Prénom", "N. Matricule", "Statut"};
            for (int i = 0; i < headersExcel.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headersExcel[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 8;
            int num = 1;
            for (LignePresence ligne : fiche.getLignesPresence()) {
                org.apache.poi.ss.usermodel.Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(num++);
                dataRow.createCell(1).setCellValue(ligne.getEtudiantNom());
                dataRow.createCell(2).setCellValue(ligne.getEtudiantPrenom());
                dataRow.createCell(3).setCellValue(ligne.getNumeroMatricule());

                org.apache.poi.ss.usermodel.Cell statusCell = dataRow.createCell(4);
                statusCell.setCellValue(ligne.getStatut().getLibelle());
                if (ligne.getStatut() == StatutPresence.PRESENT) {
                    statusCell.setCellStyle(greenStyle);
                } else {
                    statusCell.setCellStyle(redStyle);
                }
            }

            org.apache.poi.ss.usermodel.Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.createCell(0).setCellValue("Total présents : " + fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants());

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
