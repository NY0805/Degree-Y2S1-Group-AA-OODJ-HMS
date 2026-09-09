/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.TreeSet;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;

public class Department {
    private String id, departmentName, departmentDesc, headOfDepartment, location, operatingHours, departmentStatus;
    private int totalDoctors;
    private String[] headers = {"Department ID", "Department Name", "Description", "H.O.D", "Location", "Operating Hours", "No. of Doctors", "Status"};
    private String departmentFile = FilePath.DEPARTMENT.get();
    private JTable departmentTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> dptTableSorter;
    private String[] originalData;
    
    //constructor
    public Department() {
        this.id = "DP000";
        this.departmentName = null;
        this.departmentDesc = null;
        this.headOfDepartment = null;
        this.location = null;
        this.operatingHours = null;
        this.totalDoctors = 0;
        this.departmentStatus = null;
    }
    
    public Department(JTable departmentTable) {
        this.departmentTable = departmentTable;
        
        this.model = (DefaultTableModel) departmentTable.getModel();
        this.dptTableSorter = new TableRowSorter<>(model);
        departmentTable.setRowSorter(dptTableSorter);
    }
    
     //getter
    public JTable getDepartmentTable() {
        return departmentTable;
    }
    
    public TableRowSorter<DefaultTableModel> getDptTableSorter() {
        return dptTableSorter;
    }
    
    public String getDptName() {
        return departmentName;
    }
    
    public int getTotalDoctor() {
        return totalDoctors;
    }
    
    public String[] getOriginalData() {
        if (originalData == null) {
            return null;
        }
        return originalData.clone();
    }
    
    //setter
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
    
    public void setOriginalData(String[] data) {
        if (data == null) {
            originalData = null;
        } else {
             originalData = data.clone();
        }
    }
    
    public void createDepartment(String id, String[] departmentData) throws IOException {                
        FileManager writeDepartmentFile = new FileManager();
        writeDepartmentFile.updateData(false, id, headers, departmentData, departmentFile, null, "Department created successfully!");        
    }
    
    public void updateDepartment(String id, String[] departmentData) throws IOException {
        FileManager updateDepartmentFile = new FileManager();
        updateDepartmentFile.updateData(true, id, headers, departmentData, departmentFile, "Department updated successfully!", null);    
    }
    
    public void filterDptLocationComboBox(JComboBox cb_select_dpt_location) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(departmentFile);
        TreeSet<String> locations = new TreeSet<>(); //treeset is a java collection that store unique values in sorted order

        cb_select_dpt_location.removeAllItems();
        cb_select_dpt_location.addItem("All Location"); //default  selection
        for (String[] row : dataList) {
            locations.add(row[4]);            
        }
        for (String location : locations) {
            cb_select_dpt_location.addItem(location);
        }
    }
    
    public void filterDptDoctorComboBox(JComboBox cb_HOD, String selectedDepartment) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> userList = FileManager.readFile(FilePath.USER.get());
        TreeSet<String> doctors = new TreeSet<>();

        cb_HOD.removeAllItems();
        cb_HOD.addItem("Select Doctor");
        for (String[] user : userList) {
            if (user[1].equals("Doctor") && user[9].equals("Active")) {
                for (String[] doctorRow : doctorList) {
                    if (user[0].equals(doctorRow[0]) && doctorRow[2].trim().equals(selectedDepartment)) {
                        doctors.add(doctorRow[1]);
                    }
                }
            }
        }
        
        for (String doctor : doctors) {
            cb_HOD.addItem(doctor);
        }
    }
        
    public boolean checkDuplicateDptName(String departmentId, String departmentName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.DEPARTMENT.get());

        for (String[] row : dataList) {
            if (departmentId != null && row[0].equals(departmentId)) {
                continue;
            }            
            if (row[1].equalsIgnoreCase(departmentName)) {
                return true;
            }
        }

        return false;
    }
}
