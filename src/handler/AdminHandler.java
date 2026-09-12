package handler;

import model.Admin;
import model.FilePath;
import util.FileManager;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminHandler {

    /*
     * FILE CONTRACTS — synced with LoginHandler.getUserData() and each module's model header:
     * users.txt (13 fields) | patients.txt (6) | doctor.txt (6) | admin.txt (3) | medical_manager.txt (4)
     * Indexes that matter: users.txt → IC[3], email[6], phone[7], password[8], Status[9], audit[10-12]
     * Registration & ID generation live in RegisterHandler / Validator / IdGenerator — not here.
     */
    private static final String[] USER_HEADER    = {"User ID","Role","Name","IC Number","Gender","Date of Birth","Email","Phone Number","Password","Status","Last Login","Last Password Change","Account Created At"};
    private static final String[] PATIENT_HEADER = {"Patient ID", "Name", "Emergency Number", "Address", "Blood Type", "Allergies"};
    private static final String[] DOCTOR_HEADER  = {"Doctor ID", "Name", "Department", "Biography", "Qualifications", "Manager ID"};
    private static final String[] ADMIN_HEADER   = {"Admin ID", "Name", "Access Level"};
    private static final String[] MANAGER_HEADER = {"Manager ID", "Name", "Biography", "Qualifications"};

    private static final String[] CLAIMS_HEADER  = {"Claim ID", "User ID", "Amount", "Status"};
    private static final String[] ASSETS_HEADER  = {"Asset ID", "Asset Name", "Status"};

    private static final String USERS_FILE    = FilePath.USER.get();
    private static final String PATIENTS_FILE = FilePath.PATIENT.get();
    private static final String DOCTOR_FILE   = FilePath.DOCTOR.get();
    private static final String ADMIN_FILE    = FilePath.ADMIN.get();
    private static final String MANAGER_FILE  = FilePath.MEDICAL_MANAGER.get();
    private static final String CLAIMS_FILE   = FilePath.CLAIM.get();
    private static final String ASSETS_FILE   = FilePath.ASSET.get();

    // ROLE-FILE WRITES (used on registration role-changes via updateUser)

    private boolean appendRoleRecord(String userId, String name, String role,
                                     String extra1, String extra2, String extra3) {
        try {
            switch (role.toUpperCase()) {
                case "DOCTOR":
                    // extras: Department, Biography, Qualifications — Manager ID "-" until assigned
                    FileManager.updateData(false, userId, DOCTOR_HEADER,
                            new String[]{userId, nz(name), nz(extra1), nz(extra2), nz(extra3), "-"},
                            DOCTOR_FILE, null, null);
                    return true;
                case "PATIENT":
                    // admin form doesn't collect patient extras yet — placeholders
                    FileManager.updateData(false, userId, PATIENT_HEADER,
                            new String[]{userId, nz(name), "-", "-", "-", "-"},
                            PATIENTS_FILE, null, null);
                    return true;
                case "ADMIN":
                    // extra1 = Access Level
                    FileManager.updateData(false, userId, ADMIN_HEADER,
                            new String[]{userId, nz(name), nz(extra1)},
                            ADMIN_FILE, null, null);
                    return true;
                case "MEDICAL MANAGER":   // canon string uses a SPACE — combo box, login_page, getUserData all use it
                case "MEDICAL_MANAGER":
                    // extras: Biography, Qualifications
                    FileManager.updateData(false, userId, MANAGER_HEADER,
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

    // UPDATING

    public boolean updateUser(String userId, String name, String icNum, String gender, String dob, String password,
                              String email, String phone, String role, String status, String lastLogin, String lastPwdChange, String accountCreated) {
        try {
            String[] target = null;
            String oldRole = null;
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 13 && rec[0].equalsIgnoreCase(userId)) {
                    target = rec;
                    oldRole = rec[1];
                    break;
                }
            }
            if (target == null) return false;

            // Blank or "-" = keep existing value. IC is [3], password is [8] in the 13-field schema.
            String keptIc = (icNum == null || icNum.trim().isEmpty() || icNum.equals("-")) ? target[3] : icNum;
            String keptPw = (password == null || password.trim().isEmpty()) ? target[8] : password;

            String[] updated = {
                userId, nz(role), nz(name), nz(keptIc), nz(gender), nz(dob),
                nz(email), nz(phone), nz(keptPw), nz(status),
                nz(lastLogin), nz(lastPwdChange), nz(accountCreated)
            };
            FileManager.updateData(true, userId, USER_HEADER, updated, USERS_FILE, null, null);

            // If the role changed, move the role-specific record too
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

    /** Sets Status (index [9]) in users.txt — the single source of truth for active/inactive. */
    public boolean setUserStatus(String userId, String status) {
        try {
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 13 && rec[0].equalsIgnoreCase(userId)) {
                    String[] updated = rec.clone();
                    updated[9] = status;
                    FileManager.updateData(true, userId, USER_HEADER, updated, USERS_FILE, null, null);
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
                if (rec.length >= 13) users.add(rec);
            }
        } catch (IOException e) {
            System.err.println("getAllUsers failed: " + e.getMessage());
        }
        return users;
    }

    public String[] getDoctorDetailsById(String userId) {
        try {
            for (String[] rec : FileManager.readFile(DOCTOR_FILE)) {
                if (rec.length >= 6 && rec[0].equalsIgnoreCase(userId)) return rec;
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
            if ("Doctor".equalsIgnoreCase(user[1]) && "Active".equalsIgnoreCase(user[9])) count++;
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

    /*
     * HOLD: uncomment only AFTER Admin.java's constructor is fixed to the convention order
     * (accountStatus/lastLogin/lastPwdChange/accountCreated BEFORE accessLevel — see forwards list).
     * Until then this would compile but silently scramble values.
     *
     * public List<Admin> getAllAdmins() {
     *     List<Admin> admins = new ArrayList<>();
     *     try {
     *         List<String[]> extras = FileManager.readFile(ADMIN_FILE);
     *         for (String[] user : FileManager.readFile(USERS_FILE)) {
     *             if (user.length >= 13 && "Admin".equalsIgnoreCase(user[1])) {
     *                 String access = "-";
     *                 for (String[] ex : extras) {
     *                     if (ex.length >= 3 && ex[0].equalsIgnoreCase(user[0])) { access = ex[2]; break; }
     *                 }
     *                 admins.add(new Admin(user[0], user[2], user[3], user[8], user[6], user[7],
     *                         user[9], user[10], user[11], user[12], access));
     *             }
     *         }
     *     } catch (IOException e) {
     *         System.err.println("getAllAdmins failed: " + e.getMessage());
     *     }
     *     return admins;
     * }
     */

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
                FileManager.writeFile(filePath, headers, rec);
            }
            return true;
        } catch (IOException e) {
            System.err.println("rewriteFile failed for " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /** null/blank → "-" so no field is ever null. */
    private static String nz(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }
}