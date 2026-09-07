/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import util.Validator;

public abstract class User {
    private final String userId, icNum; 
    private String name, password, email, phoneNum, gender, accountStatus;
    private LocalDate dob;
    
    public User (String userId, String name, String icNum, String password, String email, String phoneNum, String accountStatus){
        
        this.userId = userId;
        this.icNum = Validator.formatIcNum(icNum);
        this.dob = Validator.getDobFromIc(this.icNum);
        this.gender = Validator.getGenderFromIc(this.icNum);
        
        setName(name);
        setPassword(password);
        setEmail(email);
        setPhoneNum(phoneNum);
        setAccountStatus(accountStatus);
    }
    
    //getter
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
    
    public String getGender(){
        return gender;
    }
    
    public LocalDate getDob(){
        return dob;
    }
    
    public String getPassword() {
        return password;
    }
    
    public String getAccountStatus() {
        return accountStatus;
    }
    
    public abstract String getRole();
    
    //setter
    public void setEmail(String email){
        if(!Validator.validateEmail(email)){
            return;
        }else{
            this.email = email.trim();
        }
    }
    
    public void setName(String name){
        if(!Validator.validateName(name, "Name")){
            return;
        }else{
            this.name = name.trim().toUpperCase();
        }
    }
    
    private void setPassword(String password){
        if(!Validator.validatePassword(password)){
            return;
        }else{
            this.password = password;
        }
    }
    
    private void setAccountStatus(String status) {
        this.accountStatus = status;
    }
     
    public void setPhoneNum(String phoneNum){
        if(!Validator.validatePhoneNum(phoneNum)){
            return;
        }else{
            this.phoneNum = Validator.finalPhoneNum(phoneNum);
        }
    }
    
    public void changePassword(String oldPassword, String newPassword){
        if(!verifyPassword(oldPassword)){
            JOptionPane.showMessageDialog(null, "Current password is incorrect.", "Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }else if(newPassword != null && newPassword.equals(oldPassword)){
            JOptionPane.showMessageDialog(null, "New password should be different from old password.", "Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }else{
            setPassword(newPassword);
        }
    }
    
    public boolean verifyPassword(String attempt){
        return (attempt != null && this.password != null && attempt.equals(this.password));
    }
    
}