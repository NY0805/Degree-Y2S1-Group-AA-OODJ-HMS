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
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JCheckBox;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class ReportExporter extends Exporter {
    
    public ReportExporter(String filename) {
        super(filename);
    }
    
    public void createShiftPdf(JCheckBox checkTransactionList, JCheckBox checkRevenueSummary, JCheckBox checkRevenueTrend) throws Exception {
        addTitle("Financial Report Overview");
        
        Table table = new Table(6);
        table.setWidth(UnitValue.createPercentValue(100));  //ensure table width expand to fit page margin

        if (checkTransactionList.isSelected()) {
            FinanceExporter transactionRecords = new FinanceExporter("Financial Report.pdf");
            transactionRecords.createFinancePdf("Transaction Records");
            document.add(table);
        }
        
        if (checkRevenueSummary.isSelected()) {
            
        }
       
            
        document.close();
                    
        
    }
    
}
