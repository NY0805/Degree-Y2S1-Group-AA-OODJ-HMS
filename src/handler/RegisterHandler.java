/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import model.Doctor;
import model.MedicalManager;
import model.Patient;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import model.Admin;
import model.FilePath;
import model.User;
import util.FileManager;
import util.Validator;
import util.IdGenerator;
import util.TextFormatter;


public class RegisterHandler {
        
    public static String[] getHeader(String role) {
        if (role.equals("patient")) {
            return Patient.getPatientHeader();
        } else if (role.equals("doctor")) {
            return Doctor.getDoctorHeader();
        } else if (role.equals("manager")) {
            return MedicalManager.getManagerHeader();
        } else if (role.equals("admin")) {
            return Admin.getAdminHeader();
        }
        return null;
    }
    
    public static boolean registerUser(String name, String icNum, String role, String phoneNum, 
            String email, String password, String emergencyNum, String address) throws IOException {

        if (!Validator.validateName(name, "Name")
                || !Validator.validateIcNum(icNum)
                || !Validator.validateEmail(email)
                || !Validator.validatePhoneNum(phoneNum)
                || !Validator.validatePassword(password)) {
            return false;
        }

        if (address == null || address.trim().isEmpty()) {
            address = "-";
        }
        
        if (emergencyNum == null || emergencyNum.trim().isEmpty()) {
            emergencyNum = "-";
        } else if (!Validator.validatePhoneNum(emergencyNum)) {
            return false;
        } else {
            emergencyNum = TextFormatter.finalPhoneNum(emergencyNum);
        }

        if(Validator.emailExists(email)){
            JOptionPane.showMessageDialog(null, "Email is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if(Validator.icExists(icNum)){
            JOptionPane.showMessageDialog(null, "IC number is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String type = role.toLowerCase().replace(" ", "_");
        String userId;
        password = User.hashPassword(password);

        do {
            userId = IdGenerator.generateId(type);
        } while (Validator.userIdExists(userId));

        String ic = TextFormatter.formatIcNum(icNum);
        LocalDateTime accountCreated = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a");
        String formattedAccountCreated = accountCreated.format(formatter);

        String[] userData = {
            userId,
            role,
            name.trim().toUpperCase(),
            ic,
            TextFormatter.getGenderFromIc(ic),
            TextFormatter.getDobFromIc(ic).toString(),
            email.trim(),
            TextFormatter.finalPhoneNum(phoneNum),
            password,
            "Active",
            "-",
            "-",
            formattedAccountCreated
        };

        String[] roleData, header;
        String file;

        switch (role.toUpperCase()) {
            case "PATIENT":
                header = getHeader("patient");
                file = FilePath.PATIENT.get();
                roleData = new String[]{userId, name.trim(), emergencyNum, address.trim(), "-", "-"};
                break;

            case "DOCTOR":
                header = getHeader("doctor");
                file = FilePath.DOCTOR.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-", "-", "-"};
                break;

            case "MEDICAL MANAGER":
                header = getHeader("manager");
                file = FilePath.MEDICAL_MANAGER.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-", "-"};
                break;

            case "ADMIN":
                header = getHeader("admin");
                file = FilePath.ADMIN.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-"};
                break;

            default:
                return false;
        }

        FileManager.updateData(false, userId, User.getUserHeader(), userData, FilePath.USER.get(), null, null);
        FileManager.updateData(false, userId, header, roleData, file, null, "Account registered successfully!");

        return true;
    }
    
    
    // !!!!! not used !!!!!
    public static boolean registerPatient(String name, String icNum, String email, String phoneNum, String emergencyNum, String address, String password) throws IOException{
        
//        if (!Validator.validateName(name, "Name") || 
//                !Validator.validateIcNum(icNum) || 
//                !Validator.validateEmail(email) || 
//                !Validator.validatePhoneNum(phoneNum) ||
//                !Validator.validatePhoneNum(emergencyNum) || 
//                !Validator.validatePassword(password)) {
//            
//            return false;
//        }
//        
//        if(address == null || address.trim().isEmpty()){
//            JOptionPane.showMessageDialog(null, "Address cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
//            return false;
//        }
//        
//        if(Validator.emailExists(email)){
//            JOptionPane.showMessageDialog(null, "Email is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
//            return false;
//        }
//        
//        if(Validator.icExists(icNum)){
//            JOptionPane.showMessageDialog(null, "IC number is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
//            return false;
//        }
//        
//        String patientId;
//        do {
//            patientId = IdGenerator.generateId("patient");
//        }while(Validator.userIdExists(patientId));   
//        
//        String formattedIc = TextFormatter.formatIcNum(icNum);        
//        String gender = TextFormatter.getGenderFromIc(formattedIc);        
//        String dob = TextFormatter.getDobFromIc(formattedIc).toString();
//        LocalDateTime accountCreated = LocalDateTime.now();
//        
//        String[] userData = {
//            patientId,
//            "Patient",
//            name.trim().toUpperCase(),
//            formattedIc,
//            gender,
//            dob,
//            email.trim(),
//            TextFormatter.finalPhoneNum(phoneNum),
//            password,
//            "Active",
//            "-",
//            "-",
//            String.valueOf(accountCreated)
//        };
//        
//        String[] patientData= {
//            patientId,
//            TextFormatter.finalPhoneNum(emergencyNum),
//            address.trim(),
//            "",
//            ""
//        };
//                
//        FileManager fileManager = new FileManager();
//        
//        fileManager.updateData(false, patientId, userHeader, userData, FilePath.USER.get(), null, null);
//        fileManager.updateData(false, patientId, patientHeader, patientData, FilePath.PATIENT.get(),null, "Account registered successfully! Please login.");
        return true;
    }
    
}
