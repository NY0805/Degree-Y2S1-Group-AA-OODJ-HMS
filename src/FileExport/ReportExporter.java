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
import handler.ReportHandler;
import java.awt.Desktop;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author user
 */
public class ReportExporter extends Exporter {
    
    public ReportExporter(String filename) {
        super(filename);
    }
    
    public void exportRevenueExpensesPdf(JCheckBox checkTransactionList, JCheckBox checkRevenueSummary, JCheckBox checkRevenueTrend,
            JPanel revenueSummary, JPanel revenueTrend) throws Exception {
        
        addTitle("Financial Report Overview");
        
        if (checkTransactionList.isSelected()) {
            Paragraph totals = new Paragraph(
                "Total Revenue: RM " + String.format("%,.2f", FinanceHandler.getTotalIncome()) +
                "   |   Total Expenses: RM " + String.format("%,.2f", FinanceHandler.getTotalExpenses()));
            totals.setBold();
            totals.setTextAlignment(TextAlignment.CENTER);
            totals.setFontColor(new DeviceRgb(13,59,102));
            document.add(totals);
            document.add(new Paragraph(""));

            document.add(new Paragraph("Transaction Records" + "\n").setBold());
            Table table = new Table(6);
            table.setWidth(UnitValue.createPercentValue(100));
            String[] headers = {"ID", "Type", "Category", "Description", "Amount (RM)", "Date"};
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
            document.add(new Paragraph().setMarginBottom(30));
        }
        
        if (checkRevenueSummary.isSelected()) {
            ReportHandler.revenueSummaryBarChart(revenueSummary, true);
            addPanelToPdf("Income Summary", revenueSummary);
            
            ReportHandler.revenueSummaryBarChart(revenueSummary, false);
            addPanelToPdf("Expenses Summary", revenueSummary);
        }
        
        if (checkRevenueTrend.isSelected()) {
            addPanelToPdf("Monthly Revenue Trend", revenueTrend);
        }
            
        document.close();
        JOptionPane.showMessageDialog(null, "PDF exported successfully!"); 
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(selectedFile);
        }
                    
        
    }
    
    public void exportHospitalMetricsPdf(JLabel todayPatient, JLabel todayAppointment, JPanel monthlyPatinetVisit, JPanel ratingOverview,
            JPanel appointmentStatus, JPanel doctorPerformance, JPanel patientDistribution) throws Exception {
        addTitle("Hospital Metrics Overview");
        
        Paragraph todayInfo = new Paragraph("Today's Patients: " + todayPatient.getText() + 
                        "   |  Today's Appointments: " + todayAppointment.getText());
            todayInfo.setBold();
            todayInfo.setTextAlignment(TextAlignment.CENTER);
            todayInfo.setFontColor(new DeviceRgb(13,59,102));
            document.add(todayInfo);
            document.add(new Paragraph(""));
            
            addPanelToPdf("Montlhy Patient Visit", monthlyPatinetVisit);
            addPanelToPdf("Rating Overview", ratingOverview);
            addPanelToPdf("Appointment Status", appointmentStatus);
            addPanelToPdf("Doctor Performance", doctorPerformance);
            addPanelToPdf("Patient Distribution", patientDistribution);
            
            document.close();
            JOptionPane.showMessageDialog(null, "PDF exported successfully!"); 
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(selectedFile);
            }
    }
    
}
