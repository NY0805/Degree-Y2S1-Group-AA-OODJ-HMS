/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Pure data class. All file I/O lives in handler.AdminHandler.
 */
public class AdministrativeStaff {
    private String adminLevel;

    public AdministrativeStaff() {
        this.adminLevel = "Standard";
    }

    public AdministrativeStaff(String adminLevel) {
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }
}