/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package handler;

import model.Admin;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AdminHandler {

    private static final String FILE_PATH = "src/data/users.txt";

    /**
     * Appends a new Admin record to the text file.
     */
    public boolean createAdmin(Admin admin) {
        //  record format: userId|name|icNum|password|email|phoneNum|role|department|accessLevel
        String record = String.join("|",
            admin.getUserId(),
            admin.getName(),
            admin.getIcNum(),
            admin.getPassword(),
            admin.getEmail(),
            admin.getPhoneNum(),
            admin.getRole(),
            admin.getDepartment(),
            admin.getAccessLevel()
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(record);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error writing admin data: " + e.getMessage());
            return false;
        }
    }

    /**
     * Parses the data file and returns all records where role is 'Admin'.
     */
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) return admins;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                // Check that array matches total fields and role index is 'Admin'
                if (data.length >= 9 && "Admin".equalsIgnoreCase(data[6])) {
                    Admin admin = new Admin(
                        data[0], // userId
                        data[1], // name
                        data[2], // icNum
                        data[3], // password
                        data[4], // email
                        data[5], // phoneNum
                        data[7], // department
                        data[8]  // accessLevel
                    );
                    admins.add(admin);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading admin data: " + e.getMessage());
        }

        return admins;
    }

    /**
     * Updates an existing Admin record by matching userId.
     */
    public boolean updateAdmin(Admin updatedAdmin) {
        List<String> lines = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data[0].equalsIgnoreCase(updatedAdmin.getUserId())) {
                    // Replace old row with updated data
                    String newRecord = String.join("|",
                        updatedAdmin.getUserId(),
                        updatedAdmin.getName(),
                        updatedAdmin.getIcNum(),
                        updatedAdmin.getPassword(),
                        updatedAdmin.getEmail(),
                        updatedAdmin.getPhoneNum(),
                        updatedAdmin.getRole(),
                        updatedAdmin.getDepartment(),
                        updatedAdmin.getAccessLevel()
                    );
                    lines.add(newRecord);
                    found = true;
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error updating admin data: " + e.getMessage());
            return false;
        }

        if (found) {
            return overWriteFile(lines);
        }
        return false;
    }

    private boolean overWriteFile(List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error rewriting file: " + e.getMessage());
            return false;
        }
    }
}