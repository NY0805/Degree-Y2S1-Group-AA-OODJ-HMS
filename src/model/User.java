/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;


public abstract class User {
    private final String userId;
    private String name, password, email, phoneNum;
    
    
    public User (String userId, String name, String password, String email, String phoneNum){
        this.userId = userId; //setter is not completed yet
        this.name = name;
        this.password = password; // password validation is not completed yet
        this.email = email;
        this.phoneNum = phoneNum;
    }
    
    public String getUserId(){
        return userId;
    }
    
    public String getName(){
        return name;
    }
    
    public String getEmail(){
        return email;
    }
    
    public String getPhoneNum(){
        return phoneNum;
    }
    
    public String setName(String name){
        if(name == null || name.trim().isEmpty()){
            return "Name cannot be empty.";
        }else{
            this.name = name.trim().toUpperCase();
            return null;
        }
    }
    
    public String setEmail(String email){
        if(email == null || email.trim().isEmpty()){
            return "Email cannot be empty.";
        }else if((!email.contains("@")||(!email.contains(".")))){
            return "Email format is invalid.";
        }else{
            this.email = email.trim();
            return null;
        }
    }
    
    public String setPhone(String phoneNum){
        if(phoneNum == null || phoneNum.trim().isEmpty()){
            return "Phone number cannot be empty.";
        }else{
            this.phoneNum = phoneNum; // format is not validated yet
            return null;
        }   
    }
    
    public abstract String getRole();
}
