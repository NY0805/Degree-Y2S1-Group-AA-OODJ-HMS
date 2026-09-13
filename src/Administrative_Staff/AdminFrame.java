/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Administrative_Staff;

import Main.login_page;
import com.formdev.flatlaf.FlatLightLaf;
import handler.AdminHandler;
import handler.LoginHandler;
import handler.NavigationHandler;
import handler.RegisterHandler;
import handler.NavigationHandler;
import util.FilterFunction;
import util.Validator;
import java.awt.CardLayout;
import model.*;
import javax.swing.ImageIcon;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableModel;
import util.FileManager;
import handler.ProfileHandler;
import util.TextFormatter;
import java.io.File;
import handler.FinanceHandler;


/**
 *
 * @author user
 */
public class AdminFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;

    private final AdminHandler adminHandler = new AdminHandler();
    private final FilterFunction userTableFilter = new FilterFunction();
    private TableRowSorter<DefaultTableModel> usersSorter;
    
    private JLabel[] navigationLabels;
    
    private String selectedUserId; //for update user data
    
    private Admin currentAdmin;
    private String currentAdminId;

    public AdminFrame(String adminId) throws IOException {
        initComponents();
        
        this.currentAdminId = adminId;
        currentAdmin = (Admin)LoginHandler.getUserData(adminId);  //use this to load profile(eg: currentAdmin.getName())
        
        //activate navigation tab
        this.navigationLabels = new JLabel[]{HomeNav, UserManagementNav, BillingNav, DoctorAssignmentNav, AssetManagementNav, ProfileNav};
        
        //loadProfile();
        loadProfile();
        
        AdminIdTF.setEditable(false);  // profile ID is display-only
        AssignmentIdTF.setEditable(false);   // leader rule: IDs generated, never typed
        AssetIdTF.setEditable(false);
        ProviderIDTF.setEditable(false);
        DoctorAssignmentDateTF.setEditable(false);
        
        setupRoleComboBoxes();
        refreshDashboardMetrics();
        loadUsersTable();
        clearUserForm();
        
        SearchTxt.setText(""); // clear "Search" placeholder so the filter starts empty
        usersSorter = new TableRowSorter<>((DefaultTableModel) UsersTbl.getModel());
        UsersTbl.setRowSorter(usersSorter);
        userTableFilter.setSearchFilter(SearchTxt, usersSorter);
        // live search: FilterFunction no longer self-wires, so attach the listener here (team pattern from MM frame)
        SearchTxt.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void search() {
                userTableFilter.setSearchFilter(SearchTxt, usersSorter);
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { search(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { search(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { search(); }
        });
        userTableFilter.setComboFilter(RoleFilterTxt, usersSorter, "All Roles", 2); // col 2 = Role
        RoleFilterTxt.addActionListener(evt ->
            userTableFilter.setComboFilter(RoleFilterTxt, usersSorter, "All Roles", 2));
        
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/logo.png"));
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Fallback if image path is missing
        }
        
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setLocationRelativeTo(null);

        // load saved profile photo so it persists across logins
        File savedPhoto = new File("src/images/profile_" + currentAdminId + ".jpg");
        if (savedPhoto.exists()) {
            ProfileHandler.uploadProfilePic(savedPhoto.getPath(), PhotoLbl);
        }
    }
    
    private void setupRoleComboBoxes() {
        RoleCB.setModel(new DefaultComboBoxModel<>(new String[] { "Doctor", "Patient", "Admin", "Medical Manager" }));
        RoleFilterTxt.setModel(new DefaultComboBoxModel<>(new String[] { "All Roles", "Doctor", "Patient", "Admin", "Medical Manager" }));
        UserStatusTF.setModel(new DefaultComboBoxModel<>(new String[] { "Active", "Inactive" }));
        RoleFilterTxt.setEditable(false);
        FinanceTypeCB.setModel(new DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceCategoryCB.setModel(new DefaultComboBoxModel<>(FinanceHandler.INCOME_CATEGORIES));
    }

    public void refreshDashboardMetrics() {
        TotalUsersValueLbl.setText(String.valueOf(adminHandler.getTotalUserCount()));
        ActiveDoctorsValueLbl.setText(String.valueOf(adminHandler.getActiveDoctorCount()));
        PendingClaimsValueLbl.setText(String.valueOf(adminHandler.getPendingClaimsCount()));
        AvailableAssetsValueLbl.setText(String.valueOf(adminHandler.getAvailableAssetsCount()));
        
        try {
            IncomeValueLbl.setText(String.format("RM %,.2f", FinanceHandler.getTotalIncome()));
            ExpensesValueLbl.setText(String.format("RM %,.2f", FinanceHandler.getTotalExpenses()));
        } catch (IOException ex) {
            System.err.println("Finance metrics failed: " + ex.getMessage());
        }
    }

    public void loadUsersTable() {
        DefaultTableModel model = (DefaultTableModel) UsersTbl.getModel();
        model.setRowCount(0);

        for (String[] user : adminHandler.getAllUsers()) {
            if (user.length >= 13) {
                model.addRow(new Object[]{user[0], user[2], user[1], user[7], user[6], user[9]});
            }
        }
    }

    private void switchCard(String cardName) {
        CardLayout cardLayout = (CardLayout) card_layout_container.getLayout();
        cardLayout.show(card_layout_container, cardName);
    }

    // Fills the profile fields from the logged-in admin's loaded data.
    private void loadProfile() {
        AdminIdTF.setText(currentAdmin.getUserId());
        AdminNameTF.setText(currentAdmin.getName());
        AdminEmailTF.setText(currentAdmin.getEmail());
        AdminPhoneTF.setText(currentAdmin.getPhoneNum());
        AdminAccessLevelTF.setText(currentAdmin.getAccessLevel());
    }
    
    // Exports all transactions + totals to a PDF via the shared Exporter
    private void GenerateFinanceReport() {
         try {
            new FileExport.Exporter(this, "finance_report.pdf", document -> {
                new FileExport.FinanceExporter(document).createFinancePdf();
            }).createPdf();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearUserForm() {
        selectedUserId = null;
        ICNumTF.setEditable(true);
        UserFulNameTF.setText("");
        ICNumTF.setText("");
        UserContactTF.setText("");
        UserEmailTF.setText("");
        UserPasswordTF.setText("");
        RoleCB.setSelectedIndex(0);
        UserStatusTF.setSelectedIndex(0);
    }
    
   // ===== DOCTOR ASSIGNMENT =====
    private void loadAssignmentPage() {
        ArrayList<String> doctors = new ArrayList<>(), managers = new ArrayList<>();
        for (String[] u : adminHandler.getAllUsers()) {
            if ("Doctor".equalsIgnoreCase(u[1])) doctors.add(u[0] + " - " + u[2]);
            else if ("Medical Manager".equalsIgnoreCase(u[1])) managers.add(u[0] + " - " + u[2]);
        }
        SelectDoctorCB.setModel(new DefaultComboBoxModel<>(doctors.toArray(new String[0])));
        SelectManagerCB.setModel(new DefaultComboBoxModel<>(managers.toArray(new String[0])));
        DoctorAssignmentDateTF.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        loadAssignmentTable();
    }

    private void loadAssignmentTable() {
        DefaultTableModel model = (DefaultTableModel) DoctorAssignmentTbl.getModel();
        model.setRowCount(0);
        try {
            for (String[] row : adminHandler.getAllAssignments()) model.addRow(row);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ===== ASSET MANAGEMENT =====
    private void loadAssetPage() {
        AssetTypeCB.setModel(new DefaultComboBoxModel<>(new String[]{"Equipment", "Furniture", "Vehicle", "Consumable", "Other"}));
        AssetCategoryCB.setModel(new DefaultComboBoxModel<>(new String[]{"Medical", "IT", "Office", "Ward", "Other"}));
        loadAssetTable();
    }

    private void loadAssetTable() {
        DefaultTableModel model = (DefaultTableModel) AssetsTbl.getModel();
        model.setRowCount(0);
        for (String[] a : adminHandler.getAllAssets()) {
            if (a.length >= 5) model.addRow(a);
        }
    }
    
    // ===== BILLING: PROVIDERS + BASE FEE =====
    private void loadBillingPage() {
        ConsultationFeeTF.setText(adminHandler.getBaseConsultationFee());
        loadProviderTable();
    }

    private void loadProviderTable() {
        DefaultTableModel model = (DefaultTableModel) InsuranceProvidersTbl.getModel();
        model.setRowCount(0);
        for (String[] p : adminHandler.getAllProviders()) {
            if (p.length >= 4) model.addRow(p);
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
        main_bg = new javax.swing.JPanel();
        side_nav2 = new javax.swing.JPanel();
        logout_icon2 = new javax.swing.JLabel();
        lb_logout2 = new javax.swing.JLabel();
        HomeNav = new javax.swing.JLabel();
        UserManagementNav = new javax.swing.JLabel();
        DoctorAssignmentNav = new javax.swing.JLabel();
        BillingNav = new javax.swing.JLabel();
        AssetManagementNav = new javax.swing.JLabel();
        ProfileNav = new javax.swing.JLabel();
        logo_panel = new javax.swing.JPanel();
        lb_HMS = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        card_layout_container = new javax.swing.JPanel();
        dashboard = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        TotalUsersLbl = new javax.swing.JLabel();
        TotalUsersValueLbl = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        PendingClaimsLbl = new javax.swing.JLabel();
        PendingClaimsValueLbl = new javax.swing.JLabel();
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
        TriggerEmergencySurgeBtn = new javax.swing.JButton();
        jPanel17 = new javax.swing.JPanel();
        ActiveDoctorsLbl1 = new javax.swing.JLabel();
        IncomeValueLbl = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        ActiveDoctorsLbl2 = new javax.swing.JLabel();
        ExpensesValueLbl = new javax.swing.JLabel();
        userManagement = new javax.swing.JPanel();
        dashboard2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        UsersTbl = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        SearchTxt = new javax.swing.JTextField();
        RoleFilterTxt = new javax.swing.JComboBox<>();
        AddNewUserBtn = new javax.swing.JButton();
        AddUserBtn = new javax.swing.JButton();
        UpdateUserBtn = new javax.swing.JButton();
        DeactivateBtn = new javax.swing.JButton();
        ClearFormBtn = new javax.swing.JButton();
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
        doctorAssignment = new javax.swing.JPanel();
        dashboard1 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblWelcome2 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        DoctorAssignmentTbl = new javax.swing.JTable();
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
        lblUpcomingAppointment3 = new javax.swing.JLabel();
        assetManagement = new javax.swing.JPanel();
        dashboard3 = new javax.swing.JPanel();
        lblUpcomingAppointment4 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        AssetsTbl = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        lblWelcome3 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        AssetIdTF = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        AssetTypeCB = new javax.swing.JComboBox<>();
        AssetNameTF = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        AssetStatusCB = new javax.swing.JComboBox<>();
        jLabel31 = new javax.swing.JLabel();
        AssetCategoryCB = new javax.swing.JComboBox<>();
        jButton11 = new javax.swing.JButton();
        ReleaseAssetBtn = new javax.swing.JButton();
        AssetTriggerEmergencySurgeBtn = new javax.swing.JButton();
        AssetClearFormBtn = new javax.swing.JButton();
        billingInsurance = new javax.swing.JPanel();
        dashboard4 = new javax.swing.JPanel();
        lblUpcomingAppointment5 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        InsuranceProvidersTbl = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        lblWelcome4 = new javax.swing.JLabel();
        lblUpcomingAppointment6 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel32 = new javax.swing.JLabel();
        ConsultationFeeTF = new javax.swing.JTextField();
        UpdateConsultationFeeBtn = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        ProviderIDTF = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        ProviderNameTF = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        ContactTF = new javax.swing.JTextField();
        CoverageTypeTF = new javax.swing.JTextField();
        jLabel44 = new javax.swing.JLabel();
        jLabel45 = new javax.swing.JLabel();
        FinanceAmountTF = new javax.swing.JTextField();
        jLabel46 = new javax.swing.JLabel();
        FinanceTypeCB = new javax.swing.JComboBox<>();
        FinanceDescTF = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        FinanceCategoryCB = new javax.swing.JComboBox<>();
        AddProviderBtn = new javax.swing.JButton();
        UpdateProviderBtn = new javax.swing.JButton();
        ClearFormProviderBtn = new javax.swing.JButton();
        RemoveProviderBtn = new javax.swing.JButton();
        GenerateInvoiceTF = new javax.swing.JButton();
        AddFinanceBtn = new javax.swing.JButton();
        adminProfile = new javax.swing.JPanel();
        dashboard5 = new javax.swing.JPanel();
        lblWelcome5 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        lblWelcome6 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel37 = new javax.swing.JLabel();
        AdminIdTF = new javax.swing.JTextField();
        AdminNameTF = new javax.swing.JTextField();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        AdminEmailTF = new javax.swing.JTextField();
        DepartmentTF = new javax.swing.JTextField();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        AdminPhoneTF = new javax.swing.JTextField();
        AdminAccessLevelTF = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        AdminChangePasswordBtn = new javax.swing.JButton();
        AdminUpdateProfileBtn = new javax.swing.JButton();
        lblWelcome7 = new javax.swing.JLabel();
        PhotoLbl = new javax.swing.JLabel();
        UploadPhotoBtn = new javax.swing.JButton();

        change_password_dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        change_password_dialog.setModal(true);
        change_password_dialog.setUndecorated(true);

        OldPassword.setText("Old Password");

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
                .addGap(89, 89, 89)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(CancelChangePwdBtn)
                        .addGap(18, 18, 18)
                        .addComponent(SaveChangePwdBtn)
                        .addGap(41, 41, 41))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(OldPassword)
                            .addComponent(NewPassword))
                        .addGap(56, 56, 56)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(NewPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(OldPasswordPF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(111, Short.MAX_VALUE))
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
                .addGap(18, 18, 18)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CancelChangePwdBtn)
                    .addComponent(SaveChangePwdBtn))
                .addGap(132, 132, 132))
        );

        javax.swing.GroupLayout change_password_dialogLayout = new javax.swing.GroupLayout(change_password_dialog.getContentPane());
        change_password_dialog.getContentPane().setLayout(change_password_dialogLayout);
        change_password_dialogLayout.setHorizontalGroup(
            change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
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
        lb_logout2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_logout2MouseClicked(evt);
            }
        });

        HomeNav.setBackground(new java.awt.Color(60, 109, 156));
        HomeNav.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        HomeNav.setForeground(new java.awt.Color(255, 255, 255));
        HomeNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        HomeNav.setText("Home");
        HomeNav.setOpaque(true);
        HomeNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                HomeNavMouseClicked(evt);
            }
        });

        UserManagementNav.setBackground(new java.awt.Color(60, 109, 156));
        UserManagementNav.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        UserManagementNav.setForeground(new java.awt.Color(255, 255, 255));
        UserManagementNav.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        UserManagementNav.setText("User Management");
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
        ProfileNav.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ProfileNavMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout side_nav2Layout = new javax.swing.GroupLayout(side_nav2);
        side_nav2.setLayout(side_nav2Layout);
        side_nav2Layout.setHorizontalGroup(
            side_nav2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(HomeNav, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(UserManagementNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(DoctorAssignmentNav, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
            .addComponent(BillingNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(AssetManagementNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, side_nav2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ProfileNav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, side_nav2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(logout_icon2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_logout2)
                .addGap(50, 50, 50))
        );
        side_nav2Layout.setVerticalGroup(
            side_nav2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_nav2Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(HomeNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(UserManagementNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(DoctorAssignmentNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(AssetManagementNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BillingNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ProfileNav, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 132, Short.MAX_VALUE)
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

        jPanel1.setPreferredSize(new java.awt.Dimension(170, 85));

        TotalUsersLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TotalUsersLbl.setForeground(new java.awt.Color(60, 109, 156));
        TotalUsersLbl.setText("Total Users");

        TotalUsersValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        TotalUsersValueLbl.setForeground(new java.awt.Color(60, 109, 156));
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
                .addContainerGap(59, Short.MAX_VALUE))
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

        PendingClaimsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        PendingClaimsLbl.setForeground(new java.awt.Color(60, 109, 156));
        PendingClaimsLbl.setText("Pending Claims");

        PendingClaimsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        PendingClaimsValueLbl.setForeground(new java.awt.Color(60, 109, 156));
        PendingClaimsValueLbl.setText("12");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(PendingClaimsValueLbl))
                    .addComponent(PendingClaimsLbl))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(PendingClaimsLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PendingClaimsValueLbl)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel3.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl.setForeground(new java.awt.Color(60, 109, 156));
        ActiveDoctorsLbl.setText("Active Doctors");

        ActiveDoctorsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsValueLbl.setForeground(new java.awt.Color(60, 109, 156));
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
                .addContainerGap(28, Short.MAX_VALUE))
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
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Timestamp", "Action / Event", "Performed By"
            }
        ));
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

        jPanel5.setPreferredSize(new java.awt.Dimension(170, 85));

        AvailableAssetsLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        AvailableAssetsLbl.setForeground(new java.awt.Color(60, 109, 156));
        AvailableAssetsLbl.setText("Available Assets");

        AvailableAssetsValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        AvailableAssetsValueLbl.setForeground(new java.awt.Color(60, 109, 156));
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
                .addContainerGap(16, Short.MAX_VALUE))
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
        RegisterNewUserBtn.addActionListener(this::RegisterNewUserBtnActionPerformed);

        AssignDoctorToManagerBtn.setText("Assign Doctor to Manager");
        AssignDoctorToManagerBtn.addActionListener(this::AssignDoctorToManagerBtnActionPerformed);

        TriggerEmergencySurgeBtn.setBackground(new java.awt.Color(255, 153, 153));
        TriggerEmergencySurgeBtn.setText("Trigger Emergency Surge");
        TriggerEmergencySurgeBtn.addActionListener(this::TriggerEmergencySurgeBtnActionPerformed);

        jPanel17.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl1.setForeground(new java.awt.Color(60, 109, 156));
        ActiveDoctorsLbl1.setText("Total Income");

        IncomeValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        IncomeValueLbl.setForeground(new java.awt.Color(60, 109, 156));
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
                .addContainerGap(42, Short.MAX_VALUE))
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

        jPanel18.setPreferredSize(new java.awt.Dimension(170, 85));

        ActiveDoctorsLbl2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ActiveDoctorsLbl2.setForeground(new java.awt.Color(60, 109, 156));
        ActiveDoctorsLbl2.setText("Total Expenses");

        ExpensesValueLbl.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ExpensesValueLbl.setForeground(new java.awt.Color(60, 109, 156));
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
                .addContainerGap(27, Short.MAX_VALUE))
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

        javax.swing.GroupLayout dashboardLayout = new javax.swing.GroupLayout(dashboard);
        dashboard.setLayout(dashboardLayout);
        dashboardLayout.setHorizontalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblWelcome1, javax.swing.GroupLayout.PREFERRED_SIZE, 405, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(dashboardLayout.createSequentialGroup()
                                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(lblUpcomingAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(35, 35, 35)
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(RegisterNewUserBtn)
                                    .addComponent(AssignDoctorToManagerBtn)
                                    .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(lblUpcomingAppointment2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(TriggerEmergencySurgeBtn, javax.swing.GroupLayout.Alignment.LEADING)))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(ScrollActivityLog, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(dashboardLayout.createSequentialGroup()
                            .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblUpcomingAppointment1, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(dashboardLayout.createSequentialGroup()
                                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(250, 250, 250)))))
        );
        dashboardLayout.setVerticalGroup(
            dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblWelcome1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addComponent(lblUpcomingAppointment1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(dashboardLayout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(14, 14, 14)
                        .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(dashboardLayout.createSequentialGroup()
                        .addComponent(lblUpcomingAppointment2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(TriggerEmergencySurgeBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(AssignDoctorToManagerBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(RegisterNewUserBtn)))
                .addGap(18, 18, 18)
                .addComponent(lblUpcomingAppointment)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ScrollActivityLog, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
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
        AddNewUserBtn.addActionListener(this::AddNewUserBtnActionPerformed);

        AddUserBtn.setText("Add User");
        AddUserBtn.addActionListener(this::AddUserBtnActionPerformed);

        UpdateUserBtn.setText("Update User");
        UpdateUserBtn.addActionListener(this::UpdateUserBtnActionPerformed);

        DeactivateBtn.setText("Deactivate");
        DeactivateBtn.addActionListener(this::DeactivateBtnActionPerformed);

        ClearFormBtn.setText("Clear Form");
        ClearFormBtn.addActionListener(this::ClearFormBtnActionPerformed);

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setText("Full Name");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel19.setText("Role");

        UserFulNameTF.addActionListener(this::UserFulNameTFActionPerformed);

        RoleCB.addActionListener(this::RoleCBActionPerformed);

        UserContactTF.addActionListener(this::UserContactTFActionPerformed);

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setText("Email");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel21.setText("Contact");

        UserPasswordTF.addActionListener(this::UserPasswordTFActionPerformed);

        jLabel22.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel22.setText("Password");

        jLabel23.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel23.setText("Status");

        UserStatusTF.addActionListener(this::UserStatusTFActionPerformed);

        jLabel43.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel43.setText("IC Number");

        ICNumTF.addActionListener(this::ICNumTFActionPerformed);

        UserEmailTF.addActionListener(this::UserEmailTFActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(29, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel22)
                            .addComponent(jLabel21)
                            .addComponent(jLabel23))
                        .addGap(53, 53, 53)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(UserPasswordTF)
                            .addComponent(UserStatusTF, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(UserContactTF, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(25, 25, 25))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel20)
                                .addComponent(jLabel18)
                                .addComponent(jLabel19))
                            .addComponent(jLabel43))
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGap(44, 44, 44)
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(ICNumTF)
                                    .addComponent(UserFulNameTF)
                                    .addComponent(RoleCB, 0, 218, Short.MAX_VALUE)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addGap(45, 45, 45)
                                .addComponent(UserEmailTF, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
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
                .addGap(62, 62, 62))
        );

        javax.swing.GroupLayout dashboard2Layout = new javax.swing.GroupLayout(dashboard2);
        dashboard2.setLayout(dashboard2Layout);
        dashboard2Layout.setHorizontalGroup(
            dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard2Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard2Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(56, 56, 56)
                        .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AddUserBtn)
                            .addComponent(UpdateUserBtn)
                            .addComponent(DeactivateBtn)
                            .addComponent(ClearFormBtn)))
                    .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 749, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(dashboard2Layout.createSequentialGroup()
                            .addComponent(SearchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(RoleFilterTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(AddNewUserBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        dashboard2Layout.setVerticalGroup(
            dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard2Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(SearchTxt, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AddNewUserBtn, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                    .addComponent(RoleFilterTxt, javax.swing.GroupLayout.Alignment.LEADING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(dashboard2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard2Layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addComponent(AddUserBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(UpdateUserBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(DeactivateBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ClearFormBtn))
                    .addGroup(dashboard2Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(64, Short.MAX_VALUE))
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
                .addContainerGap(544, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome2, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        DoctorAssignmentTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Assign ID", "Doctor ID", "Doctor Name", "Manager ID", "Manager Name", "Date Assigned"
            }
        ));
        DoctorAssignmentTbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                DoctorAssignmentTblMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(DoctorAssignmentTbl);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Assignment ID");

        AssignmentIdTF.setText("Asgn ID");
        AssignmentIdTF.addActionListener(this::AssignmentIdTFActionPerformed);

        jLabel24.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel24.setText("Select Doctor");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel25.setText("Select Manager");

        SelectManagerCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        SelectManagerCB.addActionListener(this::SelectManagerCBActionPerformed);

        DoctorAssignmentDateTF.setText("Date");
        DoctorAssignmentDateTF.addActionListener(this::DoctorAssignmentDateTFActionPerformed);

        jLabel26.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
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
        AssignDoctorBtn.addActionListener(this::AssignDoctorBtnActionPerformed);

        DoctorAssignmentClearFormBtn.setText("Clear Form");
        DoctorAssignmentClearFormBtn.addActionListener(this::DoctorAssignmentClearFormBtnActionPerformed);

        lblUpcomingAppointment3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment3.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment3.setText("Doctors & Managers");

        javax.swing.GroupLayout dashboard1Layout = new javax.swing.GroupLayout(dashboard1);
        dashboard1.setLayout(dashboard1Layout);
        dashboard1Layout.setHorizontalGroup(
            dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboard1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(dashboard1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard1Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AssignDoctorBtn)
                            .addComponent(DoctorAssignmentClearFormBtn)))
                    .addComponent(lblUpcomingAppointment3, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 739, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboard1Layout.setVerticalGroup(
            dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard1Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(lblUpcomingAppointment3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(dashboard1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(dashboard1Layout.createSequentialGroup()
                        .addComponent(AssignDoctorBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(DoctorAssignmentClearFormBtn)))
                .addContainerGap(157, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout doctorAssignmentLayout = new javax.swing.GroupLayout(doctorAssignment);
        doctorAssignment.setLayout(doctorAssignmentLayout);
        doctorAssignmentLayout.setHorizontalGroup(
            doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
            .addGroup(doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(doctorAssignmentLayout.createSequentialGroup()
                    .addGap(0, 6, Short.MAX_VALUE)
                    .addComponent(dashboard1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 6, Short.MAX_VALUE)))
        );
        doctorAssignmentLayout.setVerticalGroup(
            doctorAssignmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 620, Short.MAX_VALUE)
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
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Asset ID", "Asset Name", "Type", "Category", "Status"
            }
        ));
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

        jLabel27.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel27.setText("Asset ID");

        AssetIdTF.setText("Asgn ID");
        AssetIdTF.addActionListener(this::AssetIdTFActionPerformed);

        jLabel28.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel28.setText("Asset Name");

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel29.setText("Type");

        AssetTypeCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        AssetTypeCB.addActionListener(this::AssetTypeCBActionPerformed);

        AssetNameTF.setText("Name");
        AssetNameTF.addActionListener(this::AssetNameTFActionPerformed);

        jLabel30.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel30.setText("Category");

        AssetStatusCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Available", "Allocated", "Maintenance" }));
        AssetStatusCB.addActionListener(this::AssetStatusCBActionPerformed);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel31.setText("Status");

        AssetCategoryCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        AssetCategoryCB.addActionListener(this::AssetCategoryCBActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel30)
                    .addComponent(jLabel27)
                    .addComponent(jLabel28)
                    .addComponent(jLabel29)
                    .addComponent(jLabel31))
                .addGap(50, 50, 50)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(AssetIdTF)
                    .addComponent(AssetTypeCB, 0, 218, Short.MAX_VALUE)
                    .addComponent(AssetNameTF)
                    .addComponent(AssetStatusCB, 0, 218, Short.MAX_VALUE)
                    .addComponent(AssetCategoryCB, 0, 218, Short.MAX_VALUE))
                .addContainerGap(48, Short.MAX_VALUE))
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
                    .addComponent(jLabel30)
                    .addComponent(AssetCategoryCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel31)
                    .addComponent(AssetStatusCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jButton11.setText("Allocate Asset");
        jButton11.addActionListener(this::jButton11ActionPerformed);

        ReleaseAssetBtn.setText("Release Asset");
        ReleaseAssetBtn.addActionListener(this::ReleaseAssetBtnActionPerformed);

        AssetTriggerEmergencySurgeBtn.setBackground(new java.awt.Color(255, 153, 153));
        AssetTriggerEmergencySurgeBtn.setText("Trigger Emergency Surge");
        AssetTriggerEmergencySurgeBtn.addActionListener(this::AssetTriggerEmergencySurgeBtnActionPerformed);

        AssetClearFormBtn.setText("Clear Form");
        AssetClearFormBtn.addActionListener(this::AssetClearFormBtnActionPerformed);

        javax.swing.GroupLayout dashboard3Layout = new javax.swing.GroupLayout(dashboard3);
        dashboard3.setLayout(dashboard3Layout);
        dashboard3Layout.setHorizontalGroup(
            dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard3Layout.createSequentialGroup()
                .addGroup(dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard3Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblUpcomingAppointment4, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(dashboard3Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton11)
                            .addComponent(ReleaseAssetBtn)
                            .addComponent(AssetTriggerEmergencySurgeBtn)
                            .addComponent(AssetClearFormBtn))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboard3Layout.setVerticalGroup(
            dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard3Layout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(lblUpcomingAppointment4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(dashboard3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard3Layout.createSequentialGroup()
                        .addComponent(jButton11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(ReleaseAssetBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(AssetTriggerEmergencySurgeBtn)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(AssetClearFormBtn))
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(194, Short.MAX_VALUE))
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
            .addGap(0, 676, Short.MAX_VALUE)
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
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Provider ID", "Name", "Contact", "Coverage Type"
            }
        ));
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome4, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        lblUpcomingAppointment6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment6.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment6.setText("Base Consultation Fee");

        jPanel12.setPreferredSize(new java.awt.Dimension(170, 85));

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(60, 109, 156));
        jLabel32.setText("Current Base Fee (RM): ");

        ConsultationFeeTF.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        ConsultationFeeTF.setForeground(new java.awt.Color(60, 109, 156));
        ConsultationFeeTF.setText("-");
        ConsultationFeeTF.addActionListener(this::ConsultationFeeTFActionPerformed);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel32)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(ConsultationFeeTF, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ConsultationFeeTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        UpdateConsultationFeeBtn.setText("Update Fee");
        UpdateConsultationFeeBtn.addActionListener(this::UpdateConsultationFeeBtnActionPerformed);

        jLabel33.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel33.setText("Provider ID");

        ProviderIDTF.setText("Asgn ID");
        ProviderIDTF.addActionListener(this::ProviderIDTFActionPerformed);

        jLabel34.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel34.setText("Provider Name");

        jLabel35.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel35.setText("Contact");

        ProviderNameTF.setText("Name");
        ProviderNameTF.addActionListener(this::ProviderNameTFActionPerformed);

        jLabel36.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel36.setText("Coverage Type");

        ContactTF.setText("-");
        ContactTF.addActionListener(this::ContactTFActionPerformed);

        CoverageTypeTF.setText("Name");
        CoverageTypeTF.addActionListener(this::CoverageTypeTFActionPerformed);

        jLabel44.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel44.setText("Finance Type");

        jLabel45.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel45.setText("Finance Desc");

        FinanceAmountTF.addActionListener(this::FinanceAmountTFActionPerformed);

        jLabel46.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel46.setText("Amount");

        FinanceTypeCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceTypeCB.addActionListener(this::FinanceTypeCBActionPerformed);

        FinanceDescTF.addActionListener(this::FinanceDescTFActionPerformed);

        jLabel47.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel47.setText("Category");

        FinanceCategoryCB.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Income", "Expense" }));
        FinanceCategoryCB.addActionListener(this::FinanceCategoryCBActionPerformed);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel36)
                    .addComponent(jLabel33)
                    .addComponent(jLabel34)
                    .addComponent(jLabel35))
                .addGap(50, 50, 50)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(ProviderIDTF)
                    .addComponent(ProviderNameTF)
                    .addComponent(ContactTF, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(CoverageTypeTF, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addComponent(jLabel44)
                        .addGap(50, 50, 50)
                        .addComponent(FinanceTypeCB, 0, 205, Short.MAX_VALUE))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel45)
                            .addComponent(jLabel46)
                            .addComponent(jLabel47))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(FinanceCategoryCB, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(FinanceAmountTF)
                            .addComponent(FinanceDescTF))))
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel33)
                    .addComponent(ProviderIDTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel44)
                    .addComponent(FinanceTypeCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(ProviderNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel47)
                    .addComponent(FinanceCategoryCB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel35)
                            .addComponent(ContactTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel36)
                            .addComponent(CoverageTypeTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel45)
                            .addComponent(FinanceDescTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel46)
                            .addComponent(FinanceAmountTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        AddProviderBtn.setText("Add Provider");
        AddProviderBtn.addActionListener(this::AddProviderBtnActionPerformed);

        UpdateProviderBtn.setText("Update");
        UpdateProviderBtn.addActionListener(this::UpdateProviderBtnActionPerformed);

        ClearFormProviderBtn.setText("Clear Form");
        ClearFormProviderBtn.addActionListener(this::ClearFormProviderBtnActionPerformed);

        RemoveProviderBtn.setText("Remove Provider");
        RemoveProviderBtn.addActionListener(this::RemoveProviderBtnActionPerformed);

        GenerateInvoiceTF.setText("Generate Invoice");
        GenerateInvoiceTF.addActionListener(this::GenerateInvoiceTFActionPerformed);

        AddFinanceBtn.setText("Record Transaction");
        AddFinanceBtn.addActionListener(this::AddFinanceBtnActionPerformed);

        javax.swing.GroupLayout dashboard4Layout = new javax.swing.GroupLayout(dashboard4);
        dashboard4.setLayout(dashboard4Layout);
        dashboard4Layout.setHorizontalGroup(
            dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard4Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard4Layout.createSequentialGroup()
                        .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(UpdateConsultationFeeBtn)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(dashboard4Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboard4Layout.createSequentialGroup()
                                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(53, Short.MAX_VALUE))
                            .addGroup(dashboard4Layout.createSequentialGroup()
                                .addComponent(AddProviderBtn)
                                .addGap(18, 18, 18)
                                .addComponent(UpdateProviderBtn)
                                .addGap(18, 18, 18)
                                .addComponent(RemoveProviderBtn)
                                .addGap(18, 18, 18)
                                .addComponent(ClearFormProviderBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(AddFinanceBtn)
                                .addGap(62, 62, 62))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboard4Layout.createSequentialGroup()
                        .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(dashboard4Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 733, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, dashboard4Layout.createSequentialGroup()
                                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblUpcomingAppointment6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblUpcomingAppointment5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(GenerateInvoiceTF)))
                        .addGap(36, 36, 36))))
        );
        dashboard4Layout.setVerticalGroup(
            dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard4Layout.createSequentialGroup()
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(lblUpcomingAppointment6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(UpdateConsultationFeeBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUpcomingAppointment5)
                    .addComponent(GenerateInvoiceTF))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboard4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AddProviderBtn)
                    .addComponent(UpdateProviderBtn)
                    .addComponent(RemoveProviderBtn)
                    .addComponent(ClearFormProviderBtn)
                    .addComponent(AddFinanceBtn))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout billingInsuranceLayout = new javax.swing.GroupLayout(billingInsurance);
        billingInsurance.setLayout(billingInsuranceLayout);
        billingInsuranceLayout.setHorizontalGroup(
            billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 827, Short.MAX_VALUE)
            .addGroup(billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(billingInsuranceLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        billingInsuranceLayout.setVerticalGroup(
            billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 625, Short.MAX_VALUE)
            .addGroup(billingInsuranceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(billingInsuranceLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        card_layout_container.add(billingInsurance, "billingInsurance");

        adminProfile.setBackground(new java.awt.Color(202, 219, 231));

        dashboard5.setBackground(new java.awt.Color(202, 219, 231));

        lblWelcome5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome5.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome5.setText("Security Settings");

        lblWelcome6.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome6.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome6.setText("Admin Profile Settings");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblWelcome6)
                .addContainerGap(544, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblWelcome6, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel37.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel37.setText("User ID:");

        AdminIdTF.setText("ID");
        AdminIdTF.addActionListener(this::AdminIdTFActionPerformed);

        AdminNameTF.setText("Name");
        AdminNameTF.addActionListener(this::AdminNameTFActionPerformed);

        jLabel38.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel38.setText("Full Name:");

        jLabel39.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel39.setText("Email:");

        AdminEmailTF.setText("-");
        AdminEmailTF.addActionListener(this::AdminEmailTFActionPerformed);

        DepartmentTF.setText("-");
        DepartmentTF.addActionListener(this::DepartmentTFActionPerformed);

        jLabel40.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel40.setText("Phone:");

        jLabel41.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel41.setText("Department:");

        AdminPhoneTF.setText("-");
        AdminPhoneTF.addActionListener(this::AdminPhoneTFActionPerformed);

        AdminAccessLevelTF.setText("Super Admin");
        AdminAccessLevelTF.addActionListener(this::AdminAccessLevelTFActionPerformed);

        jLabel42.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel42.setText("Access Level:");

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel15Layout.createSequentialGroup()
                                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel37)
                                    .addComponent(jLabel38)
                                    .addComponent(jLabel39)
                                    .addComponent(jLabel40))
                                .addGap(50, 50, 50)
                                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(AdminIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(AdminPhoneTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(AdminEmailTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(AdminNameTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addGap(85, 85, 85)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel42)
                            .addComponent(jLabel41))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(DepartmentTF, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(AdminAccessLevelTF, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(265, 265, 265))
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel37)
                    .addComponent(AdminIdTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AdminNameTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel38))
                .addGap(18, 18, 18)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AdminEmailTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel39))
                .addGap(18, 18, 18)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(AdminPhoneTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DepartmentTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel41))
                .addGap(18, 18, 18)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(AdminAccessLevelTF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        AdminChangePasswordBtn.setText("Change Password");
        AdminChangePasswordBtn.addActionListener(this::AdminChangePasswordBtnActionPerformed);

        AdminUpdateProfileBtn.setText("Update Profile Details");
        AdminUpdateProfileBtn.addActionListener(this::AdminUpdateProfileBtnActionPerformed);

        lblWelcome7.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblWelcome7.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome7.setText("Admin Profile Details");

        PhotoLbl.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        PhotoLbl.setForeground(new java.awt.Color(13, 59, 102));
        PhotoLbl.setMaximumSize(new java.awt.Dimension(133, 133));
        PhotoLbl.setMinimumSize(new java.awt.Dimension(133, 133));
        PhotoLbl.setPreferredSize(new java.awt.Dimension(133, 133));

        UploadPhotoBtn.setText("Upload Photo");
        UploadPhotoBtn.addActionListener(this::UploadPhotoBtnActionPerformed);

        javax.swing.GroupLayout dashboard5Layout = new javax.swing.GroupLayout(dashboard5);
        dashboard5.setLayout(dashboard5Layout);
        dashboard5Layout.setHorizontalGroup(
            dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dashboard5Layout.createSequentialGroup()
                .addGroup(dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard5Layout.createSequentialGroup()
                        .addGap(73, 73, 73)
                        .addComponent(PhotoLbl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dashboard5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(UploadPhotoBtn)
                        .addGap(32, 32, 32)))
                .addGroup(dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWelcome5)
                    .addGroup(dashboard5Layout.createSequentialGroup()
                        .addComponent(AdminChangePasswordBtn)
                        .addGap(18, 18, 18)
                        .addComponent(AdminUpdateProfileBtn))
                    .addComponent(lblWelcome7)
                    .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dashboard5Layout.setVerticalGroup(
            dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboard5Layout.createSequentialGroup()
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboard5Layout.createSequentialGroup()
                        .addComponent(lblWelcome7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(dashboard5Layout.createSequentialGroup()
                        .addComponent(PhotoLbl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(UploadPhotoBtn)))
                .addGap(18, 18, 18)
                .addComponent(lblWelcome5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboard5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(AdminUpdateProfileBtn)
                    .addComponent(AdminChangePasswordBtn))
                .addContainerGap(95, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout adminProfileLayout = new javax.swing.GroupLayout(adminProfile);
        adminProfile.setLayout(adminProfileLayout);
        adminProfileLayout.setHorizontalGroup(
            adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 830, Short.MAX_VALUE)
            .addGroup(adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(adminProfileLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        adminProfileLayout.setVerticalGroup(
            adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 620, Short.MAX_VALUE)
            .addGroup(adminProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(adminProfileLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(dashboard5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        card_layout_container.add(adminProfile, "adminProfile");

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
            .addGroup(layout.createSequentialGroup()
                .addComponent(main_bg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ProfileNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ProfileNavMouseClicked
        NavigationHandler.activeLabel(ProfileNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("adminProfile");
        NavigationHandler.activeLabel(ProfileNav, navigationLabels);
    }//GEN-LAST:event_ProfileNavMouseClicked

    private void AssetManagementNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AssetManagementNavMouseClicked
        NavigationHandler.activeLabel(AssetManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("assetManagement");

        NavigationHandler.activeLabel(AssetManagementNav, navigationLabels);

        loadAssetPage();
    }//GEN-LAST:event_AssetManagementNavMouseClicked

    private void BillingNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BillingNavMouseClicked
        NavigationHandler.activeLabel(BillingNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("billingInsurance");

        NavigationHandler.activeLabel(BillingNav, navigationLabels);

        loadBillingPage();
    }//GEN-LAST:event_BillingNavMouseClicked

    private void DoctorAssignmentNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_DoctorAssignmentNavMouseClicked
        NavigationHandler.activeLabel(DoctorAssignmentNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("doctorAssignment");

        NavigationHandler.activeLabel(DoctorAssignmentNav, navigationLabels);

        loadAssignmentPage();
    }//GEN-LAST:event_DoctorAssignmentNavMouseClicked

    private void UserManagementNavMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UserManagementNavMouseClicked
        NavigationHandler.activeLabel(UserManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("userManagement");
        NavigationHandler.activeLabel(UserManagementNav, navigationLabels);
    }//GEN-LAST:event_UserManagementNavMouseClicked

<<<<<<< HEAD
    private void HomeNavMouseClicked(java.awt.event.MouseEvent evt) {                                     
    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {                                     

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {                                     

        NavigationHandler.activeLabel(jLabel1, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("dashboard");
        NavigationHandler.activeLabel(HomeNav, navigationLabels);
    }                                    

    private void RegisterNewUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RegisterNewUserBtnActionPerformed
        NavigationHandler.activeLabel(UserManagementNav, jLabel1, UserManagementNav,
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("userManagement");
    }//GEN-LAST:event_RegisterNewUserBtnActionPerformed

    private void AddNewUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddNewUserBtnActionPerformed
        clearUserForm();
        UserFulNameTF.requestFocus();
    }//GEN-LAST:event_AddNewUserBtnActionPerformed

    private void UsersTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersTblMouseClicked
        int row = UsersTbl.getSelectedRow();
        if (row != -1) {
            selectedUserId = UsersTbl.getValueAt(row, 0).toString();
            UserFulNameTF.setText(UsersTbl.getValueAt(row, 1).toString());
            RoleCB.setSelectedItem(UsersTbl.getValueAt(row, 2).toString());
            UserContactTF.setText(UsersTbl.getValueAt(row, 3).toString());
            UserEmailTF.setText(UsersTbl.getValueAt(row, 4).toString());
            UserStatusTF.setSelectedItem(UsersTbl.getValueAt(row, 5).toString());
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
        }
    }//GEN-LAST:event_UsersTblMouseClicked

    private void ClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClearFormBtnActionPerformed
        clearUserForm();
    }//GEN-LAST:event_ClearFormBtnActionPerformed

    private void AddUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddUserBtnActionPerformed
        String name = UserFulNameTF.getText().trim().toUpperCase();
        String icNum = ICNumTF.getText().trim();
        String role = RoleCB.getSelectedItem().toString();
        String phone = UserContactTF.getText().trim();
        String email = UserEmailTF.getText().trim();
        String password = new String(UserPasswordTF.getPassword()).trim();
        
        boolean registerUser;
        try {
            registerUser = RegisterHandler.registerUser(name, icNum, role, phone, email, password, "-", "-");
            if (registerUser) {
                clearUserForm();
                loadUsersTable();
                refreshDashboardMetrics();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_AddUserBtnActionPerformed

    private void UpdateUserBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateUserBtnActionPerformed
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

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!Validator.validateEmail(email) || !Validator.validatePhoneNum(phone)) {
            return;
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
            clearUserForm();
            loadUsersTable();
            refreshDashboardMetrics();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateUserBtnActionPerformed

    private void DeactivateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeactivateBtnActionPerformed
        String uId = selectedUserId;
        if (uId == null || uId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user to deactivate.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Set user '" + uId + "' to INACTIVE?", "Confirm Deactivate", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (adminHandler.setUserStatus(uId, "Inactive")) {
            JOptionPane.showMessageDialog(this, "User deactivated.");
            clearUserForm();
            loadUsersTable();
            refreshDashboardMetrics();
        } else {
            JOptionPane.showMessageDialog(this, "User ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_DeactivateBtnActionPerformed

    private void lb_logout2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_logout2MouseClicked

        int logout = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
        if (logout == JOptionPane.YES_OPTION) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Main.login_page login = new Main.login_page();
            login.setVisible(true);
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
                DoctorAssignmentNav, AssetManagementNav, BillingNav, ProfileNav);
        switchCard("doctorAssignment");
        loadAssignmentPage();
    }//GEN-LAST:event_AssignDoctorToManagerBtnActionPerformed

    private void TriggerEmergencySurgeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TriggerEmergencySurgeBtnActionPerformed
        JOptionPane.showMessageDialog(this, "Emergency Surge Alert triggered across system!", "Emergency Surge", JOptionPane.WARNING_MESSAGE);
    }//GEN-LAST:event_TriggerEmergencySurgeBtnActionPerformed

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
            String assignId = adminHandler.assignDoctor(doctorId, managerId);
            if (assignId == null) {
                JOptionPane.showMessageDialog(this, "Doctor or manager not found (or wrong role).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Doctor assigned! Assign ID: " + assignId);
            loadAssignmentTable();
            DoctorAssignmentClearFormBtnActionPerformed(evt);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AssignDoctorBtnActionPerformed

    private void DoctorAssignmentClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DoctorAssignmentClearFormBtnActionPerformed
        AssignmentIdTF.setText("");
        if (SelectDoctorCB.getItemCount() > 0) SelectDoctorCB.setSelectedIndex(0);
        if (SelectManagerCB.getItemCount() > 0) SelectManagerCB.setSelectedIndex(0);
        DoctorAssignmentDateTF.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }//GEN-LAST:event_DoctorAssignmentClearFormBtnActionPerformed

    private void DoctorAssignmentTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_DoctorAssignmentTblMouseClicked
        int row = DoctorAssignmentTbl.getSelectedRow();
        if (row != -1) {
            AssignmentIdTF.setText(DoctorAssignmentTbl.getValueAt(row, 0).toString());
            SelectDoctorCB.setSelectedItem(DoctorAssignmentTbl.getValueAt(row, 1) + " - " + DoctorAssignmentTbl.getValueAt(row, 2));
            SelectManagerCB.setSelectedItem(DoctorAssignmentTbl.getValueAt(row, 3) + " - " + DoctorAssignmentTbl.getValueAt(row, 4));
            DoctorAssignmentDateTF.setText(DoctorAssignmentTbl.getValueAt(row, 5).toString());
        }
    }//GEN-LAST:event_DoctorAssignmentTblMouseClicked

    private void ActivityLogTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ActivityLogTblMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_ActivityLogTblMouseClicked

    private void AssetStatusCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetStatusCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetStatusCBActionPerformed

    private void AssetsTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AssetsTblMouseClicked
        int row = AssetsTbl.getSelectedRow();
        if (row != -1) {
            AssetIdTF.setText(AssetsTbl.getValueAt(row, 0).toString());
            AssetNameTF.setText(AssetsTbl.getValueAt(row, 1).toString());
            AssetTypeCB.setSelectedItem(AssetsTbl.getValueAt(row, 2).toString());
            AssetCategoryCB.setSelectedItem(AssetsTbl.getValueAt(row, 3).toString());
            AssetStatusCB.setSelectedItem(AssetsTbl.getValueAt(row, 4).toString());
        }
    }//GEN-LAST:event_AssetsTblMouseClicked

    private void AddProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddProviderBtnActionPerformed
        String name = ProviderNameTF.getText().trim();
        String contact = ContactTF.getText().trim();
        String coverage = CoverageTypeTF.getText().trim();
        if (name.isEmpty() || contact.isEmpty() || coverage.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All provider fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String providerId = adminHandler.generateProviderId();
            adminHandler.saveProvider(providerId, name, contact, coverage);
            JOptionPane.showMessageDialog(this, "Provider added as " + providerId + "!");
            ClearFormProviderBtnActionPerformed(evt);
            loadProviderTable();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AddProviderBtnActionPerformed

    private void UpdateProviderBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateProviderBtnActionPerformed
        String id = ProviderIDTF.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a provider row first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            adminHandler.saveProvider(id, ProviderNameTF.getText().trim(), ContactTF.getText().trim(), CoverageTypeTF.getText().trim());
            JOptionPane.showMessageDialog(this, "Provider updated.");
            loadProviderTable();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateProviderBtnActionPerformed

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
    }//GEN-LAST:event_ClearFormProviderBtnActionPerformed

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
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UpdateConsultationFeeBtnActionPerformed

    private void InsuranceProvidersTblMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_InsuranceProvidersTblMouseClicked
        int row = InsuranceProvidersTbl.getSelectedRow();
        if (row != -1) {
            ProviderIDTF.setText(InsuranceProvidersTbl.getValueAt(row, 0).toString());
            ProviderNameTF.setText(InsuranceProvidersTbl.getValueAt(row, 1).toString());
            ContactTF.setText(InsuranceProvidersTbl.getValueAt(row, 2).toString());
            CoverageTypeTF.setText(InsuranceProvidersTbl.getValueAt(row, 3).toString());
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

    private void ConsultationFeeTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ConsultationFeeTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ConsultationFeeTFActionPerformed

    private void GenerateInvoiceTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GenerateInvoiceTFActionPerformed
        GenerateFinanceReport();
    }//GEN-LAST:event_GenerateInvoiceTFActionPerformed

    private void AdminIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AdminIdTFActionPerformed

    private void AdminNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AdminNameTFActionPerformed

    private void AdminEmailTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminEmailTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AdminEmailTFActionPerformed

    private void AdminPhoneTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminPhoneTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AdminPhoneTFActionPerformed

    private void DepartmentTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DepartmentTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DepartmentTFActionPerformed

    private void AdminAccessLevelTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminAccessLevelTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AdminAccessLevelTFActionPerformed

    private void AdminChangePasswordBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminChangePasswordBtnActionPerformed
        OldPasswordPF.setText("");   // clear any leftover text before showing
        NewPasswordPF.setText("");
        change_password_dialog.pack();
        change_password_dialog.setLocationRelativeTo(adminProfile);
        change_password_dialog.setVisible(true);
    }//GEN-LAST:event_AdminChangePasswordBtnActionPerformed
    
    private void AdminUpdateProfileBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AdminUpdateProfileBtnActionPerformed
        String name = AdminNameTF.getText().trim();
        String email = AdminEmailTF.getText().trim();
        String phone = AdminPhoneTF.getText().trim();

        if (!Validator.validateName(name, "Name") || !Validator.validateEmail(email) || !Validator.validatePhoneNum(phone)) {
            return; // Validator shows its own error dialog
        }

        try {
            ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
            for (String[] user : users) {
                if (user.length >= 13 && user[0].equals(currentAdminId)) {
                    user[2] = name.toUpperCase();
                    user[6] = email.trim();
                    user[7] = TextFormatter.finalPhoneNum(phone);
                    FileManager.updateData(true, currentAdminId, User.getUserHeader(), user, FilePath.USER.get(), null, null);
                    break;
                }
            }
            ArrayList<String[]> admins = FileManager.readFile(FilePath.ADMIN.get());
            for (String[] admin : admins) {
                if (admin.length >= 3 && admin[0].equals(currentAdminId)) {
                    admin[1] = name.toUpperCase();
                    FileManager.updateData(true, currentAdminId, Admin.getAdminHeader(), admin, FilePath.ADMIN.get(), "Profile updated successfully!", null);
                    break;
                }
            }
            // re-load the in-memory object from file so it matches what we just saved
            currentAdmin = (Admin) LoginHandler.getUserData(currentAdminId);
            loadProfile();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AdminUpdateProfileBtnActionPerformed

    private void AssetIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetIdTFActionPerformed

    private void AssetNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetNameTFActionPerformed

    private void AssetTypeCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetTypeCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetTypeCBActionPerformed

    private void AssetCategoryCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetCategoryCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssetCategoryCBActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        String name = AssetNameTF.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Asset Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String assetId = AssetIdTF.getText().trim();
            if (assetId.isEmpty()) assetId = adminHandler.generateAssetId(); // leader rule: ID generated in save
            adminHandler.saveAsset(assetId, name,
                    AssetTypeCB.getSelectedItem().toString(),
                    AssetCategoryCB.getSelectedItem().toString(),
                    AssetStatusCB.getSelectedItem().toString());
            JOptionPane.showMessageDialog(this, "Asset saved as " + assetId + "!");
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
        int confirm = JOptionPane.showConfirmDialog(this, "Release asset " + id + " (status -> Available)?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (adminHandler.setAssetStatus(id, "Available")) {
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

    private void AssetTriggerEmergencySurgeBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetTriggerEmergencySurgeBtnActionPerformed
        JOptionPane.showMessageDialog(this,
            "Emergency Surge Alert triggered across system!",
            "Emergency Surge", JOptionPane.WARNING_MESSAGE);
    }//GEN-LAST:event_AssetTriggerEmergencySurgeBtnActionPerformed

    private void AssetClearFormBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssetClearFormBtnActionPerformed
        AssetIdTF.setText("");
        AssetNameTF.setText("");
        if (AssetTypeCB.getItemCount() > 0) AssetTypeCB.setSelectedIndex(0);
        if (AssetCategoryCB.getItemCount() > 0) AssetCategoryCB.setSelectedIndex(0);
        if (AssetStatusCB.getItemCount() > 0) AssetStatusCB.setSelectedIndex(0);
    }//GEN-LAST:event_AssetClearFormBtnActionPerformed

    private void AssignmentIdTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssignmentIdTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AssignmentIdTFActionPerformed

    private void SelectDoctorCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SelectDoctorCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SelectDoctorCBActionPerformed

    private void SelectManagerCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SelectManagerCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SelectManagerCBActionPerformed

    private void DoctorAssignmentDateTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DoctorAssignmentDateTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DoctorAssignmentDateTFActionPerformed

    private void UserFulNameTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserFulNameTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserFulNameTFActionPerformed

    private void ICNumTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ICNumTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ICNumTFActionPerformed

    private void RoleCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RoleCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RoleCBActionPerformed

    private void UserEmailTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserEmailTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserEmailTFActionPerformed

    private void UserContactTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserContactTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserContactTFActionPerformed

    private void UserPasswordTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserPasswordTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserPasswordTFActionPerformed

    private void UserStatusTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserStatusTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UserStatusTFActionPerformed

    private void SearchTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SearchTxtActionPerformed

    private void RoleFilterTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RoleFilterTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RoleFilterTxtActionPerformed

    private void UploadPhotoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UploadPhotoBtnActionPerformed
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            File dest = new File("src/images/profile_" + currentAdminId + ".jpg");
            java.nio.file.Files.copy(chooser.getSelectedFile().toPath(), dest.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            ProfileHandler.uploadProfilePic(dest.getPath(), PhotoLbl);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save image.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_UploadPhotoBtnActionPerformed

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
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_SaveChangePwdBtnActionPerformed

    private void CancelChangePwdBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CancelChangePwdBtnActionPerformed
        change_password_dialog.dispose();
        OldPasswordPF.setText("");
        NewPasswordPF.setText("");
    }//GEN-LAST:event_CancelChangePwdBtnActionPerformed

    private void FinanceAmountTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceAmountTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceAmountTFActionPerformed

    private void FinanceTypeCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceTypeCBActionPerformed
        String[] options = FinanceTypeCB.getSelectedItem().toString().equalsIgnoreCase("Income")
                ? new String[]{"Consultation Fee", "Medication Fee", "Insurance Claim", "Donation", "Other Income"}
                : new String[]{"Staff Salary", "Medication Supply", "Asset Purchase", "Equipment Maintenance", "Utilities", "Other Expense"};
        FinanceCategoryCB.setModel(new DefaultComboBoxModel<>(options));
    }//GEN-LAST:event_FinanceTypeCBActionPerformed

    private void FinanceDescTFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceDescTFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceDescTFActionPerformed

    private void AddFinanceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddFinanceBtnActionPerformed
        String type = FinanceTypeCB.getSelectedItem().toString();
        String category = FinanceCategoryCB.getSelectedItem().toString();
        String desc = FinanceDescTF.getText().trim();
        String amount = FinanceAmountTF.getText().trim();
        try {
            if (FinanceHandler.addFinanceRecord(type, category, desc, amount, currentAdminId)) {
                FinanceDescTF.setText("");
                FinanceAmountTF.setText("");
                refreshDashboardMetrics();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_AddFinanceBtnActionPerformed

    private void FinanceCategoryCBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FinanceCategoryCBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_FinanceCategoryCBActionPerformed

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
    private javax.swing.JTextField AdminAccessLevelTF;
    private javax.swing.JButton AdminChangePasswordBtn;
    private javax.swing.JTextField AdminEmailTF;
    private javax.swing.JTextField AdminIdTF;
    private javax.swing.JTextField AdminNameTF;
    private javax.swing.JTextField AdminPhoneTF;
    private javax.swing.JButton AdminUpdateProfileBtn;
    private javax.swing.JComboBox<String> AssetCategoryCB;
    private javax.swing.JButton AssetClearFormBtn;
    private javax.swing.JTextField AssetIdTF;
    private javax.swing.JLabel AssetManagementNav;
    private javax.swing.JTextField AssetNameTF;
    private javax.swing.JComboBox<String> AssetStatusCB;
    private javax.swing.JButton AssetTriggerEmergencySurgeBtn;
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
    private javax.swing.JTextField DepartmentTF;
    private javax.swing.JButton DoctorAssignmentClearFormBtn;
    private javax.swing.JTextField DoctorAssignmentDateTF;
    private javax.swing.JLabel DoctorAssignmentNav;
    private javax.swing.JTable DoctorAssignmentTbl;
    private javax.swing.JLabel ExpensesValueLbl;
    private javax.swing.JTextField FinanceAmountTF;
    private javax.swing.JComboBox<String> FinanceCategoryCB;
    private javax.swing.JTextField FinanceDescTF;
    private javax.swing.JComboBox<String> FinanceTypeCB;
    private javax.swing.JButton GenerateInvoiceTF;
    private javax.swing.JLabel HomeNav;
    private javax.swing.JTextField ICNumTF;
    private javax.swing.JLabel IncomeValueLbl;
    private javax.swing.JTable InsuranceProvidersTbl;
    private javax.swing.JLabel NewPassword;
    private javax.swing.JPasswordField NewPasswordPF;
    private javax.swing.JLabel OldPassword;
    private javax.swing.JPasswordField OldPasswordPF;
    private javax.swing.JLabel PendingClaimsLbl;
    private javax.swing.JLabel PendingClaimsValueLbl;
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
    private javax.swing.JButton TriggerEmergencySurgeBtn;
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
    private javax.swing.JPanel adminProfile;
    private javax.swing.JPanel assetManagement;
    private javax.swing.JPanel billingInsurance;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JDialog change_password_dialog;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel dashboard1;
    private javax.swing.JPanel dashboard2;
    private javax.swing.JPanel dashboard3;
    private javax.swing.JPanel dashboard4;
    private javax.swing.JPanel dashboard5;
    private javax.swing.JPanel doctorAssignment;
    private javax.swing.JButton jButton11;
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
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel9;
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
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_logout2;
    private javax.swing.JLabel lblUpcomingAppointment;
    private javax.swing.JLabel lblUpcomingAppointment1;
    private javax.swing.JLabel lblUpcomingAppointment2;
    private javax.swing.JLabel lblUpcomingAppointment3;
    private javax.swing.JLabel lblUpcomingAppointment4;
    private javax.swing.JLabel lblUpcomingAppointment5;
    private javax.swing.JLabel lblUpcomingAppointment6;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblWelcome1;
    private javax.swing.JLabel lblWelcome2;
    private javax.swing.JLabel lblWelcome3;
    private javax.swing.JLabel lblWelcome4;
    private javax.swing.JLabel lblWelcome5;
    private javax.swing.JLabel lblWelcome6;
    private javax.swing.JLabel lblWelcome7;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon2;
    private javax.swing.JPanel main_bg;
    private javax.swing.JPanel side_nav2;
    private javax.swing.JPanel userManagement;
    // End of variables declaration//GEN-END:variables
}
