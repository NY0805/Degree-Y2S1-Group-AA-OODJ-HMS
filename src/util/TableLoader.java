/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import Medical_Manager.ShiftRoster;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import static util.FileManager.readFile;

/**
 *
 * @author user
 */
public class TableLoader {
    private String filepath;
    private JTable table;
    //private LocalDate currentWeekStart;
    
    public TableLoader(String filepath, JTable table) {
        this.filepath = filepath;
        this.table = table;
    }
    
    // int... selectedCOlumns = int[] selectedColumns
    // int... can directly write integer as parameters, int[] need to declare new int[]
    //GENERAL
    public void loadDataToTable(int... selectedColumns) throws IOException {
        ArrayList<String[]> dataList = readFile(filepath);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0); // remove all existing row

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
    
    //DEPARTMENT DOCTOR LIST
    public void loadDptDoctorList(int... selectedColumns) throws IOException {
        ArrayList<String[]> dataList = readFile(filepath);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] row : dataList) {
            String id = row[0];
            String doctorName = row[1];
            
            //model.addRow(selectedRow);
        }
    }
    
    //SHIFT ROSTER
    public void loadShiftToTable(LocalDate currentWeekStart, LocalDate currentWeekEnd, JLabel weekChooser) throws IOException {
        
        ShiftRoster.designShiftTable(table);
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
        ArrayList<String[]> dataList = FileManager.readFile(filepath);       
        LocalDate latestWeekStart = null;
        
        for (String[] row : dataList) {
            LocalDate scheduleDate = LocalDate.parse(row[5], dateFormatter);
            LocalDate weekStart = scheduleDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

            if (latestWeekStart == null || weekStart.isAfter(latestWeekStart)) {
                latestWeekStart = weekStart;
            }
        }

        //if current week has no data, use the latest week with data
        boolean currentWeekHasData = false;
        for (String[] row : dataList) {

            LocalDate scheduleDate = LocalDate.parse(row[5], dateFormatter);

            if (!scheduleDate.isBefore(currentWeekStart) && !scheduleDate.isAfter(currentWeekEnd)) {
                currentWeekHasData = true;
                break;
            }
        }

        if (!currentWeekHasData && latestWeekStart != null) {
            currentWeekStart = latestWeekStart;
            currentWeekEnd = currentWeekStart.plusDays(6);
        }

        //update the week label
        ShiftRoster.updateWeekDisplay(weekChooser, currentWeekStart);

        //load data into table
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] row : dataList) {
            LocalDate scheduleDate = LocalDate.parse(row[5], dateFormatter);
            
            //skip records outside the selected week
            if (scheduleDate.isBefore(currentWeekStart) || scheduleDate.isAfter(currentWeekEnd)) {
                continue;
            }
            
            String employee = row[3];
            String department = row[2];
            String hours;
            if (row[4].equals("-")) {
                hours = "LEAVE";
            } else {
                hours = row[4];
            }
            String day = row[5].split(", ")[1].trim();

            int r = -1;
            for (int i = 0; i < model.getRowCount(); i++) {
                
                if (model.getValueAt(i, 0).equals(employee) && model.getValueAt(i, 1).equals(department)) {
                    r = i;
                    break;
                }
            }

            if (r == -1) {
                model.addRow(new String[]{employee, department, "", "", "", "", "", "", ""});
                r = model.getRowCount() - 1;
            }
            
            int getDay;
            switch (day) {
                case "Sunday":
                    getDay = 2;
                    break;

                case "Monday":
                    getDay = 3;
                    break;

                case "Tuesday":
                    getDay = 4;
                    break;

                case "Wednesday":
                    getDay = 5;
                    break;

                case "Thursday":
                    getDay = 6;
                    break;

                case "Friday":
                    getDay = 7;
                    break;

                case "Saturday":
                    getDay = 8;
                    break;

                default:
                    getDay = -1;
                    break;
            };

            if (getDay != -1) {
                model.setValueAt(hours, r, getDay);
            }
        }
    }
    
}
