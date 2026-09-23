/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.FilePath;
import model.User;
import util.FileManager;
import util.TextFormatter;
import util.Validator;

/**
 *
 * @author user
 */
public class MedicalManager extends User {
        
    private String biography, qualifications;
    
    private static final String[] ManagerHeader = {"Manager ID", "Name", "Biography", "Qualifications"};
    
    public MedicalManager(String userId, String name, String icNum, String password, String email, 
            String phoneNum, String accountStatus, String lastLogin, String lastPwdChange, 
            String accountCreated, String biography, String qualifications){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        this.biography = biography;
        this.qualifications = qualifications;
    }
    
    //getter
    @Override
    public String getRole(){
        return "Medical Manager";
    }
    
    public static String[] getManagerHeader() {
        return ManagerHeader;
    }
        
    public String getBiography() {
        return biography;
    }
    
    public String getQualifications() {
        return qualifications;
    }
    
    //methods
    public static boolean updateProfile(String id, String name, String email, String phoneNum, String biography) throws IOException {
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> managers = FileManager.readFile(FilePath.MEDICAL_MANAGER.get());
        
        if(!Validator.validateName(name, "Name") || !Validator.validateEmail(email) || !Validator.validatePhoneNum(phoneNum)) {
            return false;
        }
        
        name = name.trim().toUpperCase();
        email = email.trim();
        phoneNum = TextFormatter.finalPhoneNum(phoneNum);
        biography = biography.trim();
        
        for(String[] user : users){
            if (user.length >= 13 && user[0].equals(id)){
                if (!user[2].equals(name) || !user[6].equals(email) || !user[7].equals(phoneNum)) {
                    user[2] = name.trim().toUpperCase();
                    user[6] = email.trim();
                    user[7] = TextFormatter.finalPhoneNum(phoneNum);

                    FileManager.updateData(true, id, getUserHeader(), user, FilePath.USER.get(), null, null);
                }                              
                break;
            }
        }
        
        for(String[] manager : managers){
            if(manager[0].equals(id)){
                if (!manager[1].equals(name) || !manager[2].equals(biography)) {
                    manager[1] = name.trim().toUpperCase();
                    manager[2] = biography.trim();

                    FileManager.updateData(true, id, ManagerHeader, manager, FilePath.MEDICAL_MANAGER.get(),"Profile updated successfully!", null);
                }
                break;
            }
        }
        return true;
    }
    
    public static boolean addDepartment(String departmentId, String departmentName, String departmentDesc, 
            String headOfDepartment, String location, String departmentStatus) throws IOException {
        
        if (!Validator.validateName(departmentName, "Department name")) {
            return false;
        }        
        if(departmentDesc == null || departmentDesc.trim().isEmpty()) {
            departmentDesc= "-";
        }
        
        if (Validator.checkDuplicateDptName(null, departmentName)) {
            JOptionPane.showMessageDialog(null, "Department name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        Department department = new Department(departmentId, departmentName, departmentDesc, headOfDepartment, location, departmentStatus);
        FileManager.updateData(false, department.getDptId(), department.getDepartmentHeader(), 
                department.getData(), FilePath.DEPARTMENT.get(), null, "Department created successfully!");
        
        return true;
        
    }
    
    public static boolean modifyDepartment(Department department, String selectedDepartmentId, String departmentName, String departmentDesc, String headOfDepartment, 
            String location, String totalDoctor, String departmentStatus) throws IOException {
        
        if (!Validator.validateHOD(headOfDepartment, department.getData()[0])) {
            return false;
        }
        if (headOfDepartment.equals("Select Doctor")) {
            headOfDepartment = "-";
        }
        
        String[] originalData = department.getData();
        String[] currentData = {selectedDepartmentId, departmentName, departmentDesc, headOfDepartment, location, totalDoctor, departmentStatus};
        
        //if data is not modified, don't save
        if (Arrays.equals(originalData, currentData)) {
            return false;
        }
        if (!Validator.validateName(departmentName, "Department name")) {
            return false;
        }        
        if(departmentDesc == null || departmentDesc.trim().isEmpty()) {
            departmentDesc= "-";
        }        
        if (Validator.checkDuplicateDptName(selectedDepartmentId, departmentName)) {
            JOptionPane.showMessageDialog(null, "Department name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        FileManager.updateData(true, selectedDepartmentId, department.getDepartmentHeader(), 
                currentData, FilePath.DEPARTMENT.get(), "Department updated successfully!", null);
        
        return true;
    }
    
    public static boolean addShift(String shiftId, String shiftType, String shiftDepartment, String shiftDoctorId, 
            String shiftDoctorAssigned, String workingHours, String shiftScheduleDate) throws IOException {
        
        if (!Validator.validateShiftTime(shiftScheduleDate)) {
            return false;
        }
        if (!Validator.validateShiftTypeTime(shiftScheduleDate, shiftType)) {
            JOptionPane.showMessageDialog(null, "Schedule shift for the previous time is not allowed.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String[] shiftData = {shiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHours, shiftScheduleDate};
        
        if (Validator.checkDuplicateShift(shiftData)) {
            JOptionPane.showMessageDialog(null, shiftDoctorAssigned + " is currently unavailable for this shift. Please select another time.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }           

        ShiftRoster shiftRoster = new ShiftRoster(shiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHours, shiftScheduleDate);            
        FileManager.updateData(false, shiftRoster.getShiftId(), shiftRoster.getShiftHeader(), shiftRoster.getData(), FilePath.SHIFT_ROSTER.get(), null, "Shift created successfully!");
        
        return true;
    }
    
    public static boolean modifyShift(ShiftRoster shiftRoster, String selectedShiftId, String shiftType, String shiftDepartment, 
            String shiftDoctorId, String shiftDoctorAssigned, String workingHour, String shiftScheduleDate) throws IOException {
        
        String[] originalData = shiftRoster.getData();
        String[] shiftData = {selectedShiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHour, shiftScheduleDate};
        //if data is not modified, don't save
        if (Arrays.equals(originalData, shiftData)) {
            return false;
        }
        if (shiftDoctorAssigned.equals("Select Doctor")) {
            JOptionPane.showMessageDialog(null, "Please select a doctor to continue.", "Failed", JOptionPane.ERROR_MESSAGE);
                return false;
        }
        if (!Validator.validateShiftTime(shiftScheduleDate)) {
            return false;
        }
        if (!Validator.validateShiftTypeTime(shiftScheduleDate, shiftType)) {
            JOptionPane.showMessageDialog(null, "Schedule shift for the previous time is not allowed.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (Validator.checkDuplicateShift(shiftData)) {
            JOptionPane.showMessageDialog(null, shiftDoctorAssigned + " is currently unavailable for this shift. Please select another time.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        FileManager.updateData(true, selectedShiftId, shiftRoster.getShiftHeader(), shiftData, FilePath.SHIFT_ROSTER.get(), "Shift updated successfully!", null);
        return true;
    }
}
