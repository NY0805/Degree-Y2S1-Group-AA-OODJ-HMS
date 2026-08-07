/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import model.User;
import model.Feedback;
import java.util.List;
import model.Role;

public class IdGenerator {
    
    public static String generateUserId(List<User> existingUsers, Role role){
        int maxNum = 0;
        
        String rolePrefix = role.getPrefix();
        
        for (User u: existingUsers){
            String id = u.getUserId();
            
            if(id != null && id.startsWith(rolePrefix)){
                String numPartOfId = id.substring(rolePrefix.length());
                int num = Integer.parseInt(numPartOfId);
                if (num > maxNum){
                    maxNum = num;
                }
            }
        }
        
        int nextNum = maxNum + 1;
        return rolePrefix + String.format("%03d", nextNum);
    }
    
    public static String generateFeedbackId(List<Feedback> existingFeedbacks, String feedbackPrefix){
        int maxNum = 0;
        
        for (Feedback f : existingFeedbacks){
            String id = f.getFeedbackId();
            
            if (id != null && id.startsWith(feedbackPrefix)){
                String numPartOfId = id.substring(feedbackPrefix.length());
                int num = Integer.parseInt(numPartOfId);
                if (num > maxNum){
                    maxNum = num;
                }      
            }
        }

        int nextNum = maxNum + 1;
        return feedbackPrefix + String.format("%03d", nextNum);
    }
}
