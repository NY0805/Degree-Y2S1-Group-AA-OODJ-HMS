/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.util.ArrayList;
import model.User;
import static model.User.getUserHeader;
import util.FileManager;
import util.TextFormatter;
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

    public boolean changeAndSavePassword(String oldPassword, String newPassword) throws IOException{
        
        if(!changePassword(oldPassword,newPassword)){
            return false;
        }
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for(String[] user : users){
            if(user.length >= 13 && user[0].equals(getUserId()) && user[1].equals("Doctor")){
                user[8] = getPassword();
                user[11] = getLastPwdChange();
                
                FileManager.updateData(true, getUserId(), Doctor.getUserHeader(), user, FilePath.USER.get(),null, null);
                
                return true;
            }
        }
        
        throw new IOException("User record not found");
    }
    
    public static boolean updateProfile(String id, String name, String email, String phoneNum, String biography) throws IOException {
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        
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
        
        for(String[] doctor : doctors){
            if(doctor[0].equals(id)){
                if (!doctor[1].equals(name) || !doctor[3].equals(biography)) {
                    doctor[1] = name.trim().toUpperCase();
                    doctor[2] = biography.trim();

                    FileManager.updateData(true, id, doctorHeader, doctor, FilePath.DOCTOR.get(),"Profile updated successfully!", null);
                }
                break;
            }
        }
        return true;
    }

}
