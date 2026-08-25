/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Random;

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
            case "shiftRoster": {
                return String.format("SR%d", randomID);
            }
            case "assessment": {
                return String.format("AS%d", randomID);
            }
            case "checkup": {
                return String.format("CH%d", randomID);
            }
            case "leave_request": {
                return String.format("LR%d", randomID);
            }
            default:
                return "Invalid ID";
        }
    }
}