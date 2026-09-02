/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.FilePath;
import util.FileManager;
import util.Validator;
import util.IdGenerator;


public class RegisterHandler {
    
    private static final String[] userHeader = {"User ID","Role","Name","IC Number","Gender","Date of Birth","Email","Phone Number","Password","Status"};
    private static final String[] patientHeader = {"Patient ID", "Emergency Number", "Address", "Blood Type", "Allergies"};
    
    public static boolean registerPatient(String name, String icNum, String email, String phoneNum, String emergencyNum, String address, String password) throws IOException{
        
        if (!Validator.validateName(name, "Name") || 
                !Validator.validateIcNum(icNum) || 
                !Validator.validateEmail(email) || 
                !Validator.validatePhoneNum(phoneNum) ||
                !Validator.validatePhoneNum(emergencyNum) 
                || !Validator.validatePassword(password)) {
            
            return false;
        }
        
        if(address == null || address.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Address cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if(emailExists(email)){
            JOptionPane.showMessageDialog(null, "Email is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if(icExists(icNum)){
            JOptionPane.showMessageDialog(null, "IC number is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String patientId = generateUserId("patient");
        
        String formattedIc = Validator.formatIcNum(icNum);
        
        String gender = Validator.getGenderFromIc(formattedIc);
        
        String dob = Validator.getDobFromIc(formattedIc).toString();
        
        String[] userData = {
            patientId,
            "Patient",
            name.trim().toUpperCase(),
            formattedIc,
            gender,
            dob,
            email.trim(),
            Validator.finalPhoneNum(phoneNum),
            password,
            "Active"
        };
        
        String[] patientData= {
            patientId,
            Validator.finalPhoneNum(emergencyNum),
            address.trim(),
            "",
            ""
        };
                
        FileManager fileManager = new FileManager();
        
        fileManager.updateData(false, patientId, userHeader, userData, FilePath.USER.get(), null, null);
        fileManager.updateData(false, patientId, patientHeader, patientData, FilePath.PATIENT.get(),null, "Account registered successfully! Please login.");
        return true;
    }
    
    // Check whether email already exists before registration
    public static boolean emailExists(String email) throws IOException{
    
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        
        for (String[] user : users){
            
            String storedEmail = user[4];
            
            if(storedEmail.equals(email.trim())){
                return true;
            }
        }
        
        return false;
    }
    
    // Check whether ic number already exists before registration
    public static boolean icExists(String icNum) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        
        String formattedIc = Validator.formatIcNum(icNum);
        
        for (String[] user : users){
            
            String storedIc = user[3];
            
            if(storedIc.equals(formattedIc)){
                return true;
            }
        }
        
        return false;
    }
    
    public static String generateUserId(String role) throws IOException{
        
        String userId;
    
        do{
            userId = IdGenerator.generateId(role);
        }while(userIdExists(userId));
        
        return userId;
    }
    
    public static boolean userIdExists(String userId)throws IOException{
        
        ArrayList<String[]> users =  FileManager.readFile(FilePath.USER.get());
        
        for (String[] user : users){
            
            if (user.length > 0 && user[0].equals(userId)){
                return true;
            }
        }
        
        return false;
    }
}
