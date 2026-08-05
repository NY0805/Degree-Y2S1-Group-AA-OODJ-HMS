/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REFERENCES_ONLY;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;



/**
 *
 * @author user
 */
public class FileHandling {
    
    // WRITE FILE
    public void WriteDataToFile(String filename, String[] headers, String[] data) throws IOException {
        if (data.length == 0) {
            System.out.println("No data to write!");
            return;
        }
        
        File file = new File(filename);
        if(!file.exists()) {
            file.createNewFile();
            System.out.println("created new file: " + filename);
        }
        
        try (BufferedWriter writeFile = new BufferedWriter(new FileWriter(filename, true))) {
            for (int i = 0; i < headers.length; i++) {
                writeFile.write(headers[i] + ": " + data[i] + "\n");            
            }
            writeFile.write("--------------------------------------------------\n");
            
            System.out.println("Data saved to " + filename);
        }

    }
        
    // READ FILE
    public static ArrayList<String[]> ReadDataFromFile(String filename) throws IOException {
        ArrayList<String[]> dataList = new ArrayList();
        ArrayList<String> record = new ArrayList<>();
        
        File file = new File(filename);
        
        if (!file.exists() || file.length() == 0) {
            System.out.println("File does not exist or is empty: " + filename);
            return dataList;
        }
        
        BufferedReader readFile = new BufferedReader(new FileReader(filename));
        String line;
        
        while ((line = readFile.readLine()) != null) {
            if (line.contains("----")) { // End of a record, add to list
                if (!record.isEmpty()) {
                    dataList.add(record.toArray(new String[0]));
                    record.clear();
                }
            } else {
                String[] parts = line.split(": ", 2);
                if (parts.length == 2) {
                    record.add(parts[1].trim()); // Store only values
                }
            }
        }
        if (!record.isEmpty()) { // Add last record if exists
            dataList.add(record.toArray(new String[0]));
        }
        return dataList;        
    }      
}
