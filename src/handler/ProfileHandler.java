/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import Patient.Patient;
import java.io.IOException;
import java.util.ArrayList;
import model.Address;
import model.FilePath;
import util.FileManager;
import util.Validator;


public class ProfileHandler {
    
    private static final String[] userHeader = {
        "User ID",
        "Role",
        "Name",
        "IC Number",
        "Email",
        "Phone Number",
        "Password",
        "Status"
    };
    
    private static final String[] patientHeader = {
        "Patient ID",
        "Emergency Number",
        "Address",
        "Blood Type",
        "Allergies"
    };
    
    // Try to split the full address
    public static String[] prefillAddress(String fullAddress){
        
        String street = fullAddress.trim();
        String postcode = "";
        String city = "";
        String state = "";
        
        String[] addressParts = fullAddress.split(",");
        
        int postcodeIndex = -1;
        
        for(int i = 0; i < addressParts.length; i++){
            
            String currentPart = addressParts[i].trim();
            
            if(currentPart.matches("^\\d{5}.*")){
                
                postcodeIndex = i;
                
                String[] postcodeCity = currentPart.split("\\s+",2);
                
                postcode = postcodeCity[0];
                
                if(postcodeCity.length > 1){
                    city = postcodeCity[1];
                }
                
                break;
            }
        }
        
        if (postcodeIndex != -1){
            street = "";
            
            for(int i = 0; i < postcodeIndex; i++){
                
                street += addressParts[i].trim();
                
                if (i < postcodeIndex - 1){
                    street += ", ";
                }
            }
            
            if(postcodeIndex + 1 < addressParts.length){
                state = addressParts[postcodeIndex + 1].trim();
            }
        }
        
        return new String[]{
            street,
            postcode,
            city,
            state
        };
    }
    
    public static Patient getPatientData(String patientId) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> patients = FileManager.readFile(FilePath.PATIENT.get());
        
        String[] userData = null;
        String[] patientData = null;
        
        for(String[] user : users){
            
            if(user.length > 0 && user[0].equals(patientId)){
                userData = user;
                break;
            }
        }
        
        for(String[] patient : patients){
            
            if(patient.length > 0 && patient[0].equals(patientId)){
                patientData = patient;
                break;
            }
        }
        
        if (userData == null || patientData == null){
            return null;
        }
        
        String userId = userData[0];
        String name = userData[2];
        String icNum = userData[3];
        String email = userData[4];
        String phoneNum = userData[5];
        String password = userData[6];
        String emergencyNum = patientData[1];
        
        String fullAddress = patientData[2];
        String[] addressParts = prefillAddress(fullAddress);
        Address address = new Address(addressParts[0], addressParts[1], addressParts[2], addressParts[3]);
        
        String bloodType = patientData[3];
        String allergies = patientData[4];
        
        return new Patient(userId, name, icNum, password, email, phoneNum, address, emergencyNum, bloodType, allergies);
    }
    
    public static String updateProfile(String patientId, String name, String email, String phoneNum, String emergencyNum, String street, String postcode, String city, String state, String bloodType, String allergies) throws IOException{
        String error;
        
        error = Validator.validateName(name);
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
        
        error = Validator.validateStreet(street);
        if(error != null){
            return error;
        }
        
        error = Validator.validatePostcode(postcode);
        if(error != null){
            return error;
        }
        
        error = Validator.validateCity(city);
        if(error != null){
            return error;
        }
        
        error = Validator.validateBloodType(bloodType);
        if(error != null){
            return error;
        }
        
        String fullAddress = street.trim() + ", " + postcode.trim() + " " + city.trim() + ", " + state.trim();
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> patients = FileManager.readFile(FilePath.PATIENT.get());
        FileManager fileManager = new FileManager();
        
        for(String[] user : users){
            if (user[0].equals(patientId)){
                String[] userData = {
                    patientId, 
                    user[1],
                    name.trim().toUpperCase(),
                    user[3],
                    email.trim(),
                    Validator.finalPhoneNum(phoneNum),
                    user[6],
                    user.length >= 8 ? user[7] : "Active"
                };
                
                fileManager.updateData(true, patientId, userHeader, userData, FilePath.USER.get(), null, null);
                
                break;
            }
        }
        
        for(String[] patient : patients){
            if(patient[0].equals(patientId)){
                String[] patientData = {
                    patientId,
                    Validator.finalPhoneNum(emergencyNum),
                    fullAddress,
                    bloodType.trim().toUpperCase(),
                    allergies.trim()
                };
                
                fileManager.updateData(true, patientId, patientHeader, patientData, FilePath.PATIENT.get(),"Profile updated successfully!", null);
                
                break;
            }
        }
        
        return null;
    }
}
