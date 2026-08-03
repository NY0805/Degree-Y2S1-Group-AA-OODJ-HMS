/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.time.LocalDate;

public class Validator {

    public static String validateName(String name){
        if (name == null || name.trim().isEmpty()){
            return "Name cannot be empty.";
        }else{
            return null;
        }
    }

    public static String validateEmail(String email){
        if(email== null || email.trim().isEmpty()){
            return "Email cannot be empty.";
        }else if(!email.contains("@")||(!email.contains("."))){
            return "Email format is invalid.";
        }else{
            return null;
        }
    }

    public static String validatePassword(String password){
        if(password == null || password.trim().isEmpty()){
            return "Password cannot be empty.";
        }else{
            String passwordFormat = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=()\\-])(?=\\S+$).{8,20}$";
            if(!password.matches(passwordFormat)){
                return "Password must be 8-20 characters with uppercase, lowercase, digit and special character.";
            }else{
                return null;
            }
        }
    }

    public static String validatePhoneNum(String phoneNum){
        if(phoneNum == null || phoneNum.trim().isEmpty()){
            return "Phone number cannot be empty.";
        }else{
            String formatted = formatPhoneNum(phoneNum);
            if(!formatted.matches("1[0-9]{8,9}")){
                return "Invalid phone number format.";
            }else{
                return null;
            }
        }
    }
    
    public static String formatPhoneNum(String phoneNum){
        String formatted = phoneNum.trim().replaceAll("[^0-9]","");
        if(formatted.startsWith("60")){
            formatted= formatted.substring(2);
        }else if(formatted.startsWith("0")){
            formatted = formatted.substring(1);
        }
        return formatted;
    }
    
    public static String finalPhoneNum(String phoneNum){
        return "+60" + formatPhoneNum(phoneNum);
    }
    
    public static String validateIcNum(String icNum){
        if(icNum == null || icNum.trim().isEmpty()){
            return "IC Number cannot be empty.";
        }else{
            String formatted = icNum.trim().replaceAll("-","");       
            if (!formatted.matches("^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{6}$")){
                return "Invalid IC format.";
            }else{
                return null;
            }
        }
    }
    
    public static String formatIcNum(String icNum){
        String formatted = icNum.trim().replaceAll("-","");
        return formatted.substring(0,6) +"-" + formatted.substring(6,8) + "-" + formatted.substring(8);
    }
    
    public static String getGenderFromIc(String icNum){
        String formatted = icNum.replaceAll("-","");
        int lastDigit = Character.getNumericValue(formatted.charAt(formatted.length()-1));
        if(lastDigit % 2 == 0){
            return "FEMALE";
        }else{
            return "MALE";
        }
    }
    
    public static LocalDate getDobFromIc(String icNum){
        String formatted = icNum.replaceAll("-","");
        int bornYear = Integer.parseInt(formatted.substring(0,2));
        int bornMonth = Integer.parseInt(formatted.substring(2,4));
        int bornDay = Integer.parseInt(formatted.substring(4,6));
        
        int currentYear = LocalDate.now().getYear() % 100;
        int century;
        
        if (bornYear > currentYear){
            century = 1900;
        }else {
            century = 2000;
        }
        
        return LocalDate.of(century + bornYear, bornMonth, bornDay);
    }
    
    public static String validateStreet(String street){
        if (street == null || street.trim().isEmpty()){
            return "Street address cannot be empty.";
        }else{
            return null;
        }
    }
    
    public static String validatePostcode(String postcode){
        if(postcode == null || !postcode.trim().matches("\\d{5}")){
            return "Postcode must be 5 digits.";
        }else{
            return null;
        }
    }
    
    public static String validateCity(String city){
        if(city == null || city.trim().isEmpty()){
            return "City cannot be empty.";
        }else{
            return null;
        }
    }
    
    public static String validateState(String state){
        if(state == null || state.trim().isEmpty()){
            return "State cannot be empty.";
        }else{
            return null;
        }
    } 
    
    public static String validateBloodType(String bloodType){
        if(bloodType == null || bloodType.trim().isEmpty()){
            return null;
        }
        
        String formatted = bloodType.trim().toUpperCase();
        String[] validBloodType = {"A+","A-","B+","B-","AB+","AB-","O+","O-"};
        
        for(String bt : validBloodType){
            if(bt.equals(formatted)){
                return null;
            }
        }
        return "Invalid blood type.";
    }

    public static String validateRating(int rating) {
        // function havent complete
        return null;
    }
    
    public static String validateRating(int rating){
        if (rating < 1 || rating > 5){
            return "Rating must be between 1 and 5.";
        }else{
            return null;
        }
    }
    
    public static String validateDiagnosis(String diagnosis){
        if(diagnosis == null || diagnosis.trim().isEmpty()){
            return "Diagnosis cannot be empty.";
        }else{
            return null;
        }
    }
}
