/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import model.FilePath;
import util.FileManager;
import util.TableLoader;

/**
 *
 * @author user
 */
public class ShiftRoster {
    private String id, shiftType, shiftDepartment, shiftDoctorAssigned, shiftHours, shiftScheduleDate;
    private String[] headers = {"Shift ID", "Shift Type", "Department", "Doctor Assigned", "Working Hours", "Schedule Date"};
    private String shiftRosterFile = FilePath.SHIFT_ROSTER.get();
    
    public void addShift(String id, String[] shiftData) throws IOException {
        FileManager writeShiftFile = new FileManager();
        writeShiftFile.updateData(false, id, headers, shiftData, shiftRosterFile, null, "Shift added successfully!"); 
    }
    
    public void updateShift(String id, String[] shiftData) throws IOException {
        FileManager updateShiftFile = new FileManager();
        updateShiftFile.updateData(true, id, headers, shiftData, shiftRosterFile, "Shift updated successfully!", null);    
    }
    
    public void goToPreviousWeek(LocalDate currentWeekStart, LocalDate currentWeekEnd, JTable table) {
        TableLoader prevShiftTable = new TableLoader(shiftRosterFile, table);
        try {
            prevShiftTable.loadShiftToTable(currentWeekStart, currentWeekEnd);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public void goToNextWeek(LocalDate currentWeekStart, LocalDate currentWeekEnd, JTable table) {
        TableLoader nextShiftTable = new TableLoader(shiftRosterFile, table);
        try {
            nextShiftTable.loadShiftToTable(currentWeekStart, currentWeekEnd);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public static void updateWeekDisplay(JLabel label, LocalDate weekStart) {

        LocalDate weekEnd = weekStart.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
        label.setText("Week " + weekStart.format(formatter) + "–" + weekEnd.format(formatter));
    }
    
}
