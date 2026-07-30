/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import model.User;
import java.util.List;

public class IdGenerator {
    
    public static String generateUserId(List<User> existingUsers, String rolePrefix){
        int nextNum =1;
        
        for(User u : existingUsers){
            String id = u.getUserId();
            
            if (id != null && id.startsWith(rolePrefix)){
                String idNum = id.substring(rolePrefix.length());
                
                int currentNum = Integer.parseInt(idNum);
                if(currentNum >= nextNum){
                    nextNum = currentNum + 1;
                }
            }
        }
        
        return String.format("%s%03d", rolePrefix, nextNum);
    }
}
