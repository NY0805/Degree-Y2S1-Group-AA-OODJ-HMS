/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import util.Validator;

public class Admin extends User {
    
    //private String department;
    private String accessLevel; // e.g., "Super Admin", "System Admin"
    private static final String[] adminHeader = {"Admin ID", "Name","Access Level"};

    public Admin(String userId, String name, String icNum, String password, String email, 
            String phoneNum, String accessLevel, String accountStatus, String lastLogin, String lastPwdChange, String accountCreated) {
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        
//        String departmentError = setDepartment(department);
//        if (departmentError != null) {
//            System.out.println(departmentError);
//        }
        
        String accessLevelError = setAccessLevel(accessLevel);
        if (accessLevelError != null) {
            System.out.println(accessLevelError);
        }
    }

    public static String[] getAdminHeader() {
        return adminHeader;
    }
    
    @Override
    public String getRole() {
        return "Admin";
    }

//    public String getDepartment() {
//        return department;
//    }

    public String getAccessLevel() {
        return accessLevel;
    }

//    public String setDepartment(String department) {
//        if (department == null || department.trim().isEmpty()) {
//            return "Department cannot be empty";
//        }
//        this.department = department.trim();
//        return null;
//    }

    public String setAccessLevel(String accessLevel) {
        if (accessLevel == null || accessLevel.trim().isEmpty()) {
            return "Access level cannot be empty";
        }
        this.accessLevel = accessLevel.trim();
        return null;
    }
}