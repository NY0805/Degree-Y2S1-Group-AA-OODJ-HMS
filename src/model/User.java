/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import util.TextFormatter;
import util.Validator;

public abstract class User {
    private static final String[] userHeader = {
        "User ID",
        "Role",
        "Name",
        "IC Number",
        "Gender",
        "Date of Birth",
        "Email",
        "Phone Number",
        "Password",
        "Status",
        "Last Login",
        "Last Password Change",
        "Account Created At"
    };
    private final String userId, icNum, accountCreated; 
    private String name, password, email, phoneNum, gender, accountStatus, lastLogin, lastPwdChange;
    private LocalDate dob;
    
    
    public User (String userId, String name, String icNum, String password, String email, 
            String phoneNum, String accountStatus, String lastLogin, String lastPwdChange, String accountCreated){
        
        this.userId = userId;
        this.icNum = TextFormatter.formatIcNum(icNum);
        this.dob = TextFormatter.getDobFromIc(this.icNum);
        this.gender = TextFormatter.getGenderFromIc(this.icNum);
        this.accountStatus = accountStatus;
        
        this.lastLogin = lastLogin;
        this.lastPwdChange = lastPwdChange;
        this.accountCreated = accountCreated;
        
        setName(name);
        setPassword(password);
        setEmail(email);
        setPhoneNum(phoneNum);
    }
    
    //getter
    public abstract String getRole();
    
    public static String[] getUserHeader() {
        return userHeader;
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
    
    public String getLastLogin() {
        return lastLogin;
    }
    
    public String getLastPwdChange() {
        return lastPwdChange;
    }
    
    public String getAccountCreated() {
        return accountCreated;
    }
    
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
    
    private boolean setPassword(String password){
        if(password == null || password.trim().isEmpty()){
            return false;
        }
        
        if(password.length() == 64){   //check whether password hashed or not
            this.password = password;
            return true;
        }
        
        if(!Validator.validatePassword(password)){
            return false;
        }
        this.password = User.hashPassword(password);
        return true;
    }
         
    public void setPhoneNum(String phoneNum){
        if(!Validator.validatePhoneNum(phoneNum)){
            return;
        }else{
            this.phoneNum = TextFormatter.finalPhoneNum(phoneNum);
        }
    }
    
    public void setLastLogin(LocalDateTime lastLogin) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a");
        String formattedLastLogin = lastLogin.format(formatter);
        this.lastLogin = formattedLastLogin;
    }
    
    public void setLastPwdChange(LocalDateTime lastPwdChange) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a");
        String formattedLastPwdChange = lastPwdChange.format(formatter);
        this.lastPwdChange = formattedLastPwdChange;
    }
            
    public boolean changePassword(String oldPassword, String newPassword){
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "New password cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if(!verifyPassword(oldPassword)){
            JOptionPane.showMessageDialog(null, "Current password is incorrect.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else if(newPassword.equals(oldPassword)){
            JOptionPane.showMessageDialog(null, "New password should be different from old password.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else if (!setPassword(newPassword)) {
            return false;
        }
        setLastPwdChange(LocalDateTime.now());
        return true;
    }
    
    public boolean verifyPassword(String password){
        
        return this.password.equals(User.hashPassword(password));
    }
    
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");  //get SHA-256 hashing algorithm
            byte[] hash = md.digest(password.getBytes());             //convert password into bytes and hash

            StringBuilder result = new StringBuilder();               //to store the hashed password in readable String

            for (byte b : hash) {
                result.append(String.format("%02x", b));              //%02x: hexadeximal value with at leatst 2 chars, and add 0 if neccesary
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}