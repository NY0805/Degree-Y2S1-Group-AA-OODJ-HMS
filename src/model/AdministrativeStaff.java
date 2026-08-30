/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author ASUS
 */
public class AdministrativeStaff {
    private String adminLevel;
    private static final String USERS_FILE = "users.txt";
    private static final String DOCTOR_FILE = "doctor.txt";

    public AdministrativeStaff() {
        this.adminLevel = "Standard";
    }

    public AdministrativeStaff(String adminLevel) {
        this.adminLevel = adminLevel;
    }

    public boolean createUserAccount(String userId, String name, String password, String email, String phone, String role, String status, String specialization) {
        // Append general user info to users.txt
        String userRecord = String.join("|", userId, name, password, email, phone, role, status);
        
        try (BufferedWriter userWriter = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            userWriter.write(userRecord);
            userWriter.newLine();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        // If the user role is Doctor, save entry into doctor.txt
        if ("Doctor".equalsIgnoreCase(role)) {
            String spec = (specialization != null && !specialization.trim().isEmpty()) ? specialization : "General";
            String doctorRecord = String.join("|", userId, name, spec, phone, email);
            
            try (BufferedWriter doctorWriter = new BufferedWriter(new FileWriter(DOCTOR_FILE, true))) {
                doctorWriter.write(doctorRecord);
                doctorWriter.newLine();
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }

        return true;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }
}
