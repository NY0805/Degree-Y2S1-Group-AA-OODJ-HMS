/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.util.ArrayList;
import model.Address;
import model.FilePath;
import model.Patient;
import util.FileManager;
import util.TextFormatter;
import util.Validator;


public class PatientProfileHandler {
            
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
        
        if (userData == null || userData.length < 13 || patientData == null || patientData.length < 6){
            return null;
        }
        
        String userId = userData[0];
        String name = userData[2];
        String icNum = userData[3];
        String email = userData[6];
        String phoneNum = userData[7];
        String password = userData[8];
        String emergencyNum = patientData[2];
        
        String fullAddress = patientData[3];
        String[] addressParts = prefillAddress(fullAddress);
        Address address = new Address(addressParts[0], addressParts[1], addressParts[2], addressParts[3]);
        
        String bloodType = patientData[4];
        String allergies = patientData[5];
        String accountStatus = userData[9];
        
        String lastLogin = userData[10].equals("-") ? "-" : userData[10];
        String lastPwdChange = userData[11].equals("-") ? "-" : userData[11];
        String accountCreated = userData[12];
        
        return new Patient(userId, name, icNum, password, email, phoneNum, address, 
                emergencyNum, bloodType, allergies, accountStatus, lastLogin, lastPwdChange, accountCreated);
    }
    
    public static void updateProfile(String patientId, String name, String email, String phoneNum, String emergencyNum, 
            String street, String postcode, String city, String state, String bloodType, String allergies) throws IOException{
        
        if(!Validator.validateName(name, "Name") || !Validator.validateEmail(email) || !Validator.validatePhoneNum(phoneNum) || 
                !Validator.validatePhoneNum(emergencyNum) || !Validator.validateStreet(street) || !Validator.validatePostcode(postcode) || 
                !Validator.validateCity(city) || !Validator.validateState(state)|| !Validator.validateBloodType(bloodType)) {
            return;
        }
              
        String fullAddress = street.trim() + ", " + postcode.trim() + " " + city.trim() + ", " + state.trim();
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> patients = FileManager.readFile(FilePath.PATIENT.get());
        
        for(String[] user : users){
            if (user.length >= 13 && user[0].equals(patientId)){
                
                user[2] = name.trim().toUpperCase();
                user[6] = email.trim();
                user[7] = TextFormatter.finalPhoneNum(phoneNum);
                
                FileManager.updateData(true, patientId, Patient.getUserHeader(), user, FilePath.USER.get(), null, null);                
                break;
            }
        }
        
        for(String[] patient : patients){
            if(patient[0].equals(patientId)){
                patient[1] = name.trim().toUpperCase();
                patient[2] = TextFormatter.finalPhoneNum(emergencyNum);
                patient[3] = fullAddress;
                patient[4] = bloodType.trim().toUpperCase();
                patient[5] = allergies.trim();
                
                FileManager.updateData(true, patientId, Patient.getPatientHeader(), patient, FilePath.PATIENT.get(),"Profile updated successfully!", null);
                
                break;
            }
        }
    }
    
    public static int getProfileCompletion(String patientId) throws IOException{
        Patient patient = getPatientData(patientId);
        
        if(patient == null){
            return 0;
        }
        
        int completedData = 0;
        int totalData = 10;
        
        if(hasRequiredValue(patient.getName())){
            completedData++;
        }
        
        if(hasRequiredValue(patient.getEmail())){
            completedData++;
        }
        
        if(hasRequiredValue(patient.getPhoneNum())){
            completedData++;
        }
        
        if(hasRequiredValue(patient.getEmergencyNum())){
            completedData++;
        }
        
        if(patient.getAddress() != null){
            if(hasRequiredValue(patient.getAddress().getStreet())){
                completedData++;
            }
            
            if(hasRequiredValue(patient.getAddress().getPostcode())){
                completedData++;
            }
            
            if(hasRequiredValue(patient.getAddress().getCity())){
                completedData++;
            }
            
            if(hasRequiredValue(patient.getAddress().getState())){
                completedData++;
            }
        }
        
        if(hasRequiredValue(patient.getBloodType())){
            completedData++;
        }
        
        if(hasValue(patient.getAllergies())){
            completedData++;
        }
        
        int percentage = completedData * 100 / totalData;
        return percentage;
    }
    
    private static boolean hasValue(String value){
        return value != null && !value.trim().isEmpty();
    }
    
    private static boolean hasRequiredValue(String value)   {
        return value != null && !value.trim().isEmpty() && !value.trim().equals("-");
    }
    
    
    public static boolean changePassword(String patientId, String oldPassword, String newPassword) throws IOException{
        Patient patient = getPatientData(patientId);
        
        if(patient == null){
            throw new IOException("Patient record not found,");
        }
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for(String[] user : users){
            if(user.length >= 13 && user[0].equals(patientId) && user[1].equals("Patient")){
                if(!patient.changePassword(oldPassword, newPassword)){
                    return false;
                }
                
                user[8] = patient.getPassword();
                user[11] = patient.getLastPwdChange();
                
                FileManager.updateData(true, patientId, Patient.getUserHeader(), user, FilePath.USER.get(),null, null);
                
                return true;
            }
        }
        
        throw new IOException("User record not found");
    }
}