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
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JOptionPane;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class ShiftExporter extends Exporter {
    
    public ShiftExporter(Document document) {
        super(document);
    }
    
    public void createShiftPdf(String currentManagerId, String department, String doctor, String shiftType, LocalDate startDate, LocalDate endDate) {
        addTitle("Shift Roster");
        
        Table table = new Table(6);
        table.setWidth(UnitValue.createPercentValue(100));  //ensure table width expand to fit page margin

        String[] headers = {"Shift ID", "Shift Type", "Department", "Doctor", "Date", "Working Hours"};
        DeviceRgb headerColor = new DeviceRgb(70, 179, 156);
        for (String header : headers) {
            table.addHeaderCell(
                new Cell()
                    .add(new Paragraph(header).setBold())
                    .setBackgroundColor(headerColor)
                    .setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.CENTER)
            );
        }
        
        try {
            ArrayList<String[]> shifts = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            ArrayList<String> managedDoctors = new ArrayList<>();
            for (String[] doc : doctors) {
                if (doc[5].equals(currentManagerId)) {
                    managedDoctors.add(doc[1]);
                }
            }
            
            ArrayList<String[]> filteredShift = new ArrayList<>();
            for (String[] shift : shifts) {
                LocalDate shiftDate = LocalDate.parse(shift[5], DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH));
                if (shiftDate.isBefore(startDate) || shiftDate.isAfter(endDate)) {
                    continue;
                }
                if (!managedDoctors.contains(shift[3])) {
                    continue;
                }
                if (!department.equals("All Department") && !shift[2].equals(department)) {
                    continue;
                }
                if (!doctor.equals("All Doctor") && !shift[3].equals(doctor)) {
                    continue;
                }
                if (!shiftType.equals("All Shift Type") && !shift[1].equals(shiftType)) {
                    continue;
                }
                filteredShift.add(shift);
            }
            if (filteredShift.isEmpty()) {
                int result = JOptionPane.showConfirmDialog(null, "No shift data found. Do you want to continue export? ", "Export shift", JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Add filtered shift data
            for (int i = 0; i < filteredShift.size(); i++) {
                String[] row = filteredShift.get(i);
                //i % 2 == 0 is to check current row is odd or even
                DeviceRgb rowColor = i % 2 == 0 ? new DeviceRgb(245, 248, 247) : new DeviceRgb(230, 240, 236);

                //create temporary list for values that want to show
                for (String value : new String[]{row[0], row[3], row[2], row[1], row[5], row[4]}) {
                    table.addCell(new Cell()           //create new cell
                        .add(new Paragraph(value))     //put text inside the cell
                        .setBackgroundColor(rowColor)  //set row color according to odd or even
                        .setPadding(5)
                    );
                }
            }
            document.add(table);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
