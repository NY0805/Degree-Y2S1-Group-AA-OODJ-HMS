/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import handler.LoginHandler;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.JLabel;
import javax.swing.JTextField;
import model.Address;
import model.User;

/**
 *
 * @author user
 */
public class MedicalManager extends User {
        
    private String biography;
    
    public MedicalManager(
            String userId, 
            String name, 
            String icNum, 
            String password,
            String email, 
            String phoneNum, 
            String accountStatus, 
            String lastLogin,
            String lastPwdChange, 
            String accountCreated, 
            String biography
    ){
        super(userId, name, icNum, password, email, phoneNum, accountStatus, lastLogin, lastPwdChange, accountCreated);
        this.biography = biography;
    }
    
    //getter  
    @Override
    public String getRole(){
        return "Medical Manager";
    }
    
    
}
