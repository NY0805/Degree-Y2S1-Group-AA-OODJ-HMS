/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.awt.Color;
import java.awt.Component;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;
import util.SearchFunction;
import util.TableLoader;
import util.Validator;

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
    
    public String getShiftHours() {
        return shiftHours;
    }
    
    public String getShiftScheduleDate() {
        return shiftScheduleDate;
    }
    
    public JLabel getWeekChooser() {
        return weekChooser;
    }
    
    public String[] getData() {
        return new String[] {this.getShiftId(), this.getShiftType(), this.getShiftDepartment(), 
            this.getShiftDoctorId(), this.getShiftDoctorAssigned(), this.getShiftHours(), this.getShiftScheduleDate()};
    }
        
    //setter
    public void setOriginalData(String[] data) {
        if (data != null) {
             this.id = data[0];
             this.shiftType = data[1];
             this.shiftDepartment =  data[2];
             this.shiftDoctorId = data[3];
             this.shiftDoctorAssigned = data[4];
             this.shiftHours = data[5];
             this.shiftScheduleDate = data[6];
        }
    }
    
    //methods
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
    
    public void shiftDoctorComboBox(boolean isExport, boolean forShiftTable, JComboBox cb_add_shift_doctor_assigned, String currentManagerId) throws IOException {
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
                        if (forShiftTable) {
                            doctors.add(doctorRow[1]);
                        } else {
                            doctors.add(doctorRow[0] + " - " + doctorRow[1]);
                        }
                    }
                }
            }
        }
        
        for (String doctor : doctors) {
            cb_add_shift_doctor_assigned.addItem(doctor);
        }
    }
    
    public String selectTableRowToDisplay(JComboBox cbShiftType, JLabel lbWorkingHour, JSpinner shiftScheduleDate, 
            JLabel modifyShiftDepartment, JComboBox cbModifyShiftDoctorAssigned, JButton btnSaveModifyShift, JButton btnDeleteShift) {
        try {
            SearchFunction selectedShift = new SearchFunction(FilePath.SHIFT_ROSTER.get(), shiftRosterTable);                        
            String[] shift = selectedShift.searchShiftTableDataById();

            if (shift != null) {
                setOriginalData(shift);

                cbShiftType.setSelectedItem(getShiftType());
                lbWorkingHour.setText(getShiftHours().replace("–", "-"));
                SimpleDateFormat scheduleDateFormat = new SimpleDateFormat("dd/MM/yyyy, EEEE");
                Date scheduleDate = scheduleDateFormat.parse(getShiftScheduleDate());                        
                shiftScheduleDate.setValue(scheduleDate);
                modifyShiftDepartment.setText(getShiftDepartment());
                cbModifyShiftDoctorAssigned.setSelectedItem(getShiftDoctorId() + " - " + getShiftDoctorAssigned());

                boolean shiftStarted = Validator.validateShiftTypeTime(getShiftScheduleDate(), getShiftType());
                btnSaveModifyShift.setEnabled(shiftStarted);
                btnDeleteShift.setEnabled(shiftStarted);
            }
        } catch (IOException | ParseException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        
        return getShiftId();
    }
    
    public void updateInfo(JComboBox cbAddShiftDoctorAssigned, JLabel lbAddShiftDepartment,
            JComboBox cbModifyShiftDoctorAssigned, JLabel lbModifyShiftDepartment) {
        //update doctor's department based on doctor selection - Add Shift Dialog
        cbAddShiftDoctorAssigned.addActionListener(e -> {
            try {
                ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
                ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
                for (String[] doctor : doctorList) {
                    String selectedDoctor = cbAddShiftDoctorAssigned.getSelectedItem().toString();
                    if (selectedDoctor.equals("Select Doctor")) {
                        lbAddShiftDepartment.setText("-");
                    } else {
                        if (doctor[1].equals(selectedDoctor.split("-")[1].trim())) {
                            for (String[] dpt : departments) {
                                if (doctor[2].equals(dpt[0])) {
                                    lbAddShiftDepartment.setText(dpt[1]);
                                    break;
                                }
                            }
                            
                        }
                    }
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        });
        
        //update doctor's department based on doctor selection - Modify Shift Panel
        cbModifyShiftDoctorAssigned.addActionListener(e -> {
            try {
                ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
                ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
                for (String[] doctor : doctorList) {
                    String selectedDoctor = cbModifyShiftDoctorAssigned.getSelectedItem().toString();
                    if (selectedDoctor.equals("Select Doctor")) {
                        lbModifyShiftDepartment.setText("-");
                    } else {
                        if (doctor[1].equals(selectedDoctor.split("-")[1].trim())) {
                            for (String[] dpt : departments) {
                                if (doctor[2].equals(dpt[0])) {
                                    lbModifyShiftDepartment.setText(dpt[1]);
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        });
    }
}
