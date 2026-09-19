/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;

import com.formdev.flatlaf.FlatLightLaf;
import handler.LoginHandler;
import handler.RegisterHandler;
import java.io.IOException;
import java.time.LocalDateTime;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import model.User;
import util.Validator;

/**
 *
 * @author user
 */
public class login_page extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(login_page.class.getName());
    private boolean showPassword = false;
    private ImageIcon showPwdIcon = new ImageIcon("src/images/show_pwd.png");
    private ImageIcon hidePwdIcon = new ImageIcon("src/images/hide_pwd.png");
    
    public login_page() {
        initComponents();
                
        setLocationRelativeTo(null); // set the window to center
        updateVisibility();
        
        //press Enter to login / register
        tf_l_pwd.addActionListener(e -> {
            btn_login.doClick();
        });
        
        tf_r_pwd.addActionListener(e -> {
            btn_register.doClick();
        });
        
        //clear textfield when switch tab
        tp_login_register.addChangeListener(e -> {
            clearTextField();
        });
        
    }

    private void updateVisibility() {
        if (btn_role_patient.isSelected()) {
            lb_l_empid.setVisible(false);
            tf_l_empid.setVisible(false);
            
            lb_l_email.setVisible(true);
            tf_l_email.setVisible(true);
            lb_no_acc_statement.setVisible(true);
            lb_register_link.setVisible(true);
                        
        } else if (btn_role_staff.isSelected()) {
            lb_l_empid.setVisible(true);
            tf_l_empid.setVisible(true);
            
            lb_l_email.setVisible(false);
            tf_l_email.setVisible(false);
            lb_no_acc_statement.setVisible(false);
            lb_register_link.setVisible(false);
        }
        clearTextField();
    }
    
    private void clearTextField() {
        tf_l_empid.setText("");
        tf_l_email.setText("");
        tf_l_pwd.setText("");
        
        tf_name.setText("");
        tf_ic.setText("");
        tf_r_email.setText("");
        tf_phone.setText("");
        tf_emer_phone.setText("");
        tf_address.setText("");
        tf_r_pwd.setText("");
    }
    
    public void selectRole(String role) {
        if (role.equals("patient")) {
            btn_role_patient.setSelected(true);
        } else if (role.equals("staff")) {
            btn_role_staff.setSelected(true);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        role_selection = new javax.swing.ButtonGroup();
        loginBackgroundPanel = new GUI.loginBackgroundPanel();
        tp_login_register = new javax.swing.JTabbedPane();
        pn_login = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        btn_login = new javax.swing.JButton();
        tf_l_empid = new javax.swing.JTextField();
        tf_l_email = new javax.swing.JTextField();
        tf_l_pwd = new javax.swing.JPasswordField();
        lb_l_empid = new javax.swing.JLabel();
        lb_l_email = new javax.swing.JLabel();
        lb_l_pwd = new javax.swing.JLabel();
        lb_title_hms = new javax.swing.JLabel();
        lb_welcome = new javax.swing.JLabel();
        lb_no_acc_statement = new javax.swing.JLabel();
        lb_register_link = new javax.swing.JLabel();
        lb_login_pwd_icon = new javax.swing.JLabel();
        pn_register = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        lb_name = new javax.swing.JLabel();
        lb_ic = new javax.swing.JLabel();
        lb_r_email = new javax.swing.JLabel();
        lb_phone = new javax.swing.JLabel();
        lb_emer_phone = new javax.swing.JLabel();
        lb_address = new javax.swing.JLabel();
        lb_r_pwd = new javax.swing.JLabel();
        btn_register = new javax.swing.JButton();
        tf_name = new javax.swing.JTextField();
        tf_ic = new javax.swing.JTextField();
        tf_r_email = new javax.swing.JTextField();
        tf_phone = new javax.swing.JTextField();
        tf_emer_phone = new javax.swing.JTextField();
        tf_address = new javax.swing.JTextField();
        tf_r_pwd = new javax.swing.JPasswordField();
        lb_register_pwd_icon = new javax.swing.JLabel();
        btn_role_patient = new javax.swing.JRadioButton();
        btn_role_staff = new javax.swing.JRadioButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png")).getImage()
        );
        setLocation(new java.awt.Point(380, 140));
        setResizable(false);
        setSize(new java.awt.Dimension(950, 550));

        loginBackgroundPanel.setPreferredSize(new java.awt.Dimension(950, 550));

        tp_login_register.setBackground(new java.awt.Color(0, 102, 102));
        tp_login_register.setForeground(new java.awt.Color(255, 255, 255));
        tp_login_register.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tp_login_register.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        pn_login.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel2.setBackground(new java.awt.Color(195, 229, 221));

        btn_login.setBackground(new java.awt.Color(0, 102, 102));
        btn_login.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        btn_login.setForeground(new java.awt.Color(255, 255, 255));
        btn_login.setText("LOGIN");
        btn_login.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_login.addActionListener(this::btn_loginActionPerformed);

        tf_l_empid.setBackground(new java.awt.Color(255, 255, 255));
        tf_l_empid.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_l_email.setBackground(new java.awt.Color(255, 255, 255));
        tf_l_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_l_email.setMaximumSize(new java.awt.Dimension(64, 31));

        tf_l_pwd.setBackground(new java.awt.Color(255, 255, 255));
        tf_l_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_l_empid.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_l_empid.setForeground(new java.awt.Color(0, 0, 0));
        lb_l_empid.setText("EMP ID");

        lb_l_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_l_email.setForeground(new java.awt.Color(0, 0, 0));
        lb_l_email.setText("Email");

        lb_l_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_l_pwd.setForeground(new java.awt.Color(0, 0, 0));
        lb_l_pwd.setText("Password");

        lb_title_hms.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lb_title_hms.setForeground(new java.awt.Color(0, 0, 0));
        lb_title_hms.setText("Hospital Management System");

        lb_welcome.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lb_welcome.setForeground(new java.awt.Color(0, 0, 0));
        lb_welcome.setText("Welcome to");

        lb_no_acc_statement.setForeground(new java.awt.Color(102, 102, 102));
        lb_no_acc_statement.setText("Don't have an account?");

        lb_register_link.setForeground(new java.awt.Color(0, 0, 255));
        lb_register_link.setText("Register");
        lb_register_link.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_register_link.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_register_linkMouseClicked(evt);
            }
        });

        lb_login_pwd_icon.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_login_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_login_pwd_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hide_pwd.png"))); // NOI18N
        lb_login_pwd_icon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_login_pwd_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_login_pwd_iconMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(59, 59, 59)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(120, 120, 120)
                                .addComponent(lb_welcome))
                            .addComponent(lb_title_hms)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(95, 95, 95)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGap(23, 23, 23)
                                        .addComponent(btn_login, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                        .addComponent(lb_no_acc_statement)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lb_register_link))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(lb_l_email, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lb_l_empid, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lb_l_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(30, 30, 30)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(tf_l_empid, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(tf_l_email, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(tf_l_pwd, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_login_pwd_icon)))))
                .addContainerGap(54, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(lb_welcome)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_title_hms)
                .addGap(37, 37, 37)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tf_l_empid, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_l_empid))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tf_l_email, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_l_email))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lb_l_pwd)
                        .addComponent(tf_l_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_login_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(btn_login)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_no_acc_statement)
                    .addComponent(lb_register_link))
                .addContainerGap())
        );

        pn_login.setViewportView(jPanel2);

        tp_login_register.addTab("Login", pn_login);

        pn_register.setBackground(new java.awt.Color(195, 229, 221));
        pn_register.setHorizontalScrollBar(null);

        jPanel1.setBackground(new java.awt.Color(195, 229, 221));

        lb_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_name.setForeground(new java.awt.Color(0, 0, 0));
        lb_name.setText("Name as per IC");

        lb_ic.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_ic.setForeground(new java.awt.Color(0, 0, 0));
        lb_ic.setText("IC / Passport No.");

        lb_r_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_r_email.setForeground(new java.awt.Color(0, 0, 0));
        lb_r_email.setText("Email");

        lb_phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_phone.setForeground(new java.awt.Color(0, 0, 0));
        lb_phone.setText("Phone No.");

        lb_emer_phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_emer_phone.setForeground(new java.awt.Color(0, 0, 0));
        lb_emer_phone.setText("Emergency Phone");

        lb_address.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_address.setForeground(new java.awt.Color(0, 0, 0));
        lb_address.setText("Address");

        lb_r_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_r_pwd.setForeground(new java.awt.Color(0, 0, 0));
        lb_r_pwd.setText("Password");

        btn_register.setBackground(new java.awt.Color(0, 102, 102));
        btn_register.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btn_register.setForeground(new java.awt.Color(255, 255, 255));
        btn_register.setText("Register");
        btn_register.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_register.addActionListener(this::btn_registerActionPerformed);

        tf_name.setBackground(new java.awt.Color(255, 255, 255));
        tf_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_ic.setBackground(new java.awt.Color(255, 255, 255));
        tf_ic.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_r_email.setBackground(new java.awt.Color(255, 255, 255));
        tf_r_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_phone.setBackground(new java.awt.Color(255, 255, 255));
        tf_phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_emer_phone.setBackground(new java.awt.Color(255, 255, 255));
        tf_emer_phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_address.setBackground(new java.awt.Color(255, 255, 255));
        tf_address.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tf_r_pwd.setBackground(new java.awt.Color(255, 255, 255));
        tf_r_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lb_register_pwd_icon.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_register_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_register_pwd_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hide_pwd.png"))); // NOI18N
        lb_register_pwd_icon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_register_pwd_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_register_pwd_iconMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lb_name, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lb_ic, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(tf_ic, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                            .addComponent(tf_name, javax.swing.GroupLayout.Alignment.LEADING)))
                    .addComponent(lb_r_email, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lb_r_pwd)
                        .addGap(77, 77, 77)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(tf_r_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_register_pwd_icon))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(btn_register))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lb_address, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addComponent(tf_address, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(tf_r_email, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lb_phone, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lb_emer_phone))
                            .addGap(24, 24, 24)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(tf_emer_phone, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                                .addComponent(tf_phone)))))
                .addContainerGap(43, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_name)
                    .addComponent(tf_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_ic)
                    .addComponent(tf_ic, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tf_r_email, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_r_email))
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lb_phone)
                    .addComponent(tf_phone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tf_emer_phone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_emer_phone))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(lb_address))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(tf_address, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(tf_r_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lb_r_pwd))
                    .addComponent(lb_register_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(btn_register)
                .addGap(34, 34, 34))
        );

        pn_register.setViewportView(jPanel1);

        tp_login_register.addTab("Register", pn_register);

        role_selection.add(btn_role_patient);
        btn_role_patient.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btn_role_patient.setForeground(new java.awt.Color(255, 255, 255));
        btn_role_patient.setSelected(true);
        btn_role_patient.setText("Patient");
        btn_role_patient.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_role_patient.setDoubleBuffered(true);
        btn_role_patient.setIconTextGap(10);
        btn_role_patient.setPreferredSize(new java.awt.Dimension(104, 37));
        btn_role_patient.addItemListener(this::btn_role_patientItemStateChanged);

        role_selection.add(btn_role_staff);
        btn_role_staff.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        btn_role_staff.setForeground(new java.awt.Color(255, 255, 255));
        btn_role_staff.setText("Staff");
        btn_role_staff.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_role_staff.setDoubleBuffered(true);
        btn_role_staff.setIconTextGap(10);
        btn_role_staff.addItemListener(this::btn_role_staffItemStateChanged);

        loginBackgroundPanel.setLayer(tp_login_register, javax.swing.JLayeredPane.DEFAULT_LAYER);
        loginBackgroundPanel.setLayer(btn_role_patient, javax.swing.JLayeredPane.DEFAULT_LAYER);
        loginBackgroundPanel.setLayer(btn_role_staff, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout loginBackgroundPanelLayout = new javax.swing.GroupLayout(loginBackgroundPanel);
        loginBackgroundPanel.setLayout(loginBackgroundPanelLayout);
        loginBackgroundPanelLayout.setHorizontalGroup(
            loginBackgroundPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, loginBackgroundPanelLayout.createSequentialGroup()
                .addContainerGap(869, Short.MAX_VALUE)
                .addComponent(btn_role_patient, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(44, 44, 44))
            .addGroup(loginBackgroundPanelLayout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addComponent(tp_login_register, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(loginBackgroundPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, loginBackgroundPanelLayout.createSequentialGroup()
                    .addContainerGap(792, Short.MAX_VALUE)
                    .addComponent(btn_role_staff, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(43, 43, 43)))
        );
        loginBackgroundPanelLayout.setVerticalGroup(
            loginBackgroundPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(loginBackgroundPanelLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(btn_role_patient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(tp_login_register, javax.swing.GroupLayout.PREFERRED_SIZE, 399, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(95, Short.MAX_VALUE))
            .addGroup(loginBackgroundPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(loginBackgroundPanelLayout.createSequentialGroup()
                    .addGap(75, 75, 75)
                    .addComponent(btn_role_staff)
                    .addContainerGap(438, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(loginBackgroundPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1028, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(loginBackgroundPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lb_register_linkMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_register_linkMouseClicked
        tp_login_register.setSelectedIndex(1);
    }//GEN-LAST:event_lb_register_linkMouseClicked

    private void btn_role_patientItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_btn_role_patientItemStateChanged
        updateVisibility();
        
        int index = tp_login_register.indexOfComponent(pn_register);
        if (index == -1) { //-1 means the tab not found
            tp_login_register.addTab("Register", pn_register);
        }
    }//GEN-LAST:event_btn_role_patientItemStateChanged

    private void btn_loginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_loginActionPerformed
        String email = tf_l_email.getText();
        String password = new String(tf_l_pwd.getPassword());
        String empId = tf_l_empid.getText();        

        
        if (!Validator.validatePassword(password)) {
            return;
        }
        
        try{
            if(btn_role_patient.isSelected()){
                if (!Validator.validateEmail(email)) {
                    return;
                }
                
                String patientId = LoginHandler.loginPatient(email, password);
                
                if (patientId == null) {
                    JOptionPane.showMessageDialog(this, "User is not registered. Please register.");
                    tp_login_register.setSelectedComponent(pn_register);
                    tf_l_email.setText("");
                    tf_l_pwd.setText("");
                    tf_l_email.requestFocus();
                } else if (patientId.equals("Invalid password")) {
                    JOptionPane.showMessageDialog(this, "Invalid email or password. Please try again.");
                    tf_l_email.setText("");
                    tf_l_pwd.setText("");
                    tf_l_email.requestFocus();
                } else {
                    LoginHandler.updateLastLogin(patientId);
                    JOptionPane.showMessageDialog(this, "Login successful!");
                    
                    PatientFrame patientFrame = new PatientFrame(patientId);
                    patientFrame.setVisible(true);
                    dispose();
                }
                
            }else if(btn_role_staff.isSelected()){
                
                //check input is null or not
                if (empId == null || empId.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Employee ID cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String staffId = LoginHandler.loginStaff(empId, password);
                
                //check return id is null or not
                if(staffId != null){
                    
                    String role = LoginHandler.getUserRole(staffId);
                    User staff = LoginHandler.getUserData(staffId);
                    staff.setLastLogin(LocalDateTime.now());
                    
                    if(role.equals("Doctor")){
                        LoginHandler.updateLastLogin(staffId);
                        JOptionPane.showMessageDialog(this, "Login successful!");
                        DoctorFrame doctorFrame = new DoctorFrame(staffId);
                        doctorFrame.setVisible(true);
                        dispose();
    
                    }else if(role.equals("Admin")){
                        LoginHandler.updateLastLogin(staffId);
                        JOptionPane.showMessageDialog(this, "Login successful!");                        
                        AdminFrame adminFrame = new AdminFrame(staffId);
                        adminFrame.setVisible(true);
                        dispose();
                        
                    }else if(role.equals("Medical Manager")){
                        LoginHandler.updateLastLogin(staffId);
                        JOptionPane.showMessageDialog(this, "Login successful!");                        
                        MedicalManagerFrame medicalManagerFrame = new MedicalManagerFrame(staffId);
                        medicalManagerFrame.setVisible(true);
                        dispose();
                    }
                }else{
                    JOptionPane.showMessageDialog(this, "Invalid ID or password. Please try again.");
                    tf_l_email.setText("");
                    tf_l_empid.setText("");
                    tf_l_pwd.setText("");
                    tf_l_empid.requestFocus();
                }
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btn_loginActionPerformed

    private void btn_role_staffItemStateChanged(java.awt.event.ItemEvent evt) {                                                
        updateVisibility();
        
        int index = tp_login_register.indexOfComponent(pn_register);
        if (index != -1) {
            tp_login_register.removeTabAt(index);
        }
    }
    
    private void btn_registerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_registerActionPerformed
        String name = tf_name.getText();
        String icNum = tf_ic.getText();
        String email = tf_r_email.getText();
        String phoneNum = tf_phone.getText();
        String emergencyNum = tf_emer_phone.getText();
        String address = tf_address.getText();
        String password = new String(tf_r_pwd.getPassword());
        
        try{
            boolean successRegisterPatient = RegisterHandler.registerUser(name, icNum, "Patient", phoneNum, email, password, emergencyNum, address);
            
            if (!successRegisterPatient) {
                return;
            }
            tf_name.setText("");
            tf_ic.setText("");
            tf_r_email.setText("");
            tf_phone.setText(""); 
            tf_emer_phone.setText("");
            tf_address.setText("");
            tf_r_pwd.setText("");

            tp_login_register.setSelectedComponent(pn_login);
            
        }catch(IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_registerActionPerformed

    private void lb_login_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_login_pwd_iconMouseClicked
        if (showPassword) {
            tf_l_pwd.setEchoChar('•');
            lb_login_pwd_icon.setIcon(hidePwdIcon);
            showPassword = false;
        } else {
            tf_l_pwd.setEchoChar((char) 0);
            lb_login_pwd_icon.setIcon(showPwdIcon);
            showPassword = true;
        }
    }//GEN-LAST:event_lb_login_pwd_iconMouseClicked

    private void lb_register_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_register_pwd_iconMouseClicked
        if (showPassword) {
            tf_r_pwd.setEchoChar('•');
            lb_register_pwd_icon.setIcon(hidePwdIcon);
            showPassword = false;
        } else {
            tf_r_pwd.setEchoChar((char) 0);
            lb_register_pwd_icon.setIcon(showPwdIcon);
            showPassword = true;
        }
    }//GEN-LAST:event_lb_register_pwd_iconMouseClicked
                                                  
    
    
    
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
        java.awt.EventQueue.invokeLater(() -> new login_page().setVisible(true));
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_login;
    private javax.swing.JButton btn_register;
    private javax.swing.JRadioButton btn_role_patient;
    private javax.swing.JRadioButton btn_role_staff;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lb_address;
    private javax.swing.JLabel lb_emer_phone;
    private javax.swing.JLabel lb_ic;
    private javax.swing.JLabel lb_l_email;
    private javax.swing.JLabel lb_l_empid;
    private javax.swing.JLabel lb_l_pwd;
    private javax.swing.JLabel lb_login_pwd_icon;
    private javax.swing.JLabel lb_name;
    private javax.swing.JLabel lb_no_acc_statement;
    private javax.swing.JLabel lb_phone;
    private javax.swing.JLabel lb_r_email;
    private javax.swing.JLabel lb_r_pwd;
    private javax.swing.JLabel lb_register_link;
    private javax.swing.JLabel lb_register_pwd_icon;
    private javax.swing.JLabel lb_title_hms;
    private javax.swing.JLabel lb_welcome;
    private GUI.loginBackgroundPanel loginBackgroundPanel;
    private javax.swing.JScrollPane pn_login;
    private javax.swing.JScrollPane pn_register;
    private javax.swing.ButtonGroup role_selection;
    private javax.swing.JTextField tf_address;
    private javax.swing.JTextField tf_emer_phone;
    private javax.swing.JTextField tf_ic;
    private javax.swing.JTextField tf_l_email;
    private javax.swing.JTextField tf_l_empid;
    private javax.swing.JPasswordField tf_l_pwd;
    private javax.swing.JTextField tf_name;
    private javax.swing.JTextField tf_phone;
    private javax.swing.JTextField tf_r_email;
    private javax.swing.JPasswordField tf_r_pwd;
    private javax.swing.JTabbedPane tp_login_register;
    // End of variables declaration//GEN-END:variables
}
