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
import java.awt.Desktop;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JOptionPane;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class ShiftExporter extends Exporter {
    
    public ShiftExporter(String filename) {
        super(filename);
    }
    
    public boolean hasData(String currentManagerId, String shiftType, String doctor, String department, LocalDate startDate, LocalDate endDate) {
        try {
            ArrayList<String[]> shifts = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            ArrayList<String> managedDoctors = new ArrayList<>();
            for (String[] doc : doctors) {
                if (doc[5].equals(currentManagerId)) {
                    managedDoctors.add(doc[0]);
                }
            }
            
            for (String[] shift : shifts) {
                LocalDate shiftDate = LocalDate.parse(shift[6], DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH));
                if (shiftDate.isBefore(startDate) || shiftDate.isAfter(endDate)) {
                    continue;
                }
                if (!managedDoctors.contains(shift[3])) {
                    continue;
                }
                if (!department.equals("All Department") && !shift[2].equals(department)) {
                    continue;
                }
                if (!doctor.equals("All Doctor") && !shift[4].equals(doctor)) {
                    continue;
                }
                if (!shiftType.equals("All Shift Type") && !shift[1].equals(shiftType)) {
                    continue;
                }
                return true;
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
    
    public void createShiftPdf(String currentManagerId, String shiftType, String doctor, String department, LocalDate startDate, LocalDate endDate) {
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
            ArrayList<String> managedDoctorId = new ArrayList<>();
            for (String[] doc : doctors) {
                if (doc[5].equals(currentManagerId)) {
                    managedDoctorId.add(doc[0]);
                }
            }
            
            int rowNumber = 0;
            
            for (String[] shift : shifts) {
                LocalDate shiftDate = LocalDate.parse(shift[6], DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH));
                if (shiftDate.isBefore(startDate) || shiftDate.isAfter(endDate)) {
                    continue;
                }
                if (!managedDoctorId.contains(shift[3])) {
                    continue;
                }
                if (!department.equals("All Department") && !shift[2].equals(department)) {
                    continue;
                }
                if (!doctor.equals("All Doctor") && !shift[4].equals(doctor)) {
                    continue;
                }
                if (!shiftType.equals("All Shift Type") && !shift[1].equals(shiftType)) {
                    continue;
                }
                
                //i % 2 == 0 is to check current row is odd or even
                DeviceRgb rowColor = rowNumber % 2 == 0 ? new DeviceRgb(245, 248, 247) : new DeviceRgb(230, 240, 236);

                String[] values = {shift[0], shift[1], shift[2], shift[4], shift[6], shift[5]};
                for (String value : values) {
                    table.addCell(new Cell()           //create new cell
                        .add(new Paragraph(value))     //put text inside the cell
                        .setBackgroundColor(rowColor)  //set row color according to odd or even
                        .setPadding(5)
                    );
                }
                rowNumber++;
            }
            document.add(table);
            document.close();
            JOptionPane.showMessageDialog(null, "PDF exported successfully!"); 
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(selectedFile);
            }
                    
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
