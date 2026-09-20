/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import handler.FinanceHandler;
import java.awt.Desktop;
import javax.swing.JOptionPane;

/**
 * Exports the finance ledger (income/expenses with categories) + totals as a PDF.
 * Usage: new FinanceExporter("file.pdf").createPdf();  if true -> exportFinancePdf("title");
 */
public class FinanceExporter extends Exporter {

    public FinanceExporter(String filename) {
        super(filename);
    }

    public void exportFinancePdf(String title) throws Exception {
        if (document == null) {
            return; // save dialog was cancelled — nothing to export
        }

        addTitle(title);

        Paragraph totals = new Paragraph(
                "Total Income: RM " + String.format("%,.2f", FinanceHandler.getTotalIncome())
              + "   |   Total Expenses: RM " + String.format("%,.2f", FinanceHandler.getTotalExpenses()));
        totals.setBold();
        document.add(totals);
        document.add(new Paragraph(" "));

        Table table = new Table(6);
        table.setWidth(UnitValue.createPercentValue(100));
        String[] headers = {"Transaction ID", "Type", "Category", "Description", "Amount (RM)", "Date"};
        DeviceRgb headerColor = new DeviceRgb(70, 179, 156);
        for (String h : headers) {
            table.addHeaderCell(new Cell().add(new Paragraph(h).setBold())
                    .setBackgroundColor(headerColor).setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.CENTER));
        }
        int i = 0;
        for (String[] rec : FinanceHandler.getAllTransactions()) {
            DeviceRgb rowColor = (i++ % 2 == 0) ? new DeviceRgb(245, 248, 247) : new DeviceRgb(230, 240, 236);
            for (String val : new String[]{rec[0], rec[1], rec[2], rec[3], rec[4], rec[5]}) {
                table.addCell(new Cell().add(new Paragraph(val)).setBackgroundColor(rowColor).setPadding(5));
            }
        }
        document.add(table);
        document.close(); // flush the PDF

        JOptionPane.showMessageDialog(null, "PDF exported successfully!");
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(selectedFile);
            }
        } catch (Exception e) {
            // no PDF reader installed — the file is still saved, ignore
        }
    }
}