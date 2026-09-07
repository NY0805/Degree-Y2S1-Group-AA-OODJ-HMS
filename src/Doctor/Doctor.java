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
    
    private String department, biography;
    
    public Doctor(String userId, String name, String icNum, String password, String email, String phoneNum, 
            String accountStatus,String department, String lastLogin, String lastPwdChange, String accountCreated, String biography){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        
        this.biography = biography;
        setDepartment(department);
    }
    
    @Override
    public String getRole(){
        return "Doctor";
    }
    
    public String getDepartment(){
        return department;
    }
    
    public void setDepartment(String department) {
        if (!Validator.validateDepartment(department)) {
            throw new IllegalArgumentException("Invalid department");
        }

        this.department = department.trim();
    }

}
