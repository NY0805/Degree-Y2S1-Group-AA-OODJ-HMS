/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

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
        
    private String biography, qualifications;
    
    private static final String[] ManagerHeader = {"Manager ID", "Name", "Biography", "Qualifications"};
    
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
            String qualifications
    ){
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        this.biography = biography;
        this.qualifications = qualifications;
    }
    
    //getter
    @Override
    public String getRole(){
        return "Medical Manager";
    }
    
    public static String[] getManagerHeader() {
        return ManagerHeader;
    }
        
    public String getBiography() {
        return biography;
    }
    
    public String getQualifications() {
        return qualifications;
    }
    
    public static boolean updateProfile(String id, String name, String email, String phoneNum, String biography) throws IOException {
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> managers = FileManager.readFile(FilePath.MEDICAL_MANAGER.get());
        
        if(!Validator.validateName(name, "Name") || !Validator.validateEmail(email) || !Validator.validatePhoneNum(phoneNum)) {
            return false;
        }
        
        name = name.trim().toUpperCase();
        email = email.trim();
        phoneNum = TextFormatter.finalPhoneNum(phoneNum);
        biography = biography.trim();
        
        for(String[] user : users){
            if (user.length >= 13 && user[0].equals(id)){
                if (!user[2].equals(name) || !user[6].equals(email) || !user[7].equals(phoneNum)) {
                    user[2] = name.trim().toUpperCase();
                    user[6] = email.trim();
                    user[7] = TextFormatter.finalPhoneNum(phoneNum);

                    FileManager.updateData(true, id, getUserHeader(), user, FilePath.USER.get(), null, null);
                }                              
                break;
            }
        }
        
        for(String[] manager : managers){
            if(manager[0].equals(id)){
                if (!manager[1].equals(name) || !manager[2].equals(biography)) {
                    manager[1] = name.trim().toUpperCase();
                    manager[2] = biography.trim();

                    FileManager.updateData(true, id, ManagerHeader, manager, FilePath.MEDICAL_MANAGER.get(),"Profile updated successfully!", null);
                }
                break;
            }
        }
        return true;
    } 
}
