/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;

import FileExport.LabReportExporter;
import FileExport.ReportExporter;
import model.Doctor;
import model.SlotAvailability;
import model.Appointment;
import GUI.login_page;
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
import java.time.format.DateTimeFormatter;
import model.ShiftRoster;
import handler.ProfilePicHandler;
import java.awt.Color;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import model.LabReport;
import model.LeaveRequest;
import model.MedicalHistory;
import java.util.ArrayList;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import util.FileManager;
import util.Validator;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.RowFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author user
 */
public class DoctorFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DoctorFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;    
    
    private Doctor currentDoctor;
    private String currentPatientId,currentPatientName,currentDoctorId, currentSlotId;
    
    private JLabel[] navigationLabels;
        
    private MedicalHistory medicalHistoryObj;
    private Appointment appointmentObj;
    private final SlotAvailability slotAvailabilityObj;
    private LabReport labRequestObj;

    private static DoctorFrame instance;
    private final CardLayout cardLayout;
    private final ArrayList<String> shiftIds = new ArrayList<>();

    
    public DoctorFrame(String id) throws IOException {         
        initComponents();
        
        //set window icon
        ImageIcon icon = new ImageIcon(getClass().getResource("/images/logo.png"));
        setIconImage(icon.getImage());
        
        // set the window to center
        setLocationRelativeTo(null); 
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        
        //Fix the position of JFrame
        Point fixedLocation = getLocation();
        addComponentListener(new ComponentAdapter(){
            @Override
            public void componentMoved(ComponentEvent e){
                setLocation(fixedLocation);
            }
        });

        //activate_navigation tab
        this.navigationLabels = new JLabel[]{lblAppointment, lblLabReport, lblLeaveRequest, lblProfile};  
        
        instance = this;
        cardLayout = (CardLayout) card_layout_container.getLayout();
        currentDoctor = (Doctor)LoginHandler.getUserData(id);
        
        //Initialize current doctor
        this.currentDoctorId = id;
        
        //Initialize objects
        this.medicalHistoryObj = new MedicalHistory(currentPatientId);
        this.slotAvailabilityObj = new SlotAvailability();      
        this.appointmentObj = new Appointment(currentDoctor.getUserId());
        this.labRequestObj = new LabReport("", "", "", currentDoctor.getUserId(), currentDoctor.getName(), "", 0);

        //load data to table
        ArrayList<String[]> doctorAppointments = appointmentObj.getDoctorAppointments(currentDoctor.getName());
        ArrayList<String[]> doctorLabRequests = labRequestObj.getLabRequestsByDoctorId(currentDoctor.getUserId());

        TableLoader loader = new TableLoader(FilePath.APPOINTMENT.get(), tableAppointmentList);
        loader.loadAppointmentList(doctorAppointments, 0, 1, 2, 3, 4, 5, 6);
        
        TableLoader leaveRequestTableLoader = new TableLoader(FilePath.LEAVE_REQUEST.get(), tblRequestLeave);
        leaveRequestTableLoader.loadLeaveRequestToTable(currentDoctorId, 0, 3, 2, 4, 5, 6, 7);
        
        TableLoader medicalHistoryTableLoader = new TableLoader(FilePath.MEDICAL_HISTORY.get(), tblMedicalHistory);
        medicalHistoryTableLoader.loadDataToTable(currentPatientId, 0, 1, 3, 7);
        
        TableLoader labRequestLoader = new TableLoader(FilePath.LAB_REQUEST.get(), tblLabResult);
        labRequestLoader.loadAppointmentList(doctorLabRequests, 0, 6, 2, 4, 9, 7);
        
     
        // Set header background color
        tblRequestLeave.getTableHeader().setBackground(new Color(13,59,102));
        tblRequestLeave.getTableHeader().setForeground(Color.WHITE);
        
        tblMedicalHistory.getTableHeader().setBackground(new Color(13,59,102));
        tblMedicalHistory.getTableHeader().setForeground(Color.WHITE);
        
        tblLabResult.getTableHeader().setBackground(new Color(13,59,102));
        tblLabResult.getTableHeader().setForeground(Color.WHITE);
        
        //call to update appointment status
        updateAppointmentStatus();
        
        // Populate combo boxes
        loadLeaveRequest();
        loadDoctorShifts(currentDoctorId);
        
        // Table sorter
        setTableSorting();
        
        // Make content of table in the center
        centerTableColumns(tableAppointmentList);
        centerTableColumns(tblRequestLeave);
        centerTableColumns(tblMedicalHistory);
        centerTableColumns(tblLabResult);
            
        setEditMode(false);        
        
        
        tableAppointmentList.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            tableAppointmentListMouseClicked(evt);
            }
        });
 
        //status of appointment list
        String[] status = {"Pending","Completed","Cancelled"};
        
        JComboBox <String> statusComboBox = new JComboBox<>(status);
        
        tableAppointmentList
                .getColumnModel()
                .getColumn(6)
                .setCellEditor(new DefaultCellEditor(statusComboBox));

        DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableAppointmentList.setRowSorter(sorter);

    }
    
    //methods
    
    //Adjust the contents to middle of columns
    private void centerTableColumns(JTable table) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }
    
    //Edit Mode
    private void setEditMode (boolean editing){
        Color editableColor = Color.WHITE;
        Color viewColor = new Color(228,238,245);
        
        Color bg = editing ? editableColor : viewColor;
        
        tfEmail.setBackground(bg);
        tfPhoneNum.setBackground(bg);
        ta_biography.setBackground(bg);
                
        
        tfEmail.setFocusable(editing);
        tfPhoneNum.setFocusable(editing);
        ta_biography.setFocusable(editing);
        
        tfEmail.setEditable(editing);
        tfPhoneNum.setEditable(editing);
        ta_biography.setEditable(editing);
        
        btn_edit_profile.setVisible(!editing);
        btn_cancel_profile.setVisible(editing);
    }    
    
    //To ensure all data is filled
    private boolean allFieldsFilled(String section){
        switch(section){
            
            case "Vital Sign":{
                DefaultTableModel vitalSignModel = (DefaultTableModel) tableVitalSigns.getModel();

                boolean vitalSignsLogged = vitalSignModel.getRowCount() > 0;
                boolean notesFilled = ! taConsultationNotes.getText().trim().isEmpty();
                boolean prescriptionFilled = !taRx.getText().trim().isEmpty() || taSig.getText().trim().isEmpty() || tfDisp.getText().trim().isEmpty() 
                    || tfRf.getText().trim().isEmpty();

                return vitalSignsLogged && notesFilled && prescriptionFilled;
            }
            
            case "Request Report":{
                String reportType = (String) cbReportType.getSelectedItem();

                boolean reportTypeSelected = reportType != null && !reportType.isEmpty();
                

                return reportTypeSelected ;
            }
            
            case "Leave Request":{ 
                String description = (String) taDescription.getText().trim();
                String leaveType = (String) cbLeaveType.getSelectedItem();
                
                boolean descriptionFilled = !description.isEmpty();
                boolean leaveTypeSelected = leaveType != null & !leaveType.isEmpty();
                
                return descriptionFilled && leaveTypeSelected;
            }
            
            default:
                return false;  
        }
    }    
    
    private void clearAllFields(String section) {
        switch (section){
            case "Vital Sign": {
                tfSystolic.setText("");
                tfDiastolic.setText("");
                tfTemperature.setText("");
                tfHeartRate.setText("");   
                DefaultTableModel vitalModel = (DefaultTableModel) tableVitalSigns.getModel();
                vitalModel.setRowCount(0);
            }
            
            case "Consultation Notes": {
                taConsultationNotes.setText("");        
            }
            
            case "Prescription": {
                taRx.setText("");
                taSig.setText("");
                tfDisp.setText("");
                tfRf.setText("");
            }
            
            case "Leave Request": {
                dateChooserStart.setDate(null);
                dateChooserEnd.setDate(null);
                taDescription.setText("");
                cbLeaveType.setSelectedItem("Select Leave Type");
            }
            
            case "Medical History": {
                lblHistoryId.setText("");
                lblTemperature.setText("");
                lblBloodPressure.setText("");
                lblDoctor.setText("");
                lblHeartRate.setText("");
                lblDate.setText("");
                txtNotes.setText("");
                lblRx.setText("");
                lblSig.setText("");
                lblDisp.setText("");
                lblRefill.setText("");
            }
            
            case "Lab Request": {
                cbReportType.setSelectedItem("Select Report Type");
                lblAmount.setText("-");
            }
        }
    }
    
    private void displayProfile() throws IOException {
        currentDoctor = (Doctor)LoginHandler.getUserData(currentDoctorId);
        
        if(currentDoctor == null){
            System.out.println("Doctor not found.");
            return;
        }
        
        lblGender.setText(currentDoctor.getGender());
        lblDOB.setText(String.valueOf(currentDoctor.getDob()));
        lblName.setText(String.valueOf(currentDoctor.getName()));
        String department = Department.getDepartmentNamebyId(currentDoctor.getDepartment());
        lblDepartment.setText(department);
       
        //professional info
        lblDoctorID.setText(currentDoctor.getUserId());      
        tfPhoneNum.setText(currentDoctor.getPhoneNum());
        tfEmail.setText(currentDoctor.getEmail());
        ta_biography.setText(currentDoctor.getBiography());
        lb_qualifications.setText(currentDoctor.getQualifications());
        
        //account info
        lblRole.setText(currentDoctor.getRole());
        lblAccStatus.setText(currentDoctor.getAccountStatus());
        lblLastLogin.setText(currentDoctor.getLastLogin());
        lblLastPasswordChange.setText(currentDoctor.getLastPwdChange());
        lblAccCreated.setText(currentDoctor.getAccountCreated());
        
        ProfilePicHandler.loadProfilePic(currentDoctorId, lblProfilePic);
    }
     
    //Appointment
    private void updateAppointmentStatus() {
        DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();

        model.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 6) {

                int selectedRow = e.getFirstRow();
                String slotId = model.getValueAt(selectedRow, 0).toString();
                String status = model.getValueAt(selectedRow, 6).toString();

                try {
                    Appointment.updateAppointmentStatus(slotId, status);
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });
    }
    
    // Medical History
    private void displayMedicalHistory(ArrayList<MedicalHistory> histories) throws IOException{
        DefaultTableModel tableModel = (DefaultTableModel) tblMedicalHistory.getModel();
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        for(MedicalHistory history : histories){
            tableModel.addRow(new Object[]{
                history.getHistoryId(),
                history.getDoctorName(),
                history.getDateTime().format(formatter),
                history.getNotes()
            });
        }
    }
    
    private void loadMedicalHistory(){
        try{
            ArrayList<MedicalHistory> histories = medicalHistoryObj.getMedicalHistoryByPatientId();
            displayMedicalHistory(histories);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load medical history", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }    
    
    //Lab Request table
    private void loadLabRequestTable() throws IOException {
        ArrayList<String[]> doctorLabRequests = labRequestObj.getLabRequestsByDoctorId(currentDoctor.getUserId());
        TableLoader labRequestLoader = new TableLoader(FilePath.LAB_REQUEST.get(), tblLabResult);
        labRequestLoader.loadAppointmentList(doctorLabRequests, 0, 6, 2, 4, 9, 7);
    }


    //Doctor Shift
    private void loadDoctorShifts(String doctorId) {
        cbShiftSelection.removeAllItems();
        shiftIds.clear();

        try {
            ArrayList<String[]> records =
                    FileManager.readFile(FilePath.SHIFT_ROSTER.get());

            for (String[] record : records) {
                if (record.length < 7) {
                    continue;
                }

                String shiftId = record[0];
                String shiftType = record[1];
                String recordDoctorId = record[3];
                String workingHours = record[5];
                String scheduleDate = record[6];

                if (recordDoctorId.equalsIgnoreCase(doctorId)) {

                    String displayText = shiftId + " | " + shiftType + " | " + scheduleDate + " | " + workingHours;

                    cbShiftSelection.addItem(displayText);
                    shiftIds.add(shiftId);
                }
            }

            if (cbShiftSelection.getItemCount() == 0) {
                cbShiftSelection.addItem("No shift available");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load shift roster: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void generateSlots() {
        try {
            int selectedIndex = cbShiftSelection.getSelectedIndex();

            if (selectedIndex == -1 || shiftIds.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please elect a valid shift.");
                return;
            }

            String shiftId = shiftIds.get(selectedIndex);

            String durationStr = (String) cbSlotDuration.getSelectedItem();
            if (durationStr == null) {
                JOptionPane.showMessageDialog(this, "Select duration.");
                return;
            }

            int interval = Integer.parseInt(durationStr);

            List<ShiftRoster> all = slotAvailabilityObj.loadAllShifts();
            ShiftRoster target = null;
            for (ShiftRoster s : all) {
                if (s.getShiftDoctorAssigned().equals(currentDoctor.getName()) 
                    && s.getShiftId().equals(shiftId)) {
                    target = s;
                    break;
                }
            }

            if (target == null) {
                JOptionPane.showMessageDialog(this, "Shift not found.");
                return;
            }

            List<SlotAvailability> slots = slotAvailabilityObj.createSlotAvailability(target, interval);
            slotAvailabilityObj.saveSlots(slots);

            JOptionPane.showMessageDialog(this, "Success! Saved " + slots.size() + " slots.");
            cbSlotDuration.setEnabled(false);
            btnGenerateSlot.setEnabled(false);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private boolean checkExistSlots(ShiftRoster target) {
        try {
            List<SlotAvailability> allSlots = slotAvailabilityObj.loadAllSlots(); 

            for (SlotAvailability slot : allSlots) {
                if (slot.getScheduleDate().equals(target.getShiftScheduleDate()) 
                    && slot.getDoctorName().equals(target.getShiftDoctorAssigned())) {
                    return true; 
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false; 
    }
    
    //Leave Request
    private void loadLeaveRequest()throws IOException{
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        lblDoctorId.setText(String.valueOf(currentDoctorId));
        lblDoctorName.setText(String.valueOf(currentDoctor.getName()));
        lblRequestDate.setText(LocalDate.now().format(formatter));
        
    }
    
    //Lab Request
    private void updateLabRequestAmount() {
        Object selectedItem = cbReportType.getSelectedItem();

        if (selectedItem == null) {
            lblAmount.setText("");
            return;
        }

        String reportType = selectedItem.toString();

        // Do not display a fee for the default option
        if (reportType.equals("Select Report Type")) {
            lblAmount.setText("");
            return;
        }

        String feeId = "";

        switch (reportType) {
            case "Blood Test":
                feeId = "BLOOD_TEST_FEE";
                break;

            case "Blood Sugar Test":
                feeId = "BLOOD_SUGAR_TEST_FEE";
                break;

            case "Urine Test":
                feeId = "URINE_TEST_FEE";
                break;

            case "X-Ray":
                feeId = "XRAY_FEE";
                break;

            case "Ultrasound Scan":
                feeId = "ULTRASOUND_FEE";
                break;

            case "CT Scan":
                feeId = "CT_SCAN_FEE";
                break;

            default:
                lblAmount.setText("");
                return;
        }

        try {
            ArrayList<String[]> settings = FileManager.readFile(FilePath.SETTINGS.get());

            for (String[] setting : settings) {
                if (setting.length >= 2 && setting[0].equalsIgnoreCase(feeId)) {
                    lblAmount.setText(setting[1].trim());
                    return;
                }
            }

            lblAmount.setText("");

            JOptionPane.showMessageDialog(this, "Fee setting not found for: " + reportType, "Fee Not Found", JOptionPane.WARNING_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this, "Unable to load report fee: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }    
       
    //Appointment List filter
    private void applyFilters() {

        Date calDate = calendarAppointment.getDate();
        final LocalDate selectedDate = (calDate != null)
                ? calDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                : null;

        String status = (String) cbStatus.getSelectedItem();
        final String selectedStatus = "All".equals(status) ? null : status;

        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>)tableAppointmentList.getRowSorter();

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(
                    Entry<? extends DefaultTableModel, ? extends Integer> entry) {

                if (selectedDate != null) {
                    String tableDate = entry.getStringValue(1);
                    if (!tableDate.equals(selectedDate.toString())) {
                        return false;
                    }
                }

                if (selectedStatus != null) {
                    String tableStatus = entry.getStringValue(6);
                    if (!tableStatus.equals(selectedStatus)) {
                        return false;
                    }
                }

                return true;
            }
        });
    }   

    public JTable getTablerequestLeave() {
        return tblRequestLeave;
    }
        
    private void setTableSorting() {
        DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        tableAppointmentList.setRowSorter(sorter);

        for (int i = 0; i < model.getColumnCount(); i++) {
            sorter.setSortable(i, false);
        }

        sorter.setSortable(5, true); 
    }
   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fc = new javax.swing.JScrollPane();
        fileChooser = new javax.swing.JFileChooser();
        jPasswordField3 = new javax.swing.JPasswordField();
        ChangePwdDialog = new javax.swing.JDialog();
        ChangePwDialog = new javax.swing.JPanel();
        DoctorID1 = new javax.swing.JLabel();
        DoctorID2 = new javax.swing.JLabel();
        DoctorID3 = new javax.swing.JLabel();
        tfNewPwd = new javax.swing.JPasswordField();
        tfOldPwd = new javax.swing.JPasswordField();
        btnChangePwd = new javax.swing.JButton();
        tfConfirmPwd = new javax.swing.JPasswordField();
        btnChangePwd1 = new javax.swing.JButton();
        labRequestPriority = new javax.swing.ButtonGroup();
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
        jLabel6 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tableAppointmentList = new javax.swing.JTable();
        calendarAppointment = new com.toedter.calendar.JDateChooser();
        jButton2 = new javax.swing.JButton();
        cbStatus = new javax.swing.JComboBox<>();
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
        jPanel2 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        tfDisp = new javax.swing.JTextField();
        tfRf = new javax.swing.JTextField();
        lblPrescriptionName = new javax.swing.JLabel();
        lblPrescriptionDateTime = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        taRx = new javax.swing.JTextArea();
        jScrollPane7 = new javax.swing.JScrollPane();
        taSig = new javax.swing.JTextArea();
        jSeparator6 = new javax.swing.JSeparator();
        lblPatientId = new javax.swing.JLabel();
        lblMedicalHistory = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        MedicalHistory = new javax.swing.JScrollPane();
        MedicalHistory1 = new javax.swing.JPanel();
        jScrollPane14 = new javax.swing.JScrollPane();
        tblMedicalHistory = new javax.swing.JTable();
        jLabel32 = new javax.swing.JLabel();
        jLabel59 = new javax.swing.JLabel();
        pnlHistoryDetailsContent1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblHistoryId = new javax.swing.JLabel();
        jLabel60 = new javax.swing.JLabel();
        lblDoctor = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        jLabel62 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jLabel85 = new javax.swing.JLabel();
        jLabel86 = new javax.swing.JLabel();
        jLabel87 = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        lblBloodPressure = new javax.swing.JLabel();
        lblTemperature = new javax.swing.JLabel();
        lblHeartRate = new javax.swing.JLabel();
        scrNotes1 = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();
        lblRx = new javax.swing.JLabel();
        lblSig = new javax.swing.JLabel();
        lblDisp = new javax.swing.JLabel();
        lblRefill = new javax.swing.JLabel();
        btnViewMedicalHistory = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        LabReportPanel = new javax.swing.JScrollPane();
        panel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel37 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        cbReportType = new javax.swing.JComboBox<>();
        btnSubmit = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        jSeparator3 = new javax.swing.JSeparator();
        jScrollPane9 = new javax.swing.JScrollPane();
        tblLabResult = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        lblRequestBy = new javax.swing.JLabel();
        lblRequestPatientName = new javax.swing.JLabel();
        lblRequestPatientId = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        lblAmount = new javax.swing.JLabel();
        lblSlotId = new javax.swing.JLabel();
        jSeparator7 = new javax.swing.JSeparator();
        btn_export_shift = new javax.swing.JButton();
        Leave_Request = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        lblDoctorName = new javax.swing.JLabel();
        lblDoctorId = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        cbLeaveType = new javax.swing.JComboBox<>();
        lblRequestDate = new javax.swing.JLabel();
        jScrollPane11 = new javax.swing.JScrollPane();
        taDescription = new javax.swing.JTextArea();
        dateChooserStart = new com.toedter.calendar.JDateChooser();
        dateChooserEnd = new com.toedter.calendar.JDateChooser();
        jLabel31 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jPanel3 = new javax.swing.JPanel();
        jscrollpane = new javax.swing.JScrollPane();
        tblRequestLeave = new javax.swing.JTable();
        Profile = new javax.swing.JScrollPane();
        jPanel5 = new javax.swing.JPanel();
        jLabel46 = new javax.swing.JLabel();
        DoctorID = new javax.swing.JLabel();
        lblProfilePic = new javax.swing.JLabel();
        jLabel82 = new javax.swing.JLabel();
        DOB = new javax.swing.JLabel();
        lblGender1 = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblChangePwd = new javax.swing.JLabel();
        btn_edit_profile = new javax.swing.JButton();
        jPanel29 = new javax.swing.JPanel();
        jLabel90 = new javax.swing.JLabel();
        lb_qualifications = new javax.swing.JLabel();
        jLabel91 = new javax.swing.JLabel();
        jScrollPane10 = new javax.swing.JScrollPane();
        ta_biography = new javax.swing.JTextArea();
        jLabel92 = new javax.swing.JLabel();
        tfEmail = new javax.swing.JTextField();
        jLabel93 = new javax.swing.JLabel();
        tfPhoneNum = new javax.swing.JTextField();
        jLabel94 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel95 = new javax.swing.JLabel();
        jLabel96 = new javax.swing.JLabel();
        cbShiftSelection = new javax.swing.JComboBox<>();
        cbSlotDuration = new javax.swing.JComboBox<>();
        btnGenerateSlot = new javax.swing.JButton();
        lblDoctorID = new javax.swing.JLabel();
        lblDepartment = new javax.swing.JLabel();
        lblDOB = new javax.swing.JLabel();
        lblGender = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel20 = new javax.swing.JPanel();
        jLabel69 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        lblLastLogin = new javax.swing.JLabel();
        lblLastPasswordChange = new javax.swing.JLabel();
        lblAccStatus = new javax.swing.JLabel();
        lblAccCreated = new javax.swing.JLabel();
        btn_save_profile = new javax.swing.JButton();
        btn_cancel_profile = new javax.swing.JButton();

        jPasswordField3.setText("jPasswordField1");

        ChangePwDialog.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Change Password", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(31, 78, 121))); // NOI18N
        ChangePwDialog.setForeground(new java.awt.Color(31, 78, 121));

        DoctorID1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DoctorID1.setForeground(new java.awt.Color(31, 78, 121));
        DoctorID1.setText("Old Password:");

        DoctorID2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DoctorID2.setForeground(new java.awt.Color(31, 78, 121));
        DoctorID2.setText("New Password:");

        DoctorID3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DoctorID3.setForeground(new java.awt.Color(31, 78, 121));
        DoctorID3.setText("Confirm Password:");

        tfNewPwd.setText("jPasswordField1");

        tfOldPwd.setText("jPasswordField1");

        btnChangePwd.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnChangePwd.setForeground(new java.awt.Color(0, 102, 153));
        btnChangePwd.setText("Change");
        btnChangePwd.setBorderPainted(false);
        btnChangePwd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnChangePwd.setFocusPainted(false);
        btnChangePwd.setPreferredSize(new java.awt.Dimension(130, 31));
        btnChangePwd.addItemListener(this::btnChangePwdItemStateChanged);
        btnChangePwd.addActionListener(this::btnChangePwdActionPerformed);

        tfConfirmPwd.setText("jPasswordField1");

        btnChangePwd1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnChangePwd1.setForeground(new java.awt.Color(0, 102, 153));
        btnChangePwd1.setText("Cancel");
        btnChangePwd1.setBorderPainted(false);
        btnChangePwd1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnChangePwd1.setFocusPainted(false);
        btnChangePwd1.setPreferredSize(new java.awt.Dimension(130, 31));
        btnChangePwd1.addItemListener(this::btnChangePwd1ItemStateChanged);
        btnChangePwd1.addActionListener(this::btnChangePwd1ActionPerformed);

        javax.swing.GroupLayout ChangePwDialogLayout = new javax.swing.GroupLayout(ChangePwDialog);
        ChangePwDialog.setLayout(ChangePwDialogLayout);
        ChangePwDialogLayout.setHorizontalGroup(
            ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ChangePwDialogLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(DoctorID1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(DoctorID2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(DoctorID3))
                .addGap(18, 18, 18)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ChangePwDialogLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(tfOldPwd, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(106, 106, 106))
                    .addGroup(ChangePwDialogLayout.createSequentialGroup()
                        .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfNewPwd, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tfConfirmPwd, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ChangePwDialogLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btnChangePwd1, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnChangePwd, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        ChangePwDialogLayout.setVerticalGroup(
            ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ChangePwDialogLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DoctorID1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfOldPwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DoctorID2, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfNewPwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DoctorID3, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfConfirmPwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addGroup(ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnChangePwd1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChangePwd, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17))
        );

        javax.swing.GroupLayout ChangePwdDialogLayout = new javax.swing.GroupLayout(ChangePwdDialog.getContentPane());
        ChangePwdDialog.getContentPane().setLayout(ChangePwdDialogLayout);
        ChangePwdDialogLayout.setHorizontalGroup(
            ChangePwdDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangePwdDialogLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(ChangePwDialog, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(38, 38, 38))
        );
        ChangePwdDialogLayout.setVerticalGroup(
            ChangePwdDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangePwdDialogLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(ChangePwDialog, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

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
        lb_logout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
        lblAppointment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
        lblLabReport.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
        lblProfile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
        lblLeaveRequest.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 250, Short.MAX_VALUE)
                .addGroup(side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_logout)
                    .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(46, 46, 46))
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

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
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
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class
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
        tableAppointmentList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableAppointmentList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableAppointmentList.getTableHeader().setReorderingAllowed(false);
        tableAppointmentList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableAppointmentListMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tableAppointmentList);
        tableAppointmentList.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        if (tableAppointmentList.getColumnModel().getColumnCount() > 0) {
            tableAppointmentList.getColumnModel().getColumn(0).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(0).setPreferredWidth(30);
            tableAppointmentList.getColumnModel().getColumn(1).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(1).setPreferredWidth(40);
            tableAppointmentList.getColumnModel().getColumn(2).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(2).setPreferredWidth(40);
            tableAppointmentList.getColumnModel().getColumn(3).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(4).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(5).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(6).setResizable(false);
            tableAppointmentList.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(new javax.swing.JComboBox<>(new String[]{"Pending","Completed","Cancelled"})));
        }

        calendarAppointment.addPropertyChangeListener(this::calendarAppointmentPropertyChange);

        jButton2.setText("Clear");
        jButton2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton2.addActionListener(this::jButton2ActionPerformed);

        cbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Completed", "Cancelled" }));
        cbStatus.addActionListener(this::cbStatusActionPerformed);

        javax.swing.GroupLayout AppoinmentLayout = new javax.swing.GroupLayout(Appoinment);
        Appoinment.setLayout(AppoinmentLayout);
        AppoinmentLayout.setHorizontalGroup(
            AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AppoinmentLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 721, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(AppoinmentLayout.createSequentialGroup()
                        .addGroup(AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(calendarAppointment, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING))
                        .addGap(34, 34, 34)
                        .addComponent(cbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(51, Short.MAX_VALUE))
        );
        AppoinmentLayout.setVerticalGroup(
            AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AppoinmentLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addGroup(AppoinmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(calendarAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 348, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(139, Short.MAX_VALUE))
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
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Date Time", "Blood Pressure", "Temperature", "Heart Rate"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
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
        btnAddVitalSigns.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAddVitalSigns.addActionListener(this::btnAddVitalSignsActionPerformed);

        taConsultationNotes.setColumns(20);
        taConsultationNotes.setRows(5);
        jScrollPane6.setViewportView(taConsultationNotes);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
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
                    .addComponent(jScrollPane1))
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
                .addGap(48, 48, 48))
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
        jLabel13.setText("Prescription");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(31, 78, 121));
        jLabel14.setText("Signatura");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(31, 78, 121));
        jLabel16.setText("Dispense");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(31, 78, 121));
        jLabel17.setText("Refills");

        lblPrescriptionName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrescriptionName.setForeground(new java.awt.Color(31, 78, 121));

        lblPrescriptionDateTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrescriptionDateTime.setForeground(new java.awt.Color(31, 78, 121));

        taRx.setColumns(20);
        taRx.setRows(5);
        jScrollPane4.setViewportView(taRx);

        taSig.setColumns(20);
        taSig.setRows(5);
        jScrollPane7.setViewportView(taSig);

        jSeparator6.setForeground(new java.awt.Color(170, 169, 169));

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
                    .addComponent(tfDisp, javax.swing.GroupLayout.DEFAULT_SIZE, 555, Short.MAX_VALUE)
                    .addComponent(tfRf, javax.swing.GroupLayout.DEFAULT_SIZE, 555, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblPrescriptionName, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPrescriptionDateTime, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4))
                .addContainerGap(21, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator6)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(lblPrescriptionDateTime)
                    .addComponent(jLabel10)
                    .addComponent(lblPrescriptionName, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel16)
                    .addComponent(tfDisp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addComponent(tfRf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(145, Short.MAX_VALUE))
        );

        jTabbedPane2.addTab("Medical Prescription", jPanel2);

        lblPatientId.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblPatientId.setForeground(new java.awt.Color(13, 59, 102));
        lblPatientId.setText("Patient Name");

        lblMedicalHistory.setForeground(new java.awt.Color(0, 102, 153));
        lblMedicalHistory.setText("View Medical History");
        lblMedicalHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblMedicalHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblMedicalHistoryMouseClicked(evt);
            }
        });

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 102, 153));
        jLabel15.setText("<< Save");
        jLabel15.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
                            .addComponent(lblMedicalHistory)
                            .addComponent(lblPatientId, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addComponent(lblMedicalHistory)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(64, Short.MAX_VALUE))
        );

        card_layout_container.add(logVitals_notes, "VitalSign");

        MedicalHistory1.setPreferredSize(new java.awt.Dimension(800, 690));

        tblMedicalHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "History ID", "Doctor", "Date Time", "Notes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMedicalHistory.getTableHeader().setReorderingAllowed(false);
        jScrollPane14.setViewportView(tblMedicalHistory);

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(13, 59, 102));
        jLabel32.setText("Medical History");

        jLabel59.setBackground(new java.awt.Color(255, 255, 255));
        jLabel59.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel59.setForeground(new java.awt.Color(13, 59, 102));
        jLabel59.setText("Record Details");

        pnlHistoryDetailsContent1.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistoryDetailsContent1.setForeground(new java.awt.Color(255, 255, 255));
        pnlHistoryDetailsContent1.setPreferredSize(new java.awt.Dimension(760, 350));

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 102, 153));
        jLabel7.setText("History ID:");

        lblHistoryId.setBackground(new java.awt.Color(255, 255, 255));
        lblHistoryId.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblHistoryId.setForeground(new java.awt.Color(0, 102, 153));
        lblHistoryId.setText("-");

        jLabel60.setBackground(new java.awt.Color(255, 255, 255));
        jLabel60.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel60.setForeground(new java.awt.Color(0, 102, 153));
        jLabel60.setText("Doctor:");

        lblDoctor.setBackground(new java.awt.Color(255, 255, 255));
        lblDoctor.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDoctor.setForeground(new java.awt.Color(0, 102, 153));
        lblDoctor.setText("-");

        jLabel61.setBackground(new java.awt.Color(255, 255, 255));
        jLabel61.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel61.setForeground(new java.awt.Color(0, 102, 153));
        jLabel61.setText("Date & Time:");

        lblDate.setBackground(new java.awt.Color(255, 255, 255));
        lblDate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDate.setForeground(new java.awt.Color(0, 102, 153));
        lblDate.setText("-");

        jLabel62.setBackground(new java.awt.Color(255, 255, 255));
        jLabel62.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel62.setForeground(new java.awt.Color(0, 102, 153));
        jLabel62.setText("Blood Pressure:");

        jLabel63.setBackground(new java.awt.Color(255, 255, 255));
        jLabel63.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel63.setForeground(new java.awt.Color(0, 102, 153));
        jLabel63.setText("Temperature:");

        jLabel64.setBackground(new java.awt.Color(255, 255, 255));
        jLabel64.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel64.setForeground(new java.awt.Color(0, 102, 153));
        jLabel64.setText("Heart Rate:");

        jLabel84.setBackground(new java.awt.Color(255, 255, 255));
        jLabel84.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel84.setForeground(new java.awt.Color(0, 102, 153));
        jLabel84.setText("Notes:");

        jLabel85.setBackground(new java.awt.Color(255, 255, 255));
        jLabel85.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel85.setForeground(new java.awt.Color(0, 102, 153));
        jLabel85.setText("Prescription:");

        jLabel86.setBackground(new java.awt.Color(255, 255, 255));
        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel86.setForeground(new java.awt.Color(0, 102, 153));
        jLabel86.setText("Sigatura:");

        jLabel87.setBackground(new java.awt.Color(255, 255, 255));
        jLabel87.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel87.setForeground(new java.awt.Color(0, 102, 153));
        jLabel87.setText("Dispense:");

        jLabel88.setBackground(new java.awt.Color(255, 255, 255));
        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel88.setForeground(new java.awt.Color(0, 102, 153));
        jLabel88.setText("Refills:");

        lblBloodPressure.setBackground(new java.awt.Color(255, 255, 255));
        lblBloodPressure.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblBloodPressure.setForeground(new java.awt.Color(0, 102, 153));
        lblBloodPressure.setText("-");

        lblTemperature.setBackground(new java.awt.Color(255, 255, 255));
        lblTemperature.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTemperature.setForeground(new java.awt.Color(0, 102, 153));
        lblTemperature.setText("-");

        lblHeartRate.setBackground(new java.awt.Color(255, 255, 255));
        lblHeartRate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblHeartRate.setForeground(new java.awt.Color(0, 102, 153));
        lblHeartRate.setText("-");

        txtNotes.setEditable(false);
        txtNotes.setBackground(new java.awt.Color(255, 255, 255));
        txtNotes.setColumns(20);
        txtNotes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtNotes.setForeground(new java.awt.Color(0, 102, 153));
        txtNotes.setLineWrap(true);
        txtNotes.setRows(2);
        txtNotes.setWrapStyleWord(true);
        scrNotes1.setViewportView(txtNotes);

        lblRx.setBackground(new java.awt.Color(255, 255, 255));
        lblRx.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRx.setForeground(new java.awt.Color(0, 102, 153));
        lblRx.setText("-");

        lblSig.setBackground(new java.awt.Color(255, 255, 255));
        lblSig.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSig.setForeground(new java.awt.Color(0, 102, 153));
        lblSig.setText("-");

        lblDisp.setBackground(new java.awt.Color(255, 255, 255));
        lblDisp.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDisp.setForeground(new java.awt.Color(0, 102, 153));
        lblDisp.setText("-");

        lblRefill.setBackground(new java.awt.Color(255, 255, 255));
        lblRefill.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRefill.setForeground(new java.awt.Color(0, 102, 153));
        lblRefill.setText("-");

        javax.swing.GroupLayout pnlHistoryDetailsContent1Layout = new javax.swing.GroupLayout(pnlHistoryDetailsContent1);
        pnlHistoryDetailsContent1.setLayout(pnlHistoryDetailsContent1Layout);
        pnlHistoryDetailsContent1Layout.setHorizontalGroup(
            pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                        .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel60, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblHistoryId, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                        .addComponent(jLabel61, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                        .addComponent(jLabel62, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblBloodPressure, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                        .addComponent(jLabel63, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                        .addComponent(jLabel64, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblHeartRate, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(462, 462, 462))
                    .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                            .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblRefill, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                            .addComponent(jLabel87, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblDisp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                            .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblSig, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                            .addComponent(jLabel85, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblRx, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContent1Layout.createSequentialGroup()
                            .addComponent(jLabel84, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(scrNotes1, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHistoryDetailsContent1Layout.setVerticalGroup(
            pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryDetailsContent1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(lblHistoryId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel60)
                    .addComponent(lblDoctor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel61)
                    .addComponent(lblDate))
                .addGap(18, 18, 18)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel62)
                    .addComponent(lblBloodPressure))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel63)
                    .addComponent(lblTemperature))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel64)
                    .addComponent(lblHeartRate))
                .addGap(18, 18, 18)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel84)
                    .addComponent(scrNotes1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel85)
                    .addComponent(lblRx))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel86)
                    .addComponent(lblSig))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel87)
                    .addComponent(lblDisp))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContent1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel88)
                    .addComponent(lblRefill))
                .addGap(110, 110, 110))
        );

        btnViewMedicalHistory.setText("View Details");
        btnViewMedicalHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnViewMedicalHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnViewMedicalHistoryMouseClicked(evt);
            }
        });
        btnViewMedicalHistory.addActionListener(this::btnViewMedicalHistoryActionPerformed);

        btnClose.setText("<< Back");
        btnClose.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClose.addActionListener(this::btnCloseActionPerformed);

        javax.swing.GroupLayout MedicalHistory1Layout = new javax.swing.GroupLayout(MedicalHistory1);
        MedicalHistory1.setLayout(MedicalHistory1Layout);
        MedicalHistory1Layout.setHorizontalGroup(
            MedicalHistory1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MedicalHistory1Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(MedicalHistory1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(MedicalHistory1Layout.createSequentialGroup()
                        .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(462, 462, 462)
                        .addComponent(btnClose))
                    .addComponent(btnViewMedicalHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(MedicalHistory1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jScrollPane14, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel59, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(pnlHistoryDetailsContent1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        MedicalHistory1Layout.setVerticalGroup(
            MedicalHistory1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MedicalHistory1Layout.createSequentialGroup()
                .addGroup(MedicalHistory1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(MedicalHistory1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jLabel32))
                    .addGroup(MedicalHistory1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnClose)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane14, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnViewMedicalHistory)
                .addGap(7, 7, 7)
                .addComponent(jLabel59)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlHistoryDetailsContent1, javax.swing.GroupLayout.PREFERRED_SIZE, 359, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        MedicalHistory.setViewportView(MedicalHistory1);

        card_layout_container.add(MedicalHistory, "Medical History");

        panel.setBackground(new java.awt.Color(202, 219, 231));
        panel.setForeground(new java.awt.Color(170, 169, 169));
        panel.setAutoscrolls(true);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 102));
        jLabel1.setText("Request For Interpretation of Laboratory Test Results");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(31, 78, 121));
        jLabel22.setText("Requested By");

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(31, 78, 121));
        jLabel28.setText("Report Type   ");

        jSeparator2.setForeground(new java.awt.Color(13, 59, 102));

        jLabel37.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(31, 78, 121));
        jLabel37.setText(":");

        jLabel38.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(31, 78, 121));
        jLabel38.setText(":");

        cbReportType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Report Type", "Blood Test", "Blood Sugar Test", "Urine Test", "X-Ray", "Ultrasound Scan", "CT Scan" }));
        cbReportType.addActionListener(this::cbReportTypeActionPerformed);

        btnSubmit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSubmit.setForeground(new java.awt.Color(0, 102, 153));
        btnSubmit.setText("Submit");
        btnSubmit.setBorderPainted(false);
        btnSubmit.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSubmit.setFocusPainted(false);
        btnSubmit.setPreferredSize(new java.awt.Dimension(130, 31));
        btnSubmit.addActionListener(this::btnSubmitActionPerformed);

        btnClear.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(0, 102, 153));
        btnClear.setText("Clear");
        btnClear.setBorderPainted(false);
        btnClear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new java.awt.Dimension(130, 31));
        btnClear.addActionListener(this::btnClearActionPerformed);

        jSeparator3.setForeground(new java.awt.Color(170, 169, 169));

        tblLabResult.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Request Date", "Patient ID", "Test Type", "Uploaded By", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Object.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblLabResult.setAutoscrolls(false);
        tblLabResult.getTableHeader().setReorderingAllowed(false);
        jScrollPane9.setViewportView(tblLabResult);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(13, 59, 102));
        jLabel2.setText("View Laboratory Test Results");

        lblRequestBy.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRequestBy.setForeground(new java.awt.Color(31, 78, 121));
        lblRequestBy.setText("-");

        lblRequestPatientName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRequestPatientName.setForeground(new java.awt.Color(31, 78, 121));
        lblRequestPatientName.setText("null");

        lblRequestPatientId.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRequestPatientId.setForeground(new java.awt.Color(31, 78, 121));
        lblRequestPatientId.setText("null");

        jLabel33.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(31, 78, 121));
        jLabel33.setText("Amount (RM)");

        jLabel39.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(31, 78, 121));
        jLabel39.setText(":");

        lblAmount.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAmount.setForeground(new java.awt.Color(31, 78, 121));
        lblAmount.setText("-");

        lblSlotId.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSlotId.setForeground(new java.awt.Color(31, 78, 121));
        lblSlotId.setText("null");

        jSeparator7.setForeground(new java.awt.Color(13, 59, 102));

        btn_export_shift.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_export_shift.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/export_icon.png"))); // NOI18N
        btn_export_shift.setText("Export");
        btn_export_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_export_shift.addActionListener(this::btn_export_shiftActionPerformed);

        javax.swing.GroupLayout panelLayout = new javax.swing.GroupLayout(panel);
        panel.setLayout(panelLayout);
        panelLayout.setHorizontalGroup(
            panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelLayout.createSequentialGroup()
                .addGap(164, 164, 164)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(panelLayout.createSequentialGroup()
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator2))
                    .addGroup(panelLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(lblRequestPatientId, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblRequestPatientName, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblSlotId, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator3))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator7))
                    .addGroup(panelLayout.createSequentialGroup()
                        .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelLayout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(panelLayout.createSequentialGroup()
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(336, 336, 336)
                                        .addComponent(btn_export_shift))
                                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 709, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(panelLayout.createSequentialGroup()
                                .addGap(42, 42, 42)
                                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel22, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel28, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 102, Short.MAX_VALUE)
                                    .addComponent(jLabel33, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(panelLayout.createSequentialGroup()
                                        .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(cbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(panelLayout.createSequentialGroup()
                                        .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(lblAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 532, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(panelLayout.createSequentialGroup()
                                        .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(lblRequestBy, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSubmit, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42))
        );
        panelLayout.setVerticalGroup(
            panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 9, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRequestPatientId)
                    .addComponent(lblRequestPatientName)
                    .addComponent(lblSlotId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel37)
                        .addComponent(lblRequestBy))
                    .addComponent(jLabel22, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(18, 18, 18)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel38)
                    .addComponent(cbReportType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28))
                .addGap(18, 18, 18)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel33)
                    .addComponent(jLabel39)
                    .addComponent(lblAmount))
                .addGap(18, 18, 18)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnClear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSubmit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(34, 34, 34)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(btn_export_shift, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(266, 266, 266))
        );

        LabReportPanel.setViewportView(panel);

        card_layout_container.add(LabReportPanel, "Lab Report");
        LabReportPanel.getAccessibleContext().setAccessibleName("");

        Leave_Request.setBackground(new java.awt.Color(202, 219, 231));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(13, 59, 102));
        jLabel3.setText("Doctor Leave");

        jTabbedPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTabbedPane1MouseClicked(evt);
            }
        });

        jPanel4.setBackground(new java.awt.Color(202, 219, 231));

        jButton5.setText("Submit");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        lblDoctorName.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        lblDoctorName.setForeground(new java.awt.Color(60, 109, 156));
        lblDoctorName.setText("x");

        lblDoctorId.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        lblDoctorId.setForeground(new java.awt.Color(60, 109, 156));
        lblDoctorId.setText("x");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(60, 109, 156));
        jLabel27.setText("Description:");

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(60, 109, 156));
        jLabel30.setText("Leave Type:");

        cbLeaveType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Leave Type", "Annual", "Medical", "Maternity", "Unpaid" }));

        lblRequestDate.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        lblRequestDate.setForeground(new java.awt.Color(60, 109, 156));
        lblRequestDate.setText("date");

        taDescription.setColumns(20);
        taDescription.setRows(5);
        jScrollPane11.setViewportView(taDescription);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(60, 109, 156));
        jLabel31.setText("Start Date:");

        jLabel40.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(60, 109, 156));
        jLabel40.setText("End Date:");

        jSeparator5.setForeground(new java.awt.Color(170, 169, 169));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator5)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(lblDoctorId, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDoctorName, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblRequestDate, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton5)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel27)
                                .addComponent(jLabel30)
                                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addGap(184, 184, 184)
                                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(cbLeaveType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel4Layout.createSequentialGroup()
                                            .addComponent(dateChooserStart, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(115, 115, 115)
                                            .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(dateChooserEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addComponent(jScrollPane11)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 102, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDoctorName)
                    .addComponent(lblDoctorId)
                    .addComponent(lblRequestDate))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(cbLeaveType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel31)
                    .addComponent(dateChooserStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateChooserEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel40))
                .addGap(18, 18, 18)
                .addComponent(jLabel27)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(jButton5)
                .addContainerGap(64, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Leave Request", jPanel4);

        jPanel3.setBackground(new java.awt.Color(202, 219, 231));

        jscrollpane.setBackground(new java.awt.Color(202, 219, 231));

        tblRequestLeave.setBackground(new java.awt.Color(202, 219, 231));
        tblRequestLeave.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Request Date", "Request Type", "Description", "Start Date", "End Date", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRequestLeave.getTableHeader().setReorderingAllowed(false);
        tblRequestLeave.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                tblRequestLeaveMouseMoved(evt);
            }
        });
        jscrollpane.setViewportView(tblRequestLeave);
        if (tblRequestLeave.getColumnModel().getColumnCount() > 0) {
            tblRequestLeave.getColumnModel().getColumn(0).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(0).setPreferredWidth(20);
            tblRequestLeave.getColumnModel().getColumn(1).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(1).setPreferredWidth(20);
            tblRequestLeave.getColumnModel().getColumn(2).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(2).setPreferredWidth(20);
            tblRequestLeave.getColumnModel().getColumn(3).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblRequestLeave.getColumnModel().getColumn(4).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(4).setPreferredWidth(30);
            tblRequestLeave.getColumnModel().getColumn(5).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(5).setPreferredWidth(30);
            tblRequestLeave.getColumnModel().getColumn(6).setResizable(false);
            tblRequestLeave.getColumnModel().getColumn(6).setPreferredWidth(30);
        }

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jscrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
                .addGap(44, 44, 44))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jscrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 156, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Past Leave Request", jPanel3);

        javax.swing.GroupLayout Leave_RequestLayout = new javax.swing.GroupLayout(Leave_Request);
        Leave_Request.setLayout(Leave_RequestLayout);
        Leave_RequestLayout.setHorizontalGroup(
            Leave_RequestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Leave_RequestLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(Leave_RequestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 776, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        Leave_RequestLayout.setVerticalGroup(
            Leave_RequestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Leave_RequestLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(116, Short.MAX_VALUE))
        );

        card_layout_container.add(Leave_Request, "Leave Request");

        Profile.setPreferredSize(new java.awt.Dimension(791, 950));

        jPanel5.setBackground(new java.awt.Color(202, 219, 231));
        jPanel5.setPreferredSize(new java.awt.Dimension(785, 950));

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(31, 78, 121));
        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel46.setText("Profile");

        DoctorID.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DoctorID.setForeground(new java.awt.Color(31, 78, 121));
        DoctorID.setText("Doctor ID:");

        lblProfilePic.setForeground(new java.awt.Color(255, 255, 255));
        lblProfilePic.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblProfilePic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblProfilePicMouseClicked(evt);
            }
        });

        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(31, 78, 121));
        jLabel82.setText("Department:");

        DOB.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DOB.setForeground(new java.awt.Color(31, 78, 121));
        DOB.setText("DOB:");

        lblGender1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblGender1.setForeground(new java.awt.Color(31, 78, 121));
        lblGender1.setText("Gender:");

        lblName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblName.setForeground(new java.awt.Color(31, 78, 121));
        lblName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblChangePwd.setForeground(new java.awt.Color(0, 102, 153));
        lblChangePwd.setText("Change Password");
        lblChangePwd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblChangePwd.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblChangePwdMouseClicked(evt);
            }
        });

        btn_edit_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_edit_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_edit_profile.setText("Edit Profile");
        btn_edit_profile.setBorderPainted(false);
        btn_edit_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_edit_profile.setFocusPainted(false);
        btn_edit_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_edit_profile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btn_edit_profileMouseClicked(evt);
            }
        });
        btn_edit_profile.addActionListener(this::btn_edit_profileActionPerformed);

        jPanel29.setBackground(new java.awt.Color(202, 219, 231));
        jPanel29.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Professional Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel29.setForeground(new java.awt.Color(31, 78, 121));

        jLabel90.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel90.setForeground(new java.awt.Color(31, 78, 121));
        jLabel90.setText("Qualifications:");

        lb_qualifications.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_qualifications.setForeground(new java.awt.Color(0, 0, 0));

        jLabel91.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel91.setForeground(new java.awt.Color(31, 78, 121));
        jLabel91.setText("Biography:");

        jScrollPane10.setBorder(null);

        ta_biography.setBackground(new java.awt.Color(228, 238, 245));
        ta_biography.setColumns(20);
        ta_biography.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_biography.setLineWrap(true);
        ta_biography.setRows(1);
        ta_biography.setWrapStyleWord(true);
        ta_biography.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 5, 3, 5));
        ta_biography.setMargin(new java.awt.Insets(0, 0, 0, 0));
        jScrollPane10.setViewportView(ta_biography);

        jLabel92.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel92.setForeground(new java.awt.Color(31, 78, 121));
        jLabel92.setText("Email:");

        tfEmail.setBackground(new java.awt.Color(228, 238, 245));
        tfEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfEmail.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        tfEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                tfEmailFocusLost(evt);
            }
        });
        tfEmail.addActionListener(this::tfEmailActionPerformed);

        jLabel93.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel93.setForeground(new java.awt.Color(31, 78, 121));
        jLabel93.setText("Phone Number:");

        tfPhoneNum.setBackground(new java.awt.Color(228, 238, 245));
        tfPhoneNum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfPhoneNum.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        tfPhoneNum.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                tfPhoneNumFocusLost(evt);
            }
        });

        jLabel94.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel94.setForeground(new java.awt.Color(31, 78, 121));
        jLabel94.setText("Available Slot");

        jSeparator4.setForeground(new java.awt.Color(170, 169, 169));

        jLabel95.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel95.setForeground(new java.awt.Color(31, 78, 121));
        jLabel95.setText("Select Shift:");

        jLabel96.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel96.setForeground(new java.awt.Color(31, 78, 121));
        jLabel96.setText("Slot Duration:");

        cbShiftSelection.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbShiftSelection.addActionListener(this::cbShiftSelectionActionPerformed);

        cbSlotDuration.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "15", "30" }));
        cbSlotDuration.addActionListener(this::cbSlotDurationActionPerformed);

        btnGenerateSlot.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGenerateSlot.setForeground(new java.awt.Color(0, 102, 153));
        btnGenerateSlot.setText("Generate Slot");
        btnGenerateSlot.setBorderPainted(false);
        btnGenerateSlot.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGenerateSlot.setFocusPainted(false);
        btnGenerateSlot.setPreferredSize(new java.awt.Dimension(130, 31));
        btnGenerateSlot.addItemListener(this::btnGenerateSlotItemStateChanged);
        btnGenerateSlot.addActionListener(this::btnGenerateSlotActionPerformed);

        javax.swing.GroupLayout jPanel29Layout = new javax.swing.GroupLayout(jPanel29);
        jPanel29.setLayout(jPanel29Layout);
        jPanel29Layout.setHorizontalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel29Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addComponent(jLabel94)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jSeparator4)
                            .addGroup(jPanel29Layout.createSequentialGroup()
                                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel29Layout.createSequentialGroup()
                                        .addComponent(jLabel90, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(lb_qualifications, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel29Layout.createSequentialGroup()
                                        .addComponent(jLabel91, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel29Layout.createSequentialGroup()
                                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel92, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel93, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(86, 86, 86)
                                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(tfEmail)
                                            .addComponent(tfPhoneNum, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 50, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(jPanel29Layout.createSequentialGroup()
                        .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel29Layout.createSequentialGroup()
                                .addComponent(jLabel95, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cbShiftSelection, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(46, 46, 46))
                            .addGroup(jPanel29Layout.createSequentialGroup()
                                .addComponent(jLabel96, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cbSlotDuration, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnGenerateSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(53, 53, 53))))
        );
        jPanel29Layout.setVerticalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel29Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel92, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel93, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfPhoneNum, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel91)
                    .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel90)
                    .addComponent(lb_qualifications, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel94, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel95)
                    .addComponent(cbShiftSelection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel96)
                    .addComponent(cbSlotDuration, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerateSlot, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        lblDoctorID.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDoctorID.setForeground(new java.awt.Color(31, 78, 121));

        lblDepartment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDepartment.setForeground(new java.awt.Color(31, 78, 121));

        lblDOB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDOB.setForeground(new java.awt.Color(31, 78, 121));

        lblGender.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblGender.setForeground(new java.awt.Color(31, 78, 121));

        jSeparator1.setForeground(new java.awt.Color(170, 169, 169));

        jPanel20.setBackground(new java.awt.Color(202, 219, 231));
        jPanel20.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Account Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel20.setForeground(new java.awt.Color(31, 78, 121));
        jPanel20.setPreferredSize(new java.awt.Dimension(353, 242));

        jLabel69.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel69.setForeground(new java.awt.Color(31, 78, 121));
        jLabel69.setText("Account Status:");

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel70.setForeground(new java.awt.Color(31, 78, 121));
        jLabel70.setText("Role:");

        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel71.setForeground(new java.awt.Color(31, 78, 121));
        jLabel71.setText("Last Login:");

        jLabel72.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel72.setForeground(new java.awt.Color(31, 78, 121));
        jLabel72.setText("Account Created:");

        jLabel73.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel73.setForeground(new java.awt.Color(31, 78, 121));
        jLabel73.setText("Last Password Change:");

        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblRole.setForeground(new java.awt.Color(0, 0, 0));

        lblLastLogin.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblLastLogin.setForeground(new java.awt.Color(0, 0, 0));

        lblLastPasswordChange.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblLastPasswordChange.setForeground(new java.awt.Color(0, 0, 0));

        lblAccStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAccStatus.setForeground(new java.awt.Color(0, 0, 0));

        lblAccCreated.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAccCreated.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel70, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel69, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel71, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel73, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel72, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblAccStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblRole, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel20Layout.createSequentialGroup()
                                .addGap(188, 188, 188)
                                .addComponent(lblLastLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblLastPasswordChange, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAccCreated, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(50, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel70, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRole, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel69, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAccStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel71, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLastLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel73, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLastPasswordChange, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel72)
                    .addComponent(lblAccCreated, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(58, 58, 58))
        );

        btn_save_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_save_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_save_profile.setText("Save Changes");
        btn_save_profile.setBorderPainted(false);
        btn_save_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_save_profile.setFocusPainted(false);
        btn_save_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_save_profile.addActionListener(this::btn_save_profileActionPerformed);

        btn_cancel_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_cancel_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_cancel_profile.setText("Cancel");
        btn_cancel_profile.setBorderPainted(false);
        btn_cancel_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cancel_profile.setFocusPainted(false);
        btn_cancel_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_cancel_profile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btn_cancel_profileMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(DoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblDoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(lblGender1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblGender, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(DOB, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblDOB, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 317, Short.MAX_VALUE)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblChangePwd, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblProfilePic, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(15, 15, 15))))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel29, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_cancel_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btn_save_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 12, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblChangePwd)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel46)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(DoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblDoctorID, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(19, 19, 19)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(DOB, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblDOB, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblGender1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblGender, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblProfilePic, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel29, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btn_cancel_profile, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_save_profile, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(45, Short.MAX_VALUE))
        );

        Profile.setViewportView(jPanel5);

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
                .addContainerGap())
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

    private void btnAddVitalSignsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddVitalSignsActionPerformed
        String systolicStr = tfSystolic.getText().trim();
        String diastolicStr = tfDiastolic.getText().trim();
        String temperatureStr = tfTemperature.getText().trim();
        String heartRateStr = tfHeartRate.getText().trim();
        
        if (systolicStr.isEmpty() || diastolicStr.isEmpty() || temperatureStr.isEmpty() || heartRateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all vital signs fields!", null, JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!Validator.validateSystolic(systolicStr)) {
            JOptionPane.showMessageDialog(this, "Systolic value out of range! Please enter again.", null, JOptionPane.WARNING_MESSAGE);
            tfSystolic.requestFocus();
            return;
        }
        
        if (!Validator.validateDiastolic(diastolicStr)) {
            JOptionPane.showMessageDialog(this, "Diastolic value out of range! Please enter again.", null, JOptionPane.WARNING_MESSAGE);
            tfDiastolic.requestFocus();
            return;
        }

        int systolic = Integer.parseInt(systolicStr);
        int diastolic = Integer.parseInt(diastolicStr);

        if (systolic <= diastolic) {
            JOptionPane.showMessageDialog(this, "Systolic pressure must be higher than diastolic pressure!", null, JOptionPane.WARNING_MESSAGE);
            tfSystolic.requestFocus();
            return;
        }

        if (!Validator.validateTemperature(temperatureStr)) {
            JOptionPane.showMessageDialog(this, "Temperature is invalid! Please enter again.", null, JOptionPane.WARNING_MESSAGE);
            tfTemperature.requestFocus();
            return;
        }

        if (!Validator.validateHeartRate(heartRateStr)) {
            JOptionPane.showMessageDialog(this, "Heart Rate out of range! Please enter again.", null, JOptionPane.WARNING_MESSAGE);
            tfHeartRate.requestFocus();
            return;
        }

        double temperature = Double.parseDouble(temperatureStr);
        int heartRate = Integer.parseInt(heartRateStr);
        String bloodPressure = systolic + "/" + diastolic;

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String formattedDateTime = now.format(formatter);

        DefaultTableModel model = (DefaultTableModel) tableVitalSigns.getModel();
        model.addRow(new Object[]{formattedDateTime, bloodPressure, temperature, heartRate});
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
        
        int viewRow = tableAppointmentList.getSelectedRow();
        int selectedRow = tableAppointmentList.convertRowIndexToModel(viewRow);

        DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();

        String slotId = model.getValueAt(selectedRow, 0).toString().trim();
        String patientName = model.getValueAt(selectedRow, 2).toString().trim();
        String patientId = model.getValueAt(selectedRow, 3).toString().trim();

        lblSlotId.setText(slotId);
        lblRequestPatientId.setText(patientId);
        lblRequestPatientName.setText(patientName);
        lblRequestBy.setText(currentDoctor.getUserId() + " - " + currentDoctor.getName()
        );

        cardLayout.show(card_layout_container, "LabReport");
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
        try {
            displayProfile();
        } catch (IOException e) {
            System.out.println("Error" + e.getMessage());
        }
    }//GEN-LAST:event_lblProfileMouseClicked

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
         try {
            
            if (!allFieldsFilled("Leave Request")) {
                JOptionPane.showMessageDialog(this,"Please fill in all information.", "Input Error", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            if (cbLeaveType.getSelectedItem() == null || "Select Leave Type".equals(cbLeaveType.getSelectedItem().toString())){
                JOptionPane.showMessageDialog(this, "Please select a leave type.");
                return;
            }
            
            LocalDate leaveStart = dateChooserStart.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate leaveEnd = dateChooserEnd.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            if(!Validator.validateLeaveDate(leaveStart, leaveEnd)){
                
                JOptionPane.showMessageDialog(this, "Invalid dates. Please check the end date and start date.");
                
            }else{
                String leaveType = cbLeaveType.getSelectedItem().toString();
                String description = taDescription.getText().trim();

                String doctorInfo = currentDoctor.getUserId() + " - " + currentDoctor.getName();

                LeaveRequest.submitRequest(
                        doctorInfo,
                        leaveType,
                        description,
                        leaveStart,
                        leaveEnd
                );    

                TableLoader leaveRequestTableLoader = new TableLoader(FilePath.LEAVE_REQUEST.get(), tblRequestLeave);
                leaveRequestTableLoader.loadLeaveRequestToTable(currentDoctorId, 0, 3, 2, 4, 5, 6, 7);         
                clearAllFields("Leave Request");                
            }
 
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Unable to submit leave request: " + ex.getMessage(),"Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace(); 
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void lb_logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_logoutMouseClicked
        int logout = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
        if (logout == JOptionPane.YES_OPTION) {
            this.dispose();
            login_page login = new login_page();
            login.selectRole("staff");
            login.setVisible(true);
        }
    }//GEN-LAST:event_lb_logoutMouseClicked

    private void tableAppointmentListMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableAppointmentListMouseClicked
        if(evt.getClickCount() != 2){
            return;
        }

        int viewRow = tableAppointmentList.getSelectedRow();

        if(viewRow != -1){
            int selectedRow = tableAppointmentList.convertRowIndexToModel(viewRow);

            DefaultTableModel model = (DefaultTableModel) tableAppointmentList.getModel();
            Object patientIdObj = model.getValueAt(selectedRow, 3);
            Object patientNameObj = model.getValueAt(selectedRow, 2);
            Object slotIdObj = model.getValueAt(selectedRow, 0);

            if(patientIdObj == null || patientNameObj == null) {
                return;
            }

            String selectedPatientId = patientIdObj.toString().trim();
            String selectedPatientName = patientNameObj.toString().trim();
            String selectedSlotId = slotIdObj.toString().trim();

            if (selectedPatientId.isEmpty() || selectedPatientName.isEmpty()) {
                return;
            }

            clearAllFields("Vital Sign");
            clearAllFields("Prescription");
            clearAllFields("Consultation Notes");
            

            this.currentPatientId = selectedPatientId;
            this.currentPatientName = selectedPatientName;
            this.currentSlotId = selectedSlotId;
            this.medicalHistoryObj = new MedicalHistory(this.currentPatientId);

            lblPatientId.setText(currentPatientId);
            lblPrescriptionName.setText(currentPatientName);

            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            lblPrescriptionDateTime.setText(now.format(formatter));

            TableLoader vitalSignsTableLoader = new TableLoader(FilePath.MEDICAL_HISTORY.get(), tableVitalSigns);
            vitalSignsTableLoader.loadVitalSignsToTable(currentPatientId);

            cardLayout.show(card_layout_container, "VitalSign");
            
            lblRequestPatientId.setText(currentPatientId);  
            lblRequestPatientName.setText(currentPatientName);
            lblRequestBy.setText(currentDoctorId);
            lblSlotId.setText(currentSlotId);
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

    private void jLabel15MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel15MouseClicked
        if (!allFieldsFilled("Vital Sign")) {
            JOptionPane.showMessageDialog(this, "Please fill in all details!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String notes = taConsultationNotes.getText().trim();
        String rx    = taRx.getText().trim();
        String sig   = taSig.getText().trim();
        String disp  = tfDisp.getText().trim();
        String rf    = tfRf.getText().trim();

        try {
            medicalHistoryObj.saveMedicalHistory(
                currentDoctorId,
                currentPatientId,
                tableVitalSigns,
                notes,
                rx,
                sig,
                disp,
                rf
            );

            JOptionPane.showMessageDialog(this, "Medical history saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadMedicalHistory();
//            clearAllFields();

            CardLayout cardLayout = (CardLayout) card_layout_container.getLayout();
            cardLayout.show(card_layout_container, "Appointment");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to save medical history: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_jLabel15MouseClicked

    private void btn_edit_profileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_edit_profileActionPerformed

    }//GEN-LAST:event_btn_edit_profileActionPerformed

    private void btn_save_profileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_profileActionPerformed
        String id = currentDoctorId;
        String name = lblName.getText();
        String email = tfEmail.getText();
        String phoneNum = tfPhoneNum.getText();
        String biography = ta_biography.getText();

       if (!Validator.validateEmail(email)) {
           return;
       }

       if (!Validator.validatePhoneNum(phoneNum)) {
           return;
       }

       try {
           boolean updated = Doctor.updateProfile(
               id, name, email, phoneNum, biography
           );

           if (updated) {
               JOptionPane.showMessageDialog(
                   this,
                   "Profile updated successfully.",
                   "Success",
                   JOptionPane.INFORMATION_MESSAGE
               );
               setEditMode(false);
           } else {
               JOptionPane.showMessageDialog(
                   this,
                   "Update failed. Please check your inputs.",
                   "Error",
                   JOptionPane.ERROR_MESSAGE
               );
           }
       } catch (IOException ex) {
           JOptionPane.showMessageDialog(
               this,
               "Could not save the profile: " + ex.getMessage(),
               "File Error",
               JOptionPane.ERROR_MESSAGE
           );
       }
    }//GEN-LAST:event_btn_save_profileActionPerformed

    private void cbShiftSelectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbShiftSelectionActionPerformed
        try {
            int selectedIndex = cbShiftSelection.getSelectedIndex();
            
            if (selectedIndex == -1 || shiftIds.isEmpty()) {
                cbSlotDuration.setEnabled(false);
                btnGenerateSlot.setEnabled(false);
                return;
            }
            
            String selectedShiftId = shiftIds.get(selectedIndex);
            
            List<ShiftRoster> all = slotAvailabilityObj.loadAllShifts();
            ShiftRoster target = null;
            
            for (ShiftRoster s : all) {
                if (s.getShiftId().equals(selectedShiftId)) {
                    target = s;
                    break;
                }
            }
            
            if (target == null) {
                cbSlotDuration.setEnabled(false);
                btnGenerateSlot.setEnabled(false);
                return;
            }
            
            boolean isLeave = target.getShiftType().equalsIgnoreCase("Leave");
            boolean slotsExist = checkExistSlots(target);
            
            if (isLeave) {
                JOptionPane.showMessageDialog(this, "This is a Leave day. No slots can be generated.");
                cbSlotDuration.setEnabled(false);
                btnGenerateSlot.setEnabled(false);
            } else if (slotsExist) {
                JOptionPane.showMessageDialog(this, "Slots for this shift have already been generated.");
                cbSlotDuration.setEnabled(false);
                btnGenerateSlot.setEnabled(false);
            } else {
                cbSlotDuration.setEnabled(true);
                btnGenerateSlot.setEnabled(true);
            }
        } catch (IOException ex) {
            System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }//GEN-LAST:event_cbShiftSelectionActionPerformed

    private void btnGenerateSlotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateSlotActionPerformed
        generateSlots();
    }//GEN-LAST:event_btnGenerateSlotActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearAllFields("Lab Request");
        lblSlotId.setText("null");
        lblRequestPatientId.setText("null");
        lblRequestPatientName.setText("null");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        String slotId = lblSlotId.getText().trim();
        String patientId = lblRequestPatientId.getText().trim();
        String requestedBy = lblRequestBy.getText().trim();
        String amountText = lblAmount.getText().trim();

        String reportType = cbReportType.getSelectedItem() == null
                ? ""
                : cbReportType.getSelectedItem().toString().trim();

        if (slotId.equals("null") || patientId.equals("null")|| patientId.equals("null")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an appointment first.",
                    "No Appointment Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (reportType.equalsIgnoreCase("Select Report Type")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a Report Type.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to retrieve the report amount.",
                    "Amount Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            String labRequestId = LabReport.saveLabRequest(
                    slotId,
                    patientId,
                    requestedBy,
                    reportType,
                    amount
            );

            Invoice invoice = new Invoice(
                    patientId,
                    slotId,
                    labRequestId,
                    reportType,
                    amount,
                    LocalDate.now().toString()
            );

            invoice.saveInvoice();

            JOptionPane.showMessageDialog(
                    this,
                    "Lab request submitted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to submit request: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        
        try {
            loadLabRequestTable();
        } catch (IOException ex) {
            System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        clearAllFields("Lab Request");
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void cbSlotDurationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbSlotDurationActionPerformed

    }//GEN-LAST:event_cbSlotDurationActionPerformed

    private void tfEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfEmailActionPerformed

    }//GEN-LAST:event_tfEmailActionPerformed

    private void tfEmailFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tfEmailFocusLost
        String email = tfEmail.getText().trim();
        
        try {
            if(!email.isEmpty() && !Validator.validateEmail(email) && !Validator.emailExists(email)){
                tfEmail.setBackground(java.awt.Color.PINK);
            }else{
                tfEmail.setBackground(java.awt.Color.WHITE);
            }
        } catch (IOException ex) {
            System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }//GEN-LAST:event_tfEmailFocusLost

    private void tfPhoneNumFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tfPhoneNumFocusLost
        String phoneNum = tfPhoneNum.getText().trim();
        
        if(!phoneNum.isEmpty() && !Validator.validatePhoneNum(phoneNum)){
            tfPhoneNum.setBackground(java.awt.Color.PINK);
        }else{
            tfPhoneNum.setBackground(java.awt.Color.WHITE);
        }
    }//GEN-LAST:event_tfPhoneNumFocusLost

    private void lblChangePwdMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblChangePwdMouseClicked
        tfOldPwd.setText("");
        tfNewPwd.setText("");
        tfConfirmPwd.setText("");

        ChangePwdDialog.pack();
        ChangePwdDialog.setLocationRelativeTo(Profile);
        ChangePwdDialog.setVisible(true);
    }//GEN-LAST:event_lblChangePwdMouseClicked

    private void btn_edit_profileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btn_edit_profileMouseClicked
        setEditMode(true);
    }//GEN-LAST:event_btn_edit_profileMouseClicked

    private void btnGenerateSlotItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_btnGenerateSlotItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
        }
    }//GEN-LAST:event_btnGenerateSlotItemStateChanged

    private void lblMedicalHistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblMedicalHistoryMouseClicked
        cardLayout.show(card_layout_container, "Medical History");
        loadMedicalHistory();        
    }//GEN-LAST:event_lblMedicalHistoryMouseClicked

    private void btnViewMedicalHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMedicalHistoryActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnViewMedicalHistoryActionPerformed

    private void btnViewMedicalHistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnViewMedicalHistoryMouseClicked
        int selectedRow = tblMedicalHistory.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this,"Please select a medical history record.");
            return;
        }
        
        int modelRow = tblMedicalHistory.convertRowIndexToModel(selectedRow);
        String historyId = tblMedicalHistory.getModel().getValueAt(modelRow, 0).toString();

        try{
            MedicalHistory history = medicalHistoryObj.getMedicalHistoryByRecordId(historyId);
            if(history == null) {
                JOptionPane.showMessageDialog(this, "Medical history record cannot be found.");
                return;
            }
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            lblHistoryId.setText(history.getHistoryId());
            lblDoctor.setText(history.getDoctorName());
            lblDate.setText(history.getDateTime().format(formatter));
            
            lblBloodPressure.setText(history.getBloodPressure());
            lblTemperature.setText(history.getTemperature() + " °C");
            lblHeartRate.setText(history.getHeartRate() + " bpm");
            
            txtNotes.setText(history.getNotes());
            txtNotes.setCaretPosition(0);
            
            lblRx.setText(history.getRx());
            lblSig.setText(history.getSig());
            lblDisp.setText(history.getDisp());
            lblRefill.setText(history.getRf());

        }catch(IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to load medical history details.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnViewMedicalHistoryMouseClicked

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        clearAllFields("Medical History");
        cardLayout.show(card_layout_container, "VitalSign");
    }//GEN-LAST:event_btnCloseActionPerformed

    private void tblRequestLeaveMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRequestLeaveMouseMoved
        int row = tblRequestLeave.rowAtPoint(evt.getPoint());
        int col = tblRequestLeave.columnAtPoint(evt.getPoint());

        if (row > -1 && col > -1) {
            Object value = tblRequestLeave.getValueAt(row, col);

            if (value != null && !value.toString().isBlank()) {
                tblRequestLeave.setToolTipText(
                    "<html><p width='250'>" + value.toString() + "</p></html>"
                );
            } else {
                tblRequestLeave.setToolTipText(null);
            }
        }
    }//GEN-LAST:event_tblRequestLeaveMouseMoved

    private void calendarAppointmentPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_calendarAppointmentPropertyChange
        if ("date".equals(evt.getPropertyName())) {
            applyFilters();
        }
    }//GEN-LAST:event_calendarAppointmentPropertyChange

    private void cbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStatusActionPerformed
        applyFilters();
    }//GEN-LAST:event_cbStatusActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        cbStatus.setSelectedItem("All");

        TableRowSorter<DefaultTableModel> sorter =
                (TableRowSorter<DefaultTableModel>)
                tableAppointmentList.getRowSorter();

        if (sorter != null) {
            sorter.setRowFilter(null);
            JOptionPane.showMessageDialog(this, "All appointments are now displayed.", "Filter Cleared",JOptionPane.INFORMATION_MESSAGE);
            calendarAppointment.setDate(null);
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void lblProfilePicMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblProfilePicMouseClicked
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(Profile);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                File profileFolder = new File("src/images/profilePic");
                if (!profileFolder.exists()) {
                    profileFolder.mkdir();
                }

                String filename = selectedFile.getName();
                String extension = filename.substring(filename.lastIndexOf("."));
                File destination = new File(profileFolder, currentDoctorId + extension);
                Files.copy(selectedFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

                ProfilePicHandler profileHandler = new ProfilePicHandler();
                profileHandler.uploadProfilePic(destination.getAbsolutePath(), lblProfilePic);

                JOptionPane.showMessageDialog(null, "Profile picture uploaded successfully.");
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_lblProfilePicMouseClicked

    private void jTabbedPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTabbedPane1MouseClicked

    }//GEN-LAST:event_jTabbedPane1MouseClicked

    private void btn_cancel_profileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btn_cancel_profileMouseClicked
        int choice = JOptionPane.showConfirmDialog(
            this, "Discard all unsaved changes?", "Confirm Cancel", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                displayProfile();
                setEditMode(false);
            } catch (IOException ex) {
                System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }//GEN-LAST:event_btn_cancel_profileMouseClicked

    private void btnChangePwdItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_btnChangePwdItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_btnChangePwdItemStateChanged

    private void btnChangePwdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePwdActionPerformed
        String oldPassword = new String(tfOldPwd.getPassword());
        String newPassword = new String(tfNewPwd.getPassword());
        String confirmPassword = new String(tfConfirmPwd.getPassword());
        
        if (oldPassword.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in both fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (oldPassword.equals(newPassword)) {
            JOptionPane.showMessageDialog(this, "New password must be different from old password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPassword.equals(confirmPassword)){
            JOptionPane.showMessageDialog(this, "New password and confirm password does not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            boolean changed = currentDoctor.changeAndSavePassword(oldPassword, newPassword);
            if (!changed) {
                JOptionPane.showMessageDialog(this, "Old password is incorrect.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "Password changed successfully.");
            tfOldPwd.setText("");
            tfNewPwd.setText("");
            tfConfirmPwd.setText("");
            displayProfile();
            ChangePwdDialog.dispose();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnChangePwdActionPerformed

    private void btnChangePwd1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_btnChangePwd1ItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_btnChangePwd1ItemStateChanged

    private void btnChangePwd1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePwd1ActionPerformed
        ChangePwdDialog.dispose();
        tfOldPwd.setText("");
        tfNewPwd.setText("");
        tfConfirmPwd.setText("");
    }//GEN-LAST:event_btnChangePwd1ActionPerformed

    private void cbReportTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbReportTypeActionPerformed
        updateLabRequestAmount();
    }//GEN-LAST:event_cbReportTypeActionPerformed

    private void btn_export_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_export_shiftActionPerformed
        int selectedRow = tblLabResult.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a lab report first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {
            
            Object idValue =
                    tblLabResult.getValueAt(
                            selectedRow,
                            0
                    );

            if (idValue == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid lab request ID.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            String labRequestId =
                    idValue.toString().trim();

            String[] record =
                    LabReport.getLabRequestById(
                            labRequestId
                    );

            if (record == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Lab request not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            if (record.length < 9) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid lab request data.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            String patientId = record[2];
            String reportType = record[4];
            String date = record[6];
            String status = record[7];
            String reportFile = record[8];

            if (status == null
                    || !"Completed".equalsIgnoreCase(
                            status.trim()
                    )) {

                JOptionPane.showMessageDialog(
                        this,
                        "This lab report is not completed yet.\n"
                        + "Status: " + status,
                        "Cannot Export",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (reportFile == null
                    || reportFile.isBlank()
                    || reportFile.trim().equals("-")) {

                JOptionPane.showMessageDialog(
                        this,
                        "No report image has been uploaded yet.",
                        "Cannot Export",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            LabReportExporter exporter =
                    new LabReportExporter(
                            "Laboratory Report"
                    );

        try {
            exporter.exportLabReportPdf(
                    patientId,
                    reportType,
                    date,
                    reportFile
            );
        } catch (Exception ex) {
            System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to export PDF:\n"
                    + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btn_export_shiftActionPerformed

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
                new DoctorFrame("DT032").setVisible(true);
            } catch (IOException ex) {
                System.getLogger(DoctorFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });
    }
    
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Appoinment;
    private javax.swing.JPanel ChangePwDialog;
    private javax.swing.JDialog ChangePwdDialog;
    private javax.swing.JLabel DOB;
    private javax.swing.JLabel DoctorID;
    private javax.swing.JLabel DoctorID1;
    private javax.swing.JLabel DoctorID2;
    private javax.swing.JLabel DoctorID3;
    private javax.swing.JScrollPane LabReportPanel;
    private javax.swing.JPanel Leave_Request;
    private javax.swing.JScrollPane MedicalHistory;
    private javax.swing.JPanel MedicalHistory1;
    private javax.swing.JScrollPane Profile;
    private javax.swing.JButton btnAddVitalSigns;
    private javax.swing.JButton btnChangePwd;
    private javax.swing.JButton btnChangePwd1;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnGenerateSlot;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JButton btnViewMedicalHistory;
    private javax.swing.JButton btn_cancel_profile;
    private javax.swing.JButton btn_edit_profile;
    private javax.swing.JButton btn_export_shift;
    private javax.swing.JButton btn_save_profile;
    private com.toedter.calendar.JDateChooser calendarAppointment;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JComboBox<String> cbLeaveType;
    private javax.swing.JComboBox<String> cbReportType;
    private javax.swing.JComboBox<String> cbShiftSelection;
    private javax.swing.JComboBox<String> cbSlotDuration;
    private javax.swing.JComboBox<String> cbStatus;
    private com.toedter.calendar.JDateChooser dateChooserEnd;
    private com.toedter.calendar.JDateChooser dateChooserStart;
    private javax.swing.JScrollPane fc;
    private javax.swing.JFileChooser fileChooser;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton5;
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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPasswordField jPasswordField3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JScrollPane jscrollpane;
    private javax.swing.ButtonGroup labRequestPriority;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_logout;
    private javax.swing.JLabel lb_qualifications;
    private javax.swing.JLabel lblAccCreated;
    private javax.swing.JLabel lblAccStatus;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JLabel lblAppointment;
    private javax.swing.JLabel lblBloodPressure;
    private javax.swing.JLabel lblChangePwd;
    private javax.swing.JLabel lblDOB;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDepartment;
    private javax.swing.JLabel lblDisp;
    private javax.swing.JLabel lblDoctor;
    private javax.swing.JLabel lblDoctorID;
    private javax.swing.JLabel lblDoctorId;
    private javax.swing.JLabel lblDoctorName;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblGender1;
    private javax.swing.JLabel lblHeartRate;
    private javax.swing.JLabel lblHistoryId;
    private javax.swing.JLabel lblLabReport;
    private javax.swing.JLabel lblLastLogin;
    private javax.swing.JLabel lblLastPasswordChange;
    private javax.swing.JLabel lblLeaveRequest;
    private javax.swing.JLabel lblMedicalHistory;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPatientId;
    private javax.swing.JLabel lblPrescriptionDateTime;
    private javax.swing.JLabel lblPrescriptionName;
    private javax.swing.JLabel lblProfile;
    private javax.swing.JLabel lblProfilePic;
    private javax.swing.JLabel lblRefill;
    private javax.swing.JLabel lblRequestBy;
    private javax.swing.JLabel lblRequestDate;
    private javax.swing.JLabel lblRequestPatientId;
    private javax.swing.JLabel lblRequestPatientName;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblRx;
    private javax.swing.JLabel lblSig;
    private javax.swing.JLabel lblSlotId;
    private javax.swing.JLabel lblTemperature;
    private javax.swing.JPanel logVitals_notes;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon;
    private javax.swing.JPanel main_bg;
    private javax.swing.JPanel panel;
    private javax.swing.JPanel pnlHistoryDetailsContent1;
    private javax.swing.JScrollPane scrNotes1;
    private javax.swing.JPanel side_nav;
    private javax.swing.JTextArea taConsultationNotes;
    private javax.swing.JTextArea taDescription;
    private javax.swing.JTextArea taRx;
    private javax.swing.JTextArea taSig;
    private javax.swing.JTextArea ta_biography;
    private javax.swing.JTable tableAppointmentList;
    private javax.swing.JTable tableVitalSigns;
    private javax.swing.JTable tblLabResult;
    private javax.swing.JTable tblMedicalHistory;
    private javax.swing.JTable tblRequestLeave;
    private javax.swing.JPasswordField tfConfirmPwd;
    private javax.swing.JTextField tfDiastolic;
    private javax.swing.JTextField tfDisp;
    private javax.swing.JTextField tfEmail;
    private javax.swing.JTextField tfHeartRate;
    private javax.swing.JPasswordField tfNewPwd;
    private javax.swing.JPasswordField tfOldPwd;
    private javax.swing.JTextField tfPhoneNum;
    private javax.swing.JTextField tfRf;
    private javax.swing.JTextField tfSystolic;
    private javax.swing.JTextField tfTemperature;
    private javax.swing.JTextArea txtNotes;
    // End of variables declaration//GEN-END:variables
}
