package handler;

import model.Admin;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AdminHandler {

    private static final String USERS_FILE_PATH = "src/data/users.txt";
    private static final String DOCTOR_FILE_PATH = "src/data/doctor.txt";
    private static final String PATIENT_FILE_PATH = "src/data/patient.txt";
    private static final String ADMIN_FILE_PATH = "src/data/admin.txt";
    private static final String MEDICAL_MANAGER_FILE_PATH = "src/data/medical_manager.txt";
    private static final String CLAIMS_FILE_PATH = "src/data/claims.txt";
    private static final String ASSETS_FILE_PATH = "src/data/assets.txt";

    // REGISTRATION & ROLE-BASED SAVING

    /**
     * Registers base user info in users.txt and appends extra details to the specific role file.
     */
    public boolean registerUser(String userId, String name, String icNum, String password, 
                                String email, String phoneNum, String role, 
                                String extra1, String extra2, String extra3) {
        
        // Base user account record (saved in users.txt)
        String userRecord = String.join("|", userId, name, icNum, password, email, phoneNum, role);
        if (!appendLine(USERS_FILE_PATH, userRecord)) return false;

        // Route extra details to role-specific text files
        switch (role.toUpperCase()) {
            case "DOCTOR":
                // extra1 = specialization, extra2 = schedule, extra3 = roomNo
                String docRecord = String.join("|", userId, name, extra1, extra2, extra3);
                return appendLine(DOCTOR_FILE_PATH, docRecord);

            case "PATIENT":
                // extra1 = bloodType, extra2 = emergencyContact, extra3 = medicalHistory
                String patientRecord = String.join("|", userId, name, extra1, extra2, extra3);
                return appendLine(PATIENT_FILE_PATH, patientRecord);

            case "ADMIN":
                // extra1 = department, extra2 = accessLevel
                String adminRecord = String.join("|", userId, name, extra1, extra2);
                return appendLine(ADMIN_FILE_PATH, adminRecord);

            case "MEDICAL MANAGER":
            case "MEDICAL_MANAGER":
                // extra1 = department, extra2 = qualification
                String mmRecord = String.join("|", userId, name, extra1, extra2);
                return appendLine(MEDICAL_MANAGER_FILE_PATH, mmRecord);

            case "RECEPTIONIST":
            default:
                // Basic info in users.txt is sufficient
                return true;
        }
    }

    // FETCHING & READING DATA

    /**
     * Reads users.txt and returns all registered users for JTable display.
     */
    public List<String[]> getAllUsers() {
        List<String[]> userList = new ArrayList<>();
        File file = new File(USERS_FILE_PATH);

        if (!file.exists()) return userList;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 7) {
                    userList.add(data);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading users.txt: " + e.getMessage());
        }

        return userList;
    }

    /**
     * Reads doctor details from doctor.txt by matching userId.
     */
    public String[] getDoctorDetailsById(String userId) {
        File file = new File(DOCTOR_FILE_PATH);
        if (!file.exists()) return null;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 5 && data[0].equalsIgnoreCase(userId)) {
                    return data;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading doctor.txt: " + e.getMessage());
        }
        return null;
    }

    // DASHBOARD METRICS

    /**
     * Returns total registered user count from users.txt.
     */
    public int getTotalUserCount() {
        return getAllUsers().size();
    }

    /**
     * Returns total active doctor count from doctor.txt.
     */
    public int getActiveDoctorCount() {
        File file = new File(DOCTOR_FILE_PATH);
        if (!file.exists()) return 0;
        
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            while (reader.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.err.println("Error counting doctors: " + e.getMessage());
        }
        return count;
    }

    /**
     * Reads claims.txt and counts records where status is 'Pending'.
     */
    public int getPendingClaimsCount() {
        File file = new File(CLAIMS_FILE_PATH);
        if (!file.exists()) return 0;

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                // Assuming record format: claimId|userId|amount|status
                if (data.length >= 4 && "Pending".equalsIgnoreCase(data[3].trim())) {
                    count++;
                } else if (data.length > 0 && line.toLowerCase().contains("pending")) {
                    count++;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading claims data: " + e.getMessage());
        }
        return count;
    }
    
    /**
     * Reads assets.txt and counts available assets.
     */
    public int getAvailableAssetsCount() {
        File file = new File(ASSETS_FILE_PATH);
        if (!file.exists()) return 0;

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 3 && "Available".equalsIgnoreCase(data[2].trim())) {
                    count++;
                } else if (!line.trim().isEmpty()) {
                    count++;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading assets data: " + e.getMessage());
        }
        return count;
    }

    // DELETION & UPDATING

    /**
     * Deletes a user by userId from users.txt and all role-specific files.
     */
    public boolean deleteUser(String userId) {
        boolean deletedFromUsers = removeLineById(USERS_FILE_PATH, userId);
        removeLineById(DOCTOR_FILE_PATH, userId);
        removeLineById(PATIENT_FILE_PATH, userId);
        removeLineById(ADMIN_FILE_PATH, userId);
        removeLineById(MEDICAL_MANAGER_FILE_PATH, userId);

        return deletedFromUsers;
    }

    // ADMIN MODEL 

    public boolean createAdmin(Admin admin) {
        return registerUser(
            admin.getUserId(), admin.getName(), admin.getIcNum(), 
            admin.getPassword(), admin.getEmail(), admin.getPhoneNum(), 
            "Admin", admin.getDepartment(), admin.getAccessLevel(), ""
        );
    }

    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        File file = new File(ADMIN_FILE_PATH);

        if (!file.exists()) return admins;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 4) {
                    Admin admin = new Admin(
                        data[0], // userId
                        data[1], // name
                        "",      // icNum
                        "",      // password
                        "",      // email
                        "",      // phoneNum
                        data[2], // department
                        data[3]  // accessLevel
                    );
                    admins.add(admin);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading admin data: " + e.getMessage());
        }

        return admins;
    }

    // PRIVATE HELPER METHODS

    private boolean appendLine(String filePath, String record) {
        // Ensure directory exists
        File file = new File(filePath);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(record);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error writing to " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    private boolean removeLineById(String filePath, String userId) {
        File file = new File(filePath);
        if (!file.exists()) return false;

        List<String> linesToKeep = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length > 0 && data[0].equalsIgnoreCase(userId)) {
                    found = true;
                } else {
                    linesToKeep.add(line);
                }
            }
        } catch (IOException e) {
            return false;
        }

        if (found) {
            return overWriteFile(filePath, linesToKeep);
        }
        return false;
    }

    private boolean overWriteFile(String filePath, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}