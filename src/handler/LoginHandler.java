/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.util.ArrayList;
import util.FileManager;
import model.FilePath;


public class LoginHandler {
    
    //Patient login using email and password
    public static String loginPatient(String email, String password) throws IOException{
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for (String[] user : users){
            if(user.length >= 10){
                String role = user[1];
                String storedEmail = user[6];
                String storedPassword = user[8];
                String status = user[9];
                
                if(role.equals("Patient") && storedEmail.equals(email.trim()) && storedPassword.equals(password) && status.equals("Active")){
                    return user[0];
                }
            }
        }
        
        return null;
    }
    
    //Staff login using EMPID and password
    public static String loginStaff(String userId, String password)throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for (String[] user : users){
            if(user.length >= 7){
                String role = user[1];
                String storedId = user[0];
                String storedPassword = user[8];
                String status = user[9];
                
                if(!role.equals("Patient") && storedId.equals(userId.trim()) && storedPassword.equals(password) && status.equals("Active")){
                    return user[0];
                }
            }
        }
        
        return null;
    }
    
    public static String getUserRole(String userId) throws IOException{
        
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        for(String[] user: users){
            if(user.length >= 7){
                String storedId = user[0];
                
                if(storedId.equals(userId)){
                    return user[1];
                }
            }
        }
        
        return null;
    }
    
    public static String[] getUserProfile(String userId) throws IOException {
        
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.USER.get());

        for (String[] row : dataList) {
            if (row[0].equals(userId)) {
                return row;
            }
        }

        return null;
    }
}
