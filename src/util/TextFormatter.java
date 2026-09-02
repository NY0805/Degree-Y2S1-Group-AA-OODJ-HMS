/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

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
    
}
