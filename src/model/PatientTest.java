/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PatientTest extends User {
    
    public static final String ROLE_PREFIX = "P";
    
    public PatientTest(String userId, String name, String icNum, String password, String email,
            String phoneNum, String emergencyNum, Address address, String accountStatus, 
            String lastLogin, String lastPwdChange, String accountCreated){
        
        super(userId, name, icNum, password, email,phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
    }
    
    @Override
    public String getRole(){
        return "Patient";
    }
}
