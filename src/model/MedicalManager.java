/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.awt.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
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
    
    public String getTotalManagedDoctor(String currentManagerId) throws IOException {
        int doctorManagedNum = 0;
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        for (String[] doctor : doctors) {
            if (doctor[5].equals(currentManagerId)) {
                doctorManagedNum += 1;
            }
        }
        return String.valueOf(doctorManagedNum);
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
    
    public static boolean addDptDoctor(JPanel pnAddDoctorCheckbox, Department department, String selectedDepartmentId, 
            JLabel lbTotalDoctor, String currentManagerId) {
        try {
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            String doctorId = "";
            for (Component component : pnAddDoctorCheckbox.getComponents()) {
                JCheckBox checkBox = (JCheckBox) component;
                if (checkBox.isSelected()) {
                    doctorId = (String) checkBox.getClientProperty("doctorId");
                    for (String[] doctor : doctors) {
                        if (doctor[0].equals(doctorId)) {
                            doctor[2] = selectedDepartmentId;
                            
                            FileManager.updateData(true, doctorId, Doctor.getDoctorHeader(), doctor, 
                                    FilePath.DOCTOR.get(), null, null);
                            break;
                        }
                    }
                }
            }
            if (doctorId.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please select at least one doctor.");
                return false;
            }
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            for (String[] dpt : departments) {
                if (dpt[0].equals(selectedDepartmentId)) {
                    int doctorCount = 0;
                    for (String[] doctor : doctors) {
                        if (doctor[2].equals(selectedDepartmentId) && doctor[5].equals(currentManagerId)) {
                            doctorCount++;
                        }
                    }
                    dpt[5] = String.valueOf(doctorCount);

                    lbTotalDoctor.setText(String.valueOf(dpt[5]) + " Doctor(s)");
                    FileManager.updateData(true, selectedDepartmentId, department.getDepartmentHeader(), dpt, FilePath.DEPARTMENT.get(), "Doctor(s) successfully added to department.", null);
                    break;
                }
            }
        } catch (IOException ex) {
            System.getLogger(MedicalManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        return true;
    }
    
    public static boolean removeDptDoctor(JTable tableDptDoctorList, Department department, 
            String selectedDepartmentId, JLabel lbTotalDoctor, String currentManagerId) {
        try {
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            
            int selectedDoctorRow = tableDptDoctorList.getSelectedRow();
            String selectedDoctorId = tableDptDoctorList.getValueAt(selectedDoctorRow, 0).toString();
            for (String[] doctor : doctors) {
                if (doctor[0].equals(selectedDoctorId)) {
                    if (doctor[5].equals(currentManagerId)) {
                        int removeDoctor = JOptionPane.showConfirmDialog(null, "Are you sure you want to remove doctor " + doctor[1] + "?", "Remove Doctor", JOptionPane.YES_NO_OPTION);
                        if (removeDoctor != JOptionPane.YES_OPTION) {
                            return false;
                        }
                        doctor[2] = "-";
                        FileManager.updateData(true, selectedDoctorId, Doctor.getDoctorHeader(), doctor, 
                                FilePath.DOCTOR.get(), doctor[1] + " successfully removed from " + department.getDptName(), null);
                        break;
                    } else {
                        JOptionPane.showMessageDialog(null, doctor[1] + " is not assigned to you. You cannot remove this doctor.");
                        return false;
                    }
                    
                }
            }
            for (String[] dpt : departments) {
                if (dpt[0].equals(selectedDepartmentId)) {
                    dpt[5] = String.valueOf(Integer.parseInt(dpt[5]) - 1);

                    lbTotalDoctor.setText(String.valueOf(dpt[5]) + " Doctor(s)");
                    FileManager.updateData(true, selectedDepartmentId, department.getDepartmentHeader(), dpt, FilePath.DEPARTMENT.get(), null, null);
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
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
    
    public static boolean addCheckup(String checkupId, String checkupName, String checkupDesc, String checkupCategory, 
            ArrayList<String> assessmentArray, double checkupFee, int checkupDuration, String checkupStatus) throws IOException {
        
        if (!Validator.validateName(checkupName, "Checkup name")) {
            return false;
        }
        if (assessmentArray.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select at least one assessment.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (Validator.checkDuplicateCheckupName(null, checkupName)) {
            JOptionPane.showMessageDialog(null, "Checkup name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        Checkup checkup = new Checkup(checkupId, checkupName, checkupDesc, checkupCategory, assessmentArray, checkupFee, checkupDuration, checkupStatus);
        FileManager.updateData(false, checkupId, checkup.getCheckupHeader(), checkup.getData(), FilePath.CHECKUP.get(), null, "Checkup created successfully!");
        
        return true;
    }
    
    public static boolean modifyCheckup(Checkup checkup, JPanel gridPanel, String selectedCheckupId, String checkupName, String checkupDesc, 
            String checkupCategory, String checkupAssessment, String checkupFee, String checkupDuration, String checkupStatus) throws IOException {
        
        String[] originalData = checkup.getData();
        String[] checkupData = {selectedCheckupId, checkupName, checkupDesc, 
            checkupCategory, checkupAssessment, checkupFee, checkupDuration, checkupStatus};
        
        if (Arrays.equals(originalData, checkupData)) {
            return false;
        }
        if (!Validator.validateName(checkupName, "Checkup name")) {
            return false;
        }
        if (Checkup.getAssessmentFromCheckBox(gridPanel).isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select at least one assessment.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (Validator.checkDuplicateCheckupName(selectedCheckupId, checkupName)) {
            JOptionPane.showMessageDialog(null, "Checkup name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        FileManager.updateData(true, selectedCheckupId, checkup.getCheckupHeader(), checkupData, FilePath.CHECKUP.get(), "Checkup updated successfully!", null);
        return true;
    }
    
    public static boolean addAssessment(String assessmentId, String assessmentName, String assessmentDesc, 
            double assessmentFee, int assessmentDuration, String assessmentStatus) throws IOException {
        
        if (!Validator.validateName(assessmentName, "Assessment name")) {
            return false;
        }
        if (assessmentFee == 0) {
            JOptionPane.showMessageDialog(null, "Please fill in assessment fee", null, JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (assessmentDuration == 0) {
            JOptionPane.showMessageDialog(null, "Please fill in duration.", null, JOptionPane.ERROR_MESSAGE);
            return false;
        }        
        if (Validator.checkDuplicateAssName(null, assessmentName)) {
            JOptionPane.showMessageDialog(null, "Assessment name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        Assessment assessment = new Assessment(assessmentId, assessmentName, assessmentDesc, assessmentFee, assessmentDuration, assessmentStatus);
        FileManager.updateData(false, assessmentId, assessment.getAssessmentHeader(), assessment.getData(), FilePath.ASSESSMENT.get(), null, "Assessment created successfully!");
        
        return true;
    }
    
    public static boolean modoifyAssessment(Assessment assessment, String selectedAssessmentId, String assName, 
            String assDesc, String assFee, String assDuration, String assStatus) throws IOException {
        
        if (assFee.equals("0.00")) {
            JOptionPane.showMessageDialog(null, "Assessment fee cannot be 0.", null, JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (assDuration.equals("0")) {
            JOptionPane.showMessageDialog(null, "Duration cannot be 0.", null, JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        String[] originalData = assessment.getData();
        String[] assessmentData = {selectedAssessmentId, assName, assDesc, assFee, assDuration, assStatus};        
        //if data is not modified, don't save
        if (Arrays.equals(originalData, assessmentData)) {
            return false;
        }
        if (!Validator.validateName(assName, "Assessment name")) {
            return false;
        }
        if (Validator.checkDuplicateAssName(selectedAssessmentId, assName)) {
            JOptionPane.showMessageDialog(null, "Assessment name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        FileManager.updateData(true, selectedAssessmentId, assessment.getAssessmentHeader(), assessmentData, FilePath.ASSESSMENT.get(), "Assessment updated successfully!", null);
        return true;
    }
    
    public static void approveRequest(LeaveRequest leaveRequest, String selectedRequestId, String requestStatus) throws IOException {
        ArrayList<String[]> requests = FileManager.readFile(FilePath.LEAVE_REQUEST.get());
        for (String[] request : requests) {
            if (request[0].equals(selectedRequestId)) {
                request[6] = requestStatus;

                FileManager.updateData(true, selectedRequestId, leaveRequest.getRequestHeader(), request, FilePath.LEAVE_REQUEST.get(), "Request updated successfully!", null);                    
                break;
            }
        }
    }
    
    public static boolean changeManagerPassword(User currentManager, String currentManagerId, String oldPassword, String newPassword) throws IOException {
        boolean changePassword = currentManager.changePassword(oldPassword, newPassword);
        if (!changePassword) {
            return false;
        }
        ArrayList<String[]> managers = FileManager.readFile(FilePath.USER.get());
        for (String[] manager : managers) {
            if (manager[0].equals(currentManagerId)) {
                    manager[8] = currentManager.getPassword();
                    manager[11] = currentManager.getLastPwdChange();
                FileManager.updateData(true, currentManagerId, getUserHeader(), manager, FilePath.USER.get(), "Password changed successfully!", null);
                break;
            }
        }
        
        return true;
    }

}
