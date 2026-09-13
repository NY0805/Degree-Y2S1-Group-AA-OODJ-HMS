/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import handler.FinanceHandler;

/**
 * Exports the finance ledger (income/expenses with categories) + totals as a PDF.
 */
public class FinanceExporter extends Exporter {

    public FinanceExporter(Document document) {
        super(document);
    }

    public void createFinancePdf() throws Exception {
        addTitle("Hospital Finance Report");

        com.itextpdf.layout.element.Paragraph totals = new com.itextpdf.layout.element.Paragraph(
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
    }
}