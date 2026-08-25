/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

import model.Address;
import model.User;
import util.Validator;


public class Patient extends User{
    
    private String emergencyNum, bloodType, allergies;
    private Address address;
    
    public Patient(String userId, String name, String icNum, String password, String email, String phoneNum, Address address, String emergencyNum, String bloodType, String allergies){
        
        super(userId, name, icNum, password, email, phoneNum);
        
        String addressError = setAddress(address);
        if(addressError != null){
            System.out.println(addressError);
        }
        
        String emergencyNumError = setEmergencyNum(emergencyNum);
        if(emergencyNumError != null){
            System.out.println(emergencyNumError);
        }
        
        String bloodTypeError = setBloodType(bloodType);
        if(bloodTypeError != null){
            System.out.println(bloodTypeError);
        }
        
        this.allergies = setAllergies(allergies);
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
    
    public String setAddress(Address address){
        if(address == null){
            return "Address cannot be empty";
        }
        this.address = address;
        return null;
    }
    
    public String setEmergencyNum(String emergencyNum){
        String error = Validator.validatePhoneNum(emergencyNum);
        if(error != null){
            return error;
        }else{
            this.emergencyNum = Validator.finalPhoneNum(emergencyNum);
            return null;
        }
    }
    
    public String setBloodType(String bloodType){
        String error = Validator.validateBloodType(bloodType);
        if(error != null){
            return error;
        }else{
            this.bloodType = bloodType.trim().toUpperCase();
            return null;
        }
    }
    
    public String setAllergies(String allergies){
        if(allergies != null){
            this.allergies = allergies.trim();
        }else{
            this.allergies = "";
        }
        return null;
    }
    
}
