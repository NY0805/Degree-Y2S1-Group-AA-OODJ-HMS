/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Random;

public class IdGenerator {
    
    private static final Random random_num = new Random();
    
    public static String generateId(String target) {
        int randomID = 1+ random_num.nextInt(1000);
        
        switch (target) {
            case "admin": {
                return String.format("AD%03d", randomID);
            }
            case "medical_manager": {
                return String.format("MA%03d", randomID);
            }
            case "doctor": {
                return String.format("DT%03d", randomID);
            }
            case "patient": {
                return String.format("PA%03d", randomID);
            }
            case "department": {
                return String.format("DP%03d", randomID);
            }
            case "feedback": {
                return String.format("FE%03d", randomID);
            }
            case "shiftRoster": {
                return String.format("SR%03d", randomID);
            }
            case "assessment": {
                return String.format("AS%03d", randomID);
            }
            case "checkup": {
                return String.format("CH%03d", randomID);
            }
            case "leave_request": {
                return String.format("LR%03d", randomID);
            }
            case "finance": {
                return String.format("FN%03d", randomID);
            }
            case "asset": {
                return String.format("AT%03d", randomID);
            }
            case "provider": {
                return String.format("IN%03d", randomID);
            }
            case "assignment": {
                return String.format("AG%03d", randomID);
            }
            case "medicalHistory":{
                return String.format("MH%03d", randomID);
            }
            case "lab_request": {
                return String.format("LT%03d", randomID);
            }
            case "report_result": {
                return String.format("RR%03d", randomID);
            }
            case "labreport": {
                return String.format("LB%03d", randomID);
            }
            case "invoice": {
                return String.format("IV%03d", randomID);
            }
            case "slot": {
                return String.format("SL%03d", randomID);
            }
            default:
                return "Invalid ID";
        }
    }
}
