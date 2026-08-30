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
                                String extra1, String extra2, String extra3, String status) {

        // Safety net: reject duplicate IDs (the Frame checks this first for a nicer message)
        if (userExists(userId)) return false;

        // Base user record — 8 fields now: id|name|ic|password|email|phone|role|status
        String userRecord = String.join("|", userId, name, icNum, password, email, phoneNum, role, status);
        if (!appendLine(USERS_FILE_PATH, userRecord)) return false;

        return appendRoleRecord(userId, name, role, extra1, extra2, extra3);
    }

    private boolean appendRoleRecord(String userId, String name, String role,
                                     String extra1, String extra2, String extra3) {
        switch (role.toUpperCase()) {
            case "DOCTOR":
                return appendLine(DOCTOR_FILE_PATH, String.join("|", userId, name, extra1, extra2, extra3));
            case "PATIENT":
                return appendLine(PATIENT_FILE_PATH, String.join("|", userId, name, extra1, extra2, extra3));
            case "ADMIN":
                return appendLine(ADMIN_FILE_PATH, String.join("|", userId, name, extra1, extra2));
            case "MEDICAL MANAGER":
            case "MEDICAL_MANAGER":
                return appendLine(MEDICAL_MANAGER_FILE_PATH, String.join("|", userId, name, extra1, extra2));
            default:
                return true;
        }
    }
    
    public boolean userExists(String userId) {
        File file = new File(USERS_FILE_PATH);
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length > 0 && data[0].equalsIgnoreCase(userId)) return true;
            }
        } catch (IOException e) {
            System.err.println("Error checking users.txt: " + e.getMessage());
        }
        return false;
    }
    
    public boolean updateUser(String userId, String name, String icNum, String password,
                              String email, String phone, String role, String status) {
        File file = new File(USERS_FILE_PATH);
        if (!file.exists()) return false;

        List<String> lines = new ArrayList<>();
        String oldRole = null;
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                if (data.length >= 7 && data[0].equalsIgnoreCase(userId)) {
                    found = true;
                    oldRole = data[6];
                    // Blank or "-" icNum/password means "keep the existing value"
                    String keptIc = (icNum == null || icNum.trim().isEmpty() || icNum.equals("-")) ? data[2] : icNum;
                    String keptPw = (password == null || password.trim().isEmpty()) ? data[3] : password;
                    lines.add(String.join("|", userId, name, keptIc, keptPw, email, phone, role, status));
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading users.txt: " + e.getMessage());
            return false;
        }

        if (!found) return false;
        if (!overWriteFile(USERS_FILE_PATH, lines)) return false;

        // If the role changed, move the role-specific record too
        if (oldRole != null && !oldRole.equalsIgnoreCase(role)) {
            String oldPath = roleFilePath(oldRole);
            if (oldPath != null) removeLineById(oldPath, userId);
            // NOTE: extras reset to "-" — the form has no specialization/etc. fields yet
            appendRoleRecord(userId, name, role, "-", "-", "-");
        }
        return true;
    }
    
    public boolean setUserStatus(String userId, String status) {
        File file = new File(USERS_FILE_PATH);
        if (!file.exists()) return false;

        List<String> lines = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                if (data.length >= 7 && data[0].equalsIgnoreCase(userId)) {
                    found = true;
                    String[] record = new String[8];
                    for (int i = 0; i < 7; i++) record[i] = data[i];
                    record[7] = status;
                    lines.add(String.join("|", record));
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading users.txt: " + e.getMessage());
            return false;
        }

        return found && overWriteFile(USERS_FILE_PATH, lines);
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
        int count = 0;
        for (String[] user : getAllUsers()) {
            if (user.length >= 7 && "Doctor".equalsIgnoreCase(user[6])) {
                String status = user.length >= 8 ? user[7] : "Active";
                if ("Active".equalsIgnoreCase(status)) count++;
            }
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
            "Admin", admin.getDepartment(), admin.getAccessLevel(), "", "Active"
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
    
    private String roleFilePath(String role) {
        switch (role.toUpperCase()) {
            case "DOCTOR":          return DOCTOR_FILE_PATH;
            case "PATIENT":         return PATIENT_FILE_PATH;
            case "ADMIN":           return ADMIN_FILE_PATH;
            case "MEDICAL_MANAGER": return MEDICAL_MANAGER_FILE_PATH;
            default:                return null;
        }
    }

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