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
    
    public MedicalManager(String userId, String name, String icNum, String password, String email, String phoneNum){
        
        super(userId, name, icNum, password, email, phoneNum);
        
    }
    
    @Override
    public String getRole(){
        return "Medical Manager";
    }
    
    public static void loadProfile(String userId, JLabel id, JTextField name, JTextField phoneNum, JTextField email) throws IOException {
        
        String[] manager = LoginHandler.getUserProfile(userId);

        if (manager != null) {
            id.setText(manager[0]);
            name.setText(manager[2]);
            phoneNum.setText(manager[5]);
            email.setText(manager[4]);
        }
    }
}
