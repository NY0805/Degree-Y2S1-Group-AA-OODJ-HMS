/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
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
import javax.swing.SwingConstants;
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
    private String id, shiftType, shiftDepartment, shiftDoctorAssigned, shiftHours, shiftScheduleDate;
    private String[] headers = {"Shift ID", "Shift Type", "Department", "Doctor Assigned", "Working Hours", "Schedule Date"};
    private String shiftRosterFile = FilePath.SHIFT_ROSTER.get();
    private JTable shiftRosterTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> shiftTableSorter;        
    private JLabel weekChooser;
        
    public ShiftRoster() {
        this.id = "SR000";
        this.shiftType = null;
        this.shiftDepartment = null;
        this.shiftDoctorAssigned = null;
        this.shiftHours = null;
        this.shiftScheduleDate = null;
    }
    
    public ShiftRoster(JTable shiftRosterTable) {
        this.shiftRosterTable = shiftRosterTable;
        
        this.model = (DefaultTableModel) shiftRosterTable.getModel();
        this.shiftTableSorter = new TableRowSorter<>(model);
        shiftRosterTable.setRowSorter(shiftTableSorter);
    }
    
    public JTable getShiftRosterTable() {
        return shiftRosterTable;
    }
    
    public TableRowSorter<DefaultTableModel> getShiftTableSorter() {
        return shiftTableSorter;
    }
    
    public JLabel getWeekChooser() {
        return weekChooser;
    }
    
//    public void setWeekChooser(JLabel weekChooser) {
//        this.weekChooser = weekChooser;
//    }
        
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
            prevShiftTable.loadShiftToTable(currentWeekStart, currentWeekEnd, weekChooser);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public void goToNextWeek(LocalDate currentWeekStart, LocalDate currentWeekEnd, JTable table) {
        TableLoader nextShiftTable = new TableLoader(shiftRosterFile, table);
        try {
            nextShiftTable.loadShiftToTable(currentWeekStart, currentWeekEnd, weekChooser);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public static void updateWeekDisplay(JLabel weekChooser, LocalDate weekStart) {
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
        
        //design table header
        DefaultTableCellRenderer header = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                component.setFont(component.getFont().deriveFont(Font.BOLD));
                component.setBackground(new Color(31, 78, 121));
                component.setForeground(new Color(187, 214, 233));

                return component;
            }
        };
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 25));
        table.getTableHeader().setDefaultRenderer(header);
        
    }
    
}
