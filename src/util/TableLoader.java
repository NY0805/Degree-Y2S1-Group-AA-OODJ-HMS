/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import static util.FileManager.readFile;

/**
 *
 * @author user
 */
public class TableLoader {
    private String filepath;
    private JTable table;
    
    public TableLoader(String filepath, JTable table) {
        this.filepath = filepath;
        this.table = table;
    }
    
    // int... selectedCOlumns = int[] selectedColumns
    // int... can directly write integer as parameters, int[] need to declare new int[]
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
}
