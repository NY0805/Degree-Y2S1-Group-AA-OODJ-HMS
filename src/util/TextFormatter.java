/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.time.LocalDate;

/**
 *
 * @author user
 */
public class TextFormatter {
    
    public static String firstLetterUpper(String context) {        

        if (context == null || context.isEmpty()) {
            return "";
        }
        String[] words = context.toLowerCase().split("\\s+");
        String result = "";
        for (String word : words) {
            result += word.substring(0, 1).toUpperCase()
                    + word.substring(1) + " ";
        }
        
        return result.trim();
    }
    
    public static String formatPhoneNum(String phoneNum){
        String formatted = phoneNum.trim().replaceAll("[^0-9]","");
        if(formatted.startsWith("60")){
            formatted= formatted.substring(2);
        }else if(formatted.startsWith("0")){
            formatted = formatted.substring(1);
        }
        return formatted;
    }
    
    public static String finalPhoneNum(String phoneNum){
        return "+60" + formatPhoneNum(phoneNum);
    }
    
    public static String formatIcNum(String icNum){
        String formatted = icNum.trim().replaceAll("-","");
        return formatted.substring(0,6) +"-" + formatted.substring(6,8) + "-" + formatted.substring(8);
    }
    
    public static String getGenderFromIc(String icNum){
        String formatted = icNum.replaceAll("-","");
        int lastDigit = Character.getNumericValue(formatted.charAt(formatted.length()-1));
        if(lastDigit % 2 == 0){
            return "FEMALE";
        }else{
            return "MALE";
        }
    }
    
    public static LocalDate getDobFromIc(String icNum){
        String formatted = icNum.replaceAll("-","");
        int bornYear = Integer.parseInt(formatted.substring(0,2));
        int bornMonth = Integer.parseInt(formatted.substring(2,4));
        int bornDay = Integer.parseInt(formatted.substring(4,6));
        
        int currentYear = LocalDate.now().getYear() % 100;
        int century;
        
        if (bornYear > currentYear){
            century = 1900;
        }else {
            century = 2000;
        }
        
        return LocalDate.of(century + bornYear, bornMonth, bornDay);
    }
}
