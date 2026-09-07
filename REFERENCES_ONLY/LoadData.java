/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REFERENCES_ONLY;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author user
 */
public class LoadData extends FileHandling {
    
    public void loadDataToTable(String filename, JTable table) throws IOException {

        ArrayList<String[]> data = ReadDataFromFile(filename);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int columnCount = model.getColumnCount();
        model.setRowCount(0);

        for (String[] row : data) {
            if (row.length == columnCount) {
                model.addRow(row);
            }
        }
    }
    
    public void loadDataToTable(String filename, JTable table, String transactionType) throws IOException {
        ArrayList<String[]> data = ReadDataFromFile(filename);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int columnCount = model.getColumnCount();
        model.setRowCount(0);

        for (String[] row : data) {
            if (row.length == columnCount + 1 && row[0].equals(transactionType)) {
                model.addRow(Arrays.copyOfRange(row, 1, row.length));
            }
        }
    }
}
