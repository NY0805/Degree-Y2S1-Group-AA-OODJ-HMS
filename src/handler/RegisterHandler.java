/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;
import java.util.ArrayList;
import model.User;
import util.FileManager;


public class RegisterHandler {
    
    private static final String USER_FILE = "data/users.txt";
    private static final String PATIENT_FILE = "data/patients.txt";
    
    // Check whether email already exists before registration
    public static boolean emailExists(String email){
    
        ArrayList<String> users = FileManager.readLines(USER_FILE);
        
        for (String line : users){
            
            String[] data = line.split("\\|", -1); // -1 --> preserved the empty info
            if(data.length == 7){
                String storedEmail = data[4];
                if(storedEmail.equals(email)){
                    return true;
                }
            }
        }
        
        return false;
    }
    
    // Check whether ic number already exists before registration
    public static boolean icExists(String icNum){
        
        ArrayList<String> users = FileManager.readLines(USER_FILE);
        
        for (String line : users){
            
            String[] data = line.split("\\|", -1 );
            if(data.length == 7){
                String storedIc = data[3];
                
                if(storedIc.equals(icNum)){
                    return true;
                }
            }
        }
        
        return false;
    }
    
    private static ArrayList<String> getExistingUserIds(){
        
        ArrayList<String> users = FileManager.readLines(USER_FILE);
        ArrayList<String> userIds = new ArrayList<>();
        
        for(String line : users){
            
            String[] data = line.split("\\|", -1);
            if(data.length == 7){
                userIds.add(data[0]);
            }
        }
        
        return userIds;
    }
}
    

