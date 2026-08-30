/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;
import util.FilterFunction;
import util.SearchFunction;


public class Department {
    private String id, departmentName, departmentDesc, headOfDepartment, location, operatingHours;
    private int totalDoctors;
    private String[] headers = {"Department ID", "Department Name", "Description", "H.O.D", "Location", "Operating Hours", "No. of Doctors"};
    private String departmentFile = FilePath.DEPARTMENT.get();
    private JTable departmentTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> dptTableSorter;
    
    public Department() {
        this.id = "DP000";
        this.departmentName = null;
        this.departmentDesc = null;
        this.headOfDepartment = null;
        this.location = null;
        this.operatingHours = null;
        this.totalDoctors = 0;
    }
    
    public Department(JTable departmentTable) {
        this.departmentTable = departmentTable;
        
        this.model = (DefaultTableModel) departmentTable.getModel();
        this.dptTableSorter = new TableRowSorter<>(model);
        departmentTable.setRowSorter(dptTableSorter);
    }
    
    public JTable getDepartmentTable() {
        return departmentTable;
    }
    
    public TableRowSorter<DefaultTableModel> getDptTableSorter() {
        return dptTableSorter;
    }
    
    public int getTotalDoctor() {
        return totalDoctors;
    }
        
    public void createDepartment(String id, String[] departmentData) throws IOException {                
        FileManager writeDepartmentFile = new FileManager();
        writeDepartmentFile.updateData(false, id, headers, departmentData, departmentFile, null, "Department created successfully!");        
    }
    
    public void updateDepartment(String id, String[] departmentData) throws IOException {
        FileManager updateDepartmentFile = new FileManager();
        updateDepartmentFile.updateData(true, id, headers, departmentData, departmentFile, "Department updated successfully!", null);    
    }
    
    public void filterDptComboBox(JComboBox cb_department) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(departmentFile);

        cb_department.removeAllItems();

        cb_department.addItem("All Location"); //default  selection
        for (String[] row : dataList) {
            cb_department.addItem(row[4]);
        }
    }
}
