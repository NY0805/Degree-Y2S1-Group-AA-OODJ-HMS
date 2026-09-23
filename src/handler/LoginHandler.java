/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import model.Doctor;
import model.MedicalManager;
import model.Patient;
import static handler.PatientProfileHandler.prefillAddress;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import model.Address;
import model.Admin;
import util.FileManager;
import model.FilePath;
import model.User;


public class LoginHandler {
    
    //Patient login using email and password
    public static String loginPatient(String email, String password) throws IOException{
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for (String[] user : users){
            if(user.length >= 12){
                String role = user[1];
                String storedEmail = user[6];
                String storedPassword = user[8];
                String status = user[9];
                
                if(role.equals("Patient") && storedEmail.equals(email.trim()) && storedPassword.equals(User.hashPassword(password)) && status.equals("Active")){
                    return user[0];
                } else if (role.equals("Patient") && storedEmail.equals(email.trim()) && !storedPassword.equals(User.hashPassword(password)) && status.equals("Active")) {
                    return "Invalid password";
                }
            }
        }
        
        return null;
    }
    
    //Staff login using EMPID and password
    public static String loginStaff(String userId, String password)throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for (String[] user : users){
            if(user.length >= 12){
                String role = user[1];
                String storedId = user[0];
                String storedPassword = user[8];
                String status = user[9];
                
                if(!role.equals("Patient") && storedId.equals(userId.trim()) && storedPassword.equals(User.hashPassword(password)) && status.equals("Active")){
                    return user[0];
                }
            }
        }
        
        return null;
    }
    
    public static String getUserRole(String userId) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for(String[] user: users){
            if(user.length >= 12){
                String storedId = user[0];
                
                if(storedId.equals(userId)){
                    return user[1];
                }
            }
        }
        
        return null;
    }
       
    public static User getUserData(String userId) throws IOException {
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());

        for (String[] user : users) {

            if (user.length > 0 && user[0].equals(userId)) {
                String role = user[1];
                String name = user[2];
                String icNum = user[3];
                String email = user[6];
                String phoneNum = user[7];
                String password = user[8];
                String status = user[9];

                String lastLogin = user[10].equals("-") ? "-" : user[10];
                String lastPwdChange = user[11].equals("-") ? "-" : user[11];
                String accountCreated = user[12];

                switch (role.toUpperCase()) {
                    case "PATIENT":
                        ArrayList<String[]> patients = FileManager.readFile(FilePath.PATIENT.get());

                        for (String[] patient : patients) {
                            if (patient[0].equals(userId)) {

                                String emergencyNum = patient[2];
                                String[] addressParts = prefillAddress(patient[3]);

                                Address address = new Address(
                                        addressParts[0],
                                        addressParts[1],
                                        addressParts[2],
                                        addressParts[3]
                                );

                                String bloodType = patient[4];
                                String allergies = patient[5];

                                return new Patient(userId, name, icNum, password, email, phoneNum, address,
                                        emergencyNum, bloodType, allergies, status, lastLogin, lastPwdChange, accountCreated
                                );
                            }
                        }
                        break;
                    
                    case "MEDICAL MANAGER":
                        ArrayList<String[]> managers = FileManager.readFile(FilePath.MEDICAL_MANAGER.get());

                        for (String[] manager : managers) {
                            if (manager[0].equals(userId)) {

                                String biography = manager[2];
                                String qualifications = manager[3];

                                return new MedicalManager(userId, name, icNum, password, email, phoneNum,
                                         status, lastLogin, lastPwdChange, accountCreated, biography, qualifications
                                );
                            }
                        }
                        break;
                        
                    case "DOCTOR":
                        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());

                        for (String[] doctor : doctors) {
                            if (doctor[0].equals(userId)) {

                                String department = doctor[2];
                                String biography = doctor[3];
                                String qualifications = doctor[4];
                                String managerId = doctor[5];

                                return new Doctor(userId, name, icNum, password, email, phoneNum,
                                         status, lastLogin, lastPwdChange, accountCreated, department, biography, qualifications, managerId
                                );
                            }
                        }
                        break;
                        
                    case "ADMIN":
                        ArrayList<String[]> admins = FileManager.readFile(FilePath.ADMIN.get());

                        for (String[] admin : admins) {
                            if (admin[0].equals(userId)) {

                                String accessLevel = admin[2];                               

                                return new Admin(userId, name, icNum, password, email, phoneNum,
                                         status, lastLogin, lastPwdChange, accountCreated, accessLevel
                                );
                            }
                        }
                        break;
                        
                    default: return null;
                }
            }            
        }
        return null;
    }
    
    public static void updateLastLogin(String userId) throws IOException {
        
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.USER.get());
        
        for (String[] row : dataList) {
            if (row[0].equals(userId)) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a");
                String formattedAccountCreated = LocalDateTime.now().format(formatter);
                row[10] = formattedAccountCreated;
                
                FileManager.updateData(true, userId, User.getUserHeader(), row, FilePath.USER.get(), null, null);
                break;
            }
        }
    }

}
