/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.FilePath;

public class Validator {

    public static boolean validateName(String name, String subject){
        if(name == null || name.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, subject + " cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else if(!name.matches("[a-zA-Z ]+")) {
            JOptionPane.showMessageDialog(null, subject + " cannot contain numbers or symbols.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }

    public static boolean validateEmail(String email){
        if(email== null || email.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Email cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else if(!email.contains("@")||(!email.contains("."))){
            JOptionPane.showMessageDialog(null, "Email format is invalid.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{            
            return true;
        }
    }

    public static boolean validatePassword(String password){
        if(password == null || password.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Password cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            String passwordFormat = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=()\\-])(?=\\S+$).{8,20}$";
            if(!password.matches(passwordFormat)){
                JOptionPane.showMessageDialog(null, "Password must be 8-20 characters with uppercase, lowercase, digit and special character.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }else{
                return true;
            }
        }
    }

    public static boolean validatePhoneNum(String phoneNum){
        if(phoneNum == null || phoneNum.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Phone number cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            String formatted = formatPhoneNum(phoneNum);
            if(!formatted.matches("1[0-9]{8,9}")){
                JOptionPane.showMessageDialog(null, "Invalid phone number format.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }else{
                return true;
            }
        }
    }
    
    public static boolean validateIcNum(String icNum){
        if(icNum == null || icNum.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "IC Number cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            String formatted = icNum.trim().replaceAll("-","");       
            if (!formatted.matches("^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{6}$")){
                JOptionPane.showMessageDialog(null, "Invalid IC format.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }else{
                return true;
            }
        }
    }
    
    public static boolean validateStreet(String street){
        if (street == null || street.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Street address cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    public static boolean validatePostcode(String postcode){
        if(postcode == null || !postcode.trim().matches("\\d{5}")){
            JOptionPane.showMessageDialog(null, "Postcode must be 5 digits.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    public static boolean validateCity(String city){
        if(city == null || city.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "City cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    public static boolean validateState(String state){
        if(state == null || state.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "State cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    } 
    
    public static boolean validateBloodType(String bloodType){
        if(bloodType == null || bloodType.trim().isEmpty()){
            return true;
        }else{
            String type = bloodType.trim().toUpperCase();
            if(!type.matches("A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-")){
                JOptionPane.showMessageDialog(null, "Invalid blood type.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }
    
    public static boolean validateRating(int rating){
        if (rating < 1 || rating > 5){
            JOptionPane.showMessageDialog(null, "Rating must be between 1 and 5.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    public static boolean validateDiagnosis(String diagnosis){
        if(diagnosis == null || diagnosis.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Diagnosis cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    // Check whether email already exists before registration
    public static boolean emailExists(String email) throws IOException{
    
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        
        for (String[] user : users){
            
            String storedEmail = user[6];
            
            if(storedEmail.equals(email.trim())){
                return true;
            }
        }
        
        return false;
    }
    
    // Check existence
    public static boolean icExists(String icNum) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        
        String formattedIc = Validator.formatIcNum(icNum);
        
        for (String[] user : users){
            
            String storedIc = user[3];
            
            if(storedIc.equals(formattedIc)){
                return true;
            }
        }
        
        return false;
    }
    
//    public static String generateUserId(String role) throws IOException{
//        
//        String userId;
//    
//        do{
//            userId = IdGenerator.generateId(role);
//        }while(userIdExists(userId));
//        
//        return userId;
//    }
    
    public static boolean userIdExists(String userId)throws IOException{
        
        ArrayList<String[]> users =  FileManager.readFile(FilePath.USER.get());
        
        for (String[] user : users){
            
            if (user.length > 0 && user[0].equals(userId)){
                return true;
            }
        }
        
        return false;
    }
    
    public static boolean validateStartEndTime(String startTime, String endTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        if (startTime != null && startTime != null) {
            LocalTime start = LocalTime.parse(startTime, formatter);
            LocalTime end = LocalTime.parse(endTime, formatter);
            if (!start.isBefore(end)) {
                JOptionPane.showMessageDialog(null, "Start time should be earlier than end time.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }        
        return true;
    }
    
    //later change to textformatter class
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
    
    public static boolean validateDepartment(String department){
        if(department == null || department.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Department cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
}
