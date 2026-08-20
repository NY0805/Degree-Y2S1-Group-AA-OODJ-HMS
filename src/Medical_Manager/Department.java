/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;
import java.io.IOException;
import model.FilePath;
import util.FileManager;


public class Department {
    private String id, departmentName, departmentDesc, headOfDepartment, location, operatingHours;
    private int totalDoctors;
    private String[] headers = {"Department ID", "Department Name", "Description", "H.O.D", "Location", "Operating Hours", "No. of Doctors"};
    private String departmentFile = FilePath.DEPARTMENT.get();
    
    public Department() {
        this.id = "DP000";
        this.departmentName = "Unknown Department";
        this.departmentDesc = "-";
        this.headOfDepartment = "-";
        this.location = "-";
        this.operatingHours = "-";
        this.totalDoctors = 0;
    }
    
//    public Department(String id, String department_name, String departmentDesc, String HOD, String location, String operating_hours, int total_doctors) {
//        this.id = id;
//        this.departmentName = department_name;
//        this.departmentDesc = departmentDesc;
//        this.headOfDepartment = HOD;
//        this.location = location;
//        this.operatingHours = operating_hours;
//        this.totalDoctors = total_doctors;
//    }
    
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
}
