package handler;

import model.Admin;
import model.FilePath;
import util.FileManager;
import util.IdGenerator;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminHandler {

    /*
     * ALL files use util.FileManager's key:value block format. The String[] arrays
     * below are the column ORDERS (the contract); position is what matters on read.
     *
     * users.txt — TEAM columns + "Status" added by this module (optional 8th field).
     * Requires FileManager.writeFile hardened with Math.min(headers.length, data.length).
     */
    private static final String[] USER_HEADER = {
        "User ID", "Role", "Name", "IC Number", "Email", "Phone Number", "Password", "Status"
    };
    private static final String[] PATIENT_HEADER = {   // TEAM patients.txt layout
        "Patient ID", "Emergency Number", "Address", "Blood Type", "Allergies"
    };
    private static final String[] DOCTOR_HEADER = {
        "Doctor ID", "Name", "Specialization", "Schedule", "Room No"   // TODO: sync with Doctor module
    };
    private static final String[] ADMIN_HEADER = {
        "Admin ID", "Department", "Access Level"
    };
    private static final String[] MANAGER_HEADER = {
        "Manager ID", "Name", "Department", "Qualification"            // TODO: sync with MM module
    };
    private static final String[] CLAIMS_HEADER = {
        "Claim ID", "User ID", "Amount", "Status"
    };
    private static final String[] ASSETS_HEADER = {
        "Asset ID", "Asset Name", "Status"
    };

    private static final String USERS_FILE    = FilePath.USER.get();
    private static final String PATIENTS_FILE = FilePath.PATIENT.get();
    private static final String DOCTOR_FILE   = "src/data/doctor.txt";
    private static final String ADMIN_FILE    = "src/data/admin.txt";
    private static final String MANAGER_FILE  = "src/data/medical_manager.txt";
    private static final String CLAIMS_FILE   = "src/data/claims.txt";
    private static final String ASSETS_FILE   = "src/data/assets.txt";

    private final FileManager fileManager = new FileManager();

    // REGISTRATION

    public boolean registerUser(String userId, String name, String icNum, String password,
                                String email, String phoneNum, String role,
                                String extra1, String extra2, String extra3, String status) {
        if (userExists(userId)) return false;

        String[] userRecord = {
            nz(userId), nz(role), nz(name), nz(icNum),
            nz(email), nz(phoneNum), nz(password), nz(status)
        };
        try {
            fileManager.updateData(false, userId, USER_HEADER, userRecord, USERS_FILE, null, null);
        } catch (IOException e) {
            System.err.println("registerUser failed: " + e.getMessage());
            return false;
        }
        return appendRoleRecord(userId, name, role, extra1, extra2, extra3);
    }

    private boolean appendRoleRecord(String userId, String name, String role,
                                     String extra1, String extra2, String extra3) {
        try {
            switch (role.toUpperCase()) {
                case "DOCTOR":
                    fileManager.updateData(false, userId, DOCTOR_HEADER,
                            new String[]{userId, nz(name), nz(extra1), nz(extra2), nz(extra3)},
                            DOCTOR_FILE, null, null);
                    return true;
                case "PATIENT":
                    fileManager.updateData(false, userId, PATIENT_HEADER,
                            new String[]{userId, nz(extra1), nz(extra2), nz(extra3), "-"},
                            PATIENTS_FILE, null, null);
                    return true;
                case "ADMIN":
                    fileManager.updateData(false, userId, ADMIN_HEADER,
                            new String[]{userId, nz(extra1), nz(extra2)},
                            ADMIN_FILE, null, null);
                    return true;
                case "MEDICAL MANAGER":
                case "MEDICAL_MANAGER":
                    fileManager.updateData(false, userId, MANAGER_HEADER,
                            new String[]{userId, nz(name), nz(extra1), nz(extra2)},
                            MANAGER_FILE, null, null);
                    return true;
                default:
                    return true;
            }
        } catch (IOException e) {
            System.err.println("appendRoleRecord failed: " + e.getMessage());
            return false;
        }
    }

    /** Auto-generates a non-colliding ID using the team's IdGenerator prefixes. */
    public String generateUserId(String role) {
        String key;
        switch (role.toUpperCase()) {
            case "DOCTOR":                        key = "doctor";  break;
            case "PATIENT":                       key = "patient"; break;
            case "ADMIN":                         key = "admin";   break;
            case "MEDICAL MANAGER":
            case "MEDICAL_MANAGER":               key = "manager"; break;
            default: return null;
        }
        String id;
        do {
            id = IdGenerator.generateId(key);
            if ("Invalid ID".equals(id)) return null;
        } while (userExists(id));
        return id;
    }

    public boolean userExists(String userId) {
        try {
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length > 0 && rec[0].equalsIgnoreCase(userId)) return true;
            }
        } catch (IOException e) {
            System.err.println("userExists failed: " + e.getMessage());
        }
        return false;
    }

    // UPDATING

    public boolean updateUser(String userId, String name, String icNum, String password,
                              String email, String phone, String role, String status) {
        try {
            String[] target = null;
            String oldRole = null;
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 7 && rec[0].equalsIgnoreCase(userId)) {
                    target = rec;
                    oldRole = rec[1];
                    break;
                }
            }
            if (target == null) return false;

            // Blank or "-" = keep existing value
            String keptIc = (icNum == null || icNum.trim().isEmpty() || icNum.equals("-")) ? target[3] : icNum;
            String keptPw = (password == null || password.trim().isEmpty()) ? target[6] : password;

            String[] updated = { userId, nz(role), nz(name), nz(keptIc), nz(email), nz(phone), nz(keptPw), nz(status) };
            fileManager.updateData(true, userId, USER_HEADER, updated, USERS_FILE, null, null);

            if (oldRole != null && !oldRole.equalsIgnoreCase(role)) {
                removeFromRoleFile(oldRole, userId);
                appendRoleRecord(userId, name, role, "-", "-", "-");
            }
            return true;
        } catch (IOException e) {
            System.err.println("updateUser failed: " + e.getMessage());
            return false;
        }
    }

    public boolean setUserStatus(String userId, String status) {
        try {
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 7 && rec[0].equalsIgnoreCase(userId)) {
                    String[] updated;
                    if (rec.length >= 8) {
                        updated = rec.clone();
                        updated[7] = status;
                    } else {
                        updated = new String[]{ rec[0], rec[1], rec[2], rec[3], rec[4], rec[5], rec[6], status };
                    }
                    fileManager.updateData(true, userId, USER_HEADER, updated, USERS_FILE, null, null);
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            System.err.println("setUserStatus failed: " + e.getMessage());
            return false;
        }
    }

    // FETCHING

    public List<String[]> getAllUsers() {
        List<String[]> users = new ArrayList<>();
        try {
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 7) users.add(rec);
            }
        } catch (IOException e) {
            System.err.println("getAllUsers failed: " + e.getMessage());
        }
        return users;
    }

    public String[] getDoctorDetailsById(String userId) {
        try {
            for (String[] rec : FileManager.readFile(DOCTOR_FILE)) {
                if (rec.length >= 5 && rec[0].equalsIgnoreCase(userId)) return rec;
            }
        } catch (IOException e) {
            System.err.println("getDoctorDetailsById failed: " + e.getMessage());
        }
        return null;
    }

    // DASHBOARD METRICS

    public int getTotalUserCount() {
        return getAllUsers().size();
    }

    public int getActiveDoctorCount() {
        int count = 0;
        for (String[] user : getAllUsers()) {
            if ("Doctor".equalsIgnoreCase(user[1])) {
                String status = user.length >= 8 ? user[7] : "Active";
                if ("Active".equalsIgnoreCase(status)) count++;
            }
        }
        return count;
    }

    public int getPendingClaimsCount() {
        try {
            int count = 0;
            for (String[] rec : FileManager.readFile(CLAIMS_FILE)) {
                if (rec.length >= 4 && "Pending".equalsIgnoreCase(rec[3].trim())) count++;
            }
            return count;
        } catch (IOException e) { return 0; }
    }

    public int getAvailableAssetsCount() {
        try {
            int count = 0;
            for (String[] rec : FileManager.readFile(ASSETS_FILE)) {
                if (rec.length >= 3 && "Available".equalsIgnoreCase(rec[2].trim())) count++;
            }
            return count;
        } catch (IOException e) { return 0; }
    }

    // DELETION

    public boolean deleteUser(String userId) {
        boolean deleted = false;
        try {
            List<String[]> kept = new ArrayList<>();
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length > 0 && rec[0].equalsIgnoreCase(userId)) deleted = true;
                else kept.add(rec);
            }
            if (deleted) rewriteFile(USERS_FILE, USER_HEADER, kept);

            removeFromRoleFile("Doctor", userId);
            removeFromRoleFile("Patient", userId);
            removeFromRoleFile("Admin", userId);
            removeFromRoleFile("Medical Manager", userId);
        } catch (IOException e) {
            System.err.println("deleteUser failed: " + e.getMessage());
        }
        return deleted;
    }

    // ADMIN MODEL

    public boolean createAdmin(Admin admin) {
        return registerUser(admin.getUserId(), admin.getName(), admin.getIcNum(),
                admin.getPassword(), admin.getEmail(), admin.getPhoneNum(),
                "Admin", admin.getDepartment(), admin.getAccessLevel(), "-", "Active");
    }

    /**
     * Rebuilds Admin objects with the REAL IC from users.txt. Never construct Admin
     * with a fake IC — User's constructor parses the IC via Validator and crashes.
     */
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        try {
            List<String[]> extras = FileManager.readFile(ADMIN_FILE);
            for (String[] user : FileManager.readFile(USERS_FILE)) {
                if (user.length >= 7 && "Admin".equalsIgnoreCase(user[1])) {
                    String dept = "-", access = "-";
                    for (String[] ex : extras) {
                        if (ex.length >= 3 && ex[0].equalsIgnoreCase(user[0])) {
                            dept = ex[1];
                            access = ex[2];
                            break;
                        }
                    }
                    admins.add(new Admin(user[0], user[2], user[3], user[6], user[4], user[5], dept, access));
                }
            }
        } catch (IOException e) {
            System.err.println("getAllAdmins failed: " + e.getMessage());
        }
        return admins;
    }

    // PRIVATE HELPERS

    private void removeFromRoleFile(String role, String userId) {
        String path = roleFilePath(role);
        String[] header = roleHeader(role);
        if (path == null || header == null) return;
        try {
            List<String[]> kept = new ArrayList<>();
            boolean found = false;
            for (String[] rec : FileManager.readFile(path)) {
                if (rec.length > 0 && rec[0].equalsIgnoreCase(userId)) found = true;
                else kept.add(rec);
            }
            if (found) rewriteFile(path, header, kept);
        } catch (IOException e) {
            System.err.println("removeFromRoleFile failed: " + e.getMessage());
        }
    }

    private String roleFilePath(String role) {
        switch (role.toUpperCase()) {
            case "DOCTOR":          return DOCTOR_FILE;
            case "PATIENT":         return PATIENTS_FILE;
            case "ADMIN":           return ADMIN_FILE;
            case "MEDICAL MANAGER":
            case "MEDICAL_MANAGER": return MANAGER_FILE;
            default:                return null;
        }
    }

    private String[] roleHeader(String role) {
        switch (role.toUpperCase()) {
            case "DOCTOR":          return DOCTOR_HEADER;
            case "PATIENT":         return PATIENT_HEADER;
            case "ADMIN":           return ADMIN_HEADER;
            case "MEDICAL MANAGER":
            case "MEDICAL_MANAGER": return MANAGER_HEADER;
            default:                return null;
        }
    }

    /** Truncates and rewrites a file — same pattern FileManager.updateData uses. */
    private boolean rewriteFile(String filePath, String[] headers, List<String[]> records) {
        try {
            new FileWriter(filePath, false).close(); // truncate
            for (String[] rec : records) {
                fileManager.writeFile(filePath, headers, rec);
            }
            return true;
        } catch (IOException e) {
            System.err.println("rewriteFile failed for " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /** null/blank → "-" so no field is ever null and no record ever has zero-length values. */
    private static String nz(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }
}