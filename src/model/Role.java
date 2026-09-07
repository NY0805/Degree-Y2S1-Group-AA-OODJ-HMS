/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package model;

// !!!!!!!!!!! unused file !!!!!!!!!!!
public enum Role {
    PATIENT("P"),
    DOCTOR("D"),
    ADMIN("A"),
    MEDICAL_MANAGER("M");
    
    private final String prefix;
    
    Role(String prefix){
        this.prefix = prefix;
    }
    
    public String getPrefix(){
        return prefix;
    }
}
