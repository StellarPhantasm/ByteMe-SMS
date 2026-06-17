package util;

import database.DBConnection;
import javafx.scene.control.Alert;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.util.JRSaver;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class ReportExportUtil {

    private static final String JRXML_PATH = "src/reports/ReportCard.jrxml";
    private static final String PDF_DIR    = "pdfs";
    private static final String JASPER_DIR = "jasper";

    public static void exportReportCard(String studentId, String studentName,
                                        String course, String year, String section) {
        try {
            // 1️ Locate JRXML
            File jrxmlFile = new File(JRXML_PATH);
            if (!jrxmlFile.exists()) {
                ValidationUtil.showAlert(Alert.AlertType.ERROR, "Error",
                        "ReportCard.jrxml not found. Expected it at:\n" + jrxmlFile.getAbsolutePath());
                return;
            }

            // 2️ Load & compile JRXML
            JasperDesign jasperDesign = JRXmlLoader.load(jrxmlFile.getAbsolutePath());
            JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

            // 3️ Save compiled .jasper
            File jasperDir = new File(JASPER_DIR);
            if (!jasperDir.exists()) jasperDir.mkdirs();
            String jasperFilePath = JASPER_DIR + "/ReportCard_" + studentId + ".jasper";
            JRSaver.saveObject(jasperReport, jasperFilePath);
            System.out.println("Compiled .jasper saved at: " + jasperFilePath);

            // 4️ Parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("studentId", studentId);
            parameters.put("studentName", studentName);
            parameters.put("course", course);
            parameters.put("year", year);
            parameters.put("section", section);

            // 5️ Fill Jasper (for Studio compatibility, not for PDF export)
            try (Connection con = DBConnection.getConnection()) {
                JasperFillManager.fillReport(jasperReport, parameters, con);
            }

         // 6️ Generate PDF manually with iText 5
            File pdfDir = new File(PDF_DIR);
            if (!pdfDir.exists()) pdfDir.mkdirs();
            String pdfPath = PDF_DIR + "/ReportCard_" + studentId + ".pdf";

            Document doc = new Document(PageSize.A4, 40, 40, 40, 40); // add margins
            PdfWriter.getInstance(doc, new FileOutputStream(pdfPath));
            doc.open();

            // Title
            Paragraph title = new Paragraph("STUDENT REPORT CARD",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK));
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(Chunk.NEWLINE);

            // Student info block
            Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
            doc.add(new Paragraph("Student Name: " + studentName, infoFont));
            doc.add(new Paragraph("Student ID: " + studentId, infoFont));
            doc.add(new Paragraph("Course: " + course, infoFont));
            doc.add(new Paragraph("Year: " + year, infoFont));
            doc.add(new Paragraph("Section: " + section, infoFont));
            doc.add(Chunk.NEWLINE);

            // Table with styled header
            PdfPTable table = new PdfPTable(new float[]{1f, 2f, 4f, 2f, 2f});
            table.setWidthPercentage(100);

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
            BaseColor darkRed = new BaseColor(139, 0, 0);

            // Helper to create header cells
            String[] headers = {"#", "Subject ID", "Subject Name", "Grade", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(darkRed);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            // Query DB manually
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT sub.code, sub.name, g.percentage, g.status " +
                     "FROM subjects sub LEFT JOIN grades g " +
                     "ON TRIM(sub.code)=TRIM(g.subject_code) " +
                     "AND TRIM(g.student_id)=? ORDER BY sub.code ASC")) {
                ps.setString(1, studentId);
                ResultSet rs = ps.executeQuery();
                int rowNum = 1;
                Font rowFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);

                while (rs.next()) {
                    table.addCell(new Phrase(String.valueOf(rowNum++), rowFont));
                    table.addCell(new Phrase(rs.getString("code"), rowFont));
                    table.addCell(new Phrase(rs.getString("name"), rowFont));
                    String grade = rs.getString("percentage");
                    table.addCell(new Phrase((grade == null || grade.equals("0.0")) ? "INC" : grade, rowFont));
                    table.addCell(new Phrase(rs.getString("status"), rowFont));
                }
            }

            doc.add(table);
            doc.close();

            System.out.println("PDF exported to: " + pdfPath);
            Desktop.getDesktop().open(new File(pdfPath));

        } catch (Exception e) {
            e.printStackTrace();
            ValidationUtil.showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to generate report card: " + e.getMessage());
        }
    }
}
