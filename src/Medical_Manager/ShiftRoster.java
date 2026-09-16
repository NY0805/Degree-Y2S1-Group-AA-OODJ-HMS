/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.awt.Color;
import java.awt.Component;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TreeSet;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;
import util.TableLoader;

/**
 *
 * @author user
 */
public class ShiftRoster {
    private String id, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, shiftHours, shiftScheduleDate;
    private static final String[] headers = {"Shift ID", "Shift Type", "Department", "Doctor ID", "Doctor Assigned", "Working Hours", "Schedule Date"};
    private JTable shiftRosterTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> shiftTableSorter;        
    private JLabel weekChooser;
    private String[] originalData;

    //constructor
    public ShiftRoster(String id, String shiftType, String shiftDepartment, String shiftDoctorId, String shiftDoctorAssigned, String shiftHours, String shiftScheduleDate) {
        this.id = id;
        this.shiftType = shiftType;
        this.shiftDepartment = shiftDepartment;
        this.shiftDoctorId = shiftDoctorId;
        this.shiftDoctorAssigned = shiftDoctorAssigned;
        this.shiftHours = shiftHours;
        this.shiftScheduleDate = shiftScheduleDate;
    }
    
    public ShiftRoster(JTable shiftRosterTable, JLabel weekChooser) {
        this.shiftRosterTable = shiftRosterTable;
        this.weekChooser = weekChooser;
        
        this.model = (DefaultTableModel) shiftRosterTable.getModel();
        this.shiftTableSorter = new TableRowSorter<>(model);
        shiftRosterTable.setRowSorter(shiftTableSorter);
    }
    
    //getter
    public String[] getShiftHeader() {
        return headers;
    }
    
    public JTable getShiftRosterTable() {
        return shiftRosterTable;
    }
    
    public TableRowSorter<DefaultTableModel> getShiftTableSorter() {
        return shiftTableSorter;
    }
    
    public String getShiftId() {
        return id;
    }
    
    public String getShiftType() {
        return shiftType;
    }
    
    public String getShiftDepartment() {
        return shiftDepartment;
    }
    
    public String getShiftDoctorId() {
        return shiftDoctorId;
    }
    
    public String getShiftDoctorAssigned() {
        return shiftDoctorAssigned;
    }
    
    public String getshiftHours() {
        return shiftHours;
    }
    
    public String shiftScheduleDate() {
        return shiftScheduleDate;
    }
    
    public JLabel getWeekChooser() {
        return weekChooser;
    }
    
    public String[] getOriginalData() {
        if (originalData == null) {
            return null;
        }
        return originalData.clone();
    }
        
    //setter
    public void setOriginalData(String[] data) {
        if (data == null) {
            originalData = null;
        } else {
             originalData = data.clone();
        }
    }
    
    //methods
    public String[] shiftArrayList() {
        return new String[] {
            id,
            shiftType,
            shiftDepartment,
            shiftDoctorId,
            shiftDoctorAssigned,
            shiftHours,
            shiftScheduleDate
        };
    }
    
    public void loadCurrentWeek(LocalDate currentWeekStart, LocalDate currentWeekEnd, JTable table, String currentManagerId) {
        TableLoader loadWeekTable = new TableLoader(FilePath.SHIFT_ROSTER.get(), table);
        try {
            loadWeekTable.loadShiftToTable(currentWeekStart, currentWeekEnd, this, false, currentManagerId);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    public void updateWeekDisplay(LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
        weekChooser.setText("Week " + weekStart.format(formatter) + "–" + weekEnd.format(formatter));
    }
    
    public static void designShiftTable(JTable table) {
        //highlight cells that are "LEAVE"
        for (int i = 2; i <= 8; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, 
                        boolean isSelected, boolean hasFocus, int row, int column) {

                    Component cellToRender = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    if (value.equals("LEAVE")) {
                        cellToRender.setBackground(Color.RED);
                        cellToRender.setForeground(Color.WHITE);
                    } else if (isSelected) {
                        cellToRender.setBackground(table.getSelectionBackground());
                        cellToRender.setForeground(table.getSelectionForeground());
                    } else {
                        cellToRender.setBackground(table.getBackground());
                        cellToRender.setForeground(table.getForeground());
                    }
                    return cellToRender;
                    }
            });
        }                
    }
    
    //combobox settings
    public void filterShiftDoctorComboBox(boolean isExport, JComboBox cb_add_shift_doctor_assigned, String currentManagerId) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> userList = FileManager.readFile(FilePath.USER.get());
        TreeSet<String> doctors = new TreeSet<>();

        cb_add_shift_doctor_assigned.removeAllItems();
        if (isExport) {
            cb_add_shift_doctor_assigned.addItem("All Doctor");
        } else {
            cb_add_shift_doctor_assigned.addItem("Select Doctor");
        }
        
        
        for (String[] user : userList) {
            if (user[1].equals("Doctor") && user[9].equals("Active")) {
                for (String[] doctorRow : doctorList) {
                    if (user[0].equals(doctorRow[0]) && !doctorRow[2].trim().equals("-") && doctorRow[5].equals(currentManagerId)) {
                        doctors.add(doctorRow[0] + " - " + doctorRow[1]);
                    }
                }
            }
        }
        
        for (String doctor : doctors) {
            cb_add_shift_doctor_assigned.addItem(doctor);
        }
    }
    
    public boolean checkDuplicateShift(String[] shiftData) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.SHIFT_ROSTER.get());

        for (String[] row : dataList) {
            if (row[1].equals(shiftData[1]) && row[2].equals(shiftData[2]) && 
                    row[3].equals(shiftData[3]) && row[4].equals(shiftData[4]) && row[5].equals(shiftData[5])) {                
                return true;
            }
        }

        return false;
    }
}
