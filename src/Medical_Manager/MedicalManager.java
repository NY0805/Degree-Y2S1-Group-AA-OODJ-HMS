/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import model.User;

/**
 *
 * @author user
 */
public class MedicalManager extends User {
        
    private String biography, qualifications, departmentManaged;
    
    public MedicalManager(
            String userId, 
            String name, 
            String icNum, 
            String password,
            String email, 
            String phoneNum, 
            String accountStatus, 
            String lastLogin,
            String lastPwdChange, 
            String accountCreated, 
            String biography,
            String qualifications,
            String departmentManaged
    ){
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        this.biography = biography;
        this.qualifications = qualifications;
        this.departmentManaged = departmentManaged;
    }
    
    //getter  
    @Override
    public String getRole(){
        return "Medical Manager";
    }
    
    public String getBiography() {
        return biography;
    }
    
    public String getQualifications() {
        return qualifications;
    }
    
    public String getDepartmnetManaged() {
        return departmentManaged;
    }
}
