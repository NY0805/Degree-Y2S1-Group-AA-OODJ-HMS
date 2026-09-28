/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;

import FileExport.FinanceExporter;
import com.formdev.flatlaf.FlatLightLaf;
import handler.AdminHandler;
import handler.LoginHandler;
import handler.RegisterHandler;
import handler.NavigationHandler;
import util.FilterFunction;
import util.Validator;
import java.awt.CardLayout;
import model.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableModel;
import util.FileManager;
import handler.ProfilePicHandler;
import util.TextFormatter;
import java.io.File;
import handler.FinanceHandler;
import util.TableLoader;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import util.SearchFunction;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;


/**
 *
 * @author user
 */
public class AdminFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;

    private final AdminHandler adminHandler = new AdminHandler();
    private TableRowSorter<DefaultTableModel> usersSorter;
    private TableRowSorter<DefaultTableModel> invoiceRecordsSorter;
    
    private String selectedUserId; //for update user data
    private String selectedUserRole; // role at row-select time — used to block role changes INTO Patient
    
    private Admin currentAdmin;
    private String currentAdminId;
    private boolean isSuperAdmin;
    private ArrayList<String[]> providers;
    private boolean profileEditMode = false; 

    public AdminFrame(String adminId) throws IOException {
        initComponents();

        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setLocationRelativeTo(null);
        //fix the position of JFrame
        Point fixedLocation = getLocation();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                setLocation(fixedLocation);
            }
        });
        
        this.currentAdminId = adminId;
        currentAdmin = (Admin)LoginHandler.getUserData(adminId);
        
        loadProfile();
                
        isSuperAdmin = "Super Admin".equalsIgnoreCase(currentAdmin.getAccessLevel());
        applyAccessLevel();
        
        AssignmentIdTF.setEditable(false); 
        AssetIdTF.setEditable(false);
        ProviderIDTF.setEditable(false);
        DoctorAssignmentDateTF.setEditable(false);
        LabIdTF.setEditable(false);
        LabUploadBtn.setEnabled(false);
        LabAddBtn.setVisible(false);
        
        setupRoleComboBoxes();
        refreshDashboardMetrics();
        loadUsersTable();

        styleTable(UsersTbl);
        styleTable(DoctorAssignmentTbl);
        styleTable(AssetsTbl);
        styleTable(InsuranceProvidersTbl);
        styleTable(tblLab);
        styleTable(ActivityLogTbl);

        clearUserForm();
        
        
        
        SearchTxt.setText(""); // clear "Search" placeholder so the filter starts empty
        usersSorter = new TableRowSorter<>((DefaultTableModel) UsersTbl.getModel());
        UsersTbl.setRowSorter(usersSorter);
        FilterFunction.setSearchFilter(SearchTxt, usersSorter);

        SearchFunction.searchBarAutoSearch(SearchTxt, usersSorter);
        
        FilterFunction.setComboFilter(RoleFilterTxt, usersSorter, "All Roles", 2); 
        RoleFilterTxt.addActionListener(evt ->
            FilterFunction.setComboFilter(RoleFilterTxt, usersSorter, "All Roles", 2));
        
        // load saved profile photo (any extension) so it persists across logins
        File picFolder = new File("src/images/profilePic");
        File[] pics = picFolder.listFiles((d, fn) -> fn.startsWith(currentAdminId + "."));
        if (pics != null && pics.length > 0) {
            ProfilePicHandler.uploadProfilePic(pics[0].getAbsolutePath(), PhotoLbl);
        }
        
        // location hint, grey example text, cleared on focus
        AssetLocationTF.setText("e.g. Block A, Level 3");
        AssetLocationTF.setForeground(java.awt.Color.GRAY);
        AssetLocationTF.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (AssetLocationTF.getForeground() == java.awt.Color.GRAY) {
                    AssetLocationTF.setText("");
                    AssetLocationTF.setForeground(java.awt.Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (AssetLocationTF.getText().trim().isEmpty()) {
                    AssetLocationTF.setText("e.g. Block A, Level 3");
                    AssetLocationTF.setForeground(java.awt.Color.GRAY);
                }
            }
        });
        
        setProfileEditMode(false);
    }
    
    // LAB REPORTS
    private void loadLabPage() {
        loadLabTable();
    }

    private void loadLabTable() {
        try {
            new TableLoader(FilePath.LAB_REQUEST.get(), tblLab).loadDataToTable(null, 0, 2, 3, 4, 5, 7, 9);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading lab requests: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private void loadActivityLog() {
        try {
            new TableLoader(null, ActivityLogTbl).loadDataToTable(new ArrayList<>(adminHandler.getRecentActivity()));
        } catch (IOException ex) {
            System.err.println("Activity log load failed: " + ex.getMessage());
        }
    }
    
    private void setupRoleComboBoxes() {
        RoleCB.setModel(new DefaultComboBoxModel<>(new String[] { "Doctor", "Patient", "Admin", "Medical Manager" }));
        RoleFilterTxt.setModel(new DefaultComboBoxModel<>(new String[] { "All Roles", "Doctor", "Patient", "Admin", "Medical Manager" }));
        UserStatusTF.setModel(new DefaultComboBoxModel<>(new String[] { "Active", "Inactive" }));
        RoleFilterTxt.setEditable(false);
        FinanceTypeCB.setModel(new DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceCategoryCB.setModel(new DefaultComboBoxModel<>(FinanceHandler.INCOME_CATEGORIES));
        Invoice.loadPatientComboBox(invoicePatientCB);
        providers = Invoice.loadInsuranceProvider(invoiceInsuranceCB);
        
        try {
            ArrayList<String> depts = new ArrayList<>();
            for (String[] d : FileManager.readFile(FilePath.DEPARTMENT.get())) depts.add(d[1]);
            cmbDocDept.setModel(new DefaultComboBoxModel<>(depts.toArray(new String[0])));
        } catch (IOException ex) { System.err.println("Dept load failed: " + ex.getMessage()); }
    }

    public void refreshDashboardMetrics() {
        TotalUsersValueLbl.setText(String.valueOf(adminHandler.getTotalUserCount()));
        ActiveDoctorsValueLbl.setText(String.valueOf(adminHandler.getActiveDoctorCount()));
        PendingLabRequestsValueLbl.setText(String.valueOf(adminHandler.getPendingLabRequestCount()));
        AvailableAssetsValueLbl.setText(String.valueOf(adminHandler.getAvailableAssetsCount()));
        
        try {
            IncomeValueLbl.setText(String.format("RM %,.2f", FinanceHandler.getTotalIncome()));
            ExpensesValueLbl.setText(String.format("RM %,.2f", FinanceHandler.getTotalExpenses()));
        } catch (IOException ex) {
            System.out.println("Finance metrics failed: " + ex.getMessage());
        }
        
        loadActivityLog();
    }

    public void loadUsersTable() {
        try {
            new TableLoader(FilePath.USER.get(), UsersTbl).loadDataToTable(null, 0, 2, 1, 7, 6, 9);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void switchCard(String cardName) {
        CardLayout cardLayout = (CardLayout) card_layout_container.getLayout();
        cardLayout.show(card_layout_container, cardName);
    }
    
    private void styleTable(javax.swing.JTable t) {
        t.setRowHeight(25);
        t.setSelectionBackground(new java.awt.Color(195, 229, 221));
        t.setSelectionForeground(new java.awt.Color(0, 0, 0));
        t.getTableHeader().setBackground(new java.awt.Color(31, 78, 121));
        t.getTableHeader().setForeground(new java.awt.Color(187, 214, 233));
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD));
        t.getTableHeader().setReorderingAllowed(false);

        // make every cell noneditable tables are display-only; edits go through the forms
        t.setDefaultEditor(Object.class, null);

        // center every column's values
        javax.swing.table.DefaultTableCellRenderer center = new javax.swing.table.DefaultTableCellRenderer();
        center.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(center);
        }
    }

    private void setProfileEditMode(boolean editing) {
        profileEditMode = editing;
        AdminNameTF.setEditable(editing);
        AdminEmailTF.setEditable(editing);
        AdminPhoneTF.setEditable(editing);
        AdminNameTF.setFocusable(editing);
        AdminEmailTF.setFocusable(editing);
        AdminPhoneTF.setFocusable(editing);
        AdminUpdateProfileBtn.setText(editing ? "Save Changes" : "Edit Profile");
        AdminCancelChangesBtn.setEnabled(editing);
        if (editing) {
            AdminNameTF.requestFocusInWindow();
            AdminNameTF.setCaretPosition(AdminNameTF.getText().length());
        }
    }

// Fills the profile fields from the logged-in admin's loaded data.
    private void loadProfile() {
        lblWelcome1.setText("Welcome Back, " + currentAdmin.getName() + "!");
        AdminIdTF.setText(currentAdmin.getUserId());
        AdminNameTF.setText(currentAdmin.getName());
        AdminEmailTF.setText(currentAdmin.getEmail());
        AdminPhoneTF.setText(currentAdmin.getPhoneNum());
        AdminAccessLevelTF.setText(currentAdmin.getAccessLevel());
        lb_profile_role.setText(currentAdmin.getRole());
        lb_profile_acc_status.setText(currentAdmin.getAccountStatus());
        lb_profile_last_login.setText(currentAdmin.getLastLogin());
        lb_profile_last_pwd_change.setText(currentAdmin.getLastPwdChange());
        lb_profile_acc_created.setText(currentAdmin.getAccountCreated());
    }
    
    // Role-based access: Super Admin gets permanent deletes (users, assets)
    private void applyAccessLevel() {
        DeleteUserBtn.setVisible(isSuperAdmin);
        DeleteAssetBtn.setVisible(isSuperAdmin);
    }
    
    private boolean isAdminRole() {
        return RoleCB.getSelectedItem() != null && RoleCB.getSelectedItem().toString().equalsIgnoreCase("Admin");
    }
    
    // Exports all transactions + totals to a PDF via the shared Exporter
    private void GenerateFinanceReport() {
        try {
            FinanceExporter financeExporter = new FinanceExporter("Hospital Finance Report.pdf");
            if (financeExporter.createPdf()) {
                financeExporter.exportFinancePdf("Hospital Finance Report");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearUserForm() {
        selectedUserId = null;
        selectedUserRole = null;
        ICNumTF.setEditable(true);
        UserFulNameTF.setText("");
        ICNumTF.setText("");
        UserContactTF.setText("");
        UserEmailTF.setText("");
        UserPasswordTF.setText("");
        RoleCB.setSelectedIndex(0);
        UserStatusTF.setSelectedIndex(0);
        RoleCB.setEnabled(true);
        cmbAccessLevel.setVisible(false);
        jLabelAccess.setVisible(false);
        cmbAccessLevel.setEnabled(true); 
    }
    
    // every card returns to a clean default when navigated to
    private void resetTabDefaults(String tab) {
        switch (tab) {
            case "userManagement" -> {
                clearUserForm();
                SearchTxt.setText("");
                RoleFilterTxt.setSelectedIndex(0);
                loadUsersTable();
                jScrollPane2.getVerticalScrollBar().setValue(0);
            }
            case "doctorAssignment" -> DoctorAssignmentClearFormBtnActionPerformed(null);
            case "assetManagement" -> {
                AssetClearFormBtnActionPerformed(null);
                jScrollPane4.getVerticalScrollBar().setValue(0);
            }
            case "billingInsurance" -> {
                ClearFormProviderBtnActionPerformed(null);
                FinanceDescTF.setText("");
                FinanceAmountTF.setText("");
                jScrollPane5.getVerticalScrollBar().setValue(0);
            }
            case "labReports" -> {
                LabClearBtnActionPerformed(null);
                jScrollPane6.getVerticalScrollBar().setValue(0);
            }
        }
    }
    
   // ===== DOCTOR ASSIGNMENT =====
    private void loadAssignmentPage() {
        ArrayList<String> doctors = new ArrayList<>(), managers = new ArrayList<>();
        for (String[] u : adminHandler.getAllUsers()) {
            if ("Doctor".equalsIgnoreCase(u[1]) && "Active".equalsIgnoreCase(u[9])) doctors.add(u[0] + " - " + u[2]);
            else if ("Medical Manager".equalsIgnoreCase(u[1]) && "Active".equalsIgnoreCase(u[9])) managers.add(u[0] + " - " + u[2]);
        }
        SelectDoctorCB.setModel(new DefaultComboBoxModel<>(doctors.toArray(new String[0])));
        SelectManagerCB.setModel(new DefaultComboBoxModel<>(managers.toArray(new String[0])));
        DoctorAssignmentDateTF.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        loadAssignmentTable();
        UnassignBtn.setEnabled(false);
    }

    private void loadAssignmentTable() {
        try {
            new TableLoader(null, DoctorAssignmentTbl).loadDataToTable(new ArrayList<>(adminHandler.getAllAssignments()));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ===== ASSET MANAGEMENT =====
    private void loadAssetPage() {
        AssetTypeCB.setModel(new DefaultComboBoxModel<>(new String[]{
            "Consultation Room", "Inpatient Ward", "Laboratory", "X-Ray Room",
            "Equipment", "Furniture", "Other"}));
        // allocation target: department names from department.txt
        try {
            ArrayList<String> depts = new ArrayList<>();
            depts.add("-"); // "-" = unallocated
            for (String[] d : FileManager.readFile(FilePath.DEPARTMENT.get())) depts.add(d[1]);
            AssetDeptCB.setModel(new DefaultComboBoxModel<>(depts.toArray(new String[0])));
        } catch (IOException ex) {
            System.err.println("Dept load failed: " + ex.getMessage());
        }
        loadAssetTable();
    }

    private void loadAssetTable() {
        try {
            new TableLoader(FilePath.ASSET.get(), AssetsTbl).loadDataToTable(null, 0, 1, 2, 3, 4, 5, 6);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading assets: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ===== BILLING: PROVIDERS + BASE FEE =====
    private void loadBillingPage() {
        ConsultationFeeTF.setText(adminHandler.getBaseConsultationFee());
        loadProviderTable();        
    }

    private void loadProviderTable() {
        try {
            new TableLoader(FilePath.INSURANCE.get(), InsuranceProvidersTbl).loadDataToTable(null, 0, 1, 2, 3, 4);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading providers: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    // picks an image, copies it to src/images/profilePic/<adminId><ext>, and shows it
    private void pickProfilePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(adminProfile) != JFileChooser.APPROVE_OPTION) return;
        try {
            File folder = new File("src/images/profilePic");
            if (!folder.exists()) folder.mkdir();
            String srcName = chooser.getSelectedFile().getName();
            File dest = new File(folder, currentAdminId + srcName.substring(srcName.lastIndexOf(".")));
            Files.copy(chooser.getSelectedFile().toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

            File[] old = folder.listFiles((d, fn) ->
                    fn.startsWith(currentAdminId + ".") && !fn.equals(dest.getName()));
            if (old != null) {
                for (File f : old) f.delete();
            }

            new ProfilePicHandler().uploadProfilePic(dest.getAbsolutePath(), PhotoLbl);
            JOptionPane.showMessageDialog(this, "Profile picture uploaded successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Upload failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        change_password_dialog = new javax.swing.JDialog();
        jPanel16 = new javax.swing.JPanel();
        OldPassword = new javax.swing.JLabel();
        NewPassword = new javax.swing.JLabel();
        OldPasswordPF = new javax.swing.JPasswordField();
        NewPasswordPF = new javax.swing.JPasswordField();
        SaveChangePwdBtn = new javax.swing.JButton();
        CancelChangePwdBtn = new javax.swing.JButton();
        patientInvoiceDialog = new javax.swing.JDialog();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel14 = new javax.swing.JPanel();
        jLabel36 = new javax.swing.JLabel();
        jLabel146 = new javax.swing.JLabel();
        invoicePatientCB = new javax.swing.JComboBox<>();
        jLabel147 = new javax.swing.JLabel();
        invoiceInsuranceCB = new javax.swing.JComboBox<>();
        jLabel148 = new javax.swing.JLabel();
        coverAmountLB = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        invoiceTbl = new javax.swing.JTable();
        jLabel149 = new javax.swing.JLabel();
        invoiceSSTLB = new javax.swing.JLabel();
        generateInvoiceBtn = new javax.swing.JButton();
        jLabel150 = new javax.swing.JLabel();
        invoiceTotalLB = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        viewInvoiceDialog = new javax.swing.JDialog();
        jPanel15 = new javax.swing.JPanel();
        lblWelcome5 = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        invoiceRecordsTbl = new javax.swing.JTable();
        invoiceStatusCB = new javax.swing.JComboBox<>();
        main_bg = new javax.swing.JPanel();
        side_nav2 = new javax.swing.JPanel();
        logout_icon2 = new javax.swing.JLabel();
        lb_logout2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        UserManagementNav = new javax.swing.JLabel();
        DoctorAssignmentNav = new javax.swing.JLabel();
        BillingNav = new javax.swing.JLabel();
        AssetManagementNav = new javax.swing.JLabel();
        ProfileNav = new javax.swing.JLabel();
        LabReportNav = new javax.swing.JLabel();
        logo_panel = new javax.swing.JPanel();
        lb_HMS = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        card_layout_container = new javax.swing.JPanel();
        dashboard = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        TotalUsersLbl = new javax.swing.JLabel();
        TotalUsersValueLbl = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        PendingLabRequestsLbl = new javax.swing.JLabel();
        PendingLabRequestsValueLbl = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        ActiveDoctorsLbl = new javax.swing.JLabel();
        ActiveDoctorsValueLbl = new javax.swing.JLabel();
        lblUpcomingAppointment = new javax.swing.JLabel();
        ScrollActivityLog = new javax.swing.JScrollPane();
        ActivityLogTbl = new javax.swing.JTable();
        lblWelcome1 = new javax.swing.JLabel();
        lblUpcomingAppointment1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        AvailableAssetsLbl = new javax.swing.JLabel();
        AvailableAssetsValueLbl = new javax.swing.JLabel();
        lblUpcomingAppointment2 = new javax.swing.JLabel();
        RegisterNewUserBtn = new javax.swing.JButton();
        AssignDoctorToManagerBtn = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        ActiveDoctorsLbl1 = new javax.swing.JLabel();
        IncomeValueLbl = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        ActiveDoctorsLbl2 = new javax.swing.JLabel();
        ExpensesValueLbl = new javax.swing.JLabel();
        GenerateInvoiceBtn = new javax.swing.JButton();
        userManagement = new javax.swing.JPanel();
        dashboard2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        UsersTbl = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        SearchTxt = new javax.swing.JTextField();
        RoleFilterTxt = new javax.swing.JComboBox<>();
        AddNewUserBtn = new javax.swing.JButton();
        modify_shift_pane4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        UserFulNameTF = new javax.swing.JTextField();
        RoleCB = new javax.swing.JComboBox<>();
        UserContactTF = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        UserPasswordTF = new javax.swing.JPasswordField();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        UserStatusTF = new javax.swing.JComboBox<>();
        jLabel43 = new javax.swing.JLabel();
        ICNumTF = new javax.swing.JTextField();
        UserEmailTF = new javax.swing.JTextField();
        lb_working_hour2 = new javax.swing.JLabel();
        AddUserBtn = new javax.swing.JButton();
        UpdateUserBtn = new javax.swing.JButton();
        DeactivateBtn = new javax.swing.JButton();
        ClearFormBtn = new javax.swing.JButton();
        DeleteUserBtn = new javax.swing.JButton();
        jLabelQuals = new javax.swing.JLabel();
        txtQuals = new javax.swing.JTextField();
        cmbDocDept = new javax.swing.JComboBox<>();
        jLabelDept = new javax.swing.JLabel();
        jLabelAccess = new javax.swing.JLabel();
        cmbAccessLevel = new javax.swing.JComboBox<>();
        doctorAssignment = new javax.swing.JPanel();
        dashboard1 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblWelcome2 = new javax.swing.JLabel();
        modify_shift_pane5 = new javax.swing.JPanel();
        lb_working_hour3 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        AssignmentIdTF = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        SelectManagerCB = new javax.swing.JComboBox<>();
        DoctorAssignmentDateTF = new javax.swing.JTextField();
        jLabel26 = new javax.swing.JLabel();
        SelectDoctorCB = new javax.swing.JComboBox<>();
        AssignDoctorBtn = new javax.swing.JButton();
        DoctorAssignmentClearFormBtn = new javax.swing.JButton();
        UnassignBtn = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        DoctorAssignmentTbl = new javax.swing.JTable();
        lblUpcomingAppointment3 = new javax.swing.JLabel();
        assetManagement = new javax.swing.JPanel();
        dashboard3 = new javax.swing.JPanel();
        lblUpcomingAppointment4 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        AssetsTbl = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        lblWelcome3 = new javax.swing.JLabel();
        modify_shift_pane6 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        AssetIdTF = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        AssetNameTF = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        AssetLocationTF = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        AssetCapacityTF = new javax.swing.JTextField();
        AssetTypeCB = new javax.swing.JComboBox<>();
        jButton11 = new javax.swing.JButton();
        ReleaseAssetBtn = new javax.swing.JButton();
        AssetClearFormBtn = new javax.swing.JButton();
        DeleteAssetBtn = new javax.swing.JButton();
        AssetStatusCB = new javax.swing.JComboBox<>();
        jLabel31 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        AssetDeptCB = new javax.swing.JComboBox<>();
        jLabelDeptCurrent = new javax.swing.JLabel();
        AssetDeptCurrentTF = new javax.swing.JTextField();
        billingInsurance = new javax.swing.JPanel();
        dashboard4 = new javax.swing.JPanel();
        lblUpcomingAppointment5 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        InsuranceProvidersTbl = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        lblWelcome4 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel32 = new javax.swing.JLabel();
        ConsultationFeeTF = new javax.swing.JTextField();
        UpdateConsultationFeeBtn = new javax.swing.JButton();
        GenerateInvoiceTF = new javax.swing.JButton();
        modify_shift_pane7 = new javax.swing.JPanel();
        lb_working_hour4 = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        jLabel75 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        jLabel74 = new javax.swing.JLabel();
        ProviderIDTF = new javax.swing.JTextField();
        ProviderNameTF = new javax.swing.JTextField();
        ContactTF = new javax.swing.JTextField();
        CoverageTypeTF = new javax.swing.JTextField();
        RemoveProviderBtn = new javax.swing.JButton();
        ClearFormProviderBtn = new javax.swing.JButton();
        AddProviderBtn = new javax.swing.JButton();
        UpdateProviderBtn = new javax.swing.JButton();
        jLabel81 = new javax.swing.JLabel();
        coverAmountSP = new javax.swing.JSpinner();
        modify_shift_pane8 = new javax.swing.JPanel();
        lb_working_hour5 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel44 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        FinanceAmountTF = new javax.swing.JTextField();
        jLabel46 = new javax.swing.JLabel();
        FinanceTypeCB = new javax.swing.JComboBox<>();
        FinanceDescTF = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        FinanceCategoryCB = new javax.swing.JComboBox<>();
        AddFinanceBtn = new javax.swing.JButton();
        ViewInvoiceBtn = new javax.swing.JButton();
        adminProfile = new javax.swing.JPanel();
        profile_scrollpane = new javax.swing.JScrollPane();
        jPanel26 = new javax.swing.JPanel();
        jPanel21 = new javax.swing.JPanel();
        jLabel69 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel76 = new javax.swing.JLabel();
        jLabel77 = new javax.swing.JLabel();
        lb_profile_role = new javax.swing.JLabel();
        lb_profile_last_login = new javax.swing.JLabel();
        lb_profile_last_pwd_change = new javax.swing.JLabel();
        lb_profile_acc_status = new javax.swing.JLabel();
        lb_profile_acc_created = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jLabel80 = new javax.swing.JLabel();
        AdminAccessLevelTF = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        AdminIdTF = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        AdminNameTF = new javax.swing.JTextField();
        jLabel88 = new javax.swing.JLabel();
        AdminEmailTF = new javax.swing.JTextField();
        jLabel86 = new javax.swing.JLabel();
        AdminPhoneTF = new javax.swing.JTextField();
        AdminChangePasswordBtn = new javax.swing.JButton();
        AdminUpdateProfileBtn = new javax.swing.JButton();
        AdminCancelChangesBtn = new javax.swing.JButton();
        UploadPhotoBtn = new javax.swing.JButton();
        jLabel55 = new javax.swing.JLabel();
        PhotoLbl = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        labReports = new javax.swing.JPanel();
        dashboard6 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        lblWelcome9 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblLab = new javax.swing.JTable();
        modify_shift_pane = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel48 = new javax.swing.JLabel();
        LabIdTF = new javax.swing.JTextField();
        LabPatientTF = new javax.swing.JTextField();
        jLabel49 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        LabDoctorTF = new javax.swing.JTextField();
        jLabel51 = new javax.swing.JLabel();
        jLabel52 = new javax.swing.JLabel();
        LabDateTF = new javax.swing.JTextField();
        jLabel53 = new javax.swing.JLabel();
        LabStatusCB = new javax.swing.JComboBox<>();
        cmbLabStatus = new javax.swing.JComboBox<>();
        jLabel54 = new javax.swing.JLabel();
        LabRemarkTF = new javax.swing.JTextField();
        LabAddBtn = new javax.swing.JButton();
        LabSaveBtn = new javax.swing.JButton();
        LabClearBtn = new javax.swing.JButton();
        LabDeleteBtn = new javax.swing.JButton();
        LabUploadBtn = new javax.swing.JButton();
        lb_working_hour1 = new javax.swing.JLabel();

        change_password_dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        change_password_dialog.setModal(true);
        change_password_dialog.setUndecorated(true);

        OldPassword.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        OldPassword.setText("Old Password");

        NewPassword.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        NewPassword.setText("New Password");

        OldPasswordPF.setText("jPasswordField1");

        NewPasswordPF.setText("jPasswordField1");

        SaveChangePwdBtn.setText("Save");
        SaveChangePwdBtn.addActionListener(this::SaveChangePwdBtnActionPerformed);

        CancelChangePwdBtn.setText("Cancel");
        CancelChangePwdBtn.addActionListener(this::CancelChangePwdBtnActionPerformed);

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(89, 89, 89)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(OldPassword)
                            .addComponent(NewPassword))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(NewPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(OldPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(119, 119, 119)
                        .addComponent(CancelChangePwdBtn)
                        .addGap(18, 18, 18)
                        .addComponent(SaveChangePwdBtn)))
                .addContainerGap(101, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addContainerGap(120, Short.MAX_VALUE)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(OldPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(OldPassword))
                .addGap(18, 18, 18)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(NewPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(NewPassword))
                .addGap(47, 47, 47)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CancelChangePwdBtn)
                    .addComponent(SaveChangePwdBtn))
                .addGap(103, 103, 103))
        );

        javax.swing.GroupLayout change_password_dialogLayout = new javax.swing.GroupLayout(change_password_dialog.getContentPane());
        change_password_dialog.getContentPane().setLayout(change_password_dialogLayout);
        change_password_dialogLayout.setHorizontalGroup(
            change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 427, Short.MAX_VALUE)
            .addGroup(change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(change_password_dialogLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        change_password_dialogLayout.setVerticalGroup(
            change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
            .addGroup(change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(change_password_dialogLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));

        jLabel36.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel36.setText("Generate Invoice");

        jLabel146.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel146.setForeground(new java.awt.Color(31, 78, 121));
        jLabel146.setText("Patient:");

        invoicePatientCB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        invoicePatientCB.addActionListener(this::invoicePatientCBActionPerformed);

        jLabel147.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel147.setForeground(new java.awt.Color(31, 78, 121));
        jLabel147.setText("Insurance Provider:");

        invoiceInsuranceCB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        invoiceInsuranceCB.addActionListener(this::invoiceInsuranceCBActionPerformed);

        jLabel148.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel148.setForeground(new java.awt.Color(31, 78, 121));
        jLabel148.setText("Cover Amount (RM):");

        coverAmountLB.setText("0.00");

        invoiceTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Invoice ID", "Item", "Amount (RM)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane7.setViewportView(invoiceTbl);
        if (invoiceTbl.getColumnModel().getColumnCount() > 0) {
            invoiceTbl.getColumnModel().getColumn(0).setResizable(false);
            invoiceTbl.getColumnModel().getColumn(1).setResizable(false);
            invoiceTbl.getColumnModel().getColumn(2).setResizable(false);
            invoiceTbl.getColumnModel().getColumn(2).setPreferredWidth(50);
        }

        jLabel149.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel149.setForeground(new java.awt.Color(31, 78, 121));
        jLabel149.setText("SST (6%):");

        invoiceSSTLB.setText("0.00");

        generateInvoiceBtn.setText("Generate");
        generateInvoiceBtn.addActionListener(this::generateInvoiceBtnActionPerformed);

        jLabel150.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel150.setForeground(new java.awt.Color(31, 78, 121));
        jLabel150.setText("Total (RM):");

        invoiceTotalLB.setText("0.00");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(generateInvoiceBtn)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                        .addComponent(jLabel150)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 125, Short.MAX_VALUE)
                        .addComponent(invoiceTotalLB, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                        .addComponent(jLabel149)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(invoiceSSTLB, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel36, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel146, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel147)
                            .addComponent(jLabel148))
                        .addGap(61, 61, 61)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(invoiceInsuranceCB, 0, 200, Short.MAX_VALUE)
                            .addComponent(invoicePatientCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(coverAmountLB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.LEADING))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel36)
                .addGap(9, 9, 9)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel146)
                    .addComponent(invoicePatientCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel147)
                    .addComponent(invoiceInsuranceCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel148)
                    .addComponent(coverAmountLB))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel149)
                    .addComponent(invoiceSSTLB))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel150)
                    .addComponent(invoiceTotalLB))
                .addGap(18, 18, 18)
                .addComponent(generateInvoiceBtn)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel14);

        javax.swing.GroupLayout patientInvoiceDialogLayout = new javax.swing.GroupLayout(patientInvoiceDialog.getContentPane());
        patientInvoiceDialog.getContentPane().setLayout(patientInvoiceDialogLayout);
        patientInvoiceDialogLayout.setHorizontalGroup(
            patientInvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        patientInvoiceDialogLayout.setVerticalGroup(
            patientInvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));

        lblWelcome5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblWelcome5.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome5.setText("Invoice Records");

        invoiceRecordsTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Description", "Amount", "Status", "Created At"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane8.setViewportView(invoiceRecordsTbl);
        if (invoiceRecordsTbl.getColumnModel().getColumnCount() > 0) {
            invoiceRecordsTbl.getColumnModel().getColumn(0).setResizable(false);
            invoiceRecordsTbl.getColumnModel().getColumn(1).setResizable(false);
            invoiceRecordsTbl.getColumnModel().getColumn(2).setResizable(false);
            invoiceRecordsTbl.getColumnModel().getColumn(3).setResizable(false);
            invoiceRecordsTbl.getColumnModel().getColumn(4).setResizable(false);
        }

        invoiceStatusCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status", "Pending", "Paid" }));
        invoiceStatusCB.addActionListener(this::invoiceStatusCBActionPerformed);

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(invoiceStatusCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblWelcome5)
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 699, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblWelcome5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 387, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(invoiceStatusCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout viewInvoiceDialogLayout = new javax.swing.GroupLayout(viewInvoiceDialog.getContentPane());
        viewInvoiceDialog.getContentPane().setLayout(viewInvoiceDialogLayout);
        viewInvoiceDialogLayout.setHorizontalGroup(
            viewInvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        viewInvoiceDialogLayout.setVerticalGroup(
            viewInvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png")).getImage());
        setMinimumSize(new java.awt.Dimension(1028, 620));
        setResizable(false);

        main_bg.setBackground(new java.awt.Color(202, 219, 231));
        main_bg.setMaximumSize(new java.awt.Dimension(1028, 620));
        main_bg.setMinimumSize(new java.awt.Dimension(1028, 620));
        main_bg.setPreferredSize(new java.awt.Dimension(1028, 620));

        side_nav2.setBackground(new java.awt.Color(13, 59, 102));
        side_nav2.setMaximumSize(new java.awt.Dimension(228, 555));
        side_nav2.setMinimumSize(new java.awt.Dimension(228, 555));
        side_nav2.setPreferredSize(new java.awt.Dimension(228, 555));

        logout_icon2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logout_icon.png"))); // NOI18N
        logout_icon2.setText("jLabel3");

        lb_logout2.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lb_logout2.setForeground(new java.awt.Color(255, 255, 255));
        lb_logout2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_logout2.setText("Log Out");
        lb_logout2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_logout2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_logout2MouseClicked(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(60, 109, 156));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Home");
        jLabel1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLabel1.setOpaque(true);
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        UserManagementNav.setBackground(new java.awt.Color(60, 109, 156));
        UserManagementNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        UserManagementNav.setForeground(new java.awt.Color(255, 255, 255));
        UserManagementNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        UserManagementNav.setText("User Management");
        UserManagementNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UserManagementNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                UserManagementNavMouseClicked(evt);
            }
        });

        DoctorAssignmentNav.setBackground(new java.awt.Color(60, 109, 156));
        DoctorAssignmentNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        DoctorAssignmentNav.setForeground(new java.awt.Color(255, 255, 255));
        DoctorAssignmentNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        DoctorAssignmentNav.setText("Doctor Assignment");
        DoctorAssignmentNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DoctorAssignmentNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                DoctorAssignmentNavMouseClicked(evt);
            }
        });

        BillingNav.setBackground(new java.awt.Color(60, 109, 156));
        BillingNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        BillingNav.setForeground(new java.awt.Color(255, 255, 255));
        BillingNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        BillingNav.setText("Billing & Insurance");
        BillingNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        BillingNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BillingNavMouseClicked(evt);
            }
        });

        AssetManagementNav.setBackground(new java.awt.Color(60, 109, 156));
        AssetManagementNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        AssetManagementNav.setForeground(new java.awt.Color(255, 255, 255));
        AssetManagementNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        AssetManagementNav.setText("Asset Management");
        AssetManagementNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AssetManagementNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AssetManagementNavMouseClicked(evt);
            }
        });

        ProfileNav.setBackground(new java.awt.Color(60, 109, 156));
        ProfileNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        ProfileNav.setForeground(new java.awt.Color(255, 255, 255));
        ProfileNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ProfileNav.setText("Profile");
        ProfileNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ProfileNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ProfileNavMouseClicked(evt);
            }
        });

        LabReportNav.setBackground(new java.awt.Color(60, 109, 156));
        LabReportNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        LabReportNav.setForeground(new java.awt.Color(255, 255, 255));
        LabReportNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LabReportNav.setText("Lab Report");
        LabReportNav.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LabReportNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LabReportNavMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout side_nav2Layout = new javax.swing.GroupLayout(side_nav2);
        side_nav2.setLayout(side_nav2Layout);
        side_nav2Layout.setHorizontalGroup(
            side_nav2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(UserManagementNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(DoctorAssignmentNav, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
            .addComponent(BillingNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(AssetManagementNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, side_nav2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout_icon2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_logout2)
                .addGap(50, 50, 50))
            .addComponent(LabReportNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(ProfileNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        side_nav2Layout.setVerticalGroup(
            side_nav2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_nav2Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(UserManagementNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(DoctorAssignmentNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AssetManagementNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BillingNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(LabReportNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ProfileNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 75, Short.MAX_VALUE)
                .addGroup(side_nav2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_logout2)
                    .addComponent(logout_icon2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50))
        );

        logo_panel.setBackground(new java.awt.Color(13, 59, 102));
        logo_panel.setMaximumSize(new java.awt.Dimension(228, 65));
        logo_panel.setMinimumSize(new java.awt.Dimension(228, 65));
        logo_panel.setPreferredSize(new java.awt.Dimension(228, 65));

        lb_HMS.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_HMS.setForeground(new java.awt.Color(255, 255, 255));
        lb_HMS.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_HMS.setText("HMS");

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo_small.png"))); // NOI18N
        logo.setText("jLabel1");

        javax.swing.GroupLayout logo_panelLayout = new javax.swing.GroupLayout(logo_panel);
        logo_panel.setLayout(logo_panelLayout);
        logo_panelLayout.setHorizontalGroup(
            logo_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logo_panelLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(logo, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_HMS)
                .addContainerGap(42, Short.MAX_VALUE))
        );
        logo_panelLayout.setVerticalGroup(
            logo_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logo_panelLayout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(logo_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(logo, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lb_HMS))
                .addGap(0, 0, 0))
        );

        card_layout_container.setMaximumSize(new java.awt.Dimension(800, 620));
        card_layout_container.setMinimumSize(new java.awt.Dimension(800, 620));
        card_layout_container.setPreferredSize(new java.awt.Dimension(800, 620));
        card_layout_container.setLayout(new java.awt.CardLayout());

        dashboard.setBackground(new java.awt.Color(202, 219, 231));

        jPanel1.setBackground(new java.awt.Color(59, 122, 153));
        jPanel1.setPreferredSize(new java.awt.Dimension(170, 85));

        TotalUsersLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TotalUsersLbl.setForeground(new java.awt.Color(242, 242, 242));
        TotalUsersLbl.setText("Total Users");

        TotalUsersValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TotalUsersValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        TotalUsersValueLbl.setText("42");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(TotalUsersValueLbl))
                    .addComponent(TotalUsersLbl))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(TotalUsersLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(TotalUsersValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(59, 122, 153));

        PendingLabRequestsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        PendingLabRequestsLbl.setForeground(new java.awt.Color(242, 242, 242));
        PendingLabRequestsLbl.setText("Pending Lab Requests");

        PendingLabRequestsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        PendingLabRequestsValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        PendingLabRequestsValueLbl.setText("12");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(PendingLabRequestsValueLbl))
                    .addComponent(PendingLabRequestsLbl))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(PendingLabRequestsLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PendingLabRequestsValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(59, 122, 153));
        jPanel3.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl.setForeground(new java.awt.Color(242, 242, 242));
        ActiveDoctorsLbl.setText("Active Doctors");

        ActiveDoctorsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        ActiveDoctorsValueLbl.setText("12");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(ActiveDoctorsValueLbl))
                    .addComponent(ActiveDoctorsLbl))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(ActiveDoctorsLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ActiveDoctorsValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        lblUpcomingAppointment.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment.setText("Recent Activity Log");

        ActivityLogTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Timestamp", "Action / Event", "Performed By"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        ActivityLogTbl.setGridColor(new java.awt.Color(203, 203, 203));
        ActivityLogTbl.setRowHeight(25);
        ActivityLogTbl.setSelectionBackground(new java.awt.Color(195, 229, 221));
        ActivityLogTbl.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        ActivityLogTbl.getTableHeader().setReorderingAllowed(false);
        ActivityLogTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ActivityLogTblMouseClicked(evt);
            }
        });
        ScrollActivityLog.setViewportView(ActivityLogTbl);

        lblWelcome1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblWelcome1.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome1.setText("Welcome Back, Admin!");

        lblUpcomingAppointment1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment1.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment1.setText("Metrics Overview");

        jPanel5.setBackground(new java.awt.Color(59, 122, 153));
        jPanel5.setPreferredSize(new java.awt.Dimension(170, 85));

        AvailableAssetsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        AvailableAssetsLbl.setForeground(new java.awt.Color(242, 242, 242));
        AvailableAssetsLbl.setText("Available Assets");

        AvailableAssetsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        AvailableAssetsValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        AvailableAssetsValueLbl.setText("89");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(AvailableAssetsValueLbl))
                    .addComponent(AvailableAssetsLbl))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(AvailableAssetsLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AvailableAssetsValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        lblUpcomingAppointment2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment2.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment2.setText("Quick Actions");

        RegisterNewUserBtn.setText("+ Register New User  ");
        RegisterNewUserBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        RegisterNewUserBtn.addActionListener(this::RegisterNewUserBtnActionPerformed);

        AssignDoctorToManagerBtn.setText("Assign Doctors");
        AssignDoctorToManagerBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AssignDoctorToManagerBtn.addActionListener(this::AssignDoctorToManagerBtnActionPerformed);

        jPanel17.setBackground(new java.awt.Color(59, 122, 153));
        jPanel17.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl1.setForeground(new java.awt.Color(242, 242, 242));
        ActiveDoctorsLbl1.setText("Total Income");

        IncomeValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        IncomeValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        IncomeValueLbl.setText("12");

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel17Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(IncomeValueLbl))
                    .addComponent(ActiveDoctorsLbl1))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(ActiveDoctorsLbl1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(IncomeValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel18.setBackground(new java.awt.Color(59, 122, 153));
        jPanel18.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl2.setForeground(new java.awt.Color(242, 242, 242));
        ActiveDoctorsLbl2.setText("Total Expenses");

        ExpensesValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ExpensesValueLbl.setForeground(new java.awt.Color(242, 242, 242));
        ExpensesValueLbl.setText("12");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel18Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(ExpensesValueLbl))
                    .addComponent(ActiveDoctorsLbl2))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(ActiveDoctorsLbl2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ExpensesValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        GenerateInvoiceBtn.setText("Generate Invoice");
        GenerateInvoiceBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        GenerateInvoiceBtn.addActionListener(this::GenerateInvoiceBtnActionPerformed);

        javax.swing.GroupLayout dashboardLayout = new javax.swing.GroupLayout(dashboard);
        dashboard.setLayout(dashboardLayout);
        dashboardLayout.setHorizontalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addComponent(lblUpcomingAppointment1, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, dashboardLayout.createSequentialGroup()
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(lblUpcomingAppointment, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblWelcome1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 405, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(ScrollActivityLog, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 731, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(dashboardLayout.createSequentialGroup()
                                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(dashboardLayout.createSequentialGroup()
                                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 179, Short.MAX_VALUE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(30, 30, 30)))
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(AssignDoctorToManagerBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblUpcomingAppointment2, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(GenerateInvoiceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(RegisterNewUserBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 16, Short.MAX_VALUE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        dashboardLayout.setVerticalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblWelcome1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblUpcomingAppointment1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(20, 20, 20)
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addComponent(lblUpcomingAppointment2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(AssignDoctorToManagerBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(GenerateInvoiceBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(RegisterNewUserBtn)))
                .addGap(18, 18, 18)
                .addComponent(lblUpcomingAppointment)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ScrollActivityLog, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(63, Short.MAX_VALUE))
        );

        card_layout_container.add(dashboard, "dashboard");

        userManagement.setBackground(new java.awt.Color(202, 219, 231));

        dashboard2.setBackground(new java.awt.Color(202, 219, 231));

        UsersTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "UserID", "Full Name", "Role", "Contact", "Email", "Status"
            }
        ));
        UsersTbl.setGridColor(new java.awt.Color(203, 203, 203));
        UsersTbl.setRowHeight(25);
        UsersTbl.setSelectionBackground(new java.awt.Color(195, 229, 221));
        UsersTbl.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        UsersTbl.getTableHeader().setReorderingAllowed(false);
        UsersTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                UsersTblMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(UsersTbl);

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome.setText("User Management");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        SearchTxt.setText("Search");
        SearchTxt.addActionListener(this::SearchTxtActionPerformed);

        RoleFilterTxt.setEditable(true);
        RoleFilterTxt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Role Filter", "Doctors", "Item 3", "Item 4" }));
        RoleFilterTxt.addActionListener(this::RoleFilterTxtActionPerformed);

        AddNewUserBtn.setText("+ Add New User  ");
        AddNewUserBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddNewUserBtn.addActionListener(this::AddNewUserBtnActionPerformed);

        modify_shift_pane4.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane4.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Modify Users ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane4.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane4.setMinimumSize(new java.awt.Dimension(721, 233));

        jPanel6.setBackground(new java.awt.Color(202, 219, 231));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel18.setText("Full Name");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel19.setText("Role");

        UserFulNameTF.addActionListener(this::UserFulNameTFActionPerformed);

        RoleCB.addActionListener(this::RoleCBActionPerformed);

        UserContactTF.addActionListener(this::UserContactTFActionPerformed);

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel20.setText("Email");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel21.setText("Contact");

        UserPasswordTF.addActionListener(this::UserPasswordTFActionPerformed);

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel22.setText("Password");

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel23.setText("Status");

        UserStatusTF.addActionListener(this::UserStatusTFActionPerformed);

        jLabel43.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel43.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel43.setText("IC Number");

        ICNumTF.addActionListener(this::ICNumTFActionPerformed);

        UserEmailTF.addActionListener(this::UserEmailTFActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel43)
                        .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(UserPasswordTF)
                            .addComponent(UserStatusTF, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(UserContactTF, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(ICNumTF)
                                .addComponent(UserFulNameTF)
                                .addComponent(RoleCB, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addComponent(UserEmailTF, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 1, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(UserFulNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel43)
                    .addComponent(ICNumTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(RoleCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel20)
                    .addComponent(UserEmailTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel21)
                    .addComponent(UserContactTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(UserPasswordTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(UserStatusTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
        );

        lb_working_hour2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        AddUserBtn.setText("Add User");
        AddUserBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddUserBtn.addActionListener(this::AddUserBtnActionPerformed);

        UpdateUserBtn.setText("Update User");
        UpdateUserBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UpdateUserBtn.addActionListener(this::UpdateUserBtnActionPerformed);

        DeactivateBtn.setText("Deactivate");
        DeactivateBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeactivateBtn.addActionListener(this::DeactivateBtnActionPerformed);

        ClearFormBtn.setText("Clear Form");
        ClearFormBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ClearFormBtn.addActionListener(this::ClearFormBtnActionPerformed);

        DeleteUserBtn.setText("Delete");
        DeleteUserBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteUserBtn.addActionListener(this::DeleteUserBtnActionPerformed);

        jLabelQuals.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelQuals.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabelQuals.setText("Qualifications");

        txtQuals.addActionListener(this::txtQualsActionPerformed);

        cmbDocDept.addActionListener(this::cmbDocDeptActionPerformed);

        jLabelDept.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelDept.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabelDept.setText("Department");

        jLabelAccess.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelAccess.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabelAccess.setText("Access Level");

        cmbAccessLevel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Standard Admin", "Super Admin" }));
        cmbAccessLevel.addActionListener(this::cmbAccessLevelActionPerformed);

        javax.swing.GroupLayout modify_shift_pane4Layout = new javax.swing.GroupLayout(modify_shift_pane4);
        modify_shift_pane4.setLayout(modify_shift_pane4Layout);
        modify_shift_pane4Layout.setHorizontalGroup(
            modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, modify_shift_pane4Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 176, Short.MAX_VALUE)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(DeactivateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(UpdateUserBtn)
                            .addComponent(AddUserBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, modify_shift_pane4Layout.createSequentialGroup()
                                .addComponent(DeleteUserBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(2, 2, 2))
                            .addComponent(ClearFormBtn, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addGap(24, 24, 24))
                    .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                                .addGap(160, 160, 160)
                                .addComponent(lb_working_hour2, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                                .addGap(32, 32, 32)
                                .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabelDept, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabelAccess, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabelQuals))
                                .addGap(18, 18, 18)
                                .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cmbAccessLevel, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtQuals, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbDocDept, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        modify_shift_pane4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {cmbAccessLevel, cmbDocDept, txtQuals});

        modify_shift_pane4Layout.setVerticalGroup(
            modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(14, Short.MAX_VALUE))
                    .addGroup(modify_shift_pane4Layout.createSequentialGroup()
                        .addComponent(lb_working_hour2)
                        .addGap(23, 23, 23)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtQuals, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelQuals))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbDocDept, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelDept))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbAccessLevel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabelAccess))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(AddUserBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(DeleteUserBtn)
                            .addComponent(UpdateUserBtn))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ClearFormBtn)
                            .addComponent(DeactivateBtn))
                        .addGap(28, 28, 28))))
        );

        javax.swing.GroupLayout dashboard2Layout = new javax.swing.GroupLayout(dashboard2);
        dashboard2.setLayout(dashboard2Layout);
        dashboard2Layout.setHorizontalGroup(
            dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard2Layout.createSequentialGroup()
                        .addComponent(SearchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(RoleFilterTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(139, 139, 139)
                        .addComponent(AddNewUserBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(modify_shift_pane4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        dashboard2Layout.setVerticalGroup(
            dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard2Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(SearchTxt, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AddNewUserBtn, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(RoleFilterTxt, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(modify_shift_pane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(56, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout userManagementLayout = new javax.swing.GroupLayout(userManagement);
        userManagement.setLayout(userManagementLayout);
        userManagementLayout.setHorizontalGroup(
            userManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
            .addGroup(userManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(dashboard2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        userManagementLayout.setVerticalGroup(
            userManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 620, Short.MAX_VALUE)
            .addGroup(userManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(dashboard2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        card_layout_container.add(userManagement, "userManagement");

        doctorAssignment.setBackground(new java.awt.Color(202, 219, 231));

        dashboard1.setBackground(new java.awt.Color(202, 219, 231));

        lblWelcome2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome2.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome2.setText("Doctor Assignment");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome2)
                .addContainerGap(563, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome2, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        modify_shift_pane5.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane5.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Modify Doctor Assignments", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane5.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane5.setMinimumSize(new java.awt.Dimension(721, 233));

        lb_working_hour3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jPanel8.setBackground(new java.awt.Color(202, 219, 231));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Assignment ID");

        AssignmentIdTF.addActionListener(this::AssignmentIdTFActionPerformed);

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel24.setText("Select Doctor");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel25.setText("Select Manager");

        SelectManagerCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        SelectManagerCB.addActionListener(this::SelectManagerCBActionPerformed);

        DoctorAssignmentDateTF.addActionListener(this::DoctorAssignmentDateTFActionPerformed);

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel26.setText("Date");

        SelectDoctorCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        SelectDoctorCB.addActionListener(this::SelectDoctorCBActionPerformed);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel26)
                    .addComponent(jLabel9)
                    .addComponent(jLabel24)
                    .addComponent(jLabel25))
                .addGap(50, 50, 50)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(AssignmentIdTF)
                    .addComponent(SelectManagerCB, 0, 218, Short.MAX_VALUE)
                    .addComponent(DoctorAssignmentDateTF)
                    .addComponent(SelectDoctorCB, 0, 218, Short.MAX_VALUE))
                .addContainerGap(48, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(AssignmentIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(SelectDoctorCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(SelectManagerCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(DoctorAssignmentDateTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        AssignDoctorBtn.setText("Assign Doctor");
        AssignDoctorBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AssignDoctorBtn.addActionListener(this::AssignDoctorBtnActionPerformed);

        DoctorAssignmentClearFormBtn.setText("Clear Form");
        DoctorAssignmentClearFormBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DoctorAssignmentClearFormBtn.addActionListener(this::DoctorAssignmentClearFormBtnActionPerformed);

        UnassignBtn.setText("Unassign");
        UnassignBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UnassignBtn.addActionListener(this::UnassignBtnActionPerformed);

        javax.swing.GroupLayout modify_shift_pane5Layout = new javax.swing.GroupLayout(modify_shift_pane5);
        modify_shift_pane5.setLayout(modify_shift_pane5Layout);
        modify_shift_pane5Layout.setHorizontalGroup(
            modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, modify_shift_pane5Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_pane5Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lb_working_hour3, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(modify_shift_pane5Layout.createSequentialGroup()
                        .addGroup(modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(AssignDoctorBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(UnassignBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(DoctorAssignmentClearFormBtn)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        modify_shift_pane5Layout.setVerticalGroup(
            modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane5Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_pane5Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(modify_shift_pane5Layout.createSequentialGroup()
                        .addComponent(lb_working_hour3, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(AssignDoctorBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(modify_shift_pane5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(DoctorAssignmentClearFormBtn)
                            .addComponent(UnassignBtn))
                        .addGap(31, 31, 31))))
        );

        DoctorAssignmentTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Assign ID", "Doctor ID", "Doctor Name", "Manager ID", "Manager Name", "Date Assigned", "Status"
            }
        ));
        DoctorAssignmentTbl.setGridColor(new java.awt.Color(203, 203, 203));
        DoctorAssignmentTbl.setRowHeight(25);
        DoctorAssignmentTbl.setSelectionBackground(new java.awt.Color(195, 229, 221));
        DoctorAssignmentTbl.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        DoctorAssignmentTbl.getTableHeader().setReorderingAllowed(false);
        DoctorAssignmentTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                DoctorAssignmentTblMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(DoctorAssignmentTbl);

        lblUpcomingAppointment3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment3.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment3.setText("Assignment History");

        javax.swing.GroupLayout dashboard1Layout = new javax.swing.GroupLayout(dashboard1);
        dashboard1.setLayout(dashboard1Layout);
        dashboard1Layout.setHorizontalGroup(
            dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(modify_shift_pane5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblUpcomingAppointment3, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 724, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboard1Layout.setVerticalGroup(
            dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard1Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblUpcomingAppointment3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(modify_shift_pane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(153, 153, 153))
        );

        javax.swing.GroupLayout doctorAssignmentLayout = new javax.swing.GroupLayout(doctorAssignment);
        doctorAssignment.setLayout(doctorAssignmentLayout);
        doctorAssignmentLayout.setHorizontalGroup(
            doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 804, Short.MAX_VALUE)
            .addGroup(doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(doctorAssignmentLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        doctorAssignmentLayout.setVerticalGroup(
            doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 706, Short.MAX_VALUE)
            .addGroup(doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(doctorAssignmentLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        card_layout_container.add(doctorAssignment, "doctorAssignment");

        assetManagement.setBackground(new java.awt.Color(202, 219, 231));

        dashboard3.setBackground(new java.awt.Color(202, 219, 231));

        lblUpcomingAppointment4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment4.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment4.setText("Assets");

        AssetsTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Asset ID", "Type", "Name", "Location", "Department", "Status", "Capacity"
            }
        ));
        AssetsTbl.setGridColor(new java.awt.Color(203, 203, 203));
        AssetsTbl.setRowHeight(25);
        AssetsTbl.setSelectionBackground(new java.awt.Color(195, 229, 221));
        AssetsTbl.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        AssetsTbl.getTableHeader().setReorderingAllowed(false);
        AssetsTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AssetsTblMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(AssetsTbl);

        lblWelcome3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome3.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome3.setText("Asset Management");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome3)
                .addContainerGap(553, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome3, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        modify_shift_pane6.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane6.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Allocate Assets", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane6.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane6.setMinimumSize(new java.awt.Dimension(721, 233));

        jPanel10.setBackground(new java.awt.Color(202, 219, 231));

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel27.setText("Asset ID");

        AssetIdTF.addActionListener(this::AssetIdTFActionPerformed);

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setText("Name");

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel29.setText("Type");

        AssetNameTF.addActionListener(this::AssetNameTFActionPerformed);

        jLabel33.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel33.setText("Location");

        AssetLocationTF.addActionListener(this::AssetLocationTFActionPerformed);

        jLabel34.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel34.setText("Capacity");

        AssetCapacityTF.addActionListener(this::AssetCapacityTFActionPerformed);

        AssetTypeCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        AssetTypeCB.addActionListener(this::AssetTypeCBActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel34)
                    .addComponent(jLabel33)
                    .addComponent(jLabel27)
                    .addComponent(jLabel28)
                    .addComponent(jLabel29))
                .addGap(50, 50, 50)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(AssetNameTF)
                    .addComponent(AssetIdTF)
                    .addComponent(AssetLocationTF)
                    .addComponent(AssetTypeCB, 0, 205, Short.MAX_VALUE)
                    .addComponent(AssetCapacityTF))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(AssetIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(AssetNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29)
                    .addComponent(AssetTypeCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel33)
                    .addComponent(AssetLocationTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(AssetCapacityTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jButton11.setText("Save Asset");
        jButton11.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton11.addActionListener(this::jButton11ActionPerformed);

        ReleaseAssetBtn.setText("Release Asset");
        ReleaseAssetBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ReleaseAssetBtn.addActionListener(this::ReleaseAssetBtnActionPerformed);

        AssetClearFormBtn.setText("Clear Form");
        AssetClearFormBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AssetClearFormBtn.addActionListener(this::AssetClearFormBtnActionPerformed);

        DeleteAssetBtn.setText("Delete");
        DeleteAssetBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        DeleteAssetBtn.addActionListener(this::DeleteAssetBtnActionPerformed);

        AssetStatusCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Available", "Allocated", "Maintenance" }));
        AssetStatusCB.addActionListener(this::AssetStatusCBActionPerformed);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel31.setText("Status");

        jLabel35.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel35.setText("Department");

        AssetDeptCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        AssetDeptCB.addActionListener(this::AssetDeptCBActionPerformed);

        jLabelDeptCurrent.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelDeptCurrent.setText("Current Dept.");

        AssetDeptCurrentTF.setEditable(false);
        AssetDeptCurrentTF.addActionListener(this::AssetDeptCurrentTFActionPerformed);

        javax.swing.GroupLayout modify_shift_pane6Layout = new javax.swing.GroupLayout(modify_shift_pane6);
        modify_shift_pane6.setLayout(modify_shift_pane6Layout);
        modify_shift_pane6Layout.setHorizontalGroup(
            modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(ReleaseAssetBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AssetClearFormBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(DeleteAssetBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel35)
                            .addComponent(jLabel31)
                            .addComponent(jLabelDeptCurrent))
                        .addGap(30, 30, 30)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AssetStatusCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(AssetDeptCurrentTF)
                            .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                                .addComponent(AssetDeptCB, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(27, 27, 27))
        );
        modify_shift_pane6Layout.setVerticalGroup(
            modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(modify_shift_pane6Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel35)
                            .addComponent(AssetDeptCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabelDeptCurrent)
                            .addComponent(AssetDeptCurrentTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel31)
                            .addComponent(AssetStatusCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton11)
                            .addComponent(DeleteAssetBtn))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(modify_shift_pane6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ReleaseAssetBtn)
                            .addComponent(AssetClearFormBtn))))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout dashboard3Layout = new javax.swing.GroupLayout(dashboard3);
        dashboard3.setLayout(dashboard3Layout);
        dashboard3Layout.setHorizontalGroup(
            dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(modify_shift_pane6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblUpcomingAppointment4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 743, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboard3Layout.setVerticalGroup(
            dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard3Layout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblUpcomingAppointment4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(modify_shift_pane6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(157, 157, 157))
        );

        javax.swing.GroupLayout assetManagementLayout = new javax.swing.GroupLayout(assetManagement);
        assetManagement.setLayout(assetManagementLayout);
        assetManagementLayout.setHorizontalGroup(
            assetManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
            .addGroup(assetManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(assetManagementLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        assetManagementLayout.setVerticalGroup(
            assetManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 688, Short.MAX_VALUE)
            .addGroup(assetManagementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(assetManagementLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        card_layout_container.add(assetManagement, "assetManagement");

        billingInsurance.setBackground(new java.awt.Color(202, 219, 231));

        dashboard4.setBackground(new java.awt.Color(202, 219, 231));

        lblUpcomingAppointment5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment5.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment5.setText("Accepted Insurance Providers");

        InsuranceProvidersTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Provider ID", "Name", "Contact", "Coverage Type"
            }
        ));
        InsuranceProvidersTbl.setGridColor(new java.awt.Color(203, 203, 203));
        InsuranceProvidersTbl.setRowHeight(25);
        InsuranceProvidersTbl.setSelectionBackground(new java.awt.Color(195, 229, 221));
        InsuranceProvidersTbl.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        InsuranceProvidersTbl.getTableHeader().setReorderingAllowed(false);
        InsuranceProvidersTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                InsuranceProvidersTblMouseClicked(evt);
            }
        });
        jScrollPane5.setViewportView(InsuranceProvidersTbl);

        lblWelcome4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome4.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome4.setText("Billing & Insurance");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome4)
                .addContainerGap(558, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome4, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel12.setPreferredSize(new java.awt.Dimension(170, 85));

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(60, 109, 156));
        jLabel32.setText("Current Base Consultation Fee (RM): ");

        ConsultationFeeTF.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ConsultationFeeTF.setForeground(new java.awt.Color(60, 109, 156));
        ConsultationFeeTF.setText("-");
        ConsultationFeeTF.addActionListener(this::ConsultationFeeTFActionPerformed);

        UpdateConsultationFeeBtn.setText("Update Fee");
        UpdateConsultationFeeBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UpdateConsultationFeeBtn.addActionListener(this::UpdateConsultationFeeBtnActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel32)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ConsultationFeeTF, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 149, Short.MAX_VALUE)
                .addComponent(UpdateConsultationFeeBtn)
                .addGap(21, 21, 21))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel12Layout.createSequentialGroup()
                        .addComponent(UpdateConsultationFeeBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(3, 3, 3))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(ConsultationFeeTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        GenerateInvoiceTF.setText("Generate Report");
        GenerateInvoiceTF.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        GenerateInvoiceTF.addActionListener(this::GenerateInvoiceTFActionPerformed);

        modify_shift_pane7.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane7.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), "Update Providers", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane7.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane7.setMinimumSize(new java.awt.Dimension(721, 233));

        lb_working_hour4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jPanel24.setBackground(new java.awt.Color(202, 219, 231));

        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel75.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel75.setText("Provider ID:");

        jLabel72.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel72.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel72.setText("Provider Name:");

        jLabel73.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel73.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel73.setText("Contact:");

        jLabel74.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel74.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel74.setText("Coverage Type:");

        ProviderIDTF.addActionListener(this::ProviderIDTFActionPerformed);

        ProviderNameTF.addActionListener(this::ProviderNameTFActionPerformed);

        ContactTF.addActionListener(this::ContactTFActionPerformed);

        CoverageTypeTF.addActionListener(this::CoverageTypeTFActionPerformed);

        RemoveProviderBtn.setText("Remove Provider");
        RemoveProviderBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        RemoveProviderBtn.addActionListener(this::RemoveProviderBtnActionPerformed);

        ClearFormProviderBtn.setText("Clear Form");
        ClearFormProviderBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ClearFormProviderBtn.addActionListener(this::ClearFormProviderBtnActionPerformed);

        AddProviderBtn.setText("Add Provider");
        AddProviderBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddProviderBtn.addActionListener(this::AddProviderBtnActionPerformed);

        UpdateProviderBtn.setText("Update");
        UpdateProviderBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UpdateProviderBtn.addActionListener(this::UpdateProviderBtnActionPerformed);

        jLabel81.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel81.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel81.setText("Cover Amount:");

        coverAmountSP.setModel(new javax.swing.SpinnerNumberModel(0.0d, null, null, 1.0d));

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel75)
                    .addComponent(jLabel72)
                    .addComponent(jLabel73)
                    .addComponent(jLabel74)
                    .addComponent(UpdateProviderBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(AddProviderBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(57, 57, 57)
                        .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(RemoveProviderBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(ClearFormProviderBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(jLabel81)
                        .addGap(63, 63, 63)
                        .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(ContactTF, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ProviderNameTF, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ProviderIDTF, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(CoverageTypeTF, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE)
                            .addComponent(coverAmountSP))))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel75)
                    .addComponent(ProviderIDTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel72)
                    .addComponent(ProviderNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel73)
                    .addComponent(ContactTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel74)
                    .addComponent(CoverageTypeTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel81)
                    .addComponent(coverAmountSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AddProviderBtn)
                    .addComponent(RemoveProviderBtn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(UpdateProviderBtn)
                    .addComponent(ClearFormProviderBtn))
                .addContainerGap())
        );

        javax.swing.GroupLayout modify_shift_pane7Layout = new javax.swing.GroupLayout(modify_shift_pane7);
        modify_shift_pane7.setLayout(modify_shift_pane7Layout);
        modify_shift_pane7Layout.setHorizontalGroup(
            modify_shift_pane7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane7Layout.createSequentialGroup()
                .addComponent(jPanel24, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lb_working_hour4, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        modify_shift_pane7Layout.setVerticalGroup(
            modify_shift_pane7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane7Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_pane7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_pane7Layout.createSequentialGroup()
                        .addComponent(lb_working_hour4, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addComponent(jPanel24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        modify_shift_pane8.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane8.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), "Update Fees", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane8.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane8.setMinimumSize(new java.awt.Dimension(721, 233));

        lb_working_hour5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jPanel13.setBackground(new java.awt.Color(202, 219, 231));

        jLabel44.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel44.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel44.setText("Finance Type:");

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel45.setText("Finance Desc:");

        FinanceAmountTF.addActionListener(this::FinanceAmountTFActionPerformed);

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel46.setText("Amount:");

        FinanceTypeCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceTypeCB.addActionListener(this::FinanceTypeCBActionPerformed);

        FinanceDescTF.addActionListener(this::FinanceDescTFActionPerformed);

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel47.setText("Category:");

        FinanceCategoryCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceCategoryCB.addActionListener(this::FinanceCategoryCBActionPerformed);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel45, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel47, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel46, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel44))
                .addGap(48, 48, 48)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(FinanceCategoryCB, 0, 156, Short.MAX_VALUE)
                    .addComponent(FinanceAmountTF)
                    .addComponent(FinanceDescTF)
                    .addComponent(FinanceTypeCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel44)
                    .addComponent(FinanceTypeCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel47)
                    .addComponent(FinanceCategoryCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel45)
                    .addComponent(FinanceDescTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel46)
                    .addComponent(FinanceAmountTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        AddFinanceBtn.setText("Record Transaction");
        AddFinanceBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AddFinanceBtn.addActionListener(this::AddFinanceBtnActionPerformed);

        javax.swing.GroupLayout modify_shift_pane8Layout = new javax.swing.GroupLayout(modify_shift_pane8);
        modify_shift_pane8.setLayout(modify_shift_pane8Layout);
        modify_shift_pane8Layout.setHorizontalGroup(
            modify_shift_pane8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, modify_shift_pane8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(modify_shift_pane8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(modify_shift_pane8Layout.createSequentialGroup()
                        .addGap(187, 187, 187)
                        .addComponent(AddFinanceBtn)))
                .addGap(27, 27, 27)
                .addComponent(lb_working_hour5, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        modify_shift_pane8Layout.setVerticalGroup(
            modify_shift_pane8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_pane8Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_pane8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_working_hour5, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(AddFinanceBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        ViewInvoiceBtn.setText("View Invoices");
        ViewInvoiceBtn.addActionListener(this::ViewInvoiceBtnActionPerformed);

        javax.swing.GroupLayout dashboard4Layout = new javax.swing.GroupLayout(dashboard4);
        dashboard4.setLayout(dashboard4Layout);
        dashboard4Layout.setHorizontalGroup(
            dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 743, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(dashboard4Layout.createSequentialGroup()
                        .addComponent(modify_shift_pane7, javax.swing.GroupLayout.PREFERRED_SIZE, 365, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(modify_shift_pane8, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(dashboard4Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 737, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(dashboard4Layout.createSequentialGroup()
                                .addComponent(lblUpcomingAppointment5)
                                .addGap(238, 238, 238)
                                .addComponent(ViewInvoiceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(GenerateInvoiceTF)))))
                .addGap(11, 11, 11))
        );
        dashboard4Layout.setVerticalGroup(
            dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard4Layout.createSequentialGroup()
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUpcomingAppointment5)
                    .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(GenerateInvoiceTF)
                        .addComponent(ViewInvoiceBtn)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(modify_shift_pane7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(modify_shift_pane8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 168, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout billingInsuranceLayout = new javax.swing.GroupLayout(billingInsurance);
        billingInsurance.setLayout(billingInsuranceLayout);
        billingInsuranceLayout.setHorizontalGroup(
            billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
            .addGroup(billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(billingInsuranceLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        billingInsuranceLayout.setVerticalGroup(
            billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 739, Short.MAX_VALUE)
            .addGroup(billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(billingInsuranceLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        card_layout_container.add(billingInsurance, "billingInsurance");

        adminProfile.setBackground(new java.awt.Color(202, 219, 231));

        profile_scrollpane.setBorder(null);
        profile_scrollpane.setHorizontalScrollBar(null);

        jPanel26.setBackground(new java.awt.Color(202, 219, 231));

        jPanel21.setBackground(new java.awt.Color(202, 219, 231));
        jPanel21.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Account Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel21.setForeground(new java.awt.Color(31, 78, 121));
        jPanel21.setPreferredSize(new java.awt.Dimension(353, 242));

        jLabel69.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel69.setText("Account Status:");

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel70.setText("Role:");

        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel71.setText("Last Login:");

        jLabel76.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel76.setText("Account Created:");

        jLabel77.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel77.setText("Last Password Change:");

        lb_profile_role.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_profile_last_login.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_profile_last_pwd_change.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_profile_acc_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_profile_acc_created.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel70, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel69, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel71, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel76, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel77, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_acc_status, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_last_login, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_last_pwd_change, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_acc_created, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_role, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel70, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_role, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel69, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_acc_status, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_last_login, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel71, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel77, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_last_pwd_change, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_acc_created, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel76, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(21, 21, 21))
        );

        jPanel28.setBackground(new java.awt.Color(202, 219, 231));
        jPanel28.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Professional Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel28.setForeground(new java.awt.Color(31, 78, 121));

        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel80.setText("Access Level:");

        AdminAccessLevelTF.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel78.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel78.setText("Employee ID:");

        AdminIdTF.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel79.setText("Full Name:");

        AdminNameTF.setBackground(new java.awt.Color(228, 238, 245));
        AdminNameTF.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        AdminNameTF.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel88.setText("Email:");

        AdminEmailTF.setBackground(new java.awt.Color(228, 238, 245));
        AdminEmailTF.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        AdminEmailTF.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel86.setText("Phone Number:");

        AdminPhoneTF.setBackground(new java.awt.Color(228, 238, 245));
        AdminPhoneTF.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        AdminPhoneTF.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        javax.swing.GroupLayout jPanel28Layout = new javax.swing.GroupLayout(jPanel28);
        jPanel28.setLayout(jPanel28Layout);
        jPanel28Layout.setHorizontalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel28Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addComponent(jLabel80, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(AdminAccessLevelTF, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(86, 86, 86)
                        .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(AdminNameTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE)
                            .addComponent(AdminIdTF, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(AdminEmailTF)
                            .addComponent(AdminPhoneTF))))
                .addContainerGap(35, Short.MAX_VALUE))
        );
        jPanel28Layout.setVerticalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminEmailTF, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminPhoneTF, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel80)
                    .addComponent(AdminAccessLevelTF, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

        AdminChangePasswordBtn.setText("Change Password");
        AdminChangePasswordBtn.setBorderPainted(false);
        AdminChangePasswordBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AdminChangePasswordBtn.setFocusPainted(false);
        AdminChangePasswordBtn.setPreferredSize(new java.awt.Dimension(130, 31));
        AdminChangePasswordBtn.addActionListener(this::AdminChangePasswordBtnActionPerformed);

        AdminUpdateProfileBtn.setText("Save Changes");
        AdminUpdateProfileBtn.setBorderPainted(false);
        AdminUpdateProfileBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AdminUpdateProfileBtn.setFocusPainted(false);
        AdminUpdateProfileBtn.setPreferredSize(new java.awt.Dimension(130, 31));
        AdminUpdateProfileBtn.addActionListener(this::AdminUpdateProfileBtnActionPerformed);

        AdminCancelChangesBtn.setText("Cancel Changes");
        AdminCancelChangesBtn.setBorderPainted(false);
        AdminCancelChangesBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        AdminCancelChangesBtn.setFocusPainted(false);
        AdminCancelChangesBtn.setPreferredSize(new java.awt.Dimension(130, 31));
        AdminCancelChangesBtn.addActionListener(this::AdminCancelChangesBtnActionPerformed);

        UploadPhotoBtn.setText("Upload Photo");
        UploadPhotoBtn.setBorderPainted(false);
        UploadPhotoBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UploadPhotoBtn.setFocusPainted(false);
        UploadPhotoBtn.setPreferredSize(new java.awt.Dimension(130, 31));
        UploadPhotoBtn.addActionListener(this::UploadPhotoBtnActionPerformed);

        jLabel55.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel55.setForeground(new java.awt.Color(31, 78, 121));
        jLabel55.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel55.setText("Profile");

        PhotoLbl.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/default_profile_pic.png"))); // NOI18N
        PhotoLbl.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        PhotoLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                PhotoLblMouseClicked(evt);
            }
        });

        jSeparator1.setForeground(new java.awt.Color(170, 169, 169));

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 729, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel26Layout.createSequentialGroup()
                                .addGap(23, 23, 23)
                                .addComponent(AdminChangePasswordBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(51, 51, 51)
                                .addComponent(AdminUpdateProfileBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(50, 50, 50)
                                .addComponent(AdminCancelChangesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(53, 53, 53)
                                .addComponent(UploadPhotoBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel26Layout.createSequentialGroup()
                                .addComponent(jLabel55, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(206, 206, 206)
                                .addComponent(PhotoLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jPanel21, javax.swing.GroupLayout.PREFERRED_SIZE, 729, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addComponent(jLabel55)
                        .addGap(135, 135, 135))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel26Layout.createSequentialGroup()
                        .addComponent(PhotoLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, Short.MAX_VALUE)
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AdminChangePasswordBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminUpdateProfileBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(AdminCancelChangesBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(UploadPhotoBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addComponent(jPanel28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel21, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52))
        );

        profile_scrollpane.setViewportView(jPanel26);

        javax.swing.GroupLayout adminProfileLayout = new javax.swing.GroupLayout(adminProfile);
        adminProfile.setLayout(adminProfileLayout);
        adminProfileLayout.setHorizontalGroup(
            adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, adminProfileLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(profile_scrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 786, Short.MAX_VALUE)
                .addContainerGap())
        );
        adminProfileLayout.setVerticalGroup(
            adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profile_scrollpane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
        );

        card_layout_container.add(adminProfile, "adminProfile");

        labReports.setBackground(new java.awt.Color(202, 219, 231));
        labReports.setPreferredSize(new java.awt.Dimension(800, 620));

        dashboard6.setBackground(new java.awt.Color(202, 219, 231));

        lblWelcome9.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome9.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome9.setText("Lab Report Requests");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome9)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome9, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        tblLab.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Lab ID", "Patient ID", "Requested By", "Report Type", "Amount (RM)", "Status", "Uploaded By"
            }
        ));
        tblLab.setRowHeight(25);
        tblLab.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblLab.getTableHeader().setReorderingAllowed(false);
        tblLab.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblLabMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tblLab);

        modify_shift_pane.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), "Update Lab Reports", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane.setMinimumSize(new java.awt.Dimension(721, 233));

        jPanel20.setBackground(new java.awt.Color(202, 219, 231));

        jLabel48.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel48.setText("Lab ID:");

        LabIdTF.addActionListener(this::LabIdTFActionPerformed);

        LabPatientTF.addActionListener(this::LabPatientTFActionPerformed);

        jLabel49.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel49.setText("Patient ID:");

        jLabel50.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel50.setText("Doctor ID:");

        LabDoctorTF.addActionListener(this::LabDoctorTFActionPerformed);

        jLabel51.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel51.setText("Report Type:");

        jLabel52.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel52.setText("Priority:");

        LabDateTF.addActionListener(this::LabDateTFActionPerformed);

        jLabel53.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel53.setText("Uploaded By:");

        LabStatusCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Normal", "High", "Urgent" }));

        cmbLabStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pending", "Processing", "Completed" }));

        jLabel54.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel54.setText("Status:");

        LabRemarkTF.setEditable(false);
        LabRemarkTF.addActionListener(this::LabRemarkTFActionPerformed);

        LabAddBtn.setText("Add");
        LabAddBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LabAddBtn.addActionListener(this::LabAddBtnActionPerformed);

        LabSaveBtn.setText("Save");
        LabSaveBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LabSaveBtn.addActionListener(this::LabSaveBtnActionPerformed);

        LabClearBtn.setText("Clear");
        LabClearBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LabClearBtn.addActionListener(this::LabClearBtnActionPerformed);

        LabDeleteBtn.setText("Delete");
        LabDeleteBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        LabDeleteBtn.addActionListener(this::LabDeleteBtnActionPerformed);

        LabUploadBtn.setText("Upload Result");
        LabUploadBtn.addActionListener(this::LabUploadBtnActionPerformed);

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel20Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel48)
                    .addComponent(jLabel49)
                    .addComponent(jLabel50)
                    .addComponent(jLabel51)
                    .addComponent(jLabel52)
                    .addComponent(jLabel54))
                .addGap(50, 50, 50)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(LabPatientTF, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LabIdTF, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(LabDoctorTF, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(LabDateTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(LabStatusCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbLabStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(31, 31, 31)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addComponent(jLabel53)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LabRemarkTF, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(LabAddBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(LabSaveBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LabUploadBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(LabDeleteBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(LabClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(17, 17, 17))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel20Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addComponent(LabUploadBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LabClearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel20Layout.createSequentialGroup()
                                .addComponent(LabAddBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(LabSaveBtn)
                                    .addComponent(LabDeleteBtn))))
                        .addGap(6, 6, 6))
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel48)
                            .addComponent(LabIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel53)
                            .addComponent(LabRemarkTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LabPatientTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel49))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LabDoctorTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel50))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel51)
                            .addComponent(LabDateTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel52)
                            .addComponent(LabStatusCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel54)
                            .addComponent(cmbLabStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(13, 13, 13))
        );

        lb_working_hour1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        javax.swing.GroupLayout modify_shift_paneLayout = new javax.swing.GroupLayout(modify_shift_pane);
        modify_shift_pane.setLayout(modify_shift_paneLayout);
        modify_shift_paneLayout.setHorizontalGroup(
            modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lb_working_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        modify_shift_paneLayout.setVerticalGroup(
            modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                        .addComponent(lb_working_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout dashboard6Layout = new javax.swing.GroupLayout(dashboard6);
        dashboard6.setLayout(dashboard6Layout);
        dashboard6Layout.setHorizontalGroup(
            dashboard6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel19, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard6Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(dashboard6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(modify_shift_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 713, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 713, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        dashboard6Layout.setVerticalGroup(
            dashboard6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard6Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(modify_shift_pane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(60, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout labReportsLayout = new javax.swing.GroupLayout(labReports);
        labReports.setLayout(labReportsLayout);
        labReportsLayout.setHorizontalGroup(
            labReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 812, Short.MAX_VALUE)
            .addGroup(labReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, labReportsLayout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dashboard6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap()))
        );
        labReportsLayout.setVerticalGroup(
            labReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 624, Short.MAX_VALUE)
            .addGroup(labReportsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, labReportsLayout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dashboard6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        card_layout_container.add(labReports, "labReports");

        javax.swing.GroupLayout main_bgLayout = new javax.swing.GroupLayout(main_bg);
        main_bg.setLayout(main_bgLayout);
        main_bgLayout.setHorizontalGroup(
            main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(main_bgLayout.createSequentialGroup()
                .addGroup(main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(side_nav2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(logo_panel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0)
                .addComponent(card_layout_container, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        main_bgLayout.setVerticalGroup(
            main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(main_bgLayout.createSequentialGroup()
                .addGroup(main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(main_bgLayout.createSequentialGroup()
                        .addComponent(logo_panel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(side_nav2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(card_layout_container, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(225, 225, 225))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ProfileNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ProfileNavMouseClicked
        NavigationHandler.activeLabel(ProfileNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav, ProfileNav);
        switchCard("adminProfile");
        loadProfile();
    }//GEN-LAST:event_ProfileNavMouseClicked

    private void AssetManagementNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AssetManagementNavMouseClicked
        NavigationHandler.activeLabel(AssetManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("assetManagement");
        loadAssetPage();
        resetTabDefaults("assetManagement");
    }//GEN-LAST:event_AssetManagementNavMouseClicked

    private void BillingNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BillingNavMouseClicked
        NavigationHandler.activeLabel(BillingNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("billingInsurance");
        loadBillingPage();
        resetTabDefaults("billingInsurance");
        if (invoiceStatusCB.getItemCount() > 0) invoiceStatusCB.setSelectedIndex(0);
    }//GEN-LAST:event_BillingNavMouseClicked

    private void DoctorAssignmentNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_DoctorAssignmentNavMouseClicked
        NavigationHandler.activeLabel(DoctorAssignmentNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("doctorAssignment");
        loadAssignmentPage();
        resetTabDefaults("doctorAssignment");
    }//GEN-LAST:event_DoctorAssignmentNavMouseClicked

    private void UserManagementNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UserManagementNavMouseClicked
        NavigationHandler.activeLabel(UserManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("userManagement");
        resetTabDefaults("userManagement");
    }//GEN-LAST:event_UserManagementNavMouseClicked

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        NavigationHandler.activeLabel(jLabel1, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        refreshDashboardMetrics();                                              
        switchCard("dashboard");
    }//GEN-LAST:event_jLabel1MouseClicked

    private void RegisterNewUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RegisterNewUserBtnActionPerformed
        clearUserForm();                                                               
        NavigationHandler.activeLabel(UserManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("userManagement");
    }//GEN-LAST:event_RegisterNewUserBtnActionPerformed

    private void AddNewUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddNewUserBtnActionPerformed
        clearUserForm();
        UserFulNameTF.requestFocus();
    }//GEN-LAST:event_AddNewUserBtnActionPerformed

    private void UsersTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersTblMouseClicked
        int viewRow = UsersTbl.getSelectedRow();
        if (viewRow == -1) return;
        int row = UsersTbl.convertRowIndexToModel(viewRow);
        javax.swing.table.TableModel model = UsersTbl.getModel();   // MODEL, not the table

        selectedUserId = model.getValueAt(row, 0).toString();
        selectedUserRole = model.getValueAt(row, 2).toString();
        UserFulNameTF.setText(model.getValueAt(row, 1).toString());
        RoleCB.setSelectedItem(model.getValueAt(row, 2).toString());
        UserContactTF.setText(model.getValueAt(row, 3).toString());
        UserEmailTF.setText(model.getValueAt(row, 4).toString());
        UserStatusTF.setSelectedItem(model.getValueAt(row, 5).toString());
        UserPasswordTF.setText(""); // never show passwords; blank = keep current on Update

        // IC isn't a table column — read it from users.txt ([3]) into the read-only field
        ICNumTF.setText("");
        try {
            for (String[] user : FileManager.readFile(FilePath.USER.get())) {
                if (user.length >= 13 && user[0].equals(selectedUserId)) {
                    ICNumTF.setText(user[3]);
                    ICNumTF.setEditable(false);
                    break;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        // show admin-input extras for doctor/manager rows
        boolean isDoctor = RoleCB.getSelectedItem().toString().equalsIgnoreCase("Doctor");
        boolean isManager = RoleCB.getSelectedItem().toString().equalsIgnoreCase("Medical Manager");
        txtQuals.setVisible(isDoctor || isManager);
        jLabelQuals.setVisible(isDoctor || isManager);
        cmbDocDept.setVisible(isDoctor);
        jLabelDept.setVisible(isDoctor);
        txtQuals.setText("");
        try {
            if (isDoctor) {
                for (String[] d : FileManager.readFile(FilePath.DOCTOR.get())) {
                    if (d.length >= 6 && d[0].equals(selectedUserId)) {
                        txtQuals.setText(d[4].equals("-") ? "" : d[4]);
                        if (d[2].equals("-")) {
                            cmbDocDept.setSelectedIndex(0);   // no department
                        } else {
                            cmbDocDept.setSelectedItem(adminHandler.getDepartmentNameById(d[2]));
                        }
                        break;
                    }
                }
            } else if (isManager) {
                for (String[] m : FileManager.readFile(FilePath.MEDICAL_MANAGER.get())) {
                    if (m.length >= 4 && m[0].equals(selectedUserId)) {
                        txtQuals.setText(m[3].equals("-") ? "" : m[3]);
                        break;
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Extras load failed: " + ex.getMessage());
        }

        // access-level editor: visible for Admin rows, editable only by Super Admin
        cmbAccessLevel.setVisible(isAdminRole());
        jLabelAccess.setVisible(isAdminRole());
        if (isAdminRole()) {
            cmbAccessLevel.setEnabled(isSuperAdmin);
            try {
                for (String[] a : FileManager.readFile(FilePath.ADMIN.get())) {
                    if (a.length >= 3 && a[0].equals(selectedUserId)) {
                        cmbAccessLevel.setSelectedItem(a[2].equals("-") ? "Standard Admin" : a[2]);
                        break;
                    }
                }
            } catch (IOException ex) {
                System.err.println("Access level load failed: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_UsersTblMouseClicked

    private void lb_logout2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_logout2MouseClicked
        int logout = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
        if (logout == JOptionPane.YES_OPTION) {
            this.dispose();
            login_page login = new login_page();
            login.selectRole("staff");
            login.setVisible(true);
        } else {
            return;
        }
    }//GEN-LAST:event_lb_logout2MouseClicked

    private void AssignDoctorToManagerBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssignDoctorToManagerBtnActionPerformed
        NavigationHandler.activeLabel(DoctorAssignmentNav , jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav, ProfileNav);
        switchCard("doctorAssignment");
        loadAssignmentPage();
    }//GEN-LAST:event_AssignDoctorToManagerBtnActionPerformed

    private void DoctorAssignmentTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_DoctorAssignmentTblMouseClicked
        int viewRow = DoctorAssignmentTbl.getSelectedRow();
        if (viewRow == -1) {
            UnassignBtn.setEnabled(false);
            return;
        }
        int row = DoctorAssignmentTbl.convertRowIndexToModel(viewRow);
        javax.swing.table.TableModel model = DoctorAssignmentTbl.getModel();   // read via MODEL from here on
        AssignmentIdTF.setText(model.getValueAt(row, 0).toString());
        SelectDoctorCB.setSelectedItem(model.getValueAt(row, 1) + " - " + model.getValueAt(row, 2));
        SelectManagerCB.setSelectedItem(model.getValueAt(row, 3) + " - " + model.getValueAt(row, 4));
        DoctorAssignmentDateTF.setText(model.getValueAt(row, 5).toString());
        UnassignBtn.setEnabled("Active".equals(model.getValueAt(row, 6)));
    }//GEN-LAST:event_DoctorAssignmentTblMouseClicked

    private void ActivityLogTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ActivityLogTblMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_ActivityLogTblMouseClicked

    private void AssetStatusCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetStatusCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetStatusCBActionPerformed

    private void AssetsTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AssetsTblMouseClicked
        int viewRow = AssetsTbl.getSelectedRow();
        if (viewRow == -1) return;
        int row = AssetsTbl.convertRowIndexToModel(viewRow);
        javax.swing.table.TableModel model = AssetsTbl.getModel();   // read via MODEL (sorter-safe)

        AssetIdTF.setText(model.getValueAt(row, 0).toString());
        AssetNameTF.setText(model.getValueAt(row, 2).toString());   // Name/Number
        AssetTypeCB.setSelectedItem(model.getValueAt(row, 1).toString());
        AssetLocationTF.setText(model.getValueAt(row, 3).toString());
        AssetDeptCB.setSelectedItem(model.getValueAt(row, 4).toString());
        AssetStatusCB.setSelectedItem(model.getValueAt(row, 5).toString());
        AssetCapacityTF.setText(model.getValueAt(row, 6).toString());
        AssetDeptCurrentTF.setText(model.getValueAt(row, 4).toString());
        ReleaseAssetBtn.setEnabled("Allocated".equalsIgnoreCase(model.getValueAt(row, 5).toString()));
    }//GEN-LAST:event_AssetsTblMouseClicked
    
    private void AssetIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetIdTFActionPerformed

    private void AssetNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetNameTFActionPerformed

    private void AssetTypeCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetTypeCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetTypeCBActionPerformed

    // normalises asset location casing to "Block A, Level 3" style, regardless of input case
    private static String formatLocation(String location) {
        String cleaned = location.trim().replaceAll(",\\s*", ", ");   // normalise spacing after commas
        String[] parts = cleaned.split(", ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            for (String word : parts[i].trim().split("\\s+")) {
                if (sb.length() > 0 && !sb.toString().endsWith(", ")) sb.append(" ");
                if (word.length() > 0) {
                    sb.append(Character.toUpperCase(word.charAt(0)));
                    sb.append(word.substring(1).toLowerCase());
                }
            }
            if (i < parts.length - 1) sb.append(", ");
        }
        return sb.toString();
    }
    
    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        String name = AssetNameTF.getText().trim();
        String type = AssetTypeCB.getSelectedItem().toString();
        String location = AssetLocationTF.getText().trim();
        if (location.equals("e.g. Block A, Level 3")) location = "";
        location = formatLocation(location);
        String capacity = AssetCapacityTF.getText().trim();
        String status = AssetStatusCB.getSelectedItem().toString();
        String department = AssetDeptCB.getSelectedItem() == null ? "-" : AssetDeptCB.getSelectedItem().toString();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required (e.g. Room 101).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!name.matches(".*[a-zA-Z].*")) {
            JOptionPane.showMessageDialog(this, "Name must contain letters (e.g. Room 101), not only numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Location is required (e.g. Block A, Level 3).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!location.matches(".*[a-zA-Z].*")) {
            JOptionPane.showMessageDialog(this, "Location must contain letters (e.g. Block A, Level 3).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (capacity.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Capacity is required (e.g. 2).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!capacity.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Capacity must be a number (e.g. 2).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String assetId = AssetIdTF.getText().trim();
            boolean isEdit = !assetId.isEmpty();

            String[] existing = isEdit ? adminHandler.getAssetById(assetId) : null;
            if (existing != null && existing.length >= 7 && "Allocated".equalsIgnoreCase(existing[5])) {
                boolean statusChanged = !"Allocated".equalsIgnoreCase(status);
                boolean deptChanged = !existing[4].equalsIgnoreCase(department);
                if (statusChanged || deptChanged) {
                    JOptionPane.showMessageDialog(this, assetId + " is currently Allocated to " + existing[4]
                            + ".\nRelease it first before changing its allocation.", "Reallocate Not Allowed", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            if ("Allocated".equalsIgnoreCase(status) && "-".equals(department)) {
                JOptionPane.showMessageDialog(this, "Status is Allocated — select the Department this asset is allocated to.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String finalId = isEdit ? assetId : adminHandler.generateAssetId();
            boolean ok = adminHandler.saveAsset(finalId, type, name, location, department, status, capacity);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Allocated assets must have a valid Department (from department.txt).",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Asset saved as " + finalId + "!");
            adminHandler.logActivity(currentAdminId, "Saved asset " + finalId + " (" + status + ")");
            AssetClearFormBtnActionPerformed(evt);
            loadAssetTable();
            refreshDashboardMetrics();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton11ActionPerformed

    private void ReleaseAssetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ReleaseAssetBtnActionPerformed
        String id = AssetIdTF.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an asset row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String[] asset = adminHandler.getAssetById(id);
            if (asset == null) {
                JOptionPane.showMessageDialog(this, "Asset ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!"Allocated".equalsIgnoreCase(asset[5])) {
                JOptionPane.showMessageDialog(this,
                        "Only Allocated assets can be released.\n" + id + " is currently " + asset[5] + ".",
                        "Cannot Release", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Release asset " + id + " (status -> Available)?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (adminHandler.releaseAsset(id)) {
                adminHandler.logActivity(currentAdminId, "Released asset " + id);
                JOptionPane.showMessageDialog(this, "Asset released.");
                AssetClearFormBtnActionPerformed(evt);
                loadAssetTable();
                refreshDashboardMetrics();
            } else {
                JOptionPane.showMessageDialog(this, "Asset ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_ReleaseAssetBtnActionPerformed

    private void AssetClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetClearFormBtnActionPerformed
        AssetIdTF.setText("");
        AssetNameTF.setText("");
        AssetLocationTF.setText("e.g. Block A, Level 3");
        AssetLocationTF.setForeground(java.awt.Color.GRAY);
        AssetCapacityTF.setText("");
        if (AssetTypeCB.getItemCount() > 0) AssetTypeCB.setSelectedIndex(0);
        if (AssetDeptCB.getItemCount() > 0) AssetDeptCB.setSelectedIndex(0);
        if (AssetStatusCB.getItemCount() > 0) AssetStatusCB.setSelectedIndex(0);
        ReleaseAssetBtn.setEnabled(false);
    }//GEN-LAST:event_AssetClearFormBtnActionPerformed

    private void SearchTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SearchTxtActionPerformed

    private void RoleFilterTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RoleFilterTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RoleFilterTxtActionPerformed

    private void SaveChangePwdBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SaveChangePwdBtnActionPerformed
        String oldPassword = new String(OldPasswordPF.getPassword());
        String newPassword = new String(NewPasswordPF.getPassword());

        if (!currentAdmin.changePassword(oldPassword, newPassword)) {
            return; // User.changePassword already showed the reason
        }
        try {
            ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
            for (String[] user : users) {
                if (user.length >= 13 && user[0].equals(currentAdminId)) {
                    user[8] = currentAdmin.getPassword();
                    user[11] = currentAdmin.getLastPwdChange();
                    FileManager.updateData(true, currentAdminId, User.getUserHeader(), user, FilePath.USER.get(), "Password changed successfully!", null);
                    break;
                }
            }
            change_password_dialog.dispose();
            OldPasswordPF.setText("");
            NewPasswordPF.setText("");
            loadProfile();   // refresh "Last Password Change" on the profile panel
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_SaveChangePwdBtnActionPerformed

    private void CancelChangePwdBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CancelChangePwdBtnActionPerformed
        change_password_dialog.dispose();
        OldPasswordPF.setText("");
        NewPasswordPF.setText("");
    }//GEN-LAST:event_CancelChangePwdBtnActionPerformed

    private void LabReportNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LabReportNavMouseClicked
        NavigationHandler.activeLabel(LabReportNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, LabReportNav,  ProfileNav);
        switchCard("labReports");
        loadLabPage();
        resetTabDefaults("labReports");
    }//GEN-LAST:event_LabReportNavMouseClicked

    private void DoctorAssignmentClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DoctorAssignmentClearFormBtnActionPerformed
        AssignmentIdTF.setText("");
        if (SelectDoctorCB.getItemCount() > 0) SelectDoctorCB.setSelectedIndex(0);
        if (SelectManagerCB.getItemCount() > 0) SelectManagerCB.setSelectedIndex(0);
        DoctorAssignmentDateTF.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        UnassignBtn.setEnabled(false);
    }//GEN-LAST:event_DoctorAssignmentClearFormBtnActionPerformed

    private void AssignDoctorBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssignDoctorBtnActionPerformed
        Object docItem = SelectDoctorCB.getSelectedItem();
        Object mgrItem = SelectManagerCB.getSelectedItem();
        if (docItem == null || mgrItem == null || docItem.toString().isEmpty() || mgrItem.toString().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select both a doctor and a manager.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String doctorId = docItem.toString().split(" - ")[0];
        String managerId = mgrItem.toString().split(" - ")[0];
        try {
            String result = adminHandler.assignDoctor(doctorId, managerId);
            if (result == null) {
                JOptionPane.showMessageDialog(this, "Doctor or manager not found (or wrong role).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (result.startsWith("ASSIGNED:")) {
                JOptionPane.showMessageDialog(this, doctorId + " is already assigned to manager " + result.substring(9)
                        + ".\nOne doctor can only have one manager — unassign first.", "Already Assigned", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Doctor assigned! Assign ID: " + result);
            adminHandler.logActivity(currentAdminId, "Assigned " + doctorId + " to manager " + managerId);
            loadAssignmentTable();
            DoctorAssignmentClearFormBtnActionPerformed(evt);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AssignDoctorBtnActionPerformed

    private void SelectDoctorCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SelectDoctorCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SelectDoctorCBActionPerformed

    private void DoctorAssignmentDateTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DoctorAssignmentDateTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DoctorAssignmentDateTFActionPerformed

    private void SelectManagerCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SelectManagerCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SelectManagerCBActionPerformed

    private void AssignmentIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssignmentIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssignmentIdTFActionPerformed

    private void AddFinanceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddFinanceBtnActionPerformed
        String type = FinanceTypeCB.getSelectedItem().toString();
        String category = FinanceCategoryCB.getSelectedItem().toString();
        String desc = FinanceDescTF.getText().trim();
        String amount = FinanceAmountTF.getText().trim();
        try {
            String txId = FinanceHandler.addFinanceRecord(type, category, desc, amount, currentAdminId);
            if (txId != null) {
                adminHandler.logActivity(currentAdminId, "Recorded " + type + " - " + category + ": RM " + amount);
                FinanceDescTF.setText("");
                FinanceAmountTF.setText("");
                refreshDashboardMetrics();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AddFinanceBtnActionPerformed

    private void GenerateInvoiceTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GenerateInvoiceTFActionPerformed
        GenerateFinanceReport();
    }//GEN-LAST:event_GenerateInvoiceTFActionPerformed

    private void RemoveProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RemoveProviderBtnActionPerformed
        String id = ProviderIDTF.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a provider row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Remove provider " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (adminHandler.removeProvider(id)) {
                adminHandler.logActivity(currentAdminId, "Removed provider " + id);
                ClearFormProviderBtnActionPerformed(evt);
                loadProviderTable();
            } else {
                JOptionPane.showMessageDialog(this, "Provider ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_RemoveProviderBtnActionPerformed

    private void ClearFormProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearFormProviderBtnActionPerformed
        ProviderIDTF.setText("");
        ProviderNameTF.setText("");
        ContactTF.setText("");
        CoverageTypeTF.setText("");
        coverAmountSP.setValue(0);
    }//GEN-LAST:event_ClearFormProviderBtnActionPerformed

    private void UpdateProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateProviderBtnActionPerformed
        try {
            String id = ProviderIDTF.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a provider row first.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            adminHandler.saveProvider(id, ProviderNameTF.getText().trim(), ContactTF.getText().trim(),
                    CoverageTypeTF.getText().trim(), String.format("%.2f", coverAmountSP.getValue()));
            JOptionPane.showMessageDialog(this, "Provider updated.");
            adminHandler.logActivity(currentAdminId, "Updated provider " + id);
            loadProviderTable();
        } catch (IOException ex) {
            System.getLogger(AdminFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }//GEN-LAST:event_UpdateProviderBtnActionPerformed

    private void AddProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddProviderBtnActionPerformed
        String name = ProviderNameTF.getText().trim();
        String contact = ContactTF.getText().trim();
        String coverage = CoverageTypeTF.getText().trim();
        String coverAmount = String.format("%.2f", coverAmountSP.getValue());
        if (name.isEmpty() || contact.isEmpty() || coverage.isEmpty() || coverAmount.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All provider fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (Double.parseDouble(coverAmount) < 0) { JOptionPane.showMessageDialog(this, "Cover amount cannot be negative.", "Validation Error", JOptionPane.ERROR_MESSAGE); return; }
        try {
            String providerId = adminHandler.generateProviderId();
            adminHandler.saveProvider(providerId, name, contact, coverage, coverAmount);
            JOptionPane.showMessageDialog(this, "Provider added as " + providerId + "!");
            adminHandler.logActivity(currentAdminId, "Added insurance provider " + providerId);
            ClearFormProviderBtnActionPerformed(evt);
            loadProviderTable();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AddProviderBtnActionPerformed

    private void FinanceCategoryCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceCategoryCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceCategoryCBActionPerformed

    private void FinanceDescTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceDescTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceDescTFActionPerformed

    private void FinanceTypeCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceTypeCBActionPerformed
        String[] options = FinanceTypeCB.getSelectedItem().toString().equalsIgnoreCase("Income")
        ? new String[]{"Consultation Fee", "Medication Fee", "Insurance Claim", "Donation", "Other Income"}
        : new String[]{"Staff Salary", "Medication Supply", "Asset Purchase", "Equipment Maintenance", "Utilities", "Other Expense"};
        FinanceCategoryCB.setModel(new DefaultComboBoxModel<>(options));
    }//GEN-LAST:event_FinanceTypeCBActionPerformed

    private void FinanceAmountTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceAmountTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceAmountTFActionPerformed

    private void UpdateConsultationFeeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateConsultationFeeBtnActionPerformed
        double fee;
        try {
            fee = Double.parseDouble(ConsultationFeeTF.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Fee must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (fee <= 0) {
            JOptionPane.showMessageDialog(this, "Fee must be greater than 0.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            adminHandler.setBaseConsultationFee(fee);
            ConsultationFeeTF.setText(String.format("%.2f", fee));
            JOptionPane.showMessageDialog(this, "Base consultation fee updated.");
            adminHandler.logActivity(currentAdminId, "Updated base consultation fee to RM " + fee);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateConsultationFeeBtnActionPerformed

    private void ConsultationFeeTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ConsultationFeeTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ConsultationFeeTFActionPerformed

    private void InsuranceProvidersTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_InsuranceProvidersTblMouseClicked
        int row = InsuranceProvidersTbl.getSelectedRow();
        if (row != -1) {
            ProviderIDTF.setText(InsuranceProvidersTbl.getValueAt(row, 0).toString());
            ProviderNameTF.setText(InsuranceProvidersTbl.getValueAt(row, 1).toString());
            ContactTF.setText(InsuranceProvidersTbl.getValueAt(row, 2).toString());
            CoverageTypeTF.setText(InsuranceProvidersTbl.getValueAt(row, 3).toString());
            try { coverAmountSP.setValue(Double.parseDouble(InsuranceProvidersTbl.getValueAt(row, 4).toString())); }
            catch (NumberFormatException e) { coverAmountSP.setValue(0); }
        }
    }//GEN-LAST:event_InsuranceProvidersTblMouseClicked

    private void ProviderIDTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ProviderIDTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProviderIDTFActionPerformed

    private void ProviderNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ProviderNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProviderNameTFActionPerformed

    private void ContactTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ContactTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ContactTFActionPerformed

    private void CoverageTypeTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CoverageTypeTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CoverageTypeTFActionPerformed

    private void DeleteAssetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteAssetBtnActionPerformed
        String id = AssetIdTF.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an asset row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String[] asset = adminHandler.getAssetById(id);
            if (asset == null) {
                JOptionPane.showMessageDialog(this, "Asset ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("Allocated".equalsIgnoreCase(asset[5])) {
                JOptionPane.showMessageDialog(this,
                        "Asset " + id + " is currently Allocated to " + asset[4]
                        + " — release it first before deleting.",
                        "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Permanently delete asset " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;    
        try {
            if (adminHandler.deleteAsset(id)) {
                adminHandler.logActivity(currentAdminId, "Deleted asset " + id);
                AssetClearFormBtnActionPerformed(evt);
                loadAssetTable();
                refreshDashboardMetrics();
            } else {
                JOptionPane.showMessageDialog(this, "Asset ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_DeleteAssetBtnActionPerformed

    private void UnassignBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UnassignBtnActionPerformed
        int row = DoctorAssignmentTbl.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an assignment row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String doctorId = DoctorAssignmentTbl.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Unassign " + doctorId + " from their manager?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (adminHandler.unassignDoctor(doctorId)) {
                adminHandler.logActivity(currentAdminId, "Unassigned doctor " + doctorId);
                JOptionPane.showMessageDialog(this, "Doctor unassigned.");
                loadAssignmentTable();
            } else {
                JOptionPane.showMessageDialog(this, "Doctor has no manager assigned.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UnassignBtnActionPerformed

    private void tblLabMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblLabMouseClicked
        int viewRow = tblLab.getSelectedRow();
        if (viewRow == -1) return;
        int row = tblLab.convertRowIndexToModel(viewRow);
        javax.swing.table.TableModel model = tblLab.getModel();           
        LabIdTF.setText(model.getValueAt(row, 0).toString());
        LabPatientTF.setText(model.getValueAt(row, 1).toString());
        LabDoctorTF.setText(model.getValueAt(row, 2).toString());
        LabDateTF.setText(model.getValueAt(row, 3).toString());         // Report Type
        LabRemarkTF.setText(model.getValueAt(row, 6).toString());       // Uploaded By
        cmbLabStatus.setSelectedItem(model.getValueAt(row, 5).toString()); // Status
        LabUploadBtn.setEnabled("Completed".equalsIgnoreCase(model.getValueAt(row, 5).toString()));
    }//GEN-LAST:event_tblLabMouseClicked

    private void AssetLocationTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetLocationTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetLocationTFActionPerformed

    private void AssetCapacityTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetCapacityTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetCapacityTFActionPerformed

    private void AssetDeptCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetDeptCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetDeptCBActionPerformed

    private void AssetDeptCurrentTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetDeptCurrentTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetDeptCurrentTFActionPerformed

    private void AdminChangePasswordBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminChangePasswordBtnActionPerformed
        change_password_dialog.pack();
        change_password_dialog.setLocationRelativeTo(adminProfile);
        change_password_dialog.setVisible(true);
    }//GEN-LAST:event_AdminChangePasswordBtnActionPerformed

    private void AdminUpdateProfileBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminUpdateProfileBtnActionPerformed
        if (!profileEditMode) {   
            setProfileEditMode(true);       
            return;                   
        }    
        
        String name = AdminNameTF.getText().trim();
        String email = AdminEmailTF.getText().trim();
        String phone = AdminPhoneTF.getText().trim();

        if (!Validator.validateName(name, "Name")) return;
        if (!Validator.validateEmail(email) || !Validator.validatePhoneNum(phone)) return;

        try {
            // duplicate email check (other accounts only) — login matches by email
            for (String[] u : FileManager.readFile(FilePath.USER.get())) {
                if (u.length >= 13 && !u[0].equalsIgnoreCase(currentAdminId) && u[6].equalsIgnoreCase(email)) {
                    JOptionPane.showMessageDialog(this, "Email is already used by another account.",
                            "Duplicate Email", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            if (adminHandler.updateAdminProfile(currentAdminId, name, email, phone)) {
                currentAdmin = (Admin) LoginHandler.getUserData(currentAdminId);
                loadProfile();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                setProfileEditMode(false);
                adminHandler.logActivity(currentAdminId, "Updated own profile");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AdminUpdateProfileBtnActionPerformed

    private void AdminCancelChangesBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminCancelChangesBtnActionPerformed
        if (!profileEditMode) return;
        loadProfile();   // discard edits, reload stored values
        setProfileEditMode(false);
    }//GEN-LAST:event_AdminCancelChangesBtnActionPerformed

    private void UploadPhotoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UploadPhotoBtnActionPerformed
        pickProfilePhoto();
    }//GEN-LAST:event_UploadPhotoBtnActionPerformed

    private void PhotoLblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_PhotoLblMouseClicked
        pickProfilePhoto();
    }//GEN-LAST:event_PhotoLblMouseClicked

    private void generateInvoiceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generateInvoiceBtnActionPerformed
        if (invoicePatientCB.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Select a patient.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String patientId = invoicePatientCB.getSelectedItem().toString().split(" ")[0].trim();
        try {
            if (!Validator.userIdExists(patientId)) {
                JOptionPane.showMessageDialog(this, "Patient not found.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (invoiceTbl.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "This patient has no unpaid invoices.", "Nothing To Pay", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String desc = JOptionPane.showInputDialog(this, "Payment description:");
        if (desc == null || desc.trim().isEmpty()) return;

        double total;
        try {
            total = Double.parseDouble(invoiceTotalLB.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Total not calculated yet — reselect the insurance provider.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (total <= 0) {
            JOptionPane.showMessageDialog(this, "Total must be greater than 0.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<String[]> pending = new ArrayList<>();
        try {
            for (String[] inv : FileManager.readFile(FilePath.INVOICE.get())) {
                for (int i = 0; i < invoiceTbl.getRowCount(); i++) {
                    if (inv.length >= 10 && inv[0].equals(invoiceTbl.getValueAt(i, 0).toString())
                            && !"Paid".equalsIgnoreCase(inv[8])) {
                        pending.add(inv);
                        break;
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (pending.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No pending invoices to pay.", "Nothing To Pay", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            String txId = adminHandler.recordInvoicePayment(pending, total,
                    desc.trim() + " (Patient " + patientId + ")", patientId, currentAdminId);
            if (txId == null) return;

            patientInvoiceDialog.dispose();
            refreshDashboardMetrics();

            String[] invoiceItems = new String[invoiceTbl.getRowCount()];
            for (int i = 0; i < invoiceTbl.getRowCount(); i++) {
                invoiceItems[i] = invoiceTbl.getValueAt(i, 1).toString() + " - " + invoiceTbl.getValueAt(i, 2).toString();
            }
            String provider = invoiceInsuranceCB.getSelectedItem().toString();
            FileExport.InvoiceExporter exporter = new FileExport.InvoiceExporter(
                    "invoice_" + txId + ".pdf", txId, patientId, invoiceItems,
                    LocalDate.now().toString(), invoiceSSTLB.getText(),
                    String.format("%.2f", total), provider, coverAmountLB.getText());
            if (exporter.createPdf()) {
                exporter.exportInvoicePdf();
            }
            Invoice.loadPatientComboBox(invoicePatientCB);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not generate invoice: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_generateInvoiceBtnActionPerformed

    private void invoiceInsuranceCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_invoiceInsuranceCBActionPerformed
        Object selectedInsurance = invoiceInsuranceCB.getSelectedItem();
        if (selectedInsurance == null || providers == null) return;

        double claimAmount = 0;
        try {
            for (int i = 0; i < invoiceTbl.getRowCount(); i++) {
                claimAmount += Double.parseDouble(invoiceTbl.getValueAt(i, 2).toString().trim());
            }
        } catch (NumberFormatException e) {
            invoiceSSTLB.setText("-");
            invoiceTotalLB.setText("-");
            return;
        }

        double coverAmount = 0;
        if ("None".equals(selectedInsurance) || claimAmount <= 0) {
            coverAmountLB.setText("-");
        } else {
            for (String[] provider : providers) {
                if (selectedInsurance.equals(provider[1])) {
                    double cover = Double.parseDouble(provider[4]);
                    if (cover > claimAmount) {
                        JOptionPane.showMessageDialog(this, "Cover amount cannot be greater than claim amount.");
                        coverAmountLB.setText("-");
                    } else {
                        coverAmount = cover;
                        coverAmountLB.setText(String.format("%.2f", cover));
                    }
                    break;
                }
            }
        }

        double remainingAmount = claimAmount - coverAmount;
        invoiceSSTLB.setText(String.format("%.2f", remainingAmount * 0.06));
        invoiceTotalLB.setText(String.format("%.2f", remainingAmount + remainingAmount * 0.06));
    }//GEN-LAST:event_invoiceInsuranceCBActionPerformed

    private void GenerateInvoiceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GenerateInvoiceBtnActionPerformed
        patientInvoiceDialog.pack();
        patientInvoiceDialog.setLocationRelativeTo(null);
        patientInvoiceDialog.setVisible(true);
    }//GEN-LAST:event_GenerateInvoiceBtnActionPerformed

    private void ViewInvoiceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ViewInvoiceBtnActionPerformed
        try {
            new TableLoader(FilePath.INVOICE.get(), invoiceRecordsTbl).loadDataToTable(null, 0, 4, 5, 8, 7);
            invoiceRecordsSorter = new TableRowSorter<>((DefaultTableModel) invoiceRecordsTbl.getModel());
            invoiceRecordsTbl.setRowSorter(invoiceRecordsSorter);
            viewInvoiceDialog.pack();
            viewInvoiceDialog.setLocationRelativeTo(null);
            viewInvoiceDialog.setVisible(true);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_ViewInvoiceBtnActionPerformed

    private void invoicePatientCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_invoicePatientCBActionPerformed
        Object selectedPatient = invoicePatientCB.getSelectedItem();
        if (selectedPatient == null) {
            return;
        }
        String patientId = selectedPatient.toString().split(" ")[0];
        new TableLoader(FilePath.INVOICE.get(), invoiceTbl).loadInvoiceTable(patientId);
        invoiceInsuranceCBActionPerformed(null);
    }//GEN-LAST:event_invoicePatientCBActionPerformed

    private void invoiceStatusCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_invoiceStatusCBActionPerformed
        if (invoiceRecordsSorter != null) {
            FilterFunction.setComboFilter2(invoiceStatusCB, invoiceRecordsSorter, "All Status", 3);
        }
    }//GEN-LAST:event_invoiceStatusCBActionPerformed

    private void LabUploadBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabUploadBtnActionPerformed
        String labId = LabIdTF.getText().trim();
        if (labId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a lab request row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"Completed".equalsIgnoreCase(cmbLabStatus.getSelectedItem().toString())) {
            JOptionPane.showMessageDialog(this, "Only completed requests can have results uploaded.", "Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            adminHandler.saveLabResultPdf(labId, chooser.getSelectedFile().getAbsolutePath(), currentAdminId);
            JOptionPane.showMessageDialog(this, "Result PDF uploaded for " + labId + ".\n"
                + "Dr can now open it from the Doctor module (" + labId + ".pdf).");
            adminHandler.logActivity(currentAdminId, "Uploaded result PDF for " + labId);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Upload failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_LabUploadBtnActionPerformed

    private void LabDeleteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabDeleteBtnActionPerformed
        String labId = LabIdTF.getText().trim();
        if (labId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a lab request row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // completed requests are clinical history — only Pending / Processing can be deleted
        try {
            for (String[] rec : FileManager.readFile(FilePath.LAB_REQUEST.get())) {
                if (rec.length >= 10 && rec[0].equalsIgnoreCase(labId)
                    && "Completed".equalsIgnoreCase(rec[7])) {
                    JOptionPane.showMessageDialog(this,
                        "Lab request " + labId + " is Completed and kept as history.\nOnly Pending or Processing requests can be deleted.",
                        "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Permanently delete lab request " + labId + "?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (adminHandler.deleteLabRequest(labId)) {
                adminHandler.logActivity(currentAdminId, "Deleted lab request " + labId);
                LabClearBtnActionPerformed(evt);
                loadLabTable();
            } else {
                JOptionPane.showMessageDialog(this, "Lab ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_LabDeleteBtnActionPerformed

    private void LabClearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabClearBtnActionPerformed
        LabIdTF.setText("");
        LabPatientTF.setText("");
        LabDoctorTF.setText("");
        LabDateTF.setText("");
        if (LabStatusCB.getItemCount() > 0) LabStatusCB.setSelectedIndex(0);
        LabRemarkTF.setText("");
        cmbLabStatus.setSelectedIndex(0);
        LabUploadBtn.setEnabled(false);
        ReleaseAssetBtn.setEnabled(false);
    }//GEN-LAST:event_LabClearBtnActionPerformed

    private void LabSaveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabSaveBtnActionPerformed
        String labId = LabIdTF.getText().trim();
        if (labId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a lab request row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (adminHandler.updateLabRequestStatus(labId, cmbLabStatus.getSelectedItem().toString())) {
                JOptionPane.showMessageDialog(this, "Lab request updated.");
                adminHandler.logActivity(currentAdminId, "Updated lab request " + labId
                    + " → " + cmbLabStatus.getSelectedItem().toString());
                loadLabTable();
                LabUploadBtn.setEnabled("Completed".equalsIgnoreCase(cmbLabStatus.getSelectedItem().toString()));
            } else {
                JOptionPane.showMessageDialog(this, "Lab ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_LabSaveBtnActionPerformed

    private void LabAddBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabAddBtnActionPerformed

    }//GEN-LAST:event_LabAddBtnActionPerformed

    private void LabRemarkTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabRemarkTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_LabRemarkTFActionPerformed

    private void LabDateTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabDateTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_LabDateTFActionPerformed

    private void LabDoctorTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabDoctorTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_LabDoctorTFActionPerformed

    private void LabPatientTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabPatientTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_LabPatientTFActionPerformed

    private void LabIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LabIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_LabIdTFActionPerformed

    private void cmbAccessLevelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAccessLevelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAccessLevelActionPerformed

    private void cmbDocDeptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDocDeptActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbDocDeptActionPerformed

    private void txtQualsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQualsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtQualsActionPerformed

    private void DeleteUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteUserBtnActionPerformed
        String uId = selectedUserId;
        if (uId == null || uId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user to delete.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (uId.equalsIgnoreCase(currentAdminId)) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own account while logged in.", "Not Allowed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // linked-record guard: permanent delete is blocked while history / shifts / pending
        // appointments still reference the user — Deactivate is the safe option for those accounts.
        try {
            String role = null;
            for (String[] u : FileManager.readFile(FilePath.USER.get())) {
                if (u.length >= 13 && u[0].equalsIgnoreCase(uId)) { role = u[1]; break; }
            }
            if (role != null && role.equalsIgnoreCase("Doctor")) {
                for (String[] h : FileManager.readFile(FilePath.MEDICAL_HISTORY.get())) {
                    if (h.length >= 2 && h[1].equalsIgnoreCase(uId)) {
                        JOptionPane.showMessageDialog(this, uId + " has medical history records.\nUse Deactivate instead of permanent delete.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                for (String[] s : FileManager.readFile(FilePath.SHIFT_ROSTER.get())) {
                    if (s.length >= 4 && s[3].equalsIgnoreCase(uId)) {
                        JOptionPane.showMessageDialog(this, uId + " is still on the shift roster.\nUse Deactivate instead of permanent delete.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            } else if (role != null && role.equalsIgnoreCase("Patient")) {
                for (String[] h : FileManager.readFile(FilePath.MEDICAL_HISTORY.get())) {
                    if (h.length >= 3 && h[2].equalsIgnoreCase(uId)) {
                        JOptionPane.showMessageDialog(this, uId + " has medical history records.\nUse Deactivate instead of permanent delete.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                for (String[] a : FileManager.readFile(FilePath.APPOINTMENT.get())) {
                    if (a.length >= 7 && a[2].equalsIgnoreCase(uId) && "Pending".equalsIgnoreCase(a[6])) {
                        JOptionPane.showMessageDialog(this, uId + " still has a pending appointment.\nUse Deactivate instead of permanent delete.", "Cannot Delete", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "PERMANENTLY delete user " + uId + " and all their role records?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        if (adminHandler.deleteUser(uId)) {
            adminHandler.logActivity(currentAdminId, "Deleted user " + uId);
            JOptionPane.showMessageDialog(this, "User deleted.");
            clearUserForm();
            loadUsersTable();
            refreshDashboardMetrics();
        } else {
            JOptionPane.showMessageDialog(this, "User ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_DeleteUserBtnActionPerformed

    private void ClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearFormBtnActionPerformed
        clearUserForm();
    }//GEN-LAST:event_ClearFormBtnActionPerformed

    private void DeactivateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeactivateBtnActionPerformed
        String uId = selectedUserId;
        if (uId == null || uId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user to deactivate.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (uId.equalsIgnoreCase(currentAdminId)) {
            JOptionPane.showMessageDialog(this, "You cannot deactivate your own account while logged in.", "Not Allowed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Set user '" + uId + "' to INACTIVE?", "Confirm Deactivate", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (adminHandler.setUserStatus(uId, "Inactive")) {
            adminHandler.logActivity(currentAdminId, "Deactivated user " + uId);
            JOptionPane.showMessageDialog(this, "User deactivated.");
            clearUserForm();
            loadUsersTable();
            refreshDashboardMetrics();
        } else {
            JOptionPane.showMessageDialog(this, "User ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_DeactivateBtnActionPerformed

    private void UpdateUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateUserBtnActionPerformed
        if (selectedUserId == null || selectedUserId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = selectedUserId;
        String name = UserFulNameTF.getText().trim().toUpperCase();
        String role = RoleCB.getSelectedItem().toString();
        String phone = UserContactTF.getText().trim();
        String email = UserEmailTF.getText().trim();
        String password = new String(UserPasswordTF.getPassword()).trim();
        String status = UserStatusTF.getSelectedItem().toString();
        String gender = null;
        String dob = null;
        String lastLogin = null;
        String lastPwdChange = null;
        String accountCreated = null;

        try {
            ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
            for (String[] user : users) {
                if (user.length >= 13 && user[0].equals(selectedUserId)) {
                    gender = user[4];
                    dob = user[5];
                    lastLogin = user[10];
                    lastPwdChange = user[11];
                    accountCreated = user[12];
                }
            }
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }

        // duplicate email check (excluding this user) — patient login matches by email
        try {
            for (String[] u : FileManager.readFile(FilePath.USER.get())) {
                if (u.length >= 13 && !u[0].equalsIgnoreCase(id) && u[6].equalsIgnoreCase(email.trim())) {
                    JOptionPane.showMessageDialog(this, "Email is already used by another account.", "Duplicate Email", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        if (!password.isEmpty() && !Validator.validatePassword(password)) {
            return;
        }

        if (!Validator.validateName(name, "Name")) { return; }

        if (!Validator.validateEmail(email) || !Validator.validatePhoneNum(phone)) {
            return;
        }

        boolean roleChanged = !role.equalsIgnoreCase(selectedUserRole);
        if (roleChanged) {
            // a role change deletes the old role record — block it while assignment links would be orphaned
            try {
                if (selectedUserRole.equalsIgnoreCase("Doctor")) {
                    for (String[] d : FileManager.readFile(FilePath.DOCTOR.get())) {
                        if (d.length >= 6 && d[0].equalsIgnoreCase(id) && !d[5].equals("-")) {
                            JOptionPane.showMessageDialog(this,
                                id + " is still assigned to manager " + d[5]
                                + ".\nUnassign them first before changing their role.",
                                "Role Change Not Allowed", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }
                if (selectedUserRole.equalsIgnoreCase("Medical Manager")) {
                    for (String[] d : FileManager.readFile(FilePath.DOCTOR.get())) {
                        if (d.length >= 6 && d[5].equalsIgnoreCase(id)) {
                            JOptionPane.showMessageDialog(this,
                                id + " still has doctor " + d[0]
                                + " assigned.\nUnassign the doctor(s) first before changing their role.",
                                "Role Change Not Allowed", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int rc = JOptionPane.showConfirmDialog(this,
                "Changing the role will move their role record (e.g. a Patient's address/allergies record is removed).\nContinue?",
                "Confirm Role Change", JOptionPane.YES_NO_OPTION);
            if (rc != JOptionPane.YES_OPTION) return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Save changes?", "Confirm Update", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // Blank IC = keep the stored IC; otherwise Validator shows its own error dialog
        String icNum = ICNumTF.getText().trim();
        if (!icNum.isEmpty() && !Validator.validateIcNum(icNum)) {
            return;
        }

        if (adminHandler.updateUser(id, name, icNum, gender, dob, password, email, phone, role, status, lastLogin, lastPwdChange, accountCreated)) {
            JOptionPane.showMessageDialog(this, "User " + name + " updated successfully!");
            adminHandler.logActivity(currentAdminId, "Updated user " + id + (roleChanged ? " (role changed to " + role + ")" : ""));

            // persist admin-editable extras for doctor/manager
            try {
                if (role.equalsIgnoreCase("Doctor")) {
                    Object dept = cmbDocDept.getSelectedItem();
                    adminHandler.updateDoctorExtras(id,
                        adminHandler.getDepartmentIdByName(dept == null ? "-" : dept.toString()),
                        txtQuals.getText().trim());
                } else if (role.equalsIgnoreCase("Medical Manager")) {
                    adminHandler.updateManagerExtras(id, txtQuals.getText().trim());
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "User saved, but extras failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

            // access level changes: Super Admin enforced again inside the handler, Admin-role users only
            if (role.equalsIgnoreCase("Admin") && isSuperAdmin && cmbAccessLevel.isVisible()
                && cmbAccessLevel.getSelectedItem() != null
                && !id.equalsIgnoreCase(currentAdminId)) {
                try {
                    adminHandler.updateAdminAccessLevel(currentAdminId, id, cmbAccessLevel.getSelectedItem().toString());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "User saved, but access level failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            clearUserForm();
            loadUsersTable();
            refreshDashboardMetrics();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateUserBtnActionPerformed

    private void AddUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddUserBtnActionPerformed
        String name = UserFulNameTF.getText().trim().toUpperCase();
        String icNum = ICNumTF.getText().trim();
        String role = RoleCB.getSelectedItem().toString();
        String phone = UserContactTF.getText().trim();
        String email = UserEmailTF.getText().trim();
        String password = new String(UserPasswordTF.getPassword()).trim();

        boolean registerUser;
        try {
            registerUser = RegisterHandler.registerUser(name, icNum, role, phone, email, password, "", "");
            if (registerUser) {
                adminHandler.logActivity(currentAdminId, "Registered new user: " + name + " (" + role + ")");
                // find the new user's generated ID via their unique IC, then save admin-input extras
                try {
                    String newId = null;
                    String formattedIc = TextFormatter.formatIcNum(icNum);
                    for (String[] u : FileManager.readFile(FilePath.USER.get())) {
                        if (u.length >= 13 && u[3].equals(formattedIc)) { newId = u[0]; break; }
                    }
                    if (newId != null) {
                        if (role.equalsIgnoreCase("Doctor")) {
                            Object dept = cmbDocDept.getSelectedItem();
                            adminHandler.updateDoctorExtras(newId,
                                adminHandler.getDepartmentIdByName(dept == null ? "-" : dept.toString()),
                                txtQuals.getText().trim());
                        } else if (role.equalsIgnoreCase("Medical Manager")) {
                            adminHandler.updateManagerExtras(newId, txtQuals.getText().trim());
                        } else if (role.equalsIgnoreCase("Admin")) {
                            adminHandler.updateAdminAccessLevel(newId, "Standard Admin");
                        }
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "User saved, but extras failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                clearUserForm();
                loadUsersTable();
                refreshDashboardMetrics();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_AddUserBtnActionPerformed

    private void UserEmailTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserEmailTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserEmailTFActionPerformed

    private void ICNumTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ICNumTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ICNumTFActionPerformed

    private void UserStatusTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserStatusTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserStatusTFActionPerformed

    private void UserPasswordTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserPasswordTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserPasswordTFActionPerformed

    private void UserContactTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserContactTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserContactTFActionPerformed

    private void RoleCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RoleCBActionPerformed
        String role = RoleCB.getSelectedItem().toString();
        boolean isDoctor = role.equalsIgnoreCase("Doctor");
        boolean isManager = role.equalsIgnoreCase("Medical Manager");
        boolean isAdmin = role.equalsIgnoreCase("Admin");
        cmbDocDept.setVisible(isDoctor);
        jLabelDept.setVisible(isDoctor);
        txtQuals.setVisible(isDoctor || isManager);
        jLabelQuals.setVisible(isDoctor || isManager);
        cmbAccessLevel.setVisible(isAdmin);
        jLabelAccess.setVisible(isAdmin);
    }//GEN-LAST:event_RoleCBActionPerformed

    private void UserFulNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserFulNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserFulNameTFActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        FlatLightLaf.setup();
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            try {
                new AdminFrame("AD123").setVisible(true);
            } catch (IOException ex) {
                System.getLogger(AdminFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });
    }
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel ActiveDoctorsLbl;
    private javax.swing.JLabel ActiveDoctorsLbl1;
    private javax.swing.JLabel ActiveDoctorsLbl2;
    private javax.swing.JLabel ActiveDoctorsValueLbl;
    private javax.swing.JTable ActivityLogTbl;
    private javax.swing.JButton AddFinanceBtn;
    private javax.swing.JButton AddNewUserBtn;
    private javax.swing.JButton AddProviderBtn;
    private javax.swing.JButton AddUserBtn;
    private javax.swing.JLabel AdminAccessLevelTF;
    private javax.swing.JButton AdminCancelChangesBtn;
    private javax.swing.JButton AdminChangePasswordBtn;
    private javax.swing.JTextField AdminEmailTF;
    private javax.swing.JLabel AdminIdTF;
    private javax.swing.JTextField AdminNameTF;
    private javax.swing.JTextField AdminPhoneTF;
    private javax.swing.JButton AdminUpdateProfileBtn;
    private javax.swing.JTextField AssetCapacityTF;
    private javax.swing.JButton AssetClearFormBtn;
    private javax.swing.JComboBox<String> AssetDeptCB;
    private javax.swing.JTextField AssetDeptCurrentTF;
    private javax.swing.JTextField AssetIdTF;
    private javax.swing.JTextField AssetLocationTF;
    private javax.swing.JLabel AssetManagementNav;
    private javax.swing.JTextField AssetNameTF;
    private javax.swing.JComboBox<String> AssetStatusCB;
    private javax.swing.JComboBox<String> AssetTypeCB;
    private javax.swing.JTable AssetsTbl;
    private javax.swing.JButton AssignDoctorBtn;
    private javax.swing.JButton AssignDoctorToManagerBtn;
    private javax.swing.JTextField AssignmentIdTF;
    private javax.swing.JLabel AvailableAssetsLbl;
    private javax.swing.JLabel AvailableAssetsValueLbl;
    private javax.swing.JLabel BillingNav;
    private javax.swing.JButton CancelChangePwdBtn;
    private javax.swing.JButton ClearFormBtn;
    private javax.swing.JButton ClearFormProviderBtn;
    private javax.swing.JTextField ConsultationFeeTF;
    private javax.swing.JTextField ContactTF;
    private javax.swing.JTextField CoverageTypeTF;
    private javax.swing.JButton DeactivateBtn;
    private javax.swing.JButton DeleteAssetBtn;
    private javax.swing.JButton DeleteUserBtn;
    private javax.swing.JButton DoctorAssignmentClearFormBtn;
    private javax.swing.JTextField DoctorAssignmentDateTF;
    private javax.swing.JLabel DoctorAssignmentNav;
    private javax.swing.JTable DoctorAssignmentTbl;
    private javax.swing.JLabel ExpensesValueLbl;
    private javax.swing.JTextField FinanceAmountTF;
    private javax.swing.JComboBox<String> FinanceCategoryCB;
    private javax.swing.JTextField FinanceDescTF;
    private javax.swing.JComboBox<String> FinanceTypeCB;
    private javax.swing.JButton GenerateInvoiceBtn;
    private javax.swing.JButton GenerateInvoiceTF;
    private javax.swing.JTextField ICNumTF;
    private javax.swing.JLabel IncomeValueLbl;
    private javax.swing.JTable InsuranceProvidersTbl;
    private javax.swing.JButton LabAddBtn;
    private javax.swing.JButton LabClearBtn;
    private javax.swing.JTextField LabDateTF;
    private javax.swing.JButton LabDeleteBtn;
    private javax.swing.JTextField LabDoctorTF;
    private javax.swing.JTextField LabIdTF;
    private javax.swing.JTextField LabPatientTF;
    private javax.swing.JTextField LabRemarkTF;
    private javax.swing.JLabel LabReportNav;
    private javax.swing.JButton LabSaveBtn;
    private javax.swing.JComboBox<String> LabStatusCB;
    private javax.swing.JButton LabUploadBtn;
    private javax.swing.JLabel NewPassword;
    private javax.swing.JPasswordField NewPasswordPF;
    private javax.swing.JLabel OldPassword;
    private javax.swing.JPasswordField OldPasswordPF;
    private javax.swing.JLabel PendingLabRequestsLbl;
    private javax.swing.JLabel PendingLabRequestsValueLbl;
    private javax.swing.JLabel PhotoLbl;
    private javax.swing.JLabel ProfileNav;
    private javax.swing.JTextField ProviderIDTF;
    private javax.swing.JTextField ProviderNameTF;
    private javax.swing.JButton RegisterNewUserBtn;
    private javax.swing.JButton ReleaseAssetBtn;
    private javax.swing.JButton RemoveProviderBtn;
    private javax.swing.JComboBox<String> RoleCB;
    private javax.swing.JComboBox<String> RoleFilterTxt;
    private javax.swing.JButton SaveChangePwdBtn;
    private javax.swing.JScrollPane ScrollActivityLog;
    private javax.swing.JTextField SearchTxt;
    private javax.swing.JComboBox<String> SelectDoctorCB;
    private javax.swing.JComboBox<String> SelectManagerCB;
    private javax.swing.JLabel TotalUsersLbl;
    private javax.swing.JLabel TotalUsersValueLbl;
    private javax.swing.JButton UnassignBtn;
    private javax.swing.JButton UpdateConsultationFeeBtn;
    private javax.swing.JButton UpdateProviderBtn;
    private javax.swing.JButton UpdateUserBtn;
    private javax.swing.JButton UploadPhotoBtn;
    private javax.swing.JTextField UserContactTF;
    private javax.swing.JTextField UserEmailTF;
    private javax.swing.JTextField UserFulNameTF;
    private javax.swing.JLabel UserManagementNav;
    private javax.swing.JPasswordField UserPasswordTF;
    private javax.swing.JComboBox<String> UserStatusTF;
    private javax.swing.JTable UsersTbl;
    private javax.swing.JButton ViewInvoiceBtn;
    private javax.swing.JPanel adminProfile;
    private javax.swing.JPanel assetManagement;
    private javax.swing.JPanel billingInsurance;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JDialog change_password_dialog;
    private javax.swing.JComboBox<String> cmbAccessLevel;
    private javax.swing.JComboBox<String> cmbDocDept;
    private javax.swing.JComboBox<String> cmbLabStatus;
    private javax.swing.JLabel coverAmountLB;
    private javax.swing.JSpinner coverAmountSP;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel dashboard1;
    private javax.swing.JPanel dashboard2;
    private javax.swing.JPanel dashboard3;
    private javax.swing.JPanel dashboard4;
    private javax.swing.JPanel dashboard6;
    private javax.swing.JPanel doctorAssignment;
    private javax.swing.JButton generateInvoiceBtn;
    private javax.swing.JComboBox<String> invoiceInsuranceCB;
    private javax.swing.JComboBox<String> invoicePatientCB;
    private javax.swing.JTable invoiceRecordsTbl;
    private javax.swing.JLabel invoiceSSTLB;
    private javax.swing.JComboBox<String> invoiceStatusCB;
    private javax.swing.JTable invoiceTbl;
    private javax.swing.JLabel invoiceTotalLB;
    private javax.swing.JButton jButton11;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel146;
    private javax.swing.JLabel jLabel147;
    private javax.swing.JLabel jLabel148;
    private javax.swing.JLabel jLabel149;
    private javax.swing.JLabel jLabel150;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelAccess;
    private javax.swing.JLabel jLabelDept;
    private javax.swing.JLabel jLabelDeptCurrent;
    private javax.swing.JLabel jLabelQuals;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JPanel labReports;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_logout2;
    private javax.swing.JLabel lb_profile_acc_created;
    private javax.swing.JLabel lb_profile_acc_status;
    private javax.swing.JLabel lb_profile_last_login;
    private javax.swing.JLabel lb_profile_last_pwd_change;
    private javax.swing.JLabel lb_profile_role;
    private javax.swing.JLabel lb_working_hour1;
    private javax.swing.JLabel lb_working_hour2;
    private javax.swing.JLabel lb_working_hour3;
    private javax.swing.JLabel lb_working_hour4;
    private javax.swing.JLabel lb_working_hour5;
    private javax.swing.JLabel lblUpcomingAppointment;
    private javax.swing.JLabel lblUpcomingAppointment1;
    private javax.swing.JLabel lblUpcomingAppointment2;
    private javax.swing.JLabel lblUpcomingAppointment3;
    private javax.swing.JLabel lblUpcomingAppointment4;
    private javax.swing.JLabel lblUpcomingAppointment5;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblWelcome1;
    private javax.swing.JLabel lblWelcome2;
    private javax.swing.JLabel lblWelcome3;
    private javax.swing.JLabel lblWelcome4;
    private javax.swing.JLabel lblWelcome5;
    private javax.swing.JLabel lblWelcome9;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon2;
    private javax.swing.JPanel main_bg;
    private javax.swing.JPanel modify_shift_pane;
    private javax.swing.JPanel modify_shift_pane4;
    private javax.swing.JPanel modify_shift_pane5;
    private javax.swing.JPanel modify_shift_pane6;
    private javax.swing.JPanel modify_shift_pane7;
    private javax.swing.JPanel modify_shift_pane8;
    private javax.swing.JDialog patientInvoiceDialog;
    private javax.swing.JScrollPane profile_scrollpane;
    private javax.swing.JPanel side_nav2;
    private javax.swing.JTable tblLab;
    private javax.swing.JTextField txtQuals;
    private javax.swing.JPanel userManagement;
    private javax.swing.JDialog viewInvoiceDialog;
    // End of variables declaration//GEN-END:variables
}
