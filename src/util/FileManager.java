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
import model.FilePath;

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
                String[] parts = line.split(":", 2);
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
    // don't use this function, it already be used in the updateData() below
    public static void writeFile(String filePath, String[] headers, String[] data) throws IOException {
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
            int fieldCount = Math.min(headers.length, data.length);
            for (int i = 0; i < fieldCount; i++) {
                writeFile.write(headers[i] + ": " + data[i] + "\n");            
            }
            writeFile.write("--------------------------------------------------\n");            
        }
    }
    
    // Add or update record
    // isEdit = false   ->   add data
    // isEdit = true    ->   modify data
    public static void updateData(boolean isEdit, String currentId, String[] headers, String[] dataToUpdate, String filepath, String updateMessage, String addMessage) throws IOException {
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
        if (updateMessage != null || addMessage != null) {
            JOptionPane.showMessageDialog(null, isEdit ? updateMessage : addMessage);
        }
    }
    
    public static void deleteData(String filePath, String[] headers, String currentId, String deleteMessage) throws IOException {
        ArrayList<String[]> dataList = readFile(filePath);

        for (int i = 0; i < dataList.size(); i++) {
            if (dataList.get(i)[0].equals(currentId)) {
                dataList.remove(i);
                JOptionPane.showMessageDialog(null, deleteMessage);
                break;
            }
        }
        
        //this is needed because writeFile() is append mode. This line is used to clear existing content in file ready for rewrite later.
        //Without this, content will be duplicated
        BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
        writer.close();

        // Rewrite remaining records
        for (String[] data : dataList) {
            writeFile(filePath, headers, data);
        }
    }
}
