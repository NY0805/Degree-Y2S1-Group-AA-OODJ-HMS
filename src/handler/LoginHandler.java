/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.util.ArrayList;
import util.FileManager;
import model.FilePath;


public class LoginHandler {
    
    //Patient login using email and password
    public static String loginPatient(String email, String password){
        
        ArrayList<String> users = FileManager.readLines(FilePath.USER.get());
        for(String line : users){
            String[] data = line.split("\\|", -1);
            if(data.length == 7){
                String role = data[1];
                String storedEmail = data[4];
                String storedPassword = data[6];
                
                if(role.equals("Patient") && storedEmail.equals(email.trim()) && storedPassword.equals(password)){
                    return data[0];
                }
            }
        }
        return null;
    }
    
    //Staff login using EMPID and password
    public static String loginStaff(String userId, String password){
        
        ArrayList<String> users = FileManager.readLines(FilePath.USER.get());
        for(String line : users){
            String[] data = line.split("\\|", -1);
            if(data.length == 7){
                String role = data[1];
                String storedId = data[0];
                String storedPassword = data[6];
                
                if(!role.equals("Patient") && storedId.equals(userId.trim()) && storedPassword.equals(password)){
                    return data[0];
                }
            }
        }
        return null;
    }
    
}
