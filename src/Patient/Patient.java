/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import model.Address;
import model.User;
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
    
}
