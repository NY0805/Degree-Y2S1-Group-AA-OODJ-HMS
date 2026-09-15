package handler;

import model.Admin;
import model.FilePath;
import util.FileManager;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import util.IdGenerator;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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
    private static final String[] ASSETS_HEADER  = {"Asset ID", "Asset Name", "Type", "Category", "Status"};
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
            System.out.println("appendRoleRecord failed: " + e.getMessage());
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
            System.out.println("updateUser failed: " + e.getMessage());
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
            System.out.println("setUserStatus failed: " + e.getMessage());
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
            System.out.println("getAllUsers failed: " + e.getMessage());
        }
        return users;
    }

    public String[] getDoctorDetailsById(String userId) {
        try {
            for (String[] rec : FileManager.readFile(DOCTOR_FILE)) {
                if (rec.length >= 6 && rec[0].equalsIgnoreCase(userId)) return rec;
            }
        } catch (IOException e) {
            System.out.println("getDoctorDetailsById failed: " + e.getMessage());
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
                if (rec.length >= 5 && "Available".equalsIgnoreCase(rec[4].trim())) count++;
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
            System.out.println("deleteUser failed: " + e.getMessage());
        }
        return deleted;
    }

    // ADMIN MODEL
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        try {
            List<String[]> extras = FileManager.readFile(ADMIN_FILE);
            for (String[] user : FileManager.readFile(USERS_FILE)) {
                if (user.length >= 13 && "Admin".equalsIgnoreCase(user[1])) {
                    String access = "-";
                    for (String[] ex : extras) {
                         if (ex.length >= 3 && ex[0].equalsIgnoreCase(user[0])) { access = ex[2]; break; }
                    }
                    admins.add(new Admin(user[0], user[2], user[3], user[8], user[6], user[7],
                            user[9], user[10], user[11], user[12], access));
                }
            }
        } catch (IOException e) {
            System.out.println("getAllAdmins failed: " + e.getMessage());
        }
        return admins;
    }
    
    
    // ASSETS / PROVIDERS / ASSIGNMENTS / BASE FEE 
    private static final String[] ASSIGNMENT_HEADER = {"Assign ID", "Doctor ID", "Manager ID", "Date Assigned"};
    private static final String[] PROVIDERS_HEADER  = {"Provider ID", "Name", "Contact", "Coverage Type"};
    private static final String[] SETTINGS_HEADER   = {"Fee ID", "Amount (RM)"};
    private static final String ASSIGNMENT_FILE = FilePath.ASSIGNMENT.get();
    private static final String PROVIDERS_FILE  = FilePath.INSURANCE.get();
    private static final String SETTINGS_FILE   = FilePath.SETTINGS.get();
    private static final String BASE_FEE_ID     = "BASE_FEE";

    // ASSETS
    public List<String[]> getAllAssets() {
        try { return FileManager.readFile(ASSETS_FILE); } catch (IOException e) { return new ArrayList<>(); }
    }

    public String generateAssetId() throws IOException { return uniqueId("asset", ASSETS_FILE); }
    public String generateProviderId() throws IOException { return uniqueId("provider", PROVIDERS_FILE); }

    private String uniqueId(String key, String file) throws IOException {
        String id;
        do { id = IdGenerator.generateId(key); } while (recordExistsIn(file, id));
        return id;
    }

    private boolean recordExistsIn(String file, String id) throws IOException {
        for (String[] rec : FileManager.readFile(file)) {
            if (rec.length > 0 && rec[0].equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    /** Adds the asset, or updates it if the ID already exists. */
    public boolean saveAsset(String assetId, String name, String type, String category, String status) throws IOException {
        boolean exists = recordExistsIn(ASSETS_FILE, assetId);
        FileManager.updateData(exists, assetId, ASSETS_HEADER,
                new String[]{assetId, nz(name), nz(type), nz(category), nz(status)}, ASSETS_FILE, null, null);
        return true;
    }

    public boolean setAssetStatus(String assetId, String status) throws IOException {
        for (String[] rec : FileManager.readFile(ASSETS_FILE)) {
            if (rec.length >= 5 && rec[0].equalsIgnoreCase(assetId)) {
                rec[4] = status;
                FileManager.updateData(true, assetId, ASSETS_HEADER, rec, ASSETS_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    // PROVIDERS
    public List<String[]> getAllProviders() {
        try { return FileManager.readFile(PROVIDERS_FILE); } catch (IOException e) { return new ArrayList<>(); }
    }

    public boolean saveProvider(String providerId, String name, String contact, String coverage) throws IOException {
        boolean exists = recordExistsIn(PROVIDERS_FILE, providerId);
        FileManager.updateData(exists, providerId, PROVIDERS_HEADER,
                new String[]{providerId, nz(name), nz(contact), nz(coverage)}, PROVIDERS_FILE, null, null);
        return true;
    }

    public boolean removeProvider(String providerId) throws IOException {
        if (!recordExistsIn(PROVIDERS_FILE, providerId)) return false;
        FileManager.deleteData(PROVIDERS_FILE, PROVIDERS_HEADER, providerId, "Provider removed.");
        return true;
    }

    // DOCTOR -> MANAGER ASSIGNMENT
    /** Validates both IDs/roles, stores the manager in doctor.txt[5] (the column the Shift Roster
     *  module filters on), and logs the assignment with its date. Returns the Assign ID, or null if invalid. */
    public String assignDoctor(String doctorId, String managerId) throws IOException {
        String doctorName = null, managerName = null;
        for (String[] u : FileManager.readFile(USERS_FILE)) {
            if (u.length >= 13 && u[0].equalsIgnoreCase(doctorId) && "Doctor".equalsIgnoreCase(u[1])) doctorName = u[2];
            if (u.length >= 13 && u[0].equalsIgnoreCase(managerId) && "Medical Manager".equalsIgnoreCase(u[1])) managerName = u[2];
        }
        if (doctorName == null || managerName == null) return null;

        for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
            if (d.length >= 6 && d[0].equalsIgnoreCase(doctorId)) {
                d[5] = managerId;
                FileManager.updateData(true, doctorId, DOCTOR_HEADER, d, DOCTOR_FILE, null, null);
                break;
            }
        }

        String assignId = uniqueId("assignment", ASSIGNMENT_FILE);
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        FileManager.updateData(false, assignId, ASSIGNMENT_HEADER,
                new String[]{assignId, doctorId, managerId, date}, ASSIGNMENT_FILE, null, null);
        return assignId;
    }

    /** Rows for the 6-column table: assignId, doctorId, doctorName, managerId, managerName, date. */
    public List<String[]> getAllAssignments() throws IOException {
        List<String[]> rows = new ArrayList<>();
        List<String[]> users = FileManager.readFile(USERS_FILE);
        for (String[] a : FileManager.readFile(ASSIGNMENT_FILE)) {
            if (a.length >= 4) rows.add(new String[]{ a[0], a[1], nameOf(users, a[1]), a[2], nameOf(users, a[2]), a[3] });
        }
        return rows;
    }

    private String nameOf(List<String[]> users, String id) {
        for (String[] u : users) {
            if (u.length >= 13 && u[0].equalsIgnoreCase(id)) return u[2];
        }
        return "-";
    }

    // BASE CONSULTATION FEE (single-record settings file)
    public String getBaseConsultationFee() {
        try {
            for (String[] rec : FileManager.readFile(SETTINGS_FILE)) {
                if (rec.length >= 2 && BASE_FEE_ID.equals(rec[0])) return rec[1];
            }
        } catch (IOException ignored) { }
        return "-";
    }

    public void setBaseConsultationFee(double fee) throws IOException {
        boolean exists = recordExistsIn(SETTINGS_FILE, BASE_FEE_ID);
        FileManager.updateData(exists, BASE_FEE_ID, SETTINGS_HEADER,
                new String[]{BASE_FEE_ID, String.format("%.2f", fee)}, SETTINGS_FILE, null, null);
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
            System.out.println("removeFromRoleFile failed: " + e.getMessage());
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
            System.out.println("rewriteFile failed for " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /** null/blank → "-" so no field is ever null. */
    private static String nz(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }
}