/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import Medical_Manager.ShiftRoster;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Predicate;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.FilePath;
import static util.FileManager.readFile;

/**
 *
 * @author user
 */
public class TableLoader {
    private String filepath;
    private JTable table;
    
    public TableLoader(String filepath, JTable tableToLoad) {
        this.filepath = filepath;
        this.table = tableToLoad;
    }
    
    // int... selectedCOlumns = int[] selectedColumns
    // int... can directly write integer as parameters, while int[] need to declare new int[]
    //GENERAL
    public void loadDataToTable(String userRole, int... selectedColumns) throws IOException {  //userRole can be null
        ArrayList<String[]> dataList = readFile(filepath);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0); // remove all existing row

        for (String[] row : dataList) {
            
            if (userRole != null && !row[1].equalsIgnoreCase(userRole)) {
                continue;
            }
                        
            String[] selectedRow = new String[selectedColumns.length];

            for (int i = 0; i < selectedColumns.length; i++) {
                if (selectedColumns[i] < row.length) {
                    selectedRow[i] = row[selectedColumns[i]];
                }                
            }
            model.addRow(selectedRow);
        }
    }
    
//    public void loadDataToTable(String userRole, Predicate<String[]> condition, int... selectedColumns) throws IOException {  //userRole can be null
//        ArrayList<String[]> dataList = readFile(filepath);
//        DefaultTableModel model = (DefaultTableModel) table.getModel();
//        model.setRowCount(0); // remove all existing row
//
//        for (String[] row : dataList) {
//            
//            if (userRole != null && !row[1].equalsIgnoreCase(userRole)) {
//                continue;
//            }
//            
//            if (condition != null && !condition.test(row)) {
//                continue;
//            }
//                        
//            String[] selectedRow = new String[selectedColumns.length];
//
//            for (int i = 0; i < selectedColumns.length; i++) {
//                if (selectedColumns[i] < row.length) {
//                    selectedRow[i] = row[selectedColumns[i]];
//                }                
//            }
//            model.addRow(selectedRow);
//        }
//    }
    
    
    
    
    //DEPARTMENT modify_dialog doctor list
    public void loadDoctorToTable(String department, int... selectedColumns) throws IOException {  //userRole can be null
        ArrayList<String[]> dataList = readFile(filepath);
        ArrayList<String[]> doctorList = readFile(FilePath.DOCTOR.get());
        
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        
        for (String[] doctor : doctorList) {
            if (doctor[2].equalsIgnoreCase(department)) {
                for (String[] row : dataList) {                    
                    if (doctor[0].equals(row[0])) {
                        String[] selectedRow = new String[selectedColumns.length];
                        for (int i = 0; i < selectedColumns.length; i++) {
                            if (selectedColumns[i] < row.length) {
                                selectedRow[i] = row[selectedColumns[i]];
                            }
                        }
                        model.addRow(selectedRow);
                    }
                }
            }
        }
    }
    
    //SHIFT ROSTER
    public LocalDate[] loadShiftToTable(LocalDate currentWeekStart, LocalDate currentWeekEnd, 
            ShiftRoster shiftRosterObj, boolean initialLoad, String currentManagerId) throws IOException {
                
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
        ArrayList<String[]> shiftRosterList = FileManager.readFile(filepath);
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String> doctorAssigned = new ArrayList<>();
        
        for (String[] doctor : doctorList) {
            if (doctor[5].equals(currentManagerId)) {
                doctorAssigned.add(doctor[1]);
            }
        }
        
        LocalDate latestWeekStart = null;
        
        if (initialLoad) {
            boolean currentWeekHasData = false;
            latestWeekStart = null;

            for (String[] shift : shiftRosterList) {
                
                String employee = shift[3];
                if (!doctorAssigned.contains(employee)) {
                    continue;
                }
                

                LocalDate scheduleDate = LocalDate.parse(shift[5], dateFormatter);
                LocalDate weekStart = scheduleDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

                // Find latest week with data
                if (latestWeekStart == null || weekStart.isAfter(latestWeekStart)) {
                    latestWeekStart = weekStart;
                }

                // Check whether current week has data
                if (!scheduleDate.isBefore(currentWeekStart) && !scheduleDate.isAfter(currentWeekEnd)) {
                    currentWeekHasData = true;
                }
            }

            // Current week has no data
            if (!currentWeekHasData && latestWeekStart != null) {
                currentWeekStart = latestWeekStart;
                currentWeekEnd = latestWeekStart.plusDays(6);
            }        
        }

        //update the week label
        shiftRosterObj.updateWeekDisplay(currentWeekStart);

        //load data into table
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] shift : shiftRosterList) {
            
            String employee = shift[3];

            if (!doctorAssigned.contains(employee)) {
                continue;
            }
        
            LocalDate scheduleDate = LocalDate.parse(shift[5], dateFormatter);
            
            //skip records outside the selected week
            if (scheduleDate.isBefore(currentWeekStart) || scheduleDate.isAfter(currentWeekEnd)) {
                continue;
            }
            
            String id = shift[0];
            String department = shift[2];
            String hours;
            if (shift[4].equals("-")) {
                hours = "LEAVE";
            } else {
                hours = shift[4];
            }
            String day = shift[5].split(", ")[1].trim();

            int r = -1;
            for (int i = 0; i < model.getRowCount(); i++) {
                
                if (model.getValueAt(i, 0).equals(employee) && model.getValueAt(i, 1).equals(department)) {
                    r = i;
                    break;
                }
            }

            if (r == -1) {
                model.addRow(new String[]{employee, department, "", "", "", "", "", "", "", id});
                r = model.getRowCount() - 1;
            }
            
            int getDay = switch (day) {
                case "Sunday" -> 2;
                case "Monday" -> 3;
                case "Tuesday" -> 4;
                case "Wednesday" -> 5;
                case "Thursday" -> 6;
                case "Friday" -> 7;
                case "Saturday" -> 8;
                default -> -1;
            };

            if (getDay != -1) {
                model.setValueAt(hours, r, getDay);
            }
        }
        return new LocalDate[] {currentWeekStart, currentWeekEnd};
    }
    
}
