/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import java.util.ArrayList;
import model.FilePath;
import util.FileManager;
import util.Validator;
import model.Role;
import util.IdGenerator;


public class RegisterHandler {
    
    public static String registerPatient(String name, String icNum, String email, String phoneNum, String emergencyNum, String address, String password){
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
        
        //ArrayList<String> existingIds = getExistingUserIds();        
        //String patientId = IdGenerator.generateUserId(existingIds, Role.PATIENT);
        
        String patientId = IdGenerator.generateId("patient");
        
        String userRecord = 
                patientId + "|"
                + "Patient" + "|"
                + name.trim().toUpperCase() + "|"
                + Validator.formatIcNum(icNum) + "|"
                + email.trim() + "|"
                + Validator.finalPhoneNum(phoneNum) + "|"
                + password;
        
        boolean userSaved = FileManager.appendLine(FilePath.USER.get(), userRecord);
        if(!userSaved){
            return "Unable to save user information.";
        }
        
        
        String patientRecord=
                patientId + "|"
                + Validator.finalPhoneNum(emergencyNum) + "|"
                + address.trim();
        
        boolean patientSaved = FileManager.appendLine(FilePath.PATIENT.get(), patientRecord);
        if(!patientSaved){
            return "Unable to save patient information";
        }
        
        return null;
    }
    // Check whether email already exists before registration
    public static boolean emailExists(String email){
    
        ArrayList<String> users = FileManager.readLines(FilePath.USER.get());
        
        for (String line : users){
            
            String[] data = line.split("\\|", -1); // -1 --> preserved the empty info
            if(data.length == 7){
                String storedEmail = data[4];
                if(storedEmail.equals(email)){
                    return true;
                }
            }
        }
        
        return false;
    }
    
    // Check whether ic number already exists before registration
    public static boolean icExists(String icNum){
        
        ArrayList<String> users = FileManager.readLines(FilePath.USER.get());
        
        for (String line : users){
            
            String[] data = line.split("\\|", -1 );
            if(data.length == 7){
                String storedIc = data[3];
                
                if(storedIc.equals(icNum)){
                    return true;
                }
            }
        }
        
        return false;
    }
    
//    private static ArrayList<String> getExistingUserIds(){
//        
//        ArrayList<String> users = FileManager.readLines(FilePath.USER.get());
//        ArrayList<String> userIds = new ArrayList<>();
//        
//        for(String line : users){
//            
//            String[] data = line.split("\\|", -1);
//            if(data.length == 7){
//                userIds.add(data[0]);
//            }
//        }
//        
//        return userIds;
//    }
}
    

