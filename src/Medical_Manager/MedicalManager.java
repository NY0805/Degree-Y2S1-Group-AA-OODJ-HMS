/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import handler.LoginHandler;
import java.io.IOException;
import javax.swing.JLabel;
import javax.swing.JTextField;
import model.Address;
import model.User;

/**
 *
 * @author user
 */
public class MedicalManager extends User {
    
    private String lastLogin, lastPwdChange, accountCreated;
    
    public MedicalManager(String userId, String name, String icNum, 
            String password, String email, String phoneNum, String accountStatus){
        
        super(userId, name, icNum, password, email, phoneNum, accountStatus);
        this.lastLogin = lastLogin;
        this.lastPwdChange = lastPwdChange;
        this.accountCreated = accountCreated;
        
    }
    
    @Override
    public String getRole(){
        return "Medical Manager";
    }
        
    public void loadProfile(String userId, JLabel id, JTextField name, JLabel gender, 
            JLabel dob, JTextField phoneNum, JTextField email,
            JLabel role, JLabel accountStatus, JLabel lastLogin, 
            JLabel lastPwdchange, JLabel accountCreated, String[] manager) throws IOException {
       
        
        id.setText(getUserId());
        name.setText(getName());
        gender.setText(getGender());
        dob.setText(getDob().toString());
        phoneNum.setText(getPhoneNum());
        email.setText(getEmail());
        role.setText(getRole());
        accountStatus.setText(getAccountStatus());
        
        
        
        lastLogin.setText(manager[4]);
        lastPwdchange.setText(manager[4]);
        accountCreated.setText(manager[4]);
    }
}
