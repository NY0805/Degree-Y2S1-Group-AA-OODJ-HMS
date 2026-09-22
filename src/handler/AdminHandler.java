package handler;

import model.Admin;
import model.FilePath;
import model.User;
import util.FileManager;
import util.IdGenerator;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminHandler {

    /*
     * FILE CONTRACTS — synced with LoginHandler.getUserData() and each module's model header:
     * users.txt (13 fields) | patients.txt (6) | doctor.txt (6) | admin.txt (3) | medical_manager.txt (4)
     * Indexes that matter: users.txt → IC[3], email[6], phone[7], password[8], Status[9], audit[10-12]
     * Registration & ID generation live in RegisterHandler / Validator / IdGenerator — not here.
     * Passwords are SHA-256 hashed everywhere: User.hashPassword() before writing, never plaintext.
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
            // New password must be hashed — plaintext here would lock the user out (SHA-256 login comparison)
            String keptPw = (password == null || password.trim().isEmpty()) ? target[8] : User.hashPassword(password);

            String[] updated = {
                userId, nz(role), nz(name), nz(keptIc), nz(gender), nz(dob),
                nz(email), nz(phone), nz(keptPw), nz(status),
                nz(lastLogin), nz(lastPwdChange), nz(accountCreated)
            };
            FileManager.updateData(true, userId, USER_HEADER, updated, USERS_FILE, null, null);

            // keep the role file's Name in sync (modules read names from role files, not users.txt)
            syncNameToRoleFile(role, userId, name);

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
                if (rec.length >= 5 && "Available".equalsIgnoreCase(rec[4].trim())) count++;
            }
            return count;
        } catch (IOException e) { return 0; }
    }

    // DELETION
    public boolean deleteUser(String userId) {
        boolean deleted = false;
        String role = null;
        try {
            List<String[]> kept = new ArrayList<>();
            for (String[] rec : FileManager.readFile(USERS_FILE)) {
                if (rec.length >= 13 && rec[0].equalsIgnoreCase(userId)) { deleted = true; role = rec[1]; }
                else kept.add(rec);
            }
            if (deleted) {
                rewriteFile(USERS_FILE, USER_HEADER, kept);

                // relationship cleanup: a deleted manager releases their doctors
                if ("Medical Manager".equalsIgnoreCase(role)) {
                    for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
                        if (d.length >= 6 && d[5].equalsIgnoreCase(userId)) {
                            d[5] = "-";
                            FileManager.updateData(true, d[0], DOCTOR_HEADER, d, DOCTOR_FILE, null, null);
                        }
                    }
                }

                removeFromRoleFile("Doctor", userId);
                removeFromRoleFile("Patient", userId);
                removeFromRoleFile("Admin", userId);
                removeFromRoleFile("Medical Manager", userId);
            }
        } catch (IOException e) {
            System.err.println("deleteUser failed: " + e.getMessage());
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
            System.err.println("getAllAdmins failed: " + e.getMessage());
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

    /** Permanently deletes an asset (complete CRUD). */
    public boolean deleteAsset(String assetId) throws IOException {
        if (!recordExistsIn(ASSETS_FILE, assetId)) return false;
        FileManager.deleteData(ASSETS_FILE, ASSETS_HEADER, assetId, "Asset deleted.");
        return true;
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

    // DOCTOR -> MANAGER ASSIGNMENT (1 doctor = 1 manager)
    /**
     * Validates both IDs/roles, stores the manager in doctor.txt[5] (the column the Shift Roster
     * module filters on), and logs the assignment with its date.
     * Returns: assignId on success, "ASSIGNED:<currentMgrId>" if the doctor already has a manager, null if invalid.
     */
    public String assignDoctor(String doctorId, String managerId) throws IOException {
        String doctorName = null, managerName = null;
        for (String[] u : FileManager.readFile(USERS_FILE)) {
            if (u.length >= 13 && u[0].equalsIgnoreCase(doctorId) && "Doctor".equalsIgnoreCase(u[1])) doctorName = u[2];
            if (u.length >= 13 && u[0].equalsIgnoreCase(managerId) && "Medical Manager".equalsIgnoreCase(u[1])) managerName = u[2];
        }
        if (doctorName == null || managerName == null) return null;

        // One doctor can only have ONE manager — block re-assignment until unassigned
        String currentManager = null;
        for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
            if (d.length >= 6 && d[0].equalsIgnoreCase(doctorId)) {
                if (!d[5].equals("-")) currentManager = d[5];
                break;
            }
        }
        if (currentManager != null) return "ASSIGNED:" + currentManager;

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

    /** Sets a doctor's Manager ID back to "-" so they can be assigned to another manager. */
    public boolean unassignDoctor(String doctorId) throws IOException {
        for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
            if (d.length >= 6 && d[0].equalsIgnoreCase(doctorId)) {
                if (d[5].equals("-")) return false; // nothing to unassign
                d[5] = "-";
                FileManager.updateData(true, doctorId, DOCTOR_HEADER, d, DOCTOR_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    /** Rows for the history table: assignId, doctorId, doctorName, managerId, managerName, date, active? */
    public List<String[]> getAllAssignments() throws IOException {
        List<String[]> rows = new ArrayList<>();
        List<String[]> users = FileManager.readFile(USERS_FILE);
        List<String[]> doctors = FileManager.readFile(DOCTOR_FILE);
        List<String[]> assignments = FileManager.readFile(ASSIGNMENT_FILE);

        // find the latest assignment row per doctor (only that one can be the active relationship)
        String latestAssignId = null;
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate latestDate = null;
        for (String[] a : assignments) {
            if (a.length < 4) continue;
            try {
                LocalDate d = LocalDate.parse(a[3], df);
                if (latestDate == null || d.isAfter(latestDate)) {
                    // only compare rows for the same doctor
                }
            } catch (Exception ignored) { }
        }
        // simpler: latest per doctor, comparing only that doctor's rows
        java.util.Map<String, String> latestPerDoctor = new java.util.HashMap<>();
        for (String[] a : assignments) {
            if (a.length < 4) continue;
            String doc = a[1];
            String prev = latestPerDoctor.get(doc);
            if (prev == null || a[3].compareTo(prev) >= 0) {   // dd/MM/yyyy compares lexicographically per-day-part
                latestPerDoctor.put(doc, a[0]);                 // store assign id of latest row
            }
        }

        for (String[] a : assignments) {
            if (a.length < 4) continue;
            String active = "-";
            if (a[0].equals(latestPerDoctor.get(a[1]))) {
                // this is the doctor's latest assignment — active only if doctor.txt still points at this manager
                for (String[] d : doctors) {
                    if (d.length >= 6 && d[0].equalsIgnoreCase(a[1])) {
                        active = d[5].equalsIgnoreCase(a[2]) ? "Active" : "Ended";
                        break;
                    }
                }
            } else {
                active = "Ended";
            }
            rows.add(new String[]{ a[0], a[1], nameOf(users, a[1]), a[2], nameOf(users, a[2]), a[3], active });
        }
        return rows;
    }

    private String nameOf(List<String[]> users, String id) {
        if ("-".equals(id)) return "-";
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
    
    /** Super Admin only: changes an existing admin's access level in admin.txt. */
    public boolean updateAdminAccessLevel(String adminId, String accessLevel) throws IOException {
        for (String[] a : FileManager.readFile(ADMIN_FILE)) {
            if (a.length >= 3 && a[0].equalsIgnoreCase(adminId)) {
                a[2] = nz(accessLevel);
                FileManager.updateData(true, adminId, ADMIN_HEADER, a, ADMIN_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    // LAB REPORT REQUESTS (doctor module creates; admin views/fulfils/deletes)
    private static final String[] LAB_HEADER = {"Lab Request ID", "Patient ID", "Requested By", "Report Type", "Priority", "Status", "Remarks"};
    private static final String LAB_FILE = FilePath.LAB_REQUEST.get();

    public List<String[]> getAllLabRequests() {
        try { return FileManager.readFile(LAB_FILE); } catch (IOException e) { return new ArrayList<>(); }
    }

    public String generateLabId() throws IOException { return uniqueId("lab_request", LAB_FILE); }

    /** Adds a lab request, or updates it if the ID already exists. */
    public boolean saveLabRequest(String labId, String patientId, String doctorId,
                                  String reportType, String priority, String status, String remarks) throws IOException {
        boolean exists = recordExistsIn(LAB_FILE, labId);
        FileManager.updateData(exists, labId, LAB_HEADER,
                new String[]{labId, nz(patientId), nz(doctorId), nz(reportType), nz(priority), nz(status), nz(remarks)},
                LAB_FILE, null, null);
        return true;
    }

    public boolean deleteLabRequest(String labId) throws IOException {
        if (!recordExistsIn(LAB_FILE, labId)) return false;
        FileManager.deleteData(LAB_FILE, LAB_HEADER, labId, "Lab request deleted.");
        return true;
    }

    // ADMIN-INPUT EXTRAS (leader: qualifications input by admin)
    /** Saves doctor Department + Qualifications collected on the admin Add User form. */
    public boolean updateDoctorExtras(String doctorId, String department, String qualifications) throws IOException {
        for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
            if (d.length >= 6 && d[0].equalsIgnoreCase(doctorId)) {
                d[2] = nz(department);
                d[4] = nz(qualifications);
                FileManager.updateData(true, doctorId, DOCTOR_HEADER, d, DOCTOR_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    /** Saves manager Qualifications collected on the admin Add User form. */
    public boolean updateManagerExtras(String managerId, String qualifications) throws IOException {
        for (String[] m : FileManager.readFile(MANAGER_FILE)) {
            if (m.length >= 4 && m[0].equalsIgnoreCase(managerId)) {
                m[3] = nz(qualifications);
                FileManager.updateData(true, managerId, MANAGER_HEADER, m, MANAGER_FILE, null, null);
                return true;
            }
        }
        return false;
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
    
    /** Keeps the Name in the role-specific file in sync with users.txt after an update. */
    private void syncNameToRoleFile(String role, String userId, String name) {
        String path = roleFilePath(role);
        if (path == null) return;
        try {
            for (String[] rec : FileManager.readFile(path)) {
                if (rec.length >= 2 && rec[0].equalsIgnoreCase(userId)) {
                    if (!rec[1].equals(nz(name))) {
                        rec[1] = nz(name);
                        FileManager.updateData(true, userId, roleHeader(role), rec, path, null, null);
                    }
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("syncNameToRoleFile failed: " + e.getMessage());
        }
    }
}