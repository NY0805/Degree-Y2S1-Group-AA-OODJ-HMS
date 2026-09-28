/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import model.ShiftRoster;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JOptionPane;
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
    
    //int... selectedCOlumns = int[] selectedColumns
    //int... can directly write integer as parameters, while int[] need to declare new int[]
    //userRole can be null, just use in appointment table and leave request table
    //GENERAL
    public void loadDataToTable(String userRole, int... selectedColumns) throws IOException { 
        ArrayList<String[]> dataList = readFile(filepath);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0); // remove all existing row

        for (String[] row : dataList) {
            
            if (userRole != null && !row[1].equalsIgnoreCase(userRole)) {
                continue;
            }
                        
            String[] selectedRow = new String[selectedColumns.length];

            for (int i = 0; i < selectedColumns.length; i++) {
                //for manager leave request table
                if (selectedColumns[i] == -1) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    LocalDate startDate = LocalDate.parse(row[5], formatter);
                    LocalDate endDate = LocalDate.parse(row[6], formatter);

                    selectedRow[i] = String.valueOf(ChronoUnit.DAYS.between(startDate, endDate) + 1);
                } else if (selectedColumns[i] < row.length) {
                    selectedRow[i] = row[selectedColumns[i]];
                }                
            }
            model.addRow(selectedRow);
        }
    }
    
    //DEPARTMENT modify_dialog doctor list
    public void loadDoctorToTable(String departmentId, String currentManagerId, int... selectedColumns) throws IOException { 
        ArrayList<String[]> userList = readFile(filepath);
        ArrayList<String[]> doctorList = readFile(FilePath.DOCTOR.get());
        
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        
        for (String[] doctor : doctorList) {
            if (doctor[2].equalsIgnoreCase(departmentId)) {
                for (String[] user : userList) {                    
                    if (doctor[0].equals(user[0])) {
                        String[] selectedRow = new String[selectedColumns.length];
                        for (int i = 0; i < selectedColumns.length; i++) {
                            if (selectedColumns[i] < user.length) {
                                selectedRow[i] = user[selectedColumns[i]];
                            }
                        }
                        model.addRow(selectedRow);
                    }
                }
            }
        }
    }
    
    //ADMIN GENERATE INVOICE DIALOG
    public void loadInvoiceTable(String patientID) {
        try {
            ArrayList<String[]> invoices = FileManager.readFile(FilePath.INVOICE.get());
            DefaultTableModel model = (DefaultTableModel) table.getModel();

            model.setRowCount(0);

            for (String[] invoice : invoices) {

                LocalDate invoiceDate = LocalDate.parse(invoice[6]);
                if (invoice[1].equals(patientID) && invoiceDate.isBefore(LocalDate.now()) && invoice[8].equals("Pending")) {
                    String[] selectedRow = {invoice[0], invoice[4], invoice[5]
                    };

                    model.addRow(selectedRow);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error loading invoice items: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //SHIFT ROSTER
    public LocalDate[] loadShiftToTable(LocalDate currentWeekStart, LocalDate currentWeekEnd, 
            ShiftRoster shiftRosterObj, boolean initialLoad, String currentManagerId) throws IOException {
                
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
        ArrayList<String[]> shiftRosterList = FileManager.readFile(filepath);
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String> doctorAssigned = new ArrayList<>();
        
        //get doctors managed by current manager
        for (String[] doctor : doctorList) {
            if (doctor[5].equals(currentManagerId)) {
                doctorAssigned.add(doctor[1]);
            }
        }
        
        LocalDate latestWeekStart = null;
        
        if (initialLoad) {
            boolean currentWeekHasData = false;

            for (String[] shift : shiftRosterList) {
                //load only current managed doctor shift
                String employee = shift[4];
                if (!doctorAssigned.contains(employee)) {
                    continue;
                }                
                LocalDate scheduleDate = LocalDate.parse(shift[6], dateFormatter);
                
                //adjust the day of week start based on schedule date
                //if schedule date is Sunday itself, weekstart set to that date, else. set find the Sunday that contain the schedule date
                LocalDate weekStart = scheduleDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

                //find latest week with data
                if (latestWeekStart == null || weekStart.isAfter(latestWeekStart)) {
                    latestWeekStart = weekStart;
                }

                //check whether current week has data
                if (!scheduleDate.isBefore(currentWeekStart) && !scheduleDate.isAfter(currentWeekEnd)) {
                    currentWeekHasData = true;
                }
            }

            //if current week has no data, move to latest week that has data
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
            //System.out.println(shift[5]);
            String employee = shift[4];

            if (!doctorAssigned.contains(employee)) {
                continue;
            }
        
            LocalDate scheduleDate = LocalDate.parse(shift[6], dateFormatter);
            
            //skip records outside the selected week
            if (scheduleDate.isBefore(currentWeekStart) || scheduleDate.isAfter(currentWeekEnd)) {
                continue;
            }
            
            String id = shift[0];
            String department = shift[2];
            String hours;
            
            if (shift[5].equals("-")) {
                hours = "LEAVE";
            } else {
                hours = shift[5];
            }
            
            String day = shift[6].split(", ")[1].trim();

            int row = model.getRowCount();
            model.addRow(new String[]{employee, department, "", "", "", "", "", "", "", id});
            
            //convert day into column index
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
                model.setValueAt(hours, row, getDay);  //value, row index, column index
            }
        }
        return new LocalDate[] {currentWeekStart, currentWeekEnd}; //return current week for initial load
    }

    public void loadLeaveRequestToTable(String userId, int... selectedColumns) throws IOException {
        ArrayList<String[]> dataList = readFile(filepath);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] row : dataList) {

            String[] applicant = row[1].split(" - ", 2);

            String id = applicant[0].trim();
            String name = applicant.length > 1
                    ? applicant[1].trim()
                    : "";

            if (userId != null && !id.equalsIgnoreCase(userId)) {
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
    
    public void loadDataToTable(ArrayList<String[]> dataList){
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        
        for(String[] row : dataList){
            model.addRow(row);
        }
    }
    
    public void loadVitalSignsToTable(String patientId) {
        try {
            ArrayList<String[]> data = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
            
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);

            for (String[] row : data) {
                if (row.length >= 7) {
                    if (row[2].trim().equals(patientId.trim())) {
                        model.addRow(new Object[]{
                            row[3], 
                            row[4], 
                            row[5], 
                            row[6]  
                        });
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void loadAppointmentList(ArrayList<String[]> dataList, int... selectedColumns) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] row : dataList) {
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
