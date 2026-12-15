package com.gestionpresences.service;

import com.gestionpresences.model.FichePresence;
import com.gestionpresences.model.LignePresence;
import com.gestionpresences.model.StatutPresence;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;

/**
 * Export d'une fiche de presence en PDF et en Excel.
 * Mise en page sobre, reprise de l'application : en-tete de tableau gris clair,
 * lignes separees par un trait fin, statut ecrit en vert, absents en rouge fonce et en gras.
 */
public class ExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String ETABLISSEMENT = "ESATIC - École Supérieure Africaine des TIC";

    // Couleurs de l'application (css/style.css)
    private static final Color TEXTE = new Color(0x1F, 0x2A, 0x2D);
    private static final Color SECONDAIRE = new Color(0x56, 0x6B, 0x6F);
    private static final Color BORDURE = new Color(0xE1, 0xE7, 0xE9);
    private static final Color FOND_ENTETE = new Color(0xF4, 0xF6, 0xF7);
    private static final Color PRESENT = new Color(0x1E, 0x7E, 0x43);
    private static final Color ABSENT = new Color(0xB8, 0x37, 0x2B);

    public byte[] exportPDF(FichePresence fiche) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 45, 45);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font etablissement = new Font(Font.HELVETICA, 9, Font.NORMAL, SECONDAIRE);
            Font titre = new Font(Font.HELVETICA, 16, Font.BOLD, TEXTE);
            Font libelle = new Font(Font.HELVETICA, 8, Font.NORMAL, SECONDAIRE);
            Font valeur = new Font(Font.HELVETICA, 10, Font.BOLD, TEXTE);
            Font entete = new Font(Font.HELVETICA, 8, Font.BOLD, SECONDAIRE);
            Font normal = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, TEXTE);
            Font discret = new Font(Font.HELVETICA, 8, Font.NORMAL, SECONDAIRE);

            // En-tete : logo ESATIC, nom de l'etablissement, titre
            PdfPTable bandeau = new PdfPTable(new float[]{6, 94});
            bandeau.setWidthPercentage(100);
            PdfPCell logo = sansBordure(new PdfPCell());
            Image marque = logo();
            if (marque != null) {
                marque.scaleToFit(18, 23);
                logo.addElement(marque);
            }
            logo.setVerticalAlignment(Element.ALIGN_MIDDLE);
            bandeau.addCell(logo);
            PdfPCell nom = sansBordure(new PdfPCell(new Phrase(ETABLISSEMENT, etablissement)));
            nom.setVerticalAlignment(Element.ALIGN_MIDDLE);
            bandeau.addCell(nom);
            document.add(bandeau);

            Paragraph p = new Paragraph("Fiche de présence", titre);
            p.setSpacingBefore(14);
            p.setSpacingAfter(12);
            document.add(p);

            // Informations de la seance sur une ligne de quatre colonnes
            PdfPTable infos = new PdfPTable(4);
            infos.setWidthPercentage(100);
            String[][] champs = {
                    {"Classe", fiche.getClasseNom()},
                    {"Matière", fiche.getMatiereNom()},
                    {"Enseignant", fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom()},
                    {"Date et heure", fiche.getDateHeure().format(DATE_FORMAT)}};
            for (String[] c : champs) {
                PdfPCell cell = sansBordure(new PdfPCell());
                cell.addElement(new Paragraph(c[0], libelle));
                cell.addElement(new Paragraph(c[1], valeur));
                cell.setPaddingBottom(10);
                cell.setBorder(Rectangle.BOTTOM);
                cell.setBorderColor(BORDURE);
                infos.addCell(cell);
            }
            infos.setSpacingAfter(16);
            document.add(infos);

            // Liste des etudiants
            PdfPTable table = new PdfPTable(new float[]{7, 26, 32, 21, 14});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);
            for (String h : new String[]{"N°", "Nom", "Prénom", "Matricule", "Statut"}) {
                PdfPCell cell = ligne(new PdfPCell(new Phrase(h, entete)));
                cell.setBackgroundColor(FOND_ENTETE);
                cell.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
                table.addCell(cell);
            }
            int i = 1;
            for (LignePresence l : fiche.getLignesPresence()) {
                table.addCell(ligne(new PdfPCell(new Phrase(String.valueOf(i++), normal))));
                table.addCell(ligne(new PdfPCell(new Phrase(l.getEtudiantNom(), normal))));
                table.addCell(ligne(new PdfPCell(new Phrase(l.getEtudiantPrenom(), normal))));
                table.addCell(ligne(new PdfPCell(new Phrase(l.getNumeroMatricule(), normal))));
                boolean present = l.getStatut() == StatutPresence.PRESENT;
                Font statut = new Font(Font.HELVETICA, 9.5f, present ? Font.NORMAL : Font.BOLD, present ? PRESENT : ABSENT);
                table.addCell(ligne(new PdfPCell(new Phrase(l.getStatut().getLibelle(), statut))));
            }
            document.add(table);

            // Total et signature
            Paragraph total = new Paragraph();
            total.setSpacingBefore(12);
            total.add(new Chunk("Présents : ", normal));
            total.add(new Chunk(fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants(), valeur));
            total.add(new Chunk("     Absents : ", normal));
            total.add(new Chunk(String.valueOf(fiche.getTotalEtudiants() - fiche.getNombrePresents()), valeur));
            document.add(total);

            Paragraph signature = new Paragraph("Signature de l'enseignant : ______________________________", discret);
            signature.setSpacingBefore(28);
            document.add(signature);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    private static PdfPCell sansBordure(PdfPCell cell) {
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(0);
        return cell;
    }

    /** Cellule de tableau : un trait fin en bas, comme les tableaux de l'application. */
    private static PdfPCell ligne(PdfPCell cell) {
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BORDURE);
        cell.setBorderWidth(0.6f);
        cell.setPaddingTop(4);
        cell.setPaddingBottom(5);
        cell.setPaddingLeft(6);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private static Image logo() {
        try (InputStream in = ExportService.class.getResourceAsStream("/images/logo-esatic-mark.png")) {
            return in == null ? null : Image.getInstance(in.readAllBytes());
        } catch (Exception e) {
            return null; // le logo est decoratif : la fiche reste exportee sans lui
        }
    }

    public byte[] exportExcel(FichePresence fiche) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Fiche de présence");

            XSSFCellStyle etablissement = style(workbook, 9, false, SECONDAIRE);
            XSSFCellStyle titre = style(workbook, 14, true, TEXTE);
            XSSFCellStyle libelle = style(workbook, 9, false, SECONDAIRE);
            XSSFCellStyle valeur = style(workbook, 10, true, TEXTE);

            XSSFCellStyle entete = style(workbook, 9, true, SECONDAIRE);
            entete.setFillForegroundColor(new XSSFColor(FOND_ENTETE, null));
            entete.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            bordureBas(entete);
            entete.setBorderTop(BorderStyle.THIN);
            entete.setTopBorderColor(new XSSFColor(BORDURE, null));

            XSSFCellStyle normal = style(workbook, 10, false, TEXTE);
            bordureBas(normal);
            XSSFCellStyle numero = style(workbook, 10, false, TEXTE);
            numero.setAlignment(HorizontalAlignment.LEFT);
            bordureBas(numero);
            XSSFCellStyle present = style(workbook, 10, false, PRESENT);
            bordureBas(present);
            XSSFCellStyle absent = style(workbook, 10, true, ABSENT);
            bordureBas(absent);

            cellule(sheet, 0, 0, ETABLISSEMENT, etablissement);
            cellule(sheet, 1, 0, "Fiche de présence", titre);
            sheet.getRow(1).setHeightInPoints(24);

            String[][] champs = {
                    {"Classe", fiche.getClasseNom()},
                    {"Matière", fiche.getMatiereNom()},
                    {"Enseignant", fiche.getEnseignantPrenom() + " " + fiche.getEnseignantNom()},
                    {"Date et heure", fiche.getDateHeure().format(DATE_FORMAT)}};
            for (int k = 0; k < champs.length; k++) {
                cellule(sheet, 3 + k, 0, champs[k][0], libelle);
                cellule(sheet, 3 + k, 1, champs[k][1], valeur);
            }

            int r = 8;
            String[] titres = {"N°", "Nom", "Prénom", "Matricule", "Statut"};
            for (int c = 0; c < titres.length; c++) cellule(sheet, r, c, titres[c], entete);
            sheet.getRow(r).setHeightInPoints(20);
            sheet.createFreezePane(0, r + 1);

            int num = 1;
            for (LignePresence l : fiche.getLignesPresence()) {
                r++;
                Cell n = ligneExcel(sheet, r).createCell(0);
                n.setCellValue(num++);
                n.setCellStyle(numero);
                cellule(sheet, r, 1, l.getEtudiantNom(), normal);
                cellule(sheet, r, 2, l.getEtudiantPrenom(), normal);
                cellule(sheet, r, 3, l.getNumeroMatricule(), normal);
                cellule(sheet, r, 4, l.getStatut().getLibelle(),
                        l.getStatut() == StatutPresence.PRESENT ? present : absent);
            }

            r += 2;
            cellule(sheet, r, 0, "Présents", libelle);
            cellule(sheet, r, 1, fiche.getNombrePresents() + " / " + fiche.getTotalEtudiants(), valeur);
            cellule(sheet, r + 1, 0, "Absents", libelle);
            cellule(sheet, r + 1, 1, String.valueOf(fiche.getTotalEtudiants() - fiche.getNombrePresents()), valeur);

            int[] largeurs = {14, 22, 30, 20, 12};
            for (int c = 0; c < largeurs.length; c++) sheet.setColumnWidth(c, largeurs[c] * 256);
            // impression : toute la largeur sur une page A4
            sheet.setFitToPage(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 0);
            sheet.getPrintSetup().setPaperSize(org.apache.poi.ss.usermodel.PrintSetup.A4_PAPERSIZE);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du fichier Excel", e);
        }
    }

    private static XSSFCellStyle style(XSSFWorkbook wb, int taille, boolean gras, Color couleur) {
        XSSFFont font = wb.createFont();
        font.setFontName("Calibri");
        font.setFontHeightInPoints((short) taille);
        font.setBold(gras);
        font.setColor(new XSSFColor(couleur, null));
        XSSFCellStyle s = wb.createCellStyle();
        s.setFont(font);
        return s;
    }

    private static void bordureBas(XSSFCellStyle s) {
        s.setBorderBottom(BorderStyle.THIN);
        s.setBottomBorderColor(new XSSFColor(BORDURE, null));
    }

    private static Row ligneExcel(Sheet sheet, int r) {
        Row row = sheet.getRow(r);
        return row != null ? row : sheet.createRow(r);
    }

    private static void cellule(Sheet sheet, int r, int c, String texte, XSSFCellStyle style) {
        Cell cell = ligneExcel(sheet, r).createCell(c);
        cell.setCellValue(texte);
        cell.setCellStyle(style);
    }
}
