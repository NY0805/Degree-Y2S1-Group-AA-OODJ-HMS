/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {
    
    
    //Read all data
    public static ArrayList<String> readLines(String filePath){
        
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(filePath);
        
        if (!file.exists()){
            System.out.println("File does not exist: " + filePath);
            return lines;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))){
            String line;
            
            while((line = reader.readLine()) != null){
                lines.add(line);
            }
        }catch(IOException e){
            System.out.println("Error reading file: " + e.getMessage());
        }
        
        return lines;
    }
    
    //Add new record without overwriting the file
    public static boolean appendLine(String filePath,String line){
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))){ //true --> append mode
            writer.write(line);
            writer.newLine();
            
            return true;  
            
        }catch(IOException e){
            System.out.println("Error writing file: " + e.getMessage());
            return false;
        }
    }
    
    //Used for editing info
    public static boolean overwriteLines(String filePath, ArrayList<String> lines){
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))){
            
            for (String line : lines){
                writer.write(line);
                writer.newLine();
            }
            
            return true;
            
        }catch(IOException e){
            System.out.println("Error writing file: " + e.getMessage());
            return false;
        }
    }
}
