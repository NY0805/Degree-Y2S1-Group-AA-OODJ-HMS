package handler;

import java.io.File;
import model.Admin;
import model.FilePath;
import model.User;
import util.FileManager;
import util.IdGenerator;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Asset;
import model.Invoice;
import util.TextFormatter;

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
    private static final String[] DEPARTMENT_HEADER = {"Department ID", "Department Name", "Description", "H.O.D", "Location", "No. of Doctors", "Status"};

    private static final String USERS_FILE    = FilePath.USER.get();
    private static final String PATIENTS_FILE = FilePath.PATIENT.get();
    private static final String DOCTOR_FILE   = FilePath.DOCTOR.get();
    private static final String ADMIN_FILE    = FilePath.ADMIN.get();
    private static final String MANAGER_FILE  = FilePath.MEDICAL_MANAGER.get();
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
                String oldDoctorDept = null;
                if (oldRole.equalsIgnoreCase("Doctor")) {
                    for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
                        if (d.length >= 6 && d[0].equalsIgnoreCase(userId)) { oldDoctorDept = d[2]; break; }
                    }
                }
                removeFromRoleFile(oldRole, userId);
                appendRoleRecord(userId, name, role, "-", "-", "-");
                if (oldDoctorDept != null && !oldDoctorDept.equals("-")) syncDepartmentDoctorCount(oldDoctorDept);
            }
            return true;
        } catch (IOException e) {
            System.err.println("updateUser failed: " + e.getMessage());
            return false;
        }
    }
    
    /** recounts doctors in the department and refreshes the no. of doctors field in
     *  department.txt, keeps the count correct after admin side doctor add/update/delete. */
    private void syncDepartmentDoctorCount(String... departmentIds) throws IOException {
        for (String deptId : departmentIds) {
            if (deptId == null || deptId.equals("-")) continue;
            int count = 0;
            for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
                if (d.length >= 6 && d[2].equals(deptId)) count++;
            }
            for (String[] dept : FileManager.readFile(FilePath.DEPARTMENT.get())) {
                if (dept.length >= 7 && dept[0].equals(deptId)) {
                    if (!dept[5].equals(String.valueOf(count))) {
                        dept[5] = String.valueOf(count);
                        FileManager.updateData(true, deptId, DEPARTMENT_HEADER, dept, FilePath.DEPARTMENT.get(), null, null);
                    }
                    break;
                }
            }
        }
    }

    /** sets status in users.txt, for active/inactive. */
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

        public int getAvailableAssetsCount() {
        try {
            int count = 0;
            for (String[] rec : FileManager.readFile(ASSETS_FILE)) {
                if (rec.length >= 7 && "Available".equalsIgnoreCase(rec[5].trim())) count++;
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
                String doctorDept = null;
                if ("Doctor".equalsIgnoreCase(role)) {
                    for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
                        if (d.length >= 6 && d[0].equalsIgnoreCase(userId)) { doctorDept = d[2]; break; }
                    }
                }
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
                if (doctorDept != null && !doctorDept.equals("-")) syncDepartmentDoctorCount(doctorDept);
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
    
    /** updates the logged in admin's own profile: users.txt name/email/phone, plus the
    *  name sync into admin.txt so getAllAdmins()/getUserData() stay consistent. */
    public boolean updateAdminProfile(String adminId, String name, String email, String phone) throws IOException {
        boolean userUpdated = false;
        for (String[] u : FileManager.readFile(USERS_FILE)) {
            if (u.length >= 13 && u[0].equalsIgnoreCase(adminId)) {
                u[2] = nz(name).toUpperCase();
                u[6] = nz(email);
                u[7] = TextFormatter.finalPhoneNum(phone);
                FileManager.updateData(true, adminId, USER_HEADER, u, USERS_FILE, null, null);
                userUpdated = true;
                break;
            }
        }
        if (!userUpdated) return false;
        for (String[] a : FileManager.readFile(ADMIN_FILE)) {
            if (a.length >= 3 && a[0].equalsIgnoreCase(adminId)) {
                a[1] = nz(name).toUpperCase();
                FileManager.updateData(true, adminId, ADMIN_HEADER, a, ADMIN_FILE, null, null);
                break;
            }
        }
        return true;
    }

    // ASSETS / PROVIDERS / ASSIGNMENTS / BASE FEE
    private static final String[] ASSIGNMENT_HEADER = {"Assign ID", "Doctor ID", "Manager ID", "Date Assigned"};
    private static final String[] PROVIDERS_HEADER  = {"Provider ID", "Name", "Contact", "Coverage Type","Cover Amount (RM)"};
    private static final String[] SETTINGS_HEADER   = {"Fee ID", "Amount (RM)"};
    private static final String ASSIGNMENT_FILE = FilePath.ASSIGNMENT.get();
    private static final String PROVIDERS_FILE  = FilePath.INSURANCE.get();
    private static final String SETTINGS_FILE   = FilePath.SETTINGS.get();
    private static final String BASE_FEE_ID     = "BASE_FEE";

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

    public String[] getAssetById(String assetId) throws IOException {
        for (String[] a : FileManager.readFile(ASSETS_FILE)) {
            if (a.length >= 7 && a[0].equalsIgnoreCase(assetId)) return a;
        }
        return null;
    }

    /** checks a department name exists in department.txt (allocation target validation). */
    public boolean departmentExists(String departmentName) throws IOException {
        if (departmentName == null || departmentName.trim().isEmpty() || "-".equals(departmentName.trim())) return false;
        for (String[] d : FileManager.readFile(FilePath.DEPARTMENT.get())) {
            if (d.length >= 2 && d[1].equalsIgnoreCase(departmentName.trim())) return true;
        }
        return false;
    }
    
    /** doctor.txt stores the department ID on department.txt
    *  returns the matching ID, "-" for blank, or null if the name is not found. */
    public String getDepartmentIdByName(String departmentName) throws IOException {
        if (departmentName == null || departmentName.trim().isEmpty() || "-".equals(departmentName.trim())) return "-";
        for (String[] d : FileManager.readFile(FilePath.DEPARTMENT.get())) {
            if (d.length >= 2 && d[1].equalsIgnoreCase(departmentName.trim())) return d[0];
        }
        return null;
    }

    // inverse lookup, prefills the admin's name from doctor.txt.
    public String getDepartmentNameById(String departmentId) throws IOException {
        if (departmentId == null || departmentId.trim().isEmpty() || "-".equals(departmentId.trim())) return "-";
        for (String[] d : FileManager.readFile(FilePath.DEPARTMENT.get())) {
            if (d.length >= 2 && d[0].equalsIgnoreCase(departmentId.trim())) return d[1];
        }
        return "-";
    }

    /**
     * creates or updates an asset
     * status "allocated" requires a valid department name from department.txt
     * status "available"/"maintenance" stores "-" in department (released/unassigned).
     * released before it can be allocated to another department.
     * returns false if the name is empty or the allocated department is invalid.
     */
    public boolean saveAsset(String assetId, String type, String nameNumber, String location,
                             String department, String status, String capacity) throws IOException {
        if (nameNumber == null || nameNumber.trim().isEmpty()) return false;

        boolean isAllocated = "Allocated".equalsIgnoreCase(status);
        if (isAllocated && !departmentExists(department)) return false;
        
        // reallocation guard for the frame check
        // asset must be released before its status or department can change
        String[] existing = getAssetById(assetId);
        if (existing != null && existing.length >= 7 && "Allocated".equalsIgnoreCase(existing[5])) {
            boolean statusChanged = !isAllocated;
            boolean deptChanged = !existing[4].equalsIgnoreCase(nz(department));
            if (statusChanged || deptChanged) return false;
        }

        String deptField = isAllocated ? nz(department) : "-";

        boolean exists = recordExistsIn(ASSETS_FILE, assetId);
        Asset asset = new Asset(assetId, type, nameNumber, location, deptField,
                isAllocated ? "Allocated" : status, capacity);
        FileManager.updateData(exists, assetId, Asset.getAssetHeader(), asset.getData(),
                ASSETS_FILE, null, null);
        return true;
    }

    /** releases an allocated asset: department to "-", Status to "available".
     *  only allocated assets can be released, available/maintenance assets have nothing to release. */
    public boolean releaseAsset(String assetId) throws IOException {
        String[] asset = getAssetById(assetId);
        if (asset == null) return false;
        if (!"Allocated".equalsIgnoreCase(asset[5])) return false; 
        String[] updated = (asset.length >= 7)
                ? asset.clone()
                : new String[]{asset[0], asset[1], asset[2], asset[3], "-", asset[4], "-"};
        updated[4] = "-";
        updated[5] = "Available";
        FileManager.updateData(true, assetId, Asset.getAssetHeader(), updated, ASSETS_FILE, null, null);
        return true;
    }
    
    public boolean deleteAsset(String assetId) throws IOException {
        String[] asset = getAssetById(assetId);
        if (asset == null) return false;
        if ("Allocated".equalsIgnoreCase(asset[5])) return false;  
        FileManager.deleteData(ASSETS_FILE, Asset.getAssetHeader(), assetId, "Asset deleted.");
        return true;
    }

    // PROVIDERS
    public List<String[]> getAllProviders() {
        try { return FileManager.readFile(PROVIDERS_FILE); } catch (IOException e) { return new ArrayList<>(); }
    }

    public boolean saveProvider(String providerId, String name, String contact, String coverage, String coverAmount) throws IOException {
        boolean exists = recordExistsIn(PROVIDERS_FILE, providerId);
        FileManager.updateData(exists, providerId, PROVIDERS_HEADER,
                new String[]{providerId, nz(name), nz(contact), nz(coverage), coverAmount}, PROVIDERS_FILE, null, null);
        return true;
    }

    public boolean removeProvider(String providerId) throws IOException {
        if (!recordExistsIn(PROVIDERS_FILE, providerId)) return false;
        FileManager.deleteData(PROVIDERS_FILE, PROVIDERS_HEADER, providerId, "Provider removed.");
        return true;
    }

    // doctor to manager assigment (1 doctor = 1 manager)
    public String assignDoctor(String doctorId, String managerId) throws IOException {
        String doctorName = null, managerName = null;
        for (String[] u : FileManager.readFile(USERS_FILE)) {
            if (u.length >= 13 && u[0].equalsIgnoreCase(doctorId) && "Doctor".equalsIgnoreCase(u[1])
                    && "Active".equalsIgnoreCase(u[9])) {
                doctorName = u[2];
            }
            if (u.length >= 13 && u[0].equalsIgnoreCase(managerId) && "Medical Manager".equalsIgnoreCase(u[1])
                    && "Active".equalsIgnoreCase(u[9])) {
                managerName = u[2];
            }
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

    /** sets a doctor's manager ID back to "-" so they can be assigned to another manager. */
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

    public List<String[]> getAllAssignments() throws IOException {
        List<String[]> rows = new ArrayList<>();
        List<String[]> users = FileManager.readFile(USERS_FILE);
        List<String[]> doctors = FileManager.readFile(DOCTOR_FILE);
        List<String[]> assignments = FileManager.readFile(ASSIGNMENT_FILE);

        // latest assignment row per doctor — dd/MM/yyyy does NOT sort correctly as plain text
        // (day comes first: "05/11" vs "28/01" compares wrongly), so dates are parsed before comparing.
        java.util.Map<String, String[]> latestPerDoctor = new java.util.HashMap<>();
        for (String[] a : assignments) {
            if (a.length < 4) continue;
            String[] prev = latestPerDoctor.get(a[1]);
            if (prev == null || isSameOrLaterDate(a[3], prev[3])) {
                latestPerDoctor.put(a[1], a);
            }
        }

        for (String[] a : assignments) {
            if (a.length < 4) continue;
            String active = "Ended";
            if (a[0].equals(latestPerDoctor.get(a[1])[0])) {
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

        // file order is chronological (records append); reversed = newest first
        java.util.Collections.reverse(rows);
        return rows;
    }
    
    /** dd/MM/yyyy strings must be parsed before comparing */
    private boolean isSameOrLaterDate(String candidate, String current) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            return !LocalDate.parse(candidate, df).isBefore(LocalDate.parse(current, df));
        } catch (Exception e) {
            return candidate.compareTo(current) >= 0;   // malformed date — fall back to text compare
        }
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

    /** super admin only: changes an existing admin's access level in admin.txt. */
    public boolean updateAdminAccessLevel(String adminId, String accessLevel) throws IOException {
        if (!"Standard Admin".equalsIgnoreCase(accessLevel) && !"Super Admin".equalsIgnoreCase(accessLevel)) {
            return false;
        }
        for (String[] a : FileManager.readFile(ADMIN_FILE)) {
            if (a.length >= 3 && a[0].equalsIgnoreCase(adminId)) {
                a[2] = nz(accessLevel);
                FileManager.updateData(true, adminId, ADMIN_HEADER, a, ADMIN_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    // changes an existing admin's access level, enforces super admin permission at the handler
    public boolean updateAdminAccessLevel(String callerAdminId, String targetAdminId, String accessLevel) throws IOException {
        if (!"Standard Admin".equalsIgnoreCase(accessLevel) && !"Super Admin".equalsIgnoreCase(accessLevel)) {
            return false;
        }
        String callerAccess = "-";
        for (String[] a : FileManager.readFile(ADMIN_FILE)) {
            if (a.length >= 3 && a[0].equalsIgnoreCase(callerAdminId)) { callerAccess = a[2]; break; }
        }
        if (!"Super Admin".equalsIgnoreCase(callerAccess)) return false;

        for (String[] a : FileManager.readFile(ADMIN_FILE)) {
            if (a.length >= 3 && a[0].equalsIgnoreCase(targetAdminId)) {
                a[2] = nz(accessLevel);
                FileManager.updateData(true, targetAdminId, ADMIN_HEADER, a, ADMIN_FILE, null, null);
                return true;
            }
        }
        return false;
    }

    // LAB REPORT REQUESTS (matches model.LabReport)
    private static final String[] LAB_HEADER = {"Lab Request ID", "Slot ID", "Patient ID", "Requested By", "Report Type", "Amount (RM)", "Request Date", "Status", "Report File", "Uploaded By"};
    private static final String LAB_FILE = FilePath.LAB_REQUEST.get();

    public List<String[]> getAllLabRequests() {
        try { return FileManager.readFile(LAB_FILE); } catch (IOException e) { return new ArrayList<>(); }
    }

    // counts lab requests awaiting fulfilment
    public int getPendingLabRequestCount() {
        try {
            int count = 0;
            for (String[] rec : FileManager.readFile(LAB_FILE)) {
                if (rec.length >= 10 && "Pending".equalsIgnoreCase(rec[7].trim())) count++;
            }
            return count;
        } catch (IOException e) { return 0; }
    }

    // admin fulfils a request: updates status only, all other fields belong to the doctor's flow
    public boolean updateLabRequestStatus(String labId, String status) throws IOException {
        if (!"Pending".equalsIgnoreCase(status)
                && !"Processing".equalsIgnoreCase(status)
                && !"Completed".equalsIgnoreCase(status)) {
            return false;
        }
        for (String[] rec : FileManager.readFile(LAB_FILE)) {
            if (rec.length >= 10 && rec[0].equalsIgnoreCase(labId)) {
                String[] updated = rec.clone();
                updated[7] = status;
                FileManager.updateData(true, labId, LAB_HEADER, updated, LAB_FILE, null, null);
                return true;
            }
        }
        return false;
    }
    
    // ADMIN AUDIT LOG — additional feature: tracks what was done, by whom, and when
    private static final String[] ACTIVITY_HEADER = {"Timestamp", "Action", "Performed By"};

    // appends one audit entry (newest at the bottom of the file, displayed newest first 
    public void logActivity(String adminId, String action) {
        try {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy, hh:mm:ss a"));
            FileManager.updateData(false, null, ACTIVITY_HEADER,
                    new String[]{ts, action, nameOf(getAllUsers(), adminId)},
                    FilePath.ACTIVITY_LOG.get(), null, null);
        } catch (IOException e) {
            System.err.println("logActivity failed: " + e.getMessage());
        }
    }

    // newest first rows for the dashboard table
    public List<String[]> getRecentActivity() throws IOException {
        List<String[]> rows = FileManager.readFile(FilePath.ACTIVITY_LOG.get());
        java.util.Collections.reverse(rows);
        return rows;
    }
    
    // INVOICE PAYMENT — links Billing to the patient module's invoice.txt
    /** marks the pending invoices as paid and records one income
     *  transaction for the combined total. returns the transaction ID, or null if rejected. */
    public String recordInvoicePayment(ArrayList<String[]> pendingInvoices, double totalAmount,
                                       String description, String patientId, String adminId) throws IOException {
        // handler-side re-verification: ownership + still-Pending, and audit the claim subtotal
        ArrayList<String[]> toPay = new ArrayList<>();
        double claimSum = 0;
        for (String[] inv : pendingInvoices) {
            if (inv.length < 10) continue;
            if (!inv[1].equalsIgnoreCase(patientId)) continue;                    // belongs to this patient?
            if (!"Pending".equalsIgnoreCase(inv[8])) continue;                    // still unpaid?
            toPay.add(inv);
            try { claimSum += Double.parseDouble(inv[5].trim()); } catch (NumberFormatException ignored) { }
        }
        if (toPay.isEmpty()) return null;

        String txId = null;
        ArrayList<String[]> marked = new ArrayList<>();   
        try {
            for (String[] inv : toPay) {
                String[] before = inv.clone();
                inv[8] = "Paid";
                inv[9] = adminId;
                FileManager.updateData(true, inv[0], Invoice.getInvoiceHeader(), inv, FilePath.INVOICE.get(), null, null);
                marked.add(before);
            }
            // all invoices marked — now record the ONE income transaction for the combined total
            txId = FinanceHandler.addFinanceRecord("Income", "Consultation Fee",
                    description, String.format("%.2f", totalAmount), adminId);
            if (txId == null) {
                rollbackMarkings(marked);
                return null;   // FinanceHandler already showed the reason
            }
        } catch (IOException e) {
            rollbackMarkings(marked);   // never leave a partial payment behind
            throw e;
        }

        // claim subtotal logged next to the charged total so (claim − cover) × 1.06 is auditable
        logActivity(adminId, "Generated invoice " + txId + " (" + toPay.size()
                + " item(s), claim RM " + String.format("%.2f", claimSum)
                + ", charged RM " + String.format("%.2f", totalAmount)
                + " incl. SST) for " + patientId);
        return txId;
    }

    // rolls invoice rows back to their prepayment state if the payment cannot complete
    private void rollbackMarkings(ArrayList<String[]> marked) {
        for (String[] before : marked) {
            try {
                FileManager.updateData(true, before[0], Invoice.getInvoiceHeader(), before, FilePath.INVOICE.get(), null, null);
            } catch (IOException e) {
                System.err.println("rollback failed for " + before[0] + ": " + e.getMessage());
            }
        }
    }

    public String generateLabId() throws IOException { return uniqueId("lab_request", LAB_FILE); }

    public boolean deleteLabRequest(String labId) throws IOException {
        if (!recordExistsIn(LAB_FILE, labId)) return false;
        FileManager.deleteData(LAB_FILE, LAB_HEADER, labId, "Lab request deleted.");
        return true;
    }
    
    // LAB RESULT PDFs — shared with the doctor module (doctor opens <LabRequestID>.pdf)
    public static final String LAB_RESULTS_DIR = "src/lab_results";

    public boolean labResultExists(String labId) {
        return new File(LAB_RESULTS_DIR, labId + ".pdf").exists();
    }

    public boolean saveLabResultPdf(String labId, String sourcePath, String adminId) throws IOException {
        String[] rec = null;
        for (String[] r : FileManager.readFile(LAB_FILE)) {
            if (r.length >= 10 && r[0].equalsIgnoreCase(labId)) { rec = r; break; }
        }
        if (rec == null) return false;   // unknown Lab ID — never leave a file behind

        File dir = new File(LAB_RESULTS_DIR);
        if (!dir.exists()) dir.mkdirs();
        String fileName = labId + ".pdf";
        Files.copy(new File(sourcePath).toPath(), new File(dir, fileName).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        String[] updated = rec.clone();
        updated[8] = LAB_RESULTS_DIR + "/" + fileName;
        updated[9] = nameOf(getAllUsers(), adminId);
        FileManager.updateData(true, labId, LAB_HEADER, updated, LAB_FILE, null, null);
        return true;
    }

    // ADMIN-INPUT EXTRAS 
    public boolean updateDoctorExtras(String doctorId, String department, String qualifications) throws IOException {
        for (String[] d : FileManager.readFile(DOCTOR_FILE)) {
            if (d.length >= 6 && d[0].equalsIgnoreCase(doctorId)) {
                String oldDept = d[2];
                d[2] = nz(department);
                d[4] = nz(qualifications);
                FileManager.updateData(true, doctorId, DOCTOR_HEADER, d, DOCTOR_FILE, null, null);
                // keep department.txt doctor counts correct for the old and new department
                if (oldDept.equals(d[2])) {
                    syncDepartmentDoctorCount(d[2]);
                } else {
                    syncDepartmentDoctorCount(oldDept, d[2]);
                }
                return true;
            }
        }
        return false;
    }

    // saves manager qualifications collected on the admin add user form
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

    private static String nz(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s.trim();
    }

    // keeps the name in the roles specific file in sync with users.txt after an update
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