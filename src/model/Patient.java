/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import util.Validator;

public class Patient extends User{
    
    private String emergencyNum;
    private Address address;
    
    public Patient(String userId, String name, String icNum, String password, String email, String phoneNum, Address address, String emergencyNum){
        
        super(userId, name, icNum, password, email, phoneNum);
        
        String addressError = setAddress(address);
        if(addressError != null){
            System.out.println(addressError);
        }
        
        String emergencyNumError = setEmergencyNum(emergencyNum);
        if(emergencyNumError != null){
            System.out.println(emergencyNumError);
        }
    }
    
    @Override
    public String getRole(){
        return "Patient";
    }
    
    public Address getAddress(){
        return address;
    }
    
    public String setAddress(Address address){
        if(address == null){
            return "Address cannot be empty";
        }
        this.address = address;
        return null;
    }
    
    public String getEmergencyNum(){
        return emergencyNum;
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
    
}
