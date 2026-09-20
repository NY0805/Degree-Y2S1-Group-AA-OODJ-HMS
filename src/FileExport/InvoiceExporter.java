/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.awt.Desktop;
import javax.swing.JOptionPane;

/**
 * Generates a single-transaction payment invoice PDF.
 * Usage: new InvoiceExporter(filename, invoiceNo, patientId, category, description, date, amount)
 *            .createPdf();  if true -> exportInvoicePdf();
 */
public class InvoiceExporter extends Exporter {

    private final String invoiceNo, patientId, category, description, date;
    private final double amount;

    public InvoiceExporter(String filename, String invoiceNo, String patientId,
                           String category, String description, String date, double amount) {
        super(filename);
        this.invoiceNo = invoiceNo;
        this.patientId = patientId;
        this.category = category;
        this.description = description;
        this.date = date;
        this.amount = amount;
    }

    public void exportInvoicePdf() throws Exception {
        if (document == null) {
            return; // save dialog was cancelled
        }

        Paragraph title = new Paragraph("HOSPITAL INVOICE")
                .setBold().setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        document.add(new Paragraph("Invoice No: " + invoiceNo
                + "    Date: " + date
                + "    Patient ID: " + patientId));
        document.add(new Paragraph(" "));

        Table t = new Table(2);
        t.setWidth(UnitValue.createPercentValue(100));
        t.addHeaderCell(new Cell().add(new Paragraph("Description").setBold()));
        t.addHeaderCell(new Cell().add(new Paragraph("Amount (RM)").setBold()));
        t.addCell(new Cell().add(new Paragraph(category + " - " + description)));
        t.addCell(new Cell().add(new Paragraph(String.format("%.2f", amount))));
        document.add(t);

        document.add(new Paragraph("Total: RM " + String.format("%,.2f", amount)).setBold());

        document.close(); // flush the PDF

        JOptionPane.showMessageDialog(null, "Invoice exported successfully!");
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(selectedFile);
            }
        } catch (Exception e) {
            // no PDF reader installed — the file is still saved, ignore
        }
    }
}