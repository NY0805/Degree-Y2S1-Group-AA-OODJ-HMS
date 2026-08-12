/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import model.Feedback;
import java.util.List;
import java.util.Random;
import model.Role;

public class IdGenerator {
    
    private static final Random random_num = new Random();
    
    public static String generateId(String target) {
        int randomID = 000 + random_num.nextInt(1000);
        
        switch (target) {
            case "admin": {
                return String.format("AD%d", randomID);
            }
            case "manager": {
                return String.format("MA%d", randomID);
            }
            case "doctor": {
                return String.format("DT%d", randomID);
            }
            case "patient": {
                return String.format("PA%d", randomID);
            }
            case "department": {
                return String.format("DP%d", randomID);
            }
            case "feedback": {
                return String.format("FE%d", randomID);
            }
            default:
                return "Invalid ID";
        }
    }
    
//    public static String generateUserId(List<String> existingUsers, Role role){
//        int maxNum = 0;
//
//        String rolePrefix = role.getPrefix();
//        
//        for (String line : existingUsers){
//            String[] data = line.split("\\|", -1);
//
//            if(data.length >= 1){
//                String id = data[0];
//
//                if(id.startsWith(rolePrefix)){
//                    String numPart = id.substring(rolePrefix.length());
//
//                    int num = Integer.parseInt(numPart);
//
//                    if(num > maxNum){
//                        maxNum = num;
//                    }
//                }
//            }
//        }
//        int nextNum = maxNum + 1;
//        return rolePrefix + String.format("%03d", nextNum);
//    }
//    
//    public static String generateFeedbackId(List<Feedback> existingFeedbacks, String feedbackPrefix){
//        int maxNum = 0;
//        
//        for (Feedback f : existingFeedbacks){
//            String id = f.getFeedbackId();
//            
//            if (id != null && id.startsWith(feedbackPrefix)){
//                String numPartOfId = id.substring(feedbackPrefix.length());
//                int num = Integer.parseInt(numPartOfId);
//                if (num > maxNum){
//                    maxNum = num;
//                }      
//            }
//        }
//
//        int nextNum = maxNum + 1;
//        return feedbackPrefix + String.format("%03d", nextNum);
//    }
//    
//    public static String generateDepartmentId() {
//        int randomID = 000 + random_num.nextInt(1000);
//        return String.format("D%d", randomID);
//    }
       
    
}
