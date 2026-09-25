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

    private final String invoiceNo, patientId, date, sst, amount, provider, coverAmount;
    private final String[] invoiceItems;

    public InvoiceExporter(String filename, String invoiceNo, String patientId,
                           String[] invoiceItems, String date, String sst, String amount, String provider, String coverAmount) {
        super(filename);
        this.invoiceNo = invoiceNo;
        this.patientId = patientId;
        this.invoiceItems = invoiceItems;
        this.date = date;
        this.amount = amount;
        this.sst = sst;
        this.provider = provider;
        this.coverAmount = coverAmount;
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
                + "    Generated Date: " + date
                + "    Patient ID: " + patientId));
        document.add(new Paragraph(" "));

        Table t = new Table(2);
        t.setWidth(UnitValue.createPercentValue(100));
        t.addHeaderCell(new Cell().add(new Paragraph("Description").setBold()));
        t.addHeaderCell(new Cell().add(new Paragraph("Amount (RM)").setBold()));
        
        for (String item : invoiceItems) {
            String itemName = item.split(" - ")[0];
            String itemFee = item.split(" - ")[1];
            t.addCell(new Cell().add(new Paragraph(itemName)));
            t.addCell(new Cell().add(new Paragraph(itemFee)));
        }
        
        document.add(t);
        document.add(new Paragraph(" "));
        if (!provider.equals("None")) {
            document.add(new Paragraph("Insurance Provider: " + provider + "    Cover Amount: RM " + coverAmount).setBold());
        }
        document.add(new Paragraph("SST (6%): RM " + sst).setBold());
        document.add(new Paragraph("Total: RM " + amount).setBold());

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