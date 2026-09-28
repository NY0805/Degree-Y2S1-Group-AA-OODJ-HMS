/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package model;

public enum FilePath {
    
    USER("src/data/users.txt"),
    ADMIN("src/data/admin.txt"),
    PATIENT("src/data/patients.txt"),
    DOCTOR("src/data/doctor.txt"),
    MEDICAL_MANAGER("src/data/medical_manager.txt"),
    MEDICAL_HISTORY("src/data/medical_history.txt"),
    DEPARTMENT("src/data/department.txt"),
    SHIFT_ROSTER("src/data/shift_roster.txt"),
    CHECKUP("src/data/checkup.txt"),
    ASSESSMENT("src/data/assessment.txt"),  
    LEAVE_REQUEST("src/data/leave_request.txt"),
    FEEDBACK("src/data/feedback.txt"),
    CLAIM("src/data/claims.txt"),
    ASSET("src/data/assets.txt"),
    APPOINTMENT("src/data/appointment.txt"),
    FINANCE("src/data/finance.txt"),
    INVOICE("src/data/invoice.txt"),
    ASSIGNMENT("src/data/assignment.txt"),
    INSURANCE("src/data/insurance.txt"),
    SETTINGS("src/data/settings.txt"),
    SLOT_AVAILABILITY("src/data/slot_availability.txt"),
    LAB_REPORT("src/data/lab_report.txt"),
    LAB_REQUEST("src/data/lab_request.txt"),
    ACTIVITY_LOG("src/data/activity_log.txt");
    
    private final String path;
    
    FilePath(String path){
        this.path = path;
    }
    
    public String get(){
        return path;
    }
}
