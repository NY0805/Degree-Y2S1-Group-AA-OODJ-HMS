/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Doctor;

import Main.login_page;
import Medical_Manager.MedicalManager;
import com.formdev.flatlaf.FlatLightLaf;
import handler.LoginHandler;
import handler.NavigationHandler;
import java.awt.CardLayout;
import model.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.JComboBox;
import javax.swing.DefaultCellEditor;
import javax.swing.JOptionPane;
import util.TableLoader;
import java.io.IOException;
import javax.swing.ImageIcon;
import handler.LeaveRequestHandler;
import java.util.ArrayList;
import handler.DoctorAvailabilityHandler;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import Medical_Manager.ShiftRoster;
import Patient.Patient;
import handler.ProfileHandler;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JLabel;
import util.FileManager;

/**
 *
 * @author user
 */
public class DoctorFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DoctorFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;    
    
    private JLabel[] navigationLabels;

    private Doctor currentDoctor;
    private String currentPatientId;
    private String currentPatientName;
    private String currentDoctorId;
    private LocalTime currentShiftStart;
    private LocalTime currentShiftEnd;
    private DoctorAvailabilityHandler slotHandler = new DoctorAvailabilityHandler();
    private static DoctorFrame instance;
    private CardLayout cardLayout;
    private VitalSign vitalSignPanel;
    
    public DoctorFrame(String id) throws IOException {         
        initComponents();
        
        tableAppointmentList.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            tableAppointmentListMouseClicked(evt);
        }
    });
        
        instance = this;
        cardLayout = (CardLayout) card_layout_container.getLayout();
        this.currentDoctorId = id;
        currentDoctor = (Doctor)LoginHandler.getUserData(id);
        //activate_navigation tab
        this.navigationLabels = new JLabel[]{lblAppointment, lblLabReport, lblLeaveRequest, lblProfile};
        
        //set window icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/images/logo.png"));
        setIconImage(icon.getImage());
        
        setLocationRelativeTo(null); // set the window to center
        
        
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        
        //load data to table
        TableLoader appointmentTableLoader = new TableLoader(FilePath.APPOINTMENT.get(), tableAppointmentList);
        appointmentTableLoader.loadDataToTable(null, 0, 1, 2, 3, 4, 5, 6);
        
        //status of appointment list
        String[] status = {"Pending","Completed","Cancelled"};
        
        JComboBox <String> statusComboBox = new JComboBox<>(status);
        
        tableAppointmentList
                .getColumnModel()
                .getColumn(6)
                .setCellEditor(new DefaultCellEditor(statusComboBox));
        
        //call to update appointment status
        updateAppointmentStatus();

        
        // Populate combo boxes once
        loadDoctorShift();
        loadSlotDurations();
        displayProfile();

    }
    
    //methods
    private void displayProfile() throws IOException {
        currentDoctor = (Doctor)LoginHandler.getUserData(currentDoctorId);
        
        if(currentDoctor == null){
            System.out.println("Manager not found.");
            return;
        }
        
        lblGender.setText(currentDoctor.getGender());
        lblDOB.setText(String.valueOf(currentDoctor.getDob()));
        
        //professional info
        lblDoctorID.setText(currentDoctor.getUserId());      
        tfPhoneNum.setText(currentDoctor.getPhoneNum());
        tfEmail.setText(currentDoctor.getEmail());
//        ta_biography.setText(currentDoctor.getBiography());
        lb_qualifications.setText(currentDoctor.getQualifications());
        
        //account info
//        lb_profile_role.setText(currentManager.getRole());
//        lb_profile_acc_status.setText(currentManager.getAccountStatus());
//        lb_profile_last_login.setText(currentManager.getLastLogin());
//        lb_profile_last_pwd_change.setText(currentManager.getLastPwdChange());
//        lb_profile_acc_created.setText(currentManager.getAccountCreated());
        
        //profile picture        
        File profileFolder = new File("src/images/profilePic");
        File[] files = profileFolder.listFiles();
        
        if(files == null) {
            return;
        }
        boolean found = false;
        
        for (File file : files) {
            String filename = file.getName();
            if (filename.startsWith(currentDoctorId + ".")) {
                ProfileHandler.uploadProfilePic(file.getAbsolutePath(), lblProfilePic);
                found = true;
                break;
            }
        }
        if(!found) {
            File defaultImg = new File("src/images/default_profile_pic.png");
            if(defaultImg.exists()) {
                ProfileHandler.uploadProfilePic(defaultImg.getAbsolutePath(), lblProfilePic);
            }
        }
       
    }    
        
    //update appointment status method
    private void updateAppointmentStatus(){
        DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();
        
        model.addTableModelListener(e -> {
            if(e.getColumn() == 6){
                
                int selectedRow = e.getFirstRow();
                String slotId = model.getValueAt(selectedRow, 0).toString();
                String date = model.getValueAt(selectedRow, 1).toString();
                String patientId = model.getValueAt(selectedRow, 2).toString();
                String patientName = model.getValueAt(selectedRow, 3).toString();
                String start_time = model.getValueAt(selectedRow, 4).toString();
                String end_time = model.getValueAt(selectedRow, 5).toString();
                String status = model.getValueAt(selectedRow, 6).toString();
                
                String[] appointmentData = {
                    slotId, date, patientId, patientName, start_time, end_time, status
                };
                
                try{
                    Appointment.updateAppointmentStatus(
                            slotId, 
                            appointmentData
                    );                
                }catch(IOException ex){
                    ex.printStackTrace();
                    
                    JOptionPane.showMessageDialog(
                            this,"Error "+ ex.getMessage()
                    );
                }
            }
        });
    }

    // Populate cbShiftSelection with doctor's shifts
    private void loadDoctorShift() {
        try {
            List<ShiftRoster> allShifts = slotHandler.loadAllShifts();
            String doctorName = currentDoctor.getName();

            cbShiftSelection.removeAllItems();
            for (ShiftRoster shift : allShifts) {
                if (shift.getShiftDoctorAssigned().equals(doctorName)) {
                    cbShiftSelection.addItem(shift.getShiftId() + " - " + shift.getshiftHours());
                }
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading shifts: " + ex.getMessage());
        }
    }

    // Parse the selected shift's working hours into currentShiftStart / currentShiftEnd
    private void updateSelectedShiftTimes() {
        String selectedDisplay = (String) cbShiftSelection.getSelectedItem();
        if (selectedDisplay == null) return;

        String selectedShiftId = selectedDisplay.split(" - ")[0].trim();

        try {
            List<ShiftRoster> allShifts = slotHandler.loadAllShifts();
            String doctorName = currentDoctor.getName();

            for (ShiftRoster shift : allShifts) {
                if (shift.getShiftDoctorAssigned().equals(doctorName) &&
                    shift.getShiftId().equals(selectedShiftId)) {
                    LocalTime[] times = slotHandler.parseWorkingHours(shift.getshiftHours());
                    currentShiftStart = times[0];
                    currentShiftEnd = times[1];
                    break;
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error parsing shift time: " + ex.getMessage());
        }
    }

    private void loadSlotDurations() {
        cbSlotDuration.removeAllItems();
        cbSlotDuration.addItem("15");
        cbSlotDuration.addItem("30");
    }

    private void generateSlots() {
        String selectedDisplay = (String) cbShiftSelection.getSelectedItem();
        String durationStr = (String) cbSlotDuration.getSelectedItem();

        if (selectedDisplay == null || durationStr == null) {
            JOptionPane.showMessageDialog(this, "Please select a shift and duration.");
            return;
        }

        String selectedShiftId = selectedDisplay.split(" - ")[0].trim();
        int interval = Integer.parseInt(durationStr);

        try {
            List<ShiftRoster> allShifts = slotHandler.loadAllShifts();
            String doctorName = currentDoctor.getName();
            ShiftRoster selectedShift = null;

            for (ShiftRoster shift : allShifts) {
                if (shift.getShiftDoctorAssigned().equals(doctorName) &&
                    shift.getShiftId().equals(selectedShiftId)) {
                    selectedShift = shift;
                    break;
                }
            }

            if (selectedShift == null) {
                JOptionPane.showMessageDialog(this, "Shift not found.");
                return;
            }

            if (slotHandler.slotsAlreadyExistForShift(selectedShift)) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Slots already exist for this shift. Generate again anyway?",
                    "Duplicate Warning", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
            }

            List<SlotAvailability> slots = slotHandler.createSlotAvailability(selectedShift, interval);
            slotHandler.saveSlots(slots);

            JOptionPane.showMessageDialog(this, slots.size() + " slots generated successfully!");

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    
    //To ensure all data is filled for vital signs and prescription
    private boolean allFieldsFilled(){
        DefaultTableModel vitalSignModel = (DefaultTableModel) tableVitalSigns.getModel();
        
        boolean vitalSignsLogged = vitalSignModel.getRowCount() > 0;
        boolean notesFilled = ! taConsultationNotes.getText().trim().isEmpty();
        boolean prescriptionFilled = !tfRx.getText().trim().isEmpty() || tfSig.getText().trim().isEmpty() || tfDisp.getText().trim().isEmpty() 
                || tfRf.getText().trim().isEmpty();

        return vitalSignsLogged && notesFilled && prescriptionFilled;
    }

    
        

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane5 = new javax.swing.JScrollPane();
        main_bg = new javax.swing.JPanel();
        side_nav = new javax.swing.JPanel();
        logout_icon = new javax.swing.JLabel();
        lb_logout = new javax.swing.JLabel();
        lblAppointment = new javax.swing.JLabel();
        lblLabReport = new javax.swing.JLabel();
        lblProfile = new javax.swing.JLabel();
        lblLeaveRequest = new javax.swing.JLabel();
        logo_panel = new javax.swing.JPanel();
        lb_HMS = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        card_layout_container = new javax.swing.JPanel();
        Appoinment = new javax.swing.JPanel();
        appointment_search = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tableAppointmentList = new javax.swing.JTable();
        jComboBox4 = new javax.swing.JComboBox<>();
        logVitals_notes = new javax.swing.JPanel();
        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableVitalSigns = new javax.swing.JTable();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        tfSystolic = new javax.swing.JTextField();
        tfDiastolic = new javax.swing.JTextField();
        tfTemperature = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        tfHeartRate = new javax.swing.JTextField();
        btnAddVitalSigns = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        taConsultationNotes = new javax.swing.JTextArea();
        btnSaveNotes = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        tfDisp = new javax.swing.JTextField();
        tfRx = new javax.swing.JTextField();
        tfSig = new javax.swing.JTextField();
        tfRf = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        lblPrescriptionName = new javax.swing.JLabel();
        lblPrescriptionDateTime = new javax.swing.JLabel();
        lblPatientId = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        LabReport = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        Leave_Request = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        lblDoctorName = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        jLabel23 = new javax.swing.JLabel();
        lblDoctorId = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        cbLeaveType = new javax.swing.JComboBox<>();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        txtDays = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        Profile = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        lblProfilePic = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        lblDoctorID = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jLabel81 = new javax.swing.JLabel();
        lb_qualifications = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        ta_biography = new javax.swing.JTextArea();
        jLabel88 = new javax.swing.JLabel();
        tfEmail = new javax.swing.JTextField();
        jLabel86 = new javax.swing.JLabel();
        tfPhoneNum = new javax.swing.JTextField();
        jLabel83 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel85 = new javax.swing.JLabel();
        jLabel87 = new javax.swing.JLabel();
        cbShiftSelection = new javax.swing.JComboBox<>();
        cbSlotDuration = new javax.swing.JComboBox<>();
        btnGenerateSlot = new javax.swing.JButton();
        jLabel82 = new javax.swing.JLabel();
        btn_edit_profile1 = new javax.swing.JButton();
        btn_edit_profile = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        lblDOB = new javax.swing.JLabel();
        lblGender = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png")).getImage());
        setMinimumSize(new java.awt.Dimension(1028, 620));
        setResizable(false);

        main_bg.setBackground(new java.awt.Color(202, 219, 231));
        main_bg.setMaximumSize(new java.awt.Dimension(1028, 620));
        main_bg.setMinimumSize(new java.awt.Dimension(1028, 620));
        main_bg.setPreferredSize(new java.awt.Dimension(1028, 620));

        side_nav.setBackground(new java.awt.Color(13, 59, 102));
        side_nav.setMaximumSize(new java.awt.Dimension(228, 555));
        side_nav.setMinimumSize(new java.awt.Dimension(228, 555));
        side_nav.setPreferredSize(new java.awt.Dimension(228, 555));

        logout_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logout_icon.png"))); // NOI18N
        logout_icon.setText("jLabel3");

        lb_logout.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lb_logout.setForeground(new java.awt.Color(255, 255, 255));
        lb_logout.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_logout.setText("Log Out");
        lb_logout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_logoutMouseClicked(evt);
            }
        });

        lblAppointment.setBackground(new java.awt.Color(60, 109, 156));
        lblAppointment.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblAppointment.setForeground(new java.awt.Color(255, 255, 255));
        lblAppointment.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAppointment.setText("Appointment");
        lblAppointment.setOpaque(true);
        lblAppointment.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblAppointmentMouseClicked(evt);
            }
        });

        lblLabReport.setBackground(new java.awt.Color(60, 109, 156));
        lblLabReport.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblLabReport.setForeground(new java.awt.Color(255, 255, 255));
        lblLabReport.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLabReport.setText("Lab Report");
        lblLabReport.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblLabReportMouseClicked(evt);
            }
        });

        lblProfile.setBackground(new java.awt.Color(60, 109, 156));
        lblProfile.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblProfile.setForeground(new java.awt.Color(255, 255, 255));
        lblProfile.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblProfile.setText("Profile");
        lblProfile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblProfileMouseClicked(evt);
            }
        });

        lblLeaveRequest.setBackground(new java.awt.Color(60, 109, 156));
        lblLeaveRequest.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblLeaveRequest.setForeground(new java.awt.Color(255, 255, 255));
        lblLeaveRequest.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLeaveRequest.setText("Leave Request");
        lblLeaveRequest.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblLeaveRequestMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout side_navLayout = new javax.swing.GroupLayout(side_nav);
        side_nav.setLayout(side_navLayout);
        side_navLayout.setHorizontalGroup(
            side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_navLayout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_logout)
                .addContainerGap(55, Short.MAX_VALUE))
            .addComponent(lblAppointment, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblLabReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblProfile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblLeaveRequest, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        side_navLayout.setVerticalGroup(
            side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_navLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblLabReport, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblLeaveRequest, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 266, Short.MAX_VALUE)
                .addGroup(side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_logout)
                    .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30))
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

        Appoinment.setBackground(new java.awt.Color(202, 219, 231));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(13, 59, 102));
        jLabel6.setText("Appointment List");

        jScrollPane3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane3MouseClicked(evt);
            }
        });

        tableAppointmentList.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Slot ID", "Date", "Patient ID", "Patient Name", "Start Time", "End Time", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableAppointmentList.setColumnSelectionAllowed(true);
        tableAppointmentList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableAppointmentListMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tableAppointmentList);
        tableAppointmentList.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        if (tableAppointmentList.getColumnModel().getColumnCount() > 0) {
            tableAppointmentList.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(new javax.swing.JComboBox<>(new String[]{"Pending","Completed","Cancelled"})));
        }

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pending", "Completed" }));

        javax.swing.GroupLayout AppoinmentLayout = new javax.swing.GroupLayout(Appoinment);
        Appoinment.setLayout(AppoinmentLayout);
        AppoinmentLayout.setHorizontalGroup(
            AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AppoinmentLayout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 691, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(AppoinmentLayout.createSequentialGroup()
                        .addComponent(appointment_search, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(70, Short.MAX_VALUE))
        );
        AppoinmentLayout.setVerticalGroup(
            AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AppoinmentLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addGroup(AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(appointment_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        card_layout_container.add(Appoinment, "Appointment");

        logVitals_notes.setBackground(new java.awt.Color(202, 219, 231));

        jTabbedPane2.setForeground(new java.awt.Color(31, 78, 121));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(60, 109, 156));
        jLabel8.setText("Log Vital Signs");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(60, 109, 156));
        jLabel9.setText("Write Consultation Notes");

        tableVitalSigns.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Date Time", "Systolic", "Diastolic", "Temperature", "Heart Rate"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tableVitalSigns);

        jLabel18.setForeground(new java.awt.Color(31, 78, 121));
        jLabel18.setText("Systolic");

        jLabel19.setForeground(new java.awt.Color(31, 78, 121));
        jLabel19.setText("Diastolic");

        jLabel20.setForeground(new java.awt.Color(31, 78, 121));
        jLabel20.setText("Temperature");

        tfSystolic.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        tfSystolic.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tfSystolicKeyTyped(evt);
            }
        });

        tfDiastolic.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        tfDiastolic.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tfDiastolicKeyTyped(evt);
            }
        });

        tfTemperature.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        tfTemperature.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tfTemperatureKeyTyped(evt);
            }
        });

        jLabel21.setForeground(new java.awt.Color(31, 78, 121));
        jLabel21.setText("Heart Rate");

        tfHeartRate.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        tfHeartRate.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tfHeartRateKeyTyped(evt);
            }
        });

        btnAddVitalSigns.setText("Add");
        btnAddVitalSigns.addActionListener(this::btnAddVitalSignsActionPerformed);

        taConsultationNotes.setColumns(20);
        taConsultationNotes.setRows(5);
        jScrollPane6.setViewportView(taConsultationNotes);

        btnSaveNotes.setText("Save");
        btnSaveNotes.addActionListener(this::btnSaveNotesActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnSaveNotes)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane6)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
                                .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(tfSystolic, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(tfDiastolic, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(57, 57, 57)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel20)
                                .addComponent(jLabel21))
                            .addGap(36, 36, 36)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(tfTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 247, Short.MAX_VALUE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(tfHeartRate, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnAddVitalSigns))))
                        .addComponent(jScrollPane1)))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(jLabel20)
                    .addComponent(tfSystolic, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(tfDiastolic, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21)
                    .addComponent(tfHeartRate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddVitalSigns))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSaveNotes)
                .addGap(15, 15, 15))
        );

        jTabbedPane2.addTab("Vital Sign and Consultation Notes", jPanel1);

        jPanel2.setForeground(new java.awt.Color(31, 78, 121));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(31, 78, 121));
        jLabel10.setText("Patient Name: ");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(31, 78, 121));
        jLabel12.setText("Date:");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(31, 78, 121));
        jLabel13.setText("Rx:");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(31, 78, 121));
        jLabel14.setText("Sig:");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(31, 78, 121));
        jLabel16.setText("Disp:");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(31, 78, 121));
        jLabel17.setText("Rf:");

        jButton2.setForeground(new java.awt.Color(31, 78, 121));
        jButton2.setText("Create");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton4.setForeground(new java.awt.Color(31, 78, 121));
        jButton4.setText("Cancel");

        lblPrescriptionName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrescriptionName.setForeground(new java.awt.Color(31, 78, 121));

        lblPrescriptionDateTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrescriptionDateTime.setForeground(new java.awt.Color(31, 78, 121));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2))
                    .addComponent(tfDisp, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 555, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfRx, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 555, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfSig, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 555, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfRf, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 555, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblPrescriptionName, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPrescriptionDateTime, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(lblPrescriptionDateTime)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel10)
                        .addComponent(lblPrescriptionName, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(64, 64, 64)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(tfRx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(tfSig, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(tfDisp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(tfRf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 72, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton4))
                .addGap(72, 72, 72))
        );

        jTabbedPane2.addTab("Medical Prescription", jPanel2);

        lblPatientId.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblPatientId.setForeground(new java.awt.Color(13, 59, 102));
        lblPatientId.setText("Patient ID");

        jLabel7.setForeground(new java.awt.Color(0, 102, 153));
        jLabel7.setText("View Medical History");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 102, 153));
        jLabel15.setText("<< Back");
        jLabel15.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel15MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout logVitals_notesLayout = new javax.swing.GroupLayout(logVitals_notes);
        logVitals_notes.setLayout(logVitals_notesLayout);
        logVitals_notesLayout.setHorizontalGroup(
            logVitals_notesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logVitals_notesLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(logVitals_notesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTabbedPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 707, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(logVitals_notesLayout.createSequentialGroup()
                        .addGroup(logVitals_notesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(lblPatientId, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(51, Short.MAX_VALUE))
        );
        logVitals_notesLayout.setVerticalGroup(
            logVitals_notesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(logVitals_notesLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(logVitals_notesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPatientId)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(64, Short.MAX_VALUE))
        );

        card_layout_container.add(logVitals_notes, "VitalSign");

        LabReport.setBackground(new java.awt.Color(202, 219, 231));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Request For Interpretation of Laboratory Test Results");

        javax.swing.GroupLayout LabReportLayout = new javax.swing.GroupLayout(LabReport);
        LabReport.setLayout(LabReportLayout);
        LabReportLayout.setHorizontalGroup(
            LabReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(LabReportLayout.createSequentialGroup()
                .addGap(162, 162, 162)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(176, Short.MAX_VALUE))
        );
        LabReportLayout.setVerticalGroup(
            LabReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(LabReportLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel1)
                .addContainerGap(568, Short.MAX_VALUE))
        );

        card_layout_container.add(LabReport, "Lab Report");

        Leave_Request.setBackground(new java.awt.Color(202, 219, 231));

        jTabbedPane1.setForeground(new java.awt.Color(13, 59, 102));

        jButton5.setText("Submit");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        lblDoctorName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDoctorName.setForeground(new java.awt.Color(60, 109, 156));
        lblDoctorName.setText("display");

        txtDescription.setColumns(20);
        txtDescription.setRows(5);
        jScrollPane2.setViewportView(txtDescription);

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(60, 109, 156));
        jLabel23.setText("Doctor ID:");

        lblDoctorId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDoctorId.setForeground(new java.awt.Color(60, 109, 156));
        lblDoctorId.setText("(display");

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(60, 109, 156));
        jLabel24.setText("Doctor Name:");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(60, 109, 156));
        jLabel25.setText("Request Date:");

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(60, 109, 156));
        jLabel26.setText("Days:");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(60, 109, 156));
        jLabel27.setText("Description:");

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(60, 109, 156));
        jLabel30.setText("Leave Type:");

        cbLeaveType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Annual", "Medical", "Maternity", "Unpaid" }));

        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(60, 109, 156));
        jLabel31.setText("display");

        jLabel32.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(60, 109, 156));
        jLabel32.setText("Request Id");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel32)
                .addGap(22, 22, 22))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addComponent(jLabel27)
                            .addGap(49, 49, 49)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addComponent(jLabel23)
                            .addGap(61, 61, 61)
                            .addComponent(lblDoctorId))
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel24)
                                .addComponent(jLabel30)
                                .addComponent(jLabel25)
                                .addComponent(jLabel26))
                            .addGap(37, 37, 37)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtDays, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblDoctorName)
                                    .addComponent(cbLeaveType, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addComponent(jButton5))
                .addContainerGap(97, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel32)
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(lblDoctorId))
                .addGap(22, 22, 22)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(lblDoctorName))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jLabel31))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txtDays, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(cbLeaveType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jButton5)
                .addContainerGap(85, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Request Leave", jPanel4);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 695, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 468, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Past Request", jPanel3);

        javax.swing.GroupLayout Leave_RequestLayout = new javax.swing.GroupLayout(Leave_Request);
        Leave_Request.setLayout(Leave_RequestLayout);
        Leave_RequestLayout.setHorizontalGroup(
            Leave_RequestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Leave_RequestLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 695, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(64, Short.MAX_VALUE))
        );
        Leave_RequestLayout.setVerticalGroup(
            Leave_RequestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Leave_RequestLayout.createSequentialGroup()
                .addContainerGap(68, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 503, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49))
        );

        card_layout_container.add(Leave_Request, "Leave Request");

        Profile.setBackground(new java.awt.Color(202, 219, 231));

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(31, 78, 121));
        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel45.setText("Profile");

        lblProfilePic.setForeground(new java.awt.Color(255, 255, 255));
        lblProfilePic.setText("jLabel1");

        jSeparator1.setForeground(new java.awt.Color(170, 169, 169));

        lblDoctorID.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDoctorID.setForeground(new java.awt.Color(31, 78, 121));
        lblDoctorID.setText("Doctor ID:");

        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(31, 78, 121));
        jLabel79.setText("Name");

        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel80.setForeground(new java.awt.Color(31, 78, 121));
        jLabel80.setText("Qualifications:");

        jPanel28.setBackground(new java.awt.Color(202, 219, 231));
        jPanel28.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Professional Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel28.setForeground(new java.awt.Color(31, 78, 121));

        jLabel81.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel81.setForeground(new java.awt.Color(31, 78, 121));
        jLabel81.setText("Qualifications:");

        lb_qualifications.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_qualifications.setForeground(new java.awt.Color(0, 0, 0));

        jLabel84.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel84.setForeground(new java.awt.Color(31, 78, 121));
        jLabel84.setText("Biography:");

        jScrollPane9.setBorder(null);

        ta_biography.setBackground(new java.awt.Color(228, 238, 245));
        ta_biography.setColumns(20);
        ta_biography.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_biography.setLineWrap(true);
        ta_biography.setRows(1);
        ta_biography.setWrapStyleWord(true);
        ta_biography.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 5, 3, 5));
        ta_biography.setMargin(new java.awt.Insets(0, 0, 0, 0));
        jScrollPane9.setViewportView(ta_biography);

        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel88.setForeground(new java.awt.Color(31, 78, 121));
        jLabel88.setText("Email:");

        tfEmail.setBackground(new java.awt.Color(228, 238, 245));
        tfEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfEmail.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel86.setForeground(new java.awt.Color(31, 78, 121));
        jLabel86.setText("Phone Number:");

        tfPhoneNum.setBackground(new java.awt.Color(228, 238, 245));
        tfPhoneNum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfPhoneNum.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel83.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel83.setForeground(new java.awt.Color(31, 78, 121));
        jLabel83.setText("Available Slot");

        jSeparator2.setForeground(new java.awt.Color(170, 169, 169));

        jLabel85.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel85.setForeground(new java.awt.Color(31, 78, 121));
        jLabel85.setText("Select Shift:");

        jLabel87.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel87.setForeground(new java.awt.Color(31, 78, 121));
        jLabel87.setText("Slot Duration:");

        cbShiftSelection.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbShiftSelection.addActionListener(this::cbShiftSelectionActionPerformed);

        cbSlotDuration.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnGenerateSlot.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGenerateSlot.setForeground(new java.awt.Color(0, 102, 153));
        btnGenerateSlot.setText("Generate Slot");
        btnGenerateSlot.setBorderPainted(false);
        btnGenerateSlot.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGenerateSlot.setFocusPainted(false);
        btnGenerateSlot.setPreferredSize(new java.awt.Dimension(130, 31));
        btnGenerateSlot.addActionListener(this::btnGenerateSlotActionPerformed);

        javax.swing.GroupLayout jPanel28Layout = new javax.swing.GroupLayout(jPanel28);
        jPanel28.setLayout(jPanel28Layout);
        jPanel28Layout.setHorizontalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel28Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator2)
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel83)
                            .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                                    .addComponent(jLabel81, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(lb_qualifications, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel28Layout.createSequentialGroup()
                                    .addComponent(jLabel84, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel28Layout.createSequentialGroup()
                                    .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel88, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel86, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(86, 86, 86)
                                    .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(tfEmail)
                                        .addComponent(tfPhoneNum, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(jPanel28Layout.createSequentialGroup()
                                    .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel28Layout.createSequentialGroup()
                                            .addComponent(jLabel87, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(cbSlotDuration, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel28Layout.createSequentialGroup()
                                            .addComponent(jLabel85, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(cbShiftSelection, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGap(46, 46, 46)
                                    .addComponent(btnGenerateSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel28Layout.setVerticalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfPhoneNum, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel84)
                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel81)
                    .addComponent(lb_qualifications, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel83, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel85)
                    .addComponent(cbShiftSelection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel87)
                    .addComponent(cbSlotDuration, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerateSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(31, 78, 121));
        jLabel82.setText("Department:");

        btn_edit_profile1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_edit_profile1.setForeground(new java.awt.Color(0, 102, 153));
        btn_edit_profile1.setText("Edit Profile");
        btn_edit_profile1.setBorderPainted(false);
        btn_edit_profile1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_edit_profile1.setFocusPainted(false);
        btn_edit_profile1.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_edit_profile1.addActionListener(this::btn_edit_profile1ActionPerformed);

        btn_edit_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_edit_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_edit_profile.setText("Save Changes");
        btn_edit_profile.setBorderPainted(false);
        btn_edit_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_edit_profile.setFocusPainted(false);
        btn_edit_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_edit_profile.addActionListener(this::btn_edit_profileActionPerformed);

        jLabel35.setForeground(new java.awt.Color(0, 102, 153));
        jLabel35.setText("Change Password");

        lblDOB.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDOB.setForeground(new java.awt.Color(31, 78, 121));
        lblDOB.setText("DOB:");

        lblGender.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblGender.setForeground(new java.awt.Color(31, 78, 121));
        lblGender.setText("gender:");

        javax.swing.GroupLayout ProfileLayout = new javax.swing.GroupLayout(Profile);
        Profile.setLayout(ProfileLayout);
        ProfileLayout.setHorizontalGroup(
            ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ProfileLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ProfileLayout.createSequentialGroup()
                        .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(ProfileLayout.createSequentialGroup()
                                .addComponent(lblDoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(131, 131, 131)
                                .addComponent(lblDOB, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ProfileLayout.createSequentialGroup()
                                .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel80, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(131, 131, 131)
                                .addComponent(lblGender, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ProfileLayout.createSequentialGroup()
                                .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblProfilePic, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(70, 70, 70))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ProfileLayout.createSequentialGroup()
                                .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap())))
                    .addGroup(ProfileLayout.createSequentialGroup()
                        .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ProfileLayout.createSequentialGroup()
                                .addComponent(btn_edit_profile1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 502, Short.MAX_VALUE)
                                .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jSeparator1)
                            .addComponent(jPanel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        ProfileLayout.setVerticalGroup(
            ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ProfileLayout.createSequentialGroup()
                .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ProfileLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jLabel45)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblDoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDOB, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ProfileLayout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel80, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(ProfileLayout.createSequentialGroup()
                                .addGap(19, 19, 19)
                                .addComponent(lblGender, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(ProfileLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel35)
                        .addGap(14, 14, 14)
                        .addComponent(lblProfilePic, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(ProfileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_edit_profile1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        card_layout_container.add(Profile, "Profile");

        javax.swing.GroupLayout main_bgLayout = new javax.swing.GroupLayout(main_bg);
        main_bg.setLayout(main_bgLayout);
        main_bgLayout.setHorizontalGroup(
            main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(main_bgLayout.createSequentialGroup()
                .addGroup(main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(side_nav, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                        .addComponent(side_nav, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(card_layout_container, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(225, 225, 225))
        );

        card_layout_container.getAccessibleContext().setAccessibleName("mainPanel");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(main_bg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jScrollPane3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane3MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jScrollPane3MouseClicked

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnAddVitalSignsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddVitalSignsActionPerformed
        String systolicStr = tfSystolic.getText().trim();
        String diastolicStr = tfDiastolic.getText().trim();
        String temperatureStr = tfTemperature.getText().trim();
        String heartRateStr = tfHeartRate.getText().trim();
        
        if(systolicStr.isEmpty()||diastolicStr.isEmpty()||temperatureStr.isEmpty()||heartRateStr.isEmpty()){
            JOptionPane.showMessageDialog(null,"Please fill in all fields!");
            return;
        }
        try{
            int systolic = Integer.parseInt(systolicStr);
            int diastolic = Integer.parseInt(diastolicStr);
            double temperature = Double.parseDouble(temperatureStr);
            int heartRate = Integer.parseInt(heartRateStr);
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedDateTime = now.format(formatter);
            
            DefaultTableModel model = (DefaultTableModel) tableVitalSigns.getModel();
            model.addRow(new Object[]{formattedDateTime, systolic, diastolic, temperature, heartRate});
            
            tfSystolic.setText("");
            tfDiastolic.setText("");
            tfTemperature.setText("");
            tfHeartRate.setText("");
            
         }catch(NumberFormatException e){
            JOptionPane.showMessageDialog(null,"Please enter valid number!");
        }
    }//GEN-LAST:event_btnAddVitalSignsActionPerformed

    private void lblAppointmentMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblAppointmentMouseClicked
        CardLayout appointmentCard = (CardLayout) card_layout_container.getLayout();
        appointmentCard.show(card_layout_container, "Appointment");
        NavigationHandler.activeLabel(lblAppointment, navigationLabels);
    }//GEN-LAST:event_lblAppointmentMouseClicked

    private void lblLabReportMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblLabReportMouseClicked
        CardLayout LabReportCard = (CardLayout) card_layout_container.getLayout();
        LabReportCard.show(card_layout_container, "Lab Report");
        NavigationHandler.activeLabel(lblLabReport, navigationLabels);
    }//GEN-LAST:event_lblLabReportMouseClicked

    private void lblLeaveRequestMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblLeaveRequestMouseClicked
        CardLayout LeaveRequestCard = (CardLayout) card_layout_container.getLayout();
        LeaveRequestCard.show(card_layout_container, "Leave Request");
        NavigationHandler.activeLabel(lblLeaveRequest, navigationLabels);
    }//GEN-LAST:event_lblLeaveRequestMouseClicked

    private void lblProfileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblProfileMouseClicked
        CardLayout ProfileCard = (CardLayout) card_layout_container.getLayout();
        ProfileCard.show(card_layout_container, "Profile");
        NavigationHandler.activeLabel(lblProfile, navigationLabels);
    }//GEN-LAST:event_lblProfileMouseClicked

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        try {
           lblDoctorName.setText(currentDoctor.getName());
           lblDoctorId.setText(currentDoctor.getUserId());

           String leaveType = cbLeaveType.getSelectedItem().toString();

           String description = txtDescription.getText().trim();

           int days = Integer.parseInt(txtDays.getText().trim());

           LeaveRequestHandler.submitRequest(
                   currentDoctor.getName(),
                   leaveType,
                   description,
                   days
           );

       } catch (NumberFormatException ex) {

           JOptionPane.showMessageDialog(
                   this, "Please enter a valid number of days."
           );

       } catch (IOException ex) {

           JOptionPane.showMessageDialog(
                   this,"Unable to submit leave request: " + ex.getMessage()
           );
       }

    }//GEN-LAST:event_jButton5ActionPerformed

    private void lb_logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_logoutMouseClicked
        int logout = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
        if (logout == JOptionPane.YES_OPTION) {
            this.dispose();
            login_page login = new login_page();
            login.selectRole("staff");
            login.setVisible(true);
        } else {
            return;
        }
    }//GEN-LAST:event_lb_logoutMouseClicked

    private void btn_edit_profileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_edit_profileActionPerformed
//        setProfileEditMode(true);
    }//GEN-LAST:event_btn_edit_profileActionPerformed

    private void btn_edit_profile1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_edit_profile1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_edit_profile1ActionPerformed

    private void btnGenerateSlotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateSlotActionPerformed
        generateSlots();
    }//GEN-LAST:event_btnGenerateSlotActionPerformed

    private void cbShiftSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbShiftSelectionActionPerformed
        updateSelectedShiftTimes();
    }//GEN-LAST:event_cbShiftSelectionActionPerformed

    private void tableAppointmentListMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableAppointmentListMouseClicked
        System.out.println("CLICKED! Count: " + evt.getClickCount());
        if(evt.getClickCount() != 2){
            return;
        }
        
        int selectedRow = tableAppointmentList.getSelectedRow();
        
        if(selectedRow != -1){
            DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();
            Object patientIdObj = model.getValueAt(selectedRow, 2);
            Object patientNameObj = model.getValueAt(selectedRow, 3);
            
            if(patientIdObj == null || patientNameObj == null) {
                return;
            }
            
            currentPatientName = model.getValueAt(selectedRow, 3).toString();
            currentPatientId = patientIdObj.toString();
            lblPatientId.setText(currentPatientId);
            lblPrescriptionName.setText(currentPatientName);
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            lblPrescriptionDateTime.setText(now.format(formatter));
            
            cardLayout.show(card_layout_container, "VitalSign");
        }   
    }//GEN-LAST:event_tableAppointmentListMouseClicked

    private void tfSystolicKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfSystolicKeyTyped
        if(Character.isLetter(evt.getKeyChar()))  {
            evt.consume();
            Toolkit.getDefaultToolkit().beep();
        } 
    }//GEN-LAST:event_tfSystolicKeyTyped

    private void tfDiastolicKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfDiastolicKeyTyped
        if(Character.isLetter(evt.getKeyChar()))  {
            evt.consume();
            Toolkit.getDefaultToolkit().beep();
        }
    }//GEN-LAST:event_tfDiastolicKeyTyped

    private void tfHeartRateKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfHeartRateKeyTyped
        if(Character.isLetter(evt.getKeyChar()))  {
            evt.consume();
            Toolkit.getDefaultToolkit().beep();
        }
    }//GEN-LAST:event_tfHeartRateKeyTyped

    private void tfTemperatureKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfTemperatureKeyTyped
        char c = evt.getKeyChar();
        if (!Character.isDigit(c) && c != '.' && c != KeyEvent.VK_BACK_SPACE) {
            evt.consume();
            Toolkit.getDefaultToolkit().beep();
        }
    }//GEN-LAST:event_tfTemperatureKeyTyped

    private void btnSaveNotesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveNotesActionPerformed
        String notes = taConsultationNotes.getText().trim();
        
        if(notes.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please enter consultation notes!");
            return;
        }
        
        if(notes.length() < 5){
            JOptionPane.showMessageDialog(null, "Notes too short! Please provide more details.");
            return;
        }
    }//GEN-LAST:event_btnSaveNotesActionPerformed

    private void jLabel15MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel15MouseClicked
            if(! allFieldsFilled()){
                JOptionPane.showMessageDialog(null, "Please fill in all details!");
                return;
            }
            else{
                cardLayout.show(card_layout_container, "Appointment");
            }
    }//GEN-LAST:event_jLabel15MouseClicked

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
                new DoctorFrame("DT031").setVisible(true);
            } catch (IOException ex) {
                System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });
    }
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Appoinment;
    private javax.swing.JPanel LabReport;
    private javax.swing.JPanel Leave_Request;
    private javax.swing.JPanel Profile;
    private javax.swing.JTextField appointment_search;
    private javax.swing.JButton btnAddVitalSigns;
    private javax.swing.JButton btnGenerateSlot;
    private javax.swing.JButton btnSaveNotes;
    private javax.swing.JButton btn_edit_profile;
    private javax.swing.JButton btn_edit_profile1;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JComboBox<String> cbLeaveType;
    private javax.swing.JComboBox<String> cbShiftSelection;
    private javax.swing.JComboBox<String> cbSlotDuration;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_logout;
    private javax.swing.JLabel lb_qualifications;
    private javax.swing.JLabel lblAppointment;
    private javax.swing.JLabel lblDOB;
    private javax.swing.JLabel lblDoctorID;
    private javax.swing.JLabel lblDoctorId;
    private javax.swing.JLabel lblDoctorName;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblLabReport;
    private javax.swing.JLabel lblLeaveRequest;
    private javax.swing.JLabel lblPatientId;
    private javax.swing.JLabel lblPrescriptionDateTime;
    private javax.swing.JLabel lblPrescriptionName;
    private javax.swing.JLabel lblProfile;
    private javax.swing.JLabel lblProfilePic;
    private javax.swing.JPanel logVitals_notes;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon;
    private javax.swing.JPanel main_bg;
    private javax.swing.JPanel side_nav;
    private javax.swing.JTextArea taConsultationNotes;
    private javax.swing.JTextArea ta_biography;
    private javax.swing.JTable tableAppointmentList;
    private javax.swing.JTable tableVitalSigns;
    private javax.swing.JTextField tfDiastolic;
    private javax.swing.JTextField tfDisp;
    private javax.swing.JTextField tfEmail;
    private javax.swing.JTextField tfHeartRate;
    private javax.swing.JTextField tfPhoneNum;
    private javax.swing.JTextField tfRf;
    private javax.swing.JTextField tfRx;
    private javax.swing.JTextField tfSig;
    private javax.swing.JTextField tfSystolic;
    private javax.swing.JTextField tfTemperature;
    private javax.swing.JTextField txtDays;
    private javax.swing.JTextArea txtDescription;
    // End of variables declaration//GEN-END:variables
}
