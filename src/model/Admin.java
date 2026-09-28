package model;

import util.Validator;

public class Admin extends User {

    private String accessLevel; // e.g. "Super Admin", "System Admin"
    private static final String[] adminHeader = {"Admin ID", "Name", "Access Level"};

    public Admin(String userId, String name, String icNum, String password, String email,
            String phoneNum, String accountStatus, String lastLogin, String lastPwdChange,
            String accountCreated, String accessLevel) {
        super(userId, name, icNum, password, email, phoneNum,
                accountStatus, lastLogin, lastPwdChange, accountCreated);

        String accessLevelError = setAccessLevel(accessLevel);
        if (accessLevelError != null) {
            System.out.println(accessLevelError);
        }
    }

    public static String[] getAdminHeader() { 
        return adminHeader; 
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public String setAccessLevel(String accessLevel) {
        if (accessLevel == null || accessLevel.trim().isEmpty()) {
            return "Access level cannot be empty";
        }
        // strict normalization: only the two valid levels exist — legacy "-" rows read as Standard Admin
        this.accessLevel = "Super Admin".equalsIgnoreCase(accessLevel.trim()) ? "Super Admin" : "Standard Admin";
        return null;
    }
}