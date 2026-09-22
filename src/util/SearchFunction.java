/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import static util.FileManager.readFile;

/**
 *
 * @author user
 */
public class SearchFunction {
    private String filepath, id;
    private JTable tableName;
    
    public SearchFunction(String filepath, JTable tableName) {
        this.filepath = filepath;
        this.tableName = tableName;
    }
    
    public SearchFunction(String filepath, String id) {
        this.filepath = filepath;
        this.id = id;
    }
    
    public String[] searchDataById() throws IOException {
        ArrayList<String[]> dataList = readFile(filepath);

        for (String[] row : dataList) {
            if (row.length > 0 && row[0].equals(id)) {
                return row;
            }
        }
        return null;
    }

    public String[] searchTableDataById() throws IOException {
        int selectedRow = tableName.getSelectedRow();

        if (selectedRow != -1) {
            Object objId = tableName.getValueAt(selectedRow, 0);

            if (objId != null) {
                id = objId.toString();
                return searchDataById();
            }          
        }      
        return null;
    }
    
    public String[] searchShiftTableDataById() throws IOException {

        int selectedRow = tableName.getSelectedRow();
        int selectedColumn = tableName.getSelectedColumn();

        // No valid selection
        if (selectedRow == -1 || selectedColumn < 2) {
            return null;
        }

        // Get employee and department from the table
        String employee = tableName.getValueAt(selectedRow, 0).toString();
        String department = tableName.getValueAt(selectedRow, 1).toString();

        // Convert table column to day
        String day = switch (selectedColumn) {
            case 2 -> "Sunday";
            case 3 -> "Monday";
            case 4 -> "Tuesday";
            case 5 -> "Wednesday";
            case 6 -> "Thursday";
            case 7 -> "Friday";
            case 8 -> "Saturday";
            default -> null;
        };

        ArrayList<String[]> dataList = readFile(filepath);

        for (String[] row : dataList) {
            String rowDepartment = row[2];
            String rowEmployee = row[4];
            String rowDay = row[6].split(", ")[1].trim();

            if (rowEmployee.equals(employee) && rowDepartment.equals(department) && rowDay.equals(day)) {

                id = row[0];
                return searchDataById();
            }
        }

        return null;
    }
    
    public static void searchBarAutoSearch(JTextField tfSearchBar, TableRowSorter<DefaultTableModel> tableSorter) {
        tfSearchBar.getDocument().addDocumentListener(new DocumentListener() {
            private void search() {
                FilterFunction.setSearchFilter(tfSearchBar, tableSorter);
            }
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });
    }
}
