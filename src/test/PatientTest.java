/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

import model.Address;
import model.User;

public class PatientTest extends User {
    
    public static final String ROLE_PREFIX = "P";
    
    public PatientTest(String userId, String name, String icNum, String password, String email,
            String phoneNum, String emergencyNum, Address address, String accountStatus){
        
        super(userId, name, icNum, password, email,phoneNum, accountStatus);
    }
    
    @Override
    public String getRole(){
        return "Patient";
    }
}
