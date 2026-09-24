    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import util.FileManager;
import util.TextFormatter;
import util.Validator;


public class Patient extends User{
    
    private String emergencyNum, bloodType, allergies;
    private Address address;
    
    private static final String[] patientHeader = {"Patient ID", "Name", "Emergency Number", "Address", "Blood Type", "Allergies"};
    
    public Patient(String userId, String name, String icNum, String password, String email, String phoneNum, Address address, 
            String emergencyNum, String bloodType, String allergies, String accountStatus, String lastLogin, String lastPwdChange, String accountCreated){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        
        setAddress(address);
        setEmergencyNum(emergencyNum);        
        setBloodType(bloodType);       
        setAllergies(allergies);
    }
    
    public static String[] getPatientHeader() {
        return patientHeader;
    }
    
    @Override
    public String getRole(){
        return "Patient";
    }
    
    public Address getAddress(){
        return address;
    }
    
    public String getBloodType(){
        return bloodType;
    }
    
    public String getEmergencyNum(){
        return emergencyNum;
    }
    
    public String getAllergies(){
        return allergies;
    }
    
    public boolean setAddress(Address address){
        if(address == null){
            JOptionPane.showMessageDialog(null, "Address cannot be empty", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        this.address = address;
        return true;
    }
    
    public boolean setEmergencyNum(String emergencyNum){
        if (emergencyNum != null || !emergencyNum.equals("-")) {
            this.emergencyNum = TextFormatter.finalPhoneNum(emergencyNum);
        } else {
            this.emergencyNum = emergencyNum;
        }
        return true;
    }
    
    public boolean setBloodType(String bloodType){
        if (bloodType == null || bloodType.equals("-")) {
            this.bloodType = "-";
            return true;
        }
        
        if(!Validator.validateBloodType(bloodType)){
            return false;
        }else{
            this.bloodType = bloodType.trim().toUpperCase();
            return true;
        }
    }
    
    public boolean setAllergies(String allergies){
        if(allergies != null){
            this.allergies = allergies.trim();
            return true;
        }else{
            this.allergies = "-";
            return true;
        }
    }
    
    public int getProfileCompletion() throws IOException{        
        int completedData = 0;
        int totalData = 10;
        
        if(hasRequiredValue(getName())){
            completedData++;
        }
        
        if(hasRequiredValue(getEmail())){
            completedData++;
        }
        
        if(hasRequiredValue(getPhoneNum())){
            completedData++;
        }
        
        if(hasRequiredValue(getEmergencyNum())){
            completedData++;
        }
        
        if(getAddress() != null){
            if(hasRequiredValue(getAddress().getStreet())){
                completedData++;
            }
            
            if(hasRequiredValue(getAddress().getPostcode())){
                completedData++;
            }
            
            if(hasRequiredValue(getAddress().getCity())){
                completedData++;
            }
            
            if(hasRequiredValue(getAddress().getState())){
                completedData++;
            }
        }
        
        if(hasRequiredValue(getBloodType())){
            completedData++;
        }
        
        if(hasValue(getAllergies())){
            completedData++;
        }
        
        int percentage = completedData * 100 / totalData;
        return percentage;
    }
    
    private boolean hasValue(String value){
        return value != null && !value.trim().isEmpty();
    }
    
    private boolean hasRequiredValue(String value)   {
        return value != null && !value.trim().isEmpty() && !value.trim().equals("-");
    }
    
    public void updateProfile(String name, String email, String phoneNum, String emergencyNum, 
            String street, String postcode, String city, String state, String bloodType, String allergies) throws IOException{
        
        String patientId = getUserId();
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
    
    public boolean changeAndSavePassword(String oldPassword, String newPassword) throws IOException{
        
        if(!changePassword(oldPassword,newPassword)){
            return false;
        }
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for(String[] user : users){
            if(user.length >= 13 && user[0].equals(getUserId()) && user[1].equals("Patient")){
                user[8] = getPassword();
                user[11] = getLastPwdChange();
                
                FileManager.updateData(true, getUserId(), Patient.getUserHeader(), user, FilePath.USER.get(),null, null);
                
                return true;
            }
        }
        
        throw new IOException("User record not found");
    }
}
