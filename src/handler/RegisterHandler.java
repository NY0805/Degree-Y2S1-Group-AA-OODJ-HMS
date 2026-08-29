/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import java.io.IOException;
import java.util.ArrayList;
import model.FilePath;
import util.FileManager;
import util.Validator;
import util.IdGenerator;


public class RegisterHandler {
    
    private static final String[] userHeader = {"User ID","Role","Name","IC Number","Email","Phone Number","Password"};
    private static final String[] patientHeader = {"Patient ID", "Emergency Number", "Address", "Blood Type", "Allergies"};
    
    public static String registerPatient(String name, String icNum, String email, String phoneNum, String emergencyNum, String address, String password) throws IOException{
        String error;
        
        error = Validator.validateName(name);
        if(error != null){
            return error;
        }
        
        error = Validator.validateIcNum(icNum);
        if(error != null){
            return error;
        }
        
        error = Validator.validateEmail(email);
        if(error != null){
            return error;
        }
        
        error = Validator.validatePhoneNum(phoneNum);
        if(error != null){
            return error;
        }
        
        error = Validator.validatePhoneNum(emergencyNum);
        if(error != null){
            return error;
        }
        
        error = Validator.validatePassword(password);
        if(error != null){
            return error;
        }
        
        // TO BE CONFIRMED
        if(address == null || address.trim().isEmpty()){
            return "Address cannot be empty.";
        }
        
        // Check for duplicate info
        if(emailExists(email)){
            return "Email is already registered.";
        }
        
        if(icExists(icNum)){
            return "IC number is already registered.";
        }
        
        String patientId = generateUserId("patient");
        
        String[] userData = {
            patientId,
            "Patient",
            name.trim().toUpperCase(),
            Validator.formatIcNum(icNum),
            email.trim(),
            Validator.finalPhoneNum(phoneNum),
            password
        };
        
        String[] patientData= {
            patientId,
            Validator.finalPhoneNum(emergencyNum),
            address.trim(),
            "",
            ""
        };
                
        FileManager fileManager = new FileManager();
        
        fileManager.updateData(false, patientId, userHeader, userData, FilePath.USER.get(), null, "User registered successfully.");
        fileManager.updateData(false, patientId, patientHeader, patientData, FilePath.PATIENT.get(),null, "Patient registered successfully.");
        return null;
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
