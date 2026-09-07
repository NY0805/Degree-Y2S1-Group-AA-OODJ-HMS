/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

import javax.swing.JOptionPane;
import model.Address;
import model.User;
import util.Validator;


public class Patient extends User{
    
    private String emergencyNum, bloodType, allergies;
    private Address address;
    
    public Patient(String userId, String name, String icNum, String password, String email, String phoneNum, Address address, String emergencyNum, String bloodType, String allergies, String accountStatus){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus);
        
        setAddress(address);
        setEmergencyNum(emergencyNum);        
        setBloodType(bloodType);       
        setAllergies(allergies);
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
        if (!Validator.validatePhoneNum(emergencyNum)) {
            return false;
        }else{
            this.emergencyNum = Validator.finalPhoneNum(emergencyNum);
            return true;
        }
    }
    
    public boolean setBloodType(String bloodType){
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
            this.allergies = "";
            return true;
        }
    }
    
}
