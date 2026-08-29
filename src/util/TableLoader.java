/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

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
    
    //SHIFT ROSTER
    public void loadShiftToTable(LocalDate currentWeekStart, LocalDate currentWeekEnd) throws IOException {
        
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
        
        //load data into table
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
        ArrayList<String[]> dataList = FileManager.readFile(filepath);
       
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (String[] row : dataList) {
            LocalDate scheduleDate = LocalDate.parse(row[5], dateFormatter);
            
            // Skip records outside the selected week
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
