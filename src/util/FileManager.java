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
import javax.swing.JOptionPane;

public class FileManager {
    
    // Read all data
    public static ArrayList<String[]> readFile(String filePath) throws IOException {
        ArrayList<String[]> dataList = new ArrayList();
        ArrayList<String> data = new ArrayList<>();
        
        File file = new File(filePath);
        
        if (!file.exists() || file.length() == 0){
            System.out.println("File does not exist or is empty: " + filePath);
            return dataList;
        }
        
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        String line;
            
        while((line = reader.readLine()) != null){
            if (line.contains("----")) { // End of a record, add to list
                if (!data.isEmpty()) {
                    dataList.add(data.toArray(new String[0]));
                    data.clear();
                }
            } else {
                String[] parts = line.split(": ", 2);
                if (parts.length == 2) {
                    data.add(parts[1].trim()); // Store only values
                }
            }
        }
        
        if (!data.isEmpty()) { // Add last record if exists
            dataList.add(data.toArray(new String[0]));
        }
        return dataList; 
    }
    
    // Write all data
    public void writeFile(String filePath, String[] headers, String[] data) throws IOException {
        if (data.length == 0) {
            System.out.println("No data to write!");
            return;
        }
        
        File file = new File(filePath);
        if(!file.exists()) {
            file.createNewFile();
            System.out.println("Created new file: " + filePath);
        }
        
        try (BufferedWriter writeFile = new BufferedWriter(new FileWriter(filePath, true))) {
            for (int i = 0; i < headers.length; i++) {
                writeFile.write(headers[i] + ": " + data[i] + "\n");            
            }
            writeFile.write("--------------------------------------------------\n");
            
            System.out.println("Data saved to " + filePath);
        }
    }
    
    // Add or update record
    public void updateData(boolean isEdit, String currentId, String[] headers, String[] dataToUpdate, String filepath, String updateMessage, String addMessage) throws IOException {
        ArrayList<String[]> objectData = readFile(filepath);
        String[] dataHeaders = headers;
        String[] data = dataToUpdate;
                        
        if (isEdit) {
            for (int i = 0; i < objectData.size(); i++) {
                if (objectData.get(i)[0].equals(currentId)) {
                    objectData.set(i, data);
                    break;
                }
            }
        } else {
            objectData.add(data);
        }
        
        BufferedWriter writer = new BufferedWriter(new FileWriter(filepath));
        writer.close();
        
        for (String[] singleData: objectData) {
            writeFile(filepath, dataHeaders, singleData);
        }
        JOptionPane.showMessageDialog(null, isEdit ? updateMessage : addMessage);
    }
    
    
    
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
