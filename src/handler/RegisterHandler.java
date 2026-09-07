/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.FilePath;
import util.FileManager;
import util.Validator;
import util.IdGenerator;
import util.TextFormatter;


public class RegisterHandler {
    
    private static final String[] userHeader = {"User ID","Role","Name","IC Number","Gender","Date of Birth","Email","Phone Number","Password","Status","Last Login","Last Password Change","Account Created At"};
    private static final String[] patientHeader = {"Patient ID", "Name", "Emergency Number", "Address", "Blood Type", "Allergies"};
    private static final String[] doctorHeader = {"Doctor ID", "Name", "Department","Biography"};
    private static final String[] adminHeader = {"Admin ID", "Name","Access Level"};
    private static final String[] managerHeader = {"Manager ID", "Name", "Biography"};
    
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
                header = patientHeader;
                file = FilePath.PATIENT.get();
                roleData = new String[]{userId, name.trim(), emergencyNum, address.trim(), "-", "-"};
                break;

            case "DOCTOR":
                header = doctorHeader;
                file = FilePath.DOCTOR.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-", "-"};
                break;

            case "MEDICAL MANAGER":
                header = managerHeader;
                file = FilePath.MEDICAL_MANAGER.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-"};
                break;

            case "ADMIN":
                header = adminHeader;
                file = FilePath.ADMIN.get();
                roleData = new String[]{userId, name.trim().toUpperCase(), "-"};
                break;

            default:
                return false;
        }

        FileManager fileManager = new FileManager();

        fileManager.updateData(false, userId, userHeader, userData, FilePath.USER.get(), null, null);

        fileManager.updateData(false, userId, header, roleData, file, null, "Account registered successfully!");

        return true;
    }
    
    public static boolean registerPatient(String name, String icNum, String email, String phoneNum, String emergencyNum, String address, String password) throws IOException{
        
        if (!Validator.validateName(name, "Name") || 
                !Validator.validateIcNum(icNum) || 
                !Validator.validateEmail(email) || 
                !Validator.validatePhoneNum(phoneNum) ||
                !Validator.validatePhoneNum(emergencyNum) || 
                !Validator.validatePassword(password)) {
            
            return false;
        }
        
        if(address == null || address.trim().isEmpty()){
            JOptionPane.showMessageDialog(null, "Address cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if(Validator.emailExists(email)){
            JOptionPane.showMessageDialog(null, "Email is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if(Validator.icExists(icNum)){
            JOptionPane.showMessageDialog(null, "IC number is already registered.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String patientId;
        do {
            patientId = IdGenerator.generateId("patient");
        }while(Validator.userIdExists(patientId));   
        
        String formattedIc = TextFormatter.formatIcNum(icNum);        
        String gender = TextFormatter.getGenderFromIc(formattedIc);        
        String dob = TextFormatter.getDobFromIc(formattedIc).toString();
        LocalDateTime accountCreated = LocalDateTime.now();
        
        String[] userData = {
            patientId,
            "Patient",
            name.trim().toUpperCase(),
            formattedIc,
            gender,
            dob,
            email.trim(),
            TextFormatter.finalPhoneNum(phoneNum),
            password,
            "Active",
            "-",
            "-",
            String.valueOf(accountCreated)
        };
        
        String[] patientData= {
            patientId,
            TextFormatter.finalPhoneNum(emergencyNum),
            address.trim(),
            "",
            ""
        };
                
        FileManager fileManager = new FileManager();
        
        fileManager.updateData(false, patientId, userHeader, userData, FilePath.USER.get(), null, null);
        fileManager.updateData(false, patientId, patientHeader, patientData, FilePath.PATIENT.get(),null, "Account registered successfully! Please login.");
        return true;
    }
    
//    public static boolean registerDoctor(String name, String icNum, String role, String phoneNum, String email, String password) throws IOException {
//        if (!Validator.validateName(name, "Name") || 
//                !Validator.validateIcNum(icNum) || 
//                !Validator.validateEmail(email) || 
//                !Validator.validatePhoneNum(phoneNum) ||
//                !Validator.validatePassword(password)) {
//            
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
//        String doctorId;
//        do {
//            doctorId = IdGenerator.generateId("doctor");
//        }while(Validator.userIdExists(doctorId));   
//        
//        String formattedIc = Validator.formatIcNum(icNum);        
//        String gender = Validator.getGenderFromIc(formattedIc);        
//        String dob = Validator.getDobFromIc(formattedIc).toString();
//        LocalDateTime accountCreated = LocalDateTime.now();
//        
//        String[] userData = {
//            doctorId,
//            role,
//            name.trim().toUpperCase(),
//            formattedIc,
//            gender,
//            dob,
//            email.trim(),
//            Validator.finalPhoneNum(phoneNum),
//            password,
//            "Active",
//            "-",
//            "-",
//            String.valueOf(accountCreated)
//        };
//        
//        String[] doctorData= {
//            doctorId,
//            name,
//            "-",
//            "-"
//        };
//                
//        FileManager fileManager = new FileManager();
//        
//        fileManager.updateData(false, doctorId, userHeader, userData, FilePath.USER.get(), null, null);
//        fileManager.updateData(false, doctorId, doctorHeader, doctorData, FilePath.DOCTOR.get(),null, "Account registered successfully!");
//        return true;
//    }
//    
//    public static boolean registerManager(String name, String icNum, String role, String phoneNum, String email, String password) throws IOException {
//        if (!Validator.validateName(name, "Name") || 
//                !Validator.validateIcNum(icNum) || 
//                !Validator.validateEmail(email) || 
//                !Validator.validatePhoneNum(phoneNum) ||
//                !Validator.validatePassword(password)) {
//            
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
//        String managerId;
//        do {
//            managerId = IdGenerator.generateId("manager");
//        }while(Validator.userIdExists(managerId));   
//        
//        String formattedIc = Validator.formatIcNum(icNum);        
//        String gender = Validator.getGenderFromIc(formattedIc);        
//        String dob = Validator.getDobFromIc(formattedIc).toString();
//        LocalDateTime accountCreated = LocalDateTime.now();
//        
//        String[] userData = {
//            managerId,
//            role,
//            name.trim().toUpperCase(),
//            formattedIc,
//            gender,
//            dob,
//            email.trim(),
//            Validator.finalPhoneNum(phoneNum),
//            password,
//            "Active",
//            "-",
//            "-",
//            String.valueOf(accountCreated)
//        };
//        
//        String[] managerData= {
//            managerId,
//            name,
//            "-"
//        };
//                
//        FileManager fileManager = new FileManager();
//        
//        fileManager.updateData(false, managerId, userHeader, userData, FilePath.USER.get(), null, null);
//        fileManager.updateData(false, managerId, managerHeader, managerData, FilePath.MEDICAL_MANAGER.get(),null, "Account registered successfully!");
//        return true;
//    }
//    
//    public static boolean registerAdmin(String name, String icNum, String role, String phoneNum, String email, String password) throws IOException {
//        if (!Validator.validateName(name, "Name") || 
//                !Validator.validateIcNum(icNum) || 
//                !Validator.validateEmail(email) || 
//                !Validator.validatePhoneNum(phoneNum) ||
//                !Validator.validatePassword(password)) {
//            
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
//        String adminId;
//        do {
//            adminId = IdGenerator.generateId("admin");
//        }while(Validator.userIdExists(adminId));   
//        
//        String formattedIc = Validator.formatIcNum(icNum);        
//        String gender = Validator.getGenderFromIc(formattedIc);        
//        String dob = Validator.getDobFromIc(formattedIc).toString();
//        LocalDateTime accountCreated = LocalDateTime.now();
//        
//        String[] userData = {
//            adminId,
//            role,
//            name.trim().toUpperCase(),
//            formattedIc,
//            gender,
//            dob,
//            email.trim(),
//            Validator.finalPhoneNum(phoneNum),
//            password,
//            "Active",
//            "-",
//            "-",
//            String.valueOf(accountCreated)
//        };
//        
//        String[] managerData= {
//            adminId,
//            name,
//            "-"
//        };
//                
//        FileManager fileManager = new FileManager();
//        
//        fileManager.updateData(false, adminId, userHeader, userData, FilePath.USER.get(), null, null);
//        fileManager.updateData(false, adminId, adminHeader, managerData, FilePath.ADMIN.get(),null, "Account registered successfully!");
//        return true;
//    }
//    
}
