/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import java.util.ArrayList;
import model.FilePath;
import model.User;
import util.FileManager;
import util.TextFormatter;
import util.Validator;

/**
 *
 * @author user
 */
public class MedicalManager extends User {
        
    private String biography, qualifications, departmentManaged;
    
    private static final String[] ManagerHeader = {
        "Manager ID",
        "Name",
        "Biography",
        "Qualifications",
        "Departments Managed"
    };
    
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
    public static String[] getManagerHeader() {
        return ManagerHeader;
    }
    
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
    
    public static void updateProfile(String id, String name, String email, String phoneNum, String biography) throws IOException {
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> managers = FileManager.readFile(FilePath.MEDICAL_MANAGER.get());
        FileManager fileManager = new FileManager();
        
        if(!Validator.validateName(name, "Name") || !Validator.validateEmail(email) || !Validator.validatePhoneNum(phoneNum)) {
            return;
        }
        
        for(String[] user : users){
            if (user.length >= 13 && user[0].equals(id)){
                String[] userData = {
                    id, 
                    user[1],
                    name.trim().toUpperCase(),
                    user[3],
                    user[4],
                    user[5],
                    email.trim(),
                    TextFormatter.finalPhoneNum(phoneNum),
                    user[8],
                    user[9],
                    user[10],
                    user[11],
                    user[12]
                };
                
                fileManager.updateData(true, id, getUserHeader(), userData, FilePath.USER.get(), null, null);                
                break;
            }
        }
        
        for(String[] manager : managers){
            if(manager[0].equals(id)){
                String[] managerData = {
                    id,
                    name.trim().toUpperCase(),
                    biography.trim(),
                    manager[3],
                    manager[4],
                    manager[5]
                };
                
                fileManager.updateData(true, id, ManagerHeader, managerData, FilePath.MEDICAL_MANAGER.get(),"Profile updated successfully!", null);                
                break;
            }
        }
    }
}
