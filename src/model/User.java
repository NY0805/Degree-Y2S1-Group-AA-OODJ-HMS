/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.time.LocalDate;
import util.Validator;

public abstract class User {
    private final String userId, icNum; 
    private String name, password, email, phoneNum, emergencyNum,gender;
    private LocalDate dob;
    private Address address;
    
    public User (String userId, String name, String icNum, String password, String email, String phoneNum, String emergencyNum, Address address){
        
        this.userId = userId; //need a automatic id generator
        
        String testIc;
        String icError = Validator.validateIcNum(icNum);
        if(icError != null){
            System.out.println(icError);
            testIc = null;
        }else{
            testIc = Validator.formatIcNum(icNum);
        }
        this.icNum = testIc;
              
        if (this.icNum != null){
            this.dob = Validator.getDobFromIc(this.icNum);
            this.gender = Validator.getGenderFromIc(this.icNum);
        }else{
            this.dob = null;
            this.gender = null;
        }
        
        String nameError = setName(name);
        if (nameError != null){
            System.out.println(nameError);
        }
        
        String passwordError = setPassword(password);
        if (passwordError != null){
            System.out.println(passwordError);
        }
        
        String emailError = setEmail(email);
        if(emailError != null){
            System.out.println(emailError);
        }
        
        String phoneNumError = setPhoneNum(phoneNum);
        if(phoneNumError != null){
            System.out.println(phoneNumError);
        }
        
        String emergencyNumError = setEmergencyNum(emergencyNum);
        if(emergencyNumError != null){
            System.out.println(emergencyNumError);
        }
        
        String addressError = setAddress(address);
        if(addressError != null){
            System.out.println(addressError);
        }
    }
    
    public String getName(){
        return name;
    }
    
    public String getUserId(){
        return userId;
    }
    
    public String getIcNum(){
        return icNum;
    }
    
    public String getEmail(){
        return email;
    }
    
    public String getPhoneNum(){
        return phoneNum;
    }
    
    public String getEmergencyNum(){
        return emergencyNum;
    }
    
    public String getGender(){
        return gender;
    }
    
    public Address getAddress(){
        return address;
    }
    
    public LocalDate getDob(){
        return dob;
    }
    
    public String setEmail(String email){
        String error = Validator.validateEmail(email);
        if(error != null){
            return error;
        }else{
            this.email = email.trim();
            return null;
        }
    }
    
    public String setName(String name){
        String error = Validator.validateName(name);
        if(error != null){
            return error;
        }else{
            this.name = name.trim().toUpperCase();
            return null;
        }
    }
    
    private String setPassword(String password){
        String error = Validator.validatePassword(password);
        if(error != null){
            return error;
        }else{
            this.password = password;
            return null;
        }
    }
    
    public String changePassword(String oldPassword, String newPassword){
        if(!verifyPassword(oldPassword)){
            return "Current password is incorrect.";
        }else if(newPassword != null && newPassword.equals(oldPassword)){
            return "New password should be different from old password.";
        }else{
            return setPassword(newPassword);
        }
    }
    
    public boolean verifyPassword(String attempt){
        return (attempt != null && this.password != null && attempt.equals(this.password));
    }
    
    public String setPhoneNum(String phoneNum){
        String error = Validator.validatePhoneNum(phoneNum);
        if(error != null){
            return error;
        }else{
            this.phoneNum = Validator.finalPhoneNum(phoneNum);
            return null;
        }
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
    
    public String setAddress(Address address){
        if(address == null){
            return "Address cannot be empty.";
        }
        this.address = address;
        return null;
    }
    
    public abstract String getRole();
}