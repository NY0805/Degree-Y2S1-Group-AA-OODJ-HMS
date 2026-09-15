/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctor;

import model.User;
import util.Validator;
/**
 *
 * @author jx102
 */
public class Doctor extends User{
    
    private String department, biography, qualifications, managerId;
    private static final String[] doctorHeader = {"Doctor ID", "Name", "Department","Biography", "Qualifications", "Manager ID"};
    
    public Doctor(String userId, String name, String icNum, String password, String email, String phoneNum,
              String accountStatus, String lastLogin, String lastPwdChange, String accountCreated,
              String department, String biography, String qualifications, String managerId){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        
        this.biography = biography;
        this.qualifications = qualifications;
        this.managerId = managerId;
        setDepartment(department);
    }
    
    //getter
    public static String[] getDoctorHeader() {
        return doctorHeader;
    }
    
    @Override
    public String getRole(){
        return "Doctor";
    }
    
    public String getDepartment(){
        return department;
    }
    
    public String getQualifications(){
        return qualifications;
    }
    
    public String getBiography() {
        return biography;
    }

    public String getManagerId() {
        return managerId;
    }
    
    //setter
    public void setDepartment(String department) {
        if (!Validator.validateDepartment(department)) {
            throw new IllegalArgumentException("Invalid department");
        }

        this.department = department.trim();
    }

}
