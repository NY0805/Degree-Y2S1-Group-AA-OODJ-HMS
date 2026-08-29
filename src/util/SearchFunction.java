/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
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
        String day;

        switch (selectedColumn) {
            case 2:
                day = "Sunday";
                break;
            case 3:
                day = "Monday";
                break;
            case 4:
                day = "Tuesday";
                break;
            case 5:
                day = "Wednesday";
                break;
            case 6:
                day = "Thursday";
                break;
            case 7:
                day = "Friday";
                break;
            case 8:
                day = "Saturday";
                break;
            default:
                return null;
        }

        ArrayList<String[]> dataList = readFile(filepath);

        for (String[] row : dataList) {

            String rowDepartment = row[2];
            String rowEmployee = row[3];
            String rowDay = row[5].split(", ")[1].trim();

            if (rowEmployee.equals(employee)
                    && rowDepartment.equals(department)
                    && rowDay.equals(day)) {

                id = row[0];

                return searchDataById();
            }
        }

        return null;
    }
    
    public String[] searchDataById() throws IOException {
        ArrayList<String[]> dataList = readFile(filepath);

        for (String[] row : dataList) {
            if (row[0].equals(id)) {
                return row;
            }
        }
        return null;
    }    
        
    public static void searchAction(JTextField searchTextField, JTable searchTable) {
        DefaultTableModel model = (DefaultTableModel) searchTable.getModel();
        TableRowSorter<DefaultTableModel> displayResult = new TableRowSorter<>(model);
        searchTable.setRowSorter(displayResult);
            
        searchTextField.getDocument().addDocumentListener(new DocumentListener() {
            
            private void search() {
                String result = searchTextField.getText().trim().toLowerCase();
                if (result.isEmpty()) {
                    displayResult.setRowFilter(null);
                } else {
                    displayResult.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(result)));
                }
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
