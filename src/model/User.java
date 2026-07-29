/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.time.LocalDate;

public abstract class User {
    private final String userId, icNum; 
    private String name, password, email, phoneNum, emergencyNum, address,gender;
    private LocalDate dob;
    
    public User (String userId, String name, String icNum, String password, String email, String phoneNum, String emergencyNum, String address){
        
        this.userId = userId; //need a automatic id generator
        this.icNum = setIcNum(icNum);
        
        String nameError = setName(name);
        if (nameError != null){
            System.out.println(name);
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
            System.out.println(emergencyNum);
        }
        
        String addressError = setAddress(address);
        if(address != null){
            System.out.println(addressError);
        }

        this.dob = getDobFromIc(this.icNum);
        this.gender = getGenderFromIc(this.icNum);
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
    
    public String getAddress(){
        return address;
    }
    
    public LocalDate getDob(){
        return dob;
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
    
    public String setName(String name){
        if(name == null || name.trim().isEmpty()){
           return "Name cannot be empty.";
        }else{
            this.name = name.trim().toUpperCase();
            return null;
        }
    }
    
    private String setPassword(String password){
        if(password == null || password.trim().isEmpty()){
            return "Password cannot be empty.";
        }
        
        String passwordFormat = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&-+=()])(?=\\S+$).{8,20}$";
        
        if(!password.matches(passwordFormat)){
            return "Invalid password format.";
        }
        
        this.password = password;
        return null;
    }
    
    public String changePassword(String oldPassword, String newPassword){
        if(!verifyPassword(oldPassword)){
            return "Current password is incorrect.";
        }else if(newPassword.equals(oldPassword)){
            return "New password should be different from old password.";
        }else{
            return setPassword(newPassword);
        }
    }
    
    public boolean verifyPassword(String attempt){
        return (attempt != null && this.password != null && attempt.equals(this.password));
    }
    
    public String setPhoneNum(String phoneNum){
        if(phoneNum == null || phoneNum.trim().isEmpty()){
            return "Phone number cannot be empty.";
        }

        String formatted = phoneNum.trim().replaceAll("[^0-9]","");

        if(formatted.startsWith("0")){
            formatted = formatted.substring(1);
        }

        if(!formatted.matches("1[0-9]{8,9}")){
            return "Invalid phone number format.";
        }

        this.phoneNum = "+60" + formatted;
        return null;     
    }
    
    public String setEmergencyNum(String emergencyNum){
        if(emergencyNum == null || emergencyNum.trim().isEmpty()){
            return "Phone number cannot be empty.";
        }
        
        String formatted = emergencyNum.trim().replaceAll("[^0-9]", "");
        
        if(formatted.startsWith("0")){
            formatted = formatted.substring(1);
        }
        
        if(!formatted.matches("1[0-9]{8,9}")){
            return "Invalid phone number format.";
        }
        
        this.emergencyNum = "+60" + formatted;
        return null;
    }
    
    public String setAddress(String address){
        if(address == null || address.trim().isEmpty()){
            return "Address cannot be empty.";
        }
        
        String formatted = address.trim();
                   
        if(!formatted.matches(".*\\d{5}.*")){
            return "Please include postcode in your address.";
        }
            
        this.address = formatted;  //Address format validation
        return null;
    }
    
    public static String validateIcNum(String icNum){
        if(icNum == null || icNum.trim().isEmpty()){
           return "IC Number cannot be empty."; 
        }
        
        String formatted = icNum.trim().replaceAll("-", "");
        
        if (!formatted.matches("^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{6}$")){
            return "Invalid IC format.";
        }
        
        return null;
    }
    
    private static String setIcNum(String icNum){
        if(validateIcNum(icNum) == null){
            String formatted = icNum.trim().replaceAll("-","");
            return formatted.substring(0,6) + "-" + formatted.substring(6,8) + "-" + formatted.substring(8);
        }
        else{
            return null;
        }
    }

    public static String getGenderFromIc(String icNum){
        if(validateIcNum(icNum)== null){
            String formatted = icNum.replaceAll("-","");
            int lastDigit = Character.getNumericValue(formatted.charAt(formatted.length()-1));
            if(lastDigit % 2 == 0){
                return "FEMALE";
            }else{
                return "MALE";
            }
        }else
        {
            return "INVALID";
        }
    }
    
    public static LocalDate getDobFromIc(String icNum){
        if(validateIcNum(icNum) == null){
            String formatted = icNum.replaceAll("-","");
            int bornYear = Integer.parseInt(formatted.substring(0,2));
            int bornMonth = Integer.parseInt(formatted.substring(2,4));
            int bornDay = Integer.parseInt(formatted.substring(4,6));
            
            int currentYear = LocalDate.now().getYear() % 100;
            int century;
            
            if (bornYear > currentYear){
                century = 1900;
            }
            else{
                century = 2000;
            }
            
            return LocalDate.of(century + bornYear, bornMonth, bornDay);
        }
        else{
            return null;
        }
    }
    
    public abstract String getRole();
}