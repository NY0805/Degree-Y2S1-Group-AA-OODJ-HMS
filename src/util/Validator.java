/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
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
            String formatted = TextFormatter.formatPhoneNum(phoneNum);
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
        if(bloodType == null || bloodType.trim().isEmpty() ||bloodType.trim().equals("-")){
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
    
    public static boolean validateStartEndDate(LocalDate startDate, LocalDate endDate) throws IOException {
        ArrayList<String[]> shifts = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);

        LocalDate earliestDate = null;
        LocalDate latestDate = null;

        for (String[] shift : shifts) {
            LocalDate shiftDate = LocalDate.parse(shift[6], formatter);
            if (earliestDate == null || shiftDate.isBefore(earliestDate)) {
                earliestDate = shiftDate;
            }
            if(latestDate == null || shiftDate.isAfter(latestDate)) {
                latestDate = shiftDate;
            }
        }
        if (startDate.equals(endDate)) {
            return true;
        }
        if (!startDate.isBefore(endDate)) {
            JOptionPane.showMessageDialog(null, "Start date should be earlier than end date.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    public static boolean validateShiftTime(String scheduleDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate date = LocalDate.parse(scheduleDate.split(", ")[0], formatter);
        if (date.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(null, "You cannot schedule a shift for the previous date.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    public static boolean validateShiftTypeTime(String scheduledDate, String shiftType) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);

        LocalDate shiftDate = LocalDate.parse(scheduledDate, dateFormatter);

        LocalTime shiftStartTime;

        switch (shiftType) {
            case "Morning" -> shiftStartTime = LocalTime.of(6, 0);

            case "Afternoon" -> shiftStartTime = LocalTime.of(14, 0);

            case "Night" -> shiftStartTime = LocalTime.of(22, 0);

            default -> shiftStartTime = LocalTime.MIDNIGHT; //00:00
        }
        LocalDateTime shiftStart = LocalDateTime.of(shiftDate, shiftStartTime);
        LocalDateTime now = LocalDateTime.now(); //get current time in yyyy-mm-dd HH:mm

        return now.isBefore(shiftStart); //check whether current time is before shift start
    }
    
    public static boolean validateLeaveDate(LocalDate leaveStart, LocalDate leaveEnd){
        if(leaveStart == null || leaveEnd == null){
            return false;
        }
        if(leaveStart.isBefore(LocalDate.now())){
            return false;
        }
        if(leaveEnd.isBefore(leaveStart)){
            return false;
        }
        return true;
    }
    
    public static boolean validateDepartment(String department){
        if(department == null || department.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Department cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }else{
            return true;
        }
    }
    
    public static boolean validateHOD(String HOD, String departmentId) throws IOException {
        ArrayList<String[]> departments =  FileManager.readFile(FilePath.DEPARTMENT.get());
        if (HOD == null || HOD.equals("Select Doctor")) {
            return true;
        }
        
        for (String[] department : departments) {
            if(department[0].equals(departmentId)) {
                continue;
            }
            if (department[3].equals(HOD)){
                JOptionPane.showMessageDialog(null, "Selected doctor has been assigned for other department.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    public static boolean validateSystolic(String systolic) {
        if (systolic == null || systolic.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(systolic.trim());
            return value >= 50 && value <= 250;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateDiastolic(String diastolic) {
        if (diastolic == null || diastolic.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(diastolic.trim());
            return value >= 30 && value <= 150;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validateTemperature(String temperature) {
        if (temperature == null || temperature.trim().isEmpty()) {
            return false;
        }
        
        String temp = temperature.trim(); 
        if (!temp.matches("\\d+(\\.\\d)?")) {
            return false;
        }        
        
        try {
            double value = Double.parseDouble(temp);
            return value >= 30.0 && value <= 45.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateHeartRate(String heartRate) {
        if (heartRate == null || heartRate.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(heartRate.trim());
            return value >= 30 && value <= 250;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateBloodPressure(String systolic, String diastolic) {
        if (!validateSystolic(systolic) || !validateDiastolic(diastolic)) {
            return false;
        }
        int sys = Integer.parseInt(systolic.trim());
        int dia = Integer.parseInt(diastolic.trim());
        return sys > dia;
    }
    
    // Check existence
    public static boolean icExists(String icNum) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        
        String formattedIc = TextFormatter.formatIcNum(icNum);
        
        for (String[] user : users){
            
            String storedIc = user[3];
            
            if(storedIc.equals(formattedIc)){
                return true;
            }
        }
        
        return false;
    }
    
    public static boolean userIdExists(String userId)throws IOException{
        
        ArrayList<String[]> users =  FileManager.readFile(FilePath.USER.get());
        
        for (String[] user : users){
            
            if (user.length > 0 && user[0].equals(userId)){
                return true;
            }
        }
        
        return false;
    }
    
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
    
    //check duplicate
    public static boolean checkDuplicateDptName(String departmentId, String departmentName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.DEPARTMENT.get());

        for (String[] row : dataList) {
            if (departmentId != null && row[0].equals(departmentId)) {
                continue;
            }            
            if (row[1].equalsIgnoreCase(departmentName)) {
                return true;
            }
        }

        return false;
    }
    
    public static boolean checkDuplicateAssName(String assId, String assName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.ASSESSMENT.get());
        for (String[] row : dataList) {
            if (assId != null && row[0].equals(assId)) {
                continue;
            }
            if (row[1].equalsIgnoreCase(assName)) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean checkDuplicateCheckupName(String checkupId, String checkupName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.CHECKUP.get());

        for (String[] row : dataList) {
            if (checkupId != null && row[0].equals(checkupId)) {
                continue;
            }
            if (row[1].equalsIgnoreCase(checkupName)) {
                return true;
            }
        }

        return false;
    }
    
    public static boolean checkDuplicateShift(String[] shiftData) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        
        for (String[] row : dataList) {
            if (row[0].equals(shiftData[0])) {
                continue;
            }
            //doctor ID, working hours, scheduled date
            if (row[3].equals(shiftData[3]) && row[5].equals(shiftData[5]) && row[6].equals(shiftData[6])) {
                return true;
            }
        }
        return false;
    }
}
