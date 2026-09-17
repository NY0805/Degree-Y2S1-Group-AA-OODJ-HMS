/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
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
    private static final String[] headers = {"Department ID", "Department Name", "Description", "H.O.D", "Location", 
        "Operating Hours", "No. of Doctors", "Status"};
    private JTable departmentTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> dptTableSorter;
    
    //constructor
    public Department() {};
    public Department(String id, String dptName, String dptDesc, String HOD, String location, String operatingHours, String dptStatus) {
        this.id = id;
        this.departmentName = dptName;
        this.departmentDesc = dptDesc;
        this.headOfDepartment = HOD;
        this.location = location;
        this.operatingHours = operatingHours;
        this.totalDoctors = 0;
        this.departmentStatus = dptStatus;
    }
    
    public Department(JTable departmentTable) {
        this.departmentTable = departmentTable;
        
        this.model = (DefaultTableModel) departmentTable.getModel();
        this.dptTableSorter = new TableRowSorter<>(model);
        departmentTable.setRowSorter(dptTableSorter);
    }
    
    //getter
    public String[] getDepartmentHeader() {
        return headers;
    }  
    
    public String getDptId() {
        return id;
    }
    
    public String getDptName() {
        return departmentName;
    }
    
    public String getDptDesc() {
        return departmentDesc;
    }
    
    public String getHOD() {
        return headOfDepartment;
    }
    
    public String getLocation() {
        return location;
    }
    
    public String getOperatingHours() {
        return operatingHours;
    }
    
    public String getdptStatus() {
        return departmentStatus;
    }
    
    public int getTotalDoctor() {
        return totalDoctors;
    }
    
    public ArrayList<String[]> getDoctorsWithoutDepartement(String currentManagerId) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> assignments = FileManager.readFile(FilePath.ASSIGNMENT.get());
        ArrayList<String[]> doctors = new ArrayList<>();
        
        for(String[] assign : assignments) {
            for (String[] doctor : doctorList) {
                if (assign[1].equals(doctor[0]) && doctor[5].equals(currentManagerId)) {
                    for (String[] user : users ) {
                        if (doctor[0].equals(user[0]) && !user[9].equals("Inactive") && doctor[2].equals("-")) {
                            doctors.add(doctor);
                            break;
                        }
                    }
                }
                
            }
        }
            
        return doctors;
    }
    
    public String[] getData() {
        return new String[] {this.getDptId(), this.getDptName(), this.getDptDesc(), this.getHOD(), 
            this.getLocation(), this.getOperatingHours(), String.valueOf(this.getTotalDoctor()), this.getdptStatus()};
    }
    
    public JTable getDepartmentTable() {
        return departmentTable;
    }
    
    public TableRowSorter<DefaultTableModel> getDptTableSorter() {
        return dptTableSorter;
    }
    
    //setter
    public void setTotalDoctor(int totalDoctor) {
        this.totalDoctors = totalDoctor;
    }
    
    public void setOriginalData(String[] data) {
        if (data != null) {
             this.id = data[0];
             this.departmentName = data[1];
             this.departmentDesc =  data[2];
             this.headOfDepartment = data[3];
             this.location = data[4];
             this.operatingHours = data[5];
             this.totalDoctors = Integer.parseInt(data[6]);
             this.departmentStatus = data[7];
        }
    }

    public void filterDptComboBox(JComboBox combobox, String obj, String currentManagerId) throws IOException {
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String> doctorDepartment = new ArrayList<>();
        for (String[] doctor : doctors) {
            if (doctor[5].equals(currentManagerId)) {
                doctorDepartment.add(doctor[2]);
            }
        }
        
        TreeSet<String> itemList = new TreeSet<>(); //treeset is a java collection that store unique values in sorted order

        combobox.removeAllItems();
        if (obj == null || obj.trim().isEmpty()) {
            return;
        }
        if (obj.equals("location")) {
            combobox.addItem("All Location");
            for (String[] row : departments) {
                itemList.add(row[4]);            
            }
            for (String item : itemList) {
                combobox.addItem(item);
            }
        } else if (obj.equals("department")) {
            combobox.addItem("All Department");
            
            for (String[] row : departments) {
                if (doctorDepartment.contains(row[0])) {
                    itemList.add(row[1]);
                }
            }
            for (String item : itemList) {
                combobox.addItem(item);
            }
        }
    }
    
    public void filterDptDoctorComboBox(JComboBox cb_HOD, String departmentId, String currentManagerId) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> userList = FileManager.readFile(FilePath.USER.get());
        
        TreeSet<String> doctors = new TreeSet<>();

        cb_HOD.removeAllItems();
        cb_HOD.addItem("Select Doctor");
        
        for (String[] user : userList) {
            if (user[1].equals("Doctor") && user[9].equals("Active")) {
                for (String[] doctorRow : doctorList) {
                    if (user[0].equals(doctorRow[0]) && doctorRow[2].equals(departmentId) && 
                            doctorRow[5].equals(currentManagerId) && !doctorRow[2].trim().equals("-")) {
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
