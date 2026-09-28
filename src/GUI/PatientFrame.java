/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;

import model.Patient;
import com.formdev.flatlaf.FlatLightLaf;
import handler.LoginHandler;
import handler.NavigationHandler;
import handler.ProfilePicHandler;
import java.awt.CardLayout;
import java.awt.Color;      
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import javax.swing.DefaultListModel;
import javax.swing.GroupLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.plaf.basic.BasicProgressBarUI;
import model.Appointment;
import model.Checkup;
import model.Feedback;
import model.FilePath;
import model.MedicalHistory;
import util.FileManager;
import util.TableLoader;

/**
 *
 * @author user
 */
public class PatientFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PatientFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;
    
    private Patient currentPatient;
    private String currentPatientId;
    private Appointment appointmentObj;
    private MedicalHistory medicalHistoryObj;
    private Feedback feedbackObj;
    private Checkup checkupObj;
    private ArrayList<Checkup> activeCheckups = new ArrayList<>();
    private ArrayList<String[]> historyDoctors = new ArrayList<>();
    private ArrayList<String[]> feedbackAppointments = new ArrayList<>();
    private ArrayList<String[]> clinicVisits = new ArrayList<>();
    
    private JLabel[] navigationLabels;

    public PatientFrame(String patientId) throws IOException {
        initComponents();
        
        this.currentPatientId = patientId;
        this.appointmentObj= new Appointment(patientId);
        lblConsultationBaseFee.setText(String.format("*Consultation Base Fee: RM %.2f", appointmentObj.getConsultationBaseFee()));
        this.medicalHistoryObj = new MedicalHistory(patientId);
        this.feedbackObj = new Feedback(patientId);
        this.checkupObj = new Checkup();
        
        //activate navigation tab
        this.navigationLabels = new JLabel[]{lblHome, lblAppointment, lblHistory, lblFeedback, lblProfile};
        
        setLocationRelativeTo(null); // set the window to center
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        //fix the position of JFrame
        Point fixedLocation = getLocation();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                setLocation(fixedLocation);
            }
        });
        
        configureBookingDateSpinner(spnAppointmentDate);
        configureBookingDateSpinner(spnCheckupDate);
        configureHistoryDateSpinners();
        
        GroupLayout layout = (GroupLayout) pnlProfileCompletion.getLayout();
        layout.setHonorsVisibility(btnCompleteProfile, false);
        
        progressProfile.setUI(
            new BasicProgressBarUI(){
                
                protected Color getSelectionForeground(){
                    return Color.WHITE;
                }
                
                protected Color getSelectionBackground(){
                    return Color.DARK_GRAY;
                }
            }
        );
        
        progressProfile.setBackground(new Color(220,230,238));
        progressProfile.setStringPainted(true);
        progressProfile.setBorderPainted(false);
        
        tblAvailableSlots.getTableHeader().setReorderingAllowed(false);
        tblAvailableSlots.getTableHeader().setResizingAllowed(false);
        tblAppointments.getTableHeader().setReorderingAllowed(false);
        tblAppointments.getTableHeader().setResizingAllowed(false);
        tblMedicalHistory.getTableHeader().setReorderingAllowed(false);
        tblMedicalHistory.getTableHeader().setResizingAllowed(false);
        
        loadProfile();
        loadProfileCompletion();  
        loadPendingFeedback();
        loadUpcomingAppointment();
        loadTotalVisits();
        loadLastVisits();
        loadLatestPrescription();
        loadAppointmentDoctors();
        loadActiveCheckups();
                
        
        setEditMode(false);
        btnCheckupBook.setEnabled(false);
        
        
    }
    
    private void configureBookingDateSpinner(JSpinner spinner){
        Calendar todayCalendar = Calendar.getInstance();
        
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        todayCalendar.set(Calendar.MILLISECOND, 0);
        Date today = todayCalendar.getTime();
        
        SpinnerDateModel dateModel = new SpinnerDateModel(today, null, null, Calendar.DAY_OF_MONTH);
        
        spinner.setModel(dateModel);
        
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        dateEditor.getFormat().setLenient(false);
        dateEditor.getTextField().setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);
        spinner.setEditor(dateEditor);
        dateEditor.getTextField().setEditable(true);
        spinner.setEnabled(true);
    }
    
    private String getValidBookingDate(JSpinner spinner){
        try{
            spinner.commitEdit();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this, "Please enter a valid date.");
            spinner.setValue(new Date());
            return null;
        }
        
        Date selectedDate = (Date) spinner.getValue();
        
        Calendar selectedCalendar = Calendar.getInstance();
        selectedCalendar.setTime(selectedDate);
        selectedCalendar.set(Calendar.HOUR_OF_DAY, 0);
        selectedCalendar.set(Calendar.MINUTE, 0);
        selectedCalendar.set(Calendar.SECOND, 0);
        selectedCalendar.set(Calendar.MILLISECOND, 0);

        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        todayCalendar.set(Calendar.MILLISECOND, 0);
        
        if(selectedCalendar.before(todayCalendar)){
            JOptionPane.showMessageDialog(this, "Past dates cannot be selected.");
            spinner.setValue(new Date());
            return null;
        }
        
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(selectedDate);
    }
    
    private void loadProfile(){
        try{
            currentPatient = (Patient)LoginHandler.getUserData(currentPatientId);

            if(currentPatient == null){
                System.out.println("Patient not found.");
                return;
            }

            // Personal Information
            lblUserID.setText(currentPatient.getUserId());
            txtName.setText(currentPatient.getName());
            lblICNum.setText(currentPatient.getIcNum());
            lblGender.setText(currentPatient.getGender());
            lblDOB.setText(currentPatient.getDob().toString());

            // Contact Information
            txtEmail.setText(currentPatient.getEmail());
            txtPhoneNum.setText(currentPatient.getPhoneNum());
            txtEmergencyNum.setText(currentPatient.getEmergencyNum());

            // Medical Information
            String storedBloodType = currentPatient.getBloodType();
            if(storedBloodType == null || storedBloodType.trim().isEmpty() || storedBloodType.trim().equals("-")){
                cmbBloodType.setSelectedIndex(0);
            }else{
                cmbBloodType.setSelectedItem(storedBloodType);
            }

            if(currentPatient.getAllergies() == null || currentPatient.getAllergies().trim().isEmpty()){
                txtAllergies.setText("-");
            }else{
                txtAllergies.setText(currentPatient.getAllergies());
            }

            // Address Information
            if (currentPatient.getAddress() != null){
                txtStreet.setText(currentPatient.getAddress().getStreet());
                txtPostcode.setText(currentPatient.getAddress().getPostcode());
                txtCity.setText(currentPatient.getAddress().getCity());
                txtState.setText(currentPatient.getAddress().getState());
            }else{
                txtStreet.setText("");
                txtPostcode.setText("");
                txtCity.setText("");
                txtState.setText("");
            } 
        }catch(IOException e){
            System.out.println("Error loading profile: " + e.getMessage());
        }
    }
    
    private void setEditMode(boolean editing){
        txtName.setFocusable(editing);
        txtEmail.setFocusable(editing);
        txtPhoneNum.setFocusable(editing);
        txtEmergencyNum.setFocusable(editing);
        cmbBloodType.setEnabled(editing);
        txtAllergies.setFocusable(editing);
        txtStreet.setFocusable(editing);
        txtPostcode.setFocusable(editing);
        txtCity.setFocusable(editing);
        txtState.setFocusable(editing);
        btnEdit.setEnabled(!editing);
        btnSave.setEnabled(editing);
        btnCancelChanges.setEnabled(editing);
    }
    
    private void loadProfileCompletion(){
        if(currentPatient == null){
            progressProfile.setValue(0);
            progressProfile.setString("0% Complete");
            return;
        }
        
        try{
            int percentage = currentPatient.getProfileCompletion();
            progressProfile.setValue(percentage);
            progressProfile.setString(percentage + "% Complete");
            
            if(percentage < 50){
                progressProfile.setForeground(new java.awt.Color(220,80,80));
            }else if(percentage < 100){
                progressProfile.setForeground(new java.awt.Color(255,170,50));
            }else{
                progressProfile.setForeground(new java.awt.Color(60,160,100));
            }
            
            btnCompleteProfile.setVisible(percentage < 100);
            
            progressProfile.repaint();
            
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load profile completion.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadFeedbackAppointments(){
        try{
            feedbackAppointments = feedbackObj.getCompletedAppointments();
            cmbAppointment.removeAllItems();
            cmbAppointment.addItem("Select Appointment");
            
            for(String[] appointment : feedbackAppointments){
                String appointmentDetails = appointment[1] + " | " + appointment[4] + " - " + appointment[5];
                cmbAppointment.addItem(appointmentDetails);
            }
            
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load completed appointments", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadPendingFeedback(){
        try{
            int pendingCount = feedbackObj.getPendingFeedbackCount();
            
            if(pendingCount == 0){
                lblPendingFeedback.setText("You have no appointment waiting for feedback.");
                lblPendingFeedback.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                btnGiveFeedback.setVisible(false);
            }else{
                lblPendingFeedback.setText("You have " + pendingCount + " appointment(s) waiting for feedback.");
                btnGiveFeedback.setVisible(true);
                btnGiveFeedback.setEnabled(true);
            }
        }catch(IOException e){
            lblPendingFeedback.setText("Unable to load pending feedback.");
            btnGiveFeedback.setVisible(false);
        }
    }
    
    private void loadClinicVisits(){
        try{
            clinicVisits = feedbackObj.getCompletedClinicVisits();
            cmbClinicVisit.removeAllItems();
            cmbClinicVisit.addItem("Select Visit");
            for(String[] visit : clinicVisits){
                String visitDetails = visit[0];
                cmbClinicVisit.addItem(visitDetails);
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load completed clinic visits.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadAppointmentSpecialities(){
        try{
            ArrayList<String> specialities = appointmentObj.getSpecialities();
            cmbSpeciality.removeAllItems();
            cmbSpeciality.addItem("Select Speciality");
            
            for(String speciality : specialities){
                cmbSpeciality.addItem(speciality);
            }

        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load appointment specialities.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadAppointmentDoctors() throws IOException {
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        DefaultListModel<String> doctorListModel = new DefaultListModel<>();
        for (String[] doctor : doctors) {
            if (!doctor[2].equals("-")) {
                doctorListModel.addElement(doctor[1]);
            }
        }
         doctorList.setModel(doctorListModel);
    }

    private void clearDoctorFeedbackForm(){
        cmbAppointment.setSelectedIndex(0);
        lblDoctorFeedback.setText("-");
        cmbDoctorRating.setSelectedIndex(0);
        txtDoctorComment.setText("");
    }
    
    private void clearClinicFeedbackForm(){
        cmbClinicVisit.setSelectedIndex(0);
        lblClinic.setText("-");
        cmbClinicRating.setSelectedIndex(0);
        txtClinicComment.setText("");
    }
    
    private boolean confirmClearFeedback(){
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear the form?", "Confirm Clear", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }
    
    private void displayAvailableSlots(ArrayList<String[]> slots){
        TableLoader tableLoader = new TableLoader(FilePath.SLOT_AVAILABILITY.get(), tblAvailableSlots);
        tableLoader.loadDataToTable(slots);
    }
    
    private void displayCheckupSlots(ArrayList<String[]> slots){
        TableLoader tableLoader = new TableLoader(FilePath.SLOT_AVAILABILITY.get(), tblCheckupSlots);
        tableLoader.loadDataToTable(slots);
    }
    
    private void loadAllAvailableSlots(){
        try{
            ArrayList<String[]> slots = appointmentObj.getAvailableSlots();
            displayAvailableSlots(slots);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load available slots", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }
    
    private void loadPatientAppointments(){
        try{
            ArrayList<String[]> appointments = appointmentObj.getPatientAppointments();
            TableLoader tableLoader = new TableLoader(FilePath.APPOINTMENT.get(), tblAppointments);
            tableLoader.loadDataToTable(appointments);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load your appointments.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadUpcomingAppointment(){
        try{
            String[] appointment = appointmentObj.getUpcomingAppointment();
            if(appointment == null){
                lblAppointmentDate.setText("-");
                lblAppointmentTime.setText("-");
                lblDoctorName.setText("-");
                lblStatus.setText("None");
                return;
            }
            
            lblAppointmentDate.setText(appointment[0]);
            lblAppointmentTime.setText(appointment[1]);
            lblDoctorName.setText("DR. " + appointment[2]);
            lblStatus.setText(appointment[3]);
        }catch(IOException e){
            lblAppointmentDate.setText("-");
            lblAppointmentTime.setText("-");
            lblDoctorName.setText("-");
            lblStatus.setText("Unable to load");
        }
    }
    
    private void configureHistoryDateSpinners(){
        Calendar fromCalendar = Calendar.getInstance();
        fromCalendar.add(Calendar.MONTH, -1);
        Date fromDate = fromCalendar.getTime();
        Date toDate = new Date();

        spnFromDate.setModel(
                new SpinnerDateModel(
                        fromDate,
                        null,
                        null,
                        Calendar.DAY_OF_MONTH
                )
        );

        spnToDate.setModel(
                new SpinnerDateModel(
                        toDate,
                        null,
                        null,
                        Calendar.DAY_OF_MONTH
                )
        );

        JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(spnFromDate, "yyyy-MM-dd");
        JSpinner.DateEditor toEditor = new JSpinner.DateEditor(spnToDate, "yyyy-MM-dd");

        fromEditor.getFormat().setLenient(false);
        toEditor.getFormat().setLenient(false);

        fromEditor.getTextField().setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);
        toEditor.getTextField().setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);

        spnFromDate.setEditor(fromEditor);
        spnToDate.setEditor(toEditor);

        fromEditor.getTextField().setEditable(true);
        toEditor.getTextField().setEditable(true);
    }
    
    private void loadMedicalHistory(){
        try{
            ArrayList<MedicalHistory> histories = medicalHistoryObj.getMedicalHistoryByPatientId();
            displayMedicalHistory(histories);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load medical history", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadHistoryDoctors() {
        try{
            historyDoctors = medicalHistoryObj.getHistoryDoctors();
            cmbDoctorMH.removeAllItems();
            cmbDoctorMH.addItem("All Doctors");

            for(String[] doctor : historyDoctors){
                cmbDoctorMH.addItem(doctor[1]);
            }

        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load medical history doctors.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void displayMedicalHistory(ArrayList<MedicalHistory> histories) throws IOException{
        ArrayList<String[]> historyRows = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for(MedicalHistory history : histories){
            String[] row = {
                history.getHistoryId(), 
                history.getDoctorName(),
                history.getDateTime().format(formatter),
                history.getNotes()
            };
                    
            historyRows.add(row);
        }
        
        TableLoader tableLoader = new TableLoader(FilePath.MEDICAL_HISTORY.get(), tblMedicalHistory);
        tableLoader.loadDataToTable(historyRows);
            
    }
    
    private void clearMedicalHistoryDetails(){
        tblMedicalHistory.clearSelection();
        lblHistoryId.setText("-");
        lblDoctor.setText("-");
        lblDate.setText("-");
        lblBloodPressure.setText("-");
        lblTemperature.setText("-");
        lblHeartRate.setText("-");
        txtNotes.setText("");
        txtNotes.setCaretPosition(0);
        lblRx.setText("-");
        lblSig.setText("-");
        lblDisp.setText("-");
        lblRefill.setText("-"); 
    }
    
    private void loadTotalVisits(){
        try{
            int totalVisits = medicalHistoryObj.getTotalVisits();
            lblTotalVisits.setText(totalVisits + " completed visit(s)");
            lblTotalVisits.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        }catch(IOException e){
            lblTotalVisits.setText("Unable to load");
        }
    }
    
    private void loadLastVisits(){
        try{
            MedicalHistory lastVisit = medicalHistoryObj.getLastVisit();
            if(lastVisit == null){
                lblLastVisit.setText("No previous visit");
            }else{
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                lblLastVisit.setText(lastVisit.getDateTime().format(formatter));
            }
            
            lblLastVisit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        }catch(IOException e){
            lblLastVisit.setText("Unable to load");
        }
    }
    
    private void loadLatestPrescription(){
        try{
            MedicalHistory prescription = medicalHistoryObj.getLatestPrescription();
            if(prescription == null){
                lblPrescription.setText("No prescription");
            }else{
                lblPrescription.setText(prescription.getRx());
            }
            
            lblPrescription.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        }catch(IOException e){
            lblPrescription.setText("Unable to load");
        }
    }
    
    private void loadActiveCheckups(){
        try{
            activeCheckups = checkupObj.getActiveCheckups();
            cmbCheckup.removeAllItems();
            cmbCheckup.addItem("Select Checkup");
            
            for(Checkup checkup : activeCheckups){
                cmbCheckup.addItem(checkup.getCheckupName());
            }
            cmbCheckup.setSelectedIndex(0);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load available checkups.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void pwdIconVisibility(JPasswordField passwordField, JLabel iconLabel) {
        if (passwordField.getEchoChar() == 0) {
            passwordField.setEchoChar('•');
            iconLabel.setText("Show");
        } else {
            passwordField.setEchoChar((char) 0);
            iconLabel.setText("Hide");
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

        ChangePwDialog = new javax.swing.JDialog();
        jPanel25 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        txtOldPassword = new javax.swing.JPasswordField();
        txtNewPassword = new javax.swing.JPasswordField();
        btnSavePassword = new javax.swing.JButton();
        btnCancelPassword = new javax.swing.JButton();
        lb_old_pwd_icon = new javax.swing.JLabel();
        lb_new_pwd_icon = new javax.swing.JLabel();
        doctorListDialog = new javax.swing.JDialog();
        jScrollPane4 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        lblAppDoctorName = new javax.swing.JLabel();
        jLabel85 = new javax.swing.JLabel();
        jLabel86 = new javax.swing.JLabel();
        jLabel87 = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        jLabel89 = new javax.swing.JLabel();
        jLabel90 = new javax.swing.JLabel();
        lblAppDoctorId = new javax.swing.JLabel();
        lblAppDoctorDepartment = new javax.swing.JLabel();
        lblAppDoctorEmail = new javax.swing.JLabel();
        lblAppDoctorPhoneNum = new javax.swing.JLabel();
        lblAppDoctorBio = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        taAppDoctorQualifications = new javax.swing.JTextArea();
        lblAppDoctorPic = new javax.swing.JLabel();
        main_bg = new javax.swing.JPanel();
        side_nav = new javax.swing.JPanel();
        logout_icon = new javax.swing.JLabel();
        lb_logout = new javax.swing.JLabel();
        lblHome = new javax.swing.JLabel();
        lblAppointment = new javax.swing.JLabel();
        lblHistory = new javax.swing.JLabel();
        lblProfile = new javax.swing.JLabel();
        lblFeedback = new javax.swing.JLabel();
        logo_panel = new javax.swing.JPanel();
        lb_HMS = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        card_layout_container = new javax.swing.JPanel();
        home = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        pnlUpcomingAppointment = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblViewDetails = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        lblAppointmentDate = new javax.swing.JLabel();
        lblAppointmentTime = new javax.swing.JLabel();
        lblDoctorName = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        btnViewPrescription = new javax.swing.JButton();
        btnBookAppointment = new javax.swing.JButton();
        lblQuickAccess = new javax.swing.JLabel();
        lblUpcomingAppointment = new javax.swing.JLabel();
        pnlLastVisit = new javax.swing.JPanel();
        lblLastVisit = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        pnlProfileCompletion = new javax.swing.JPanel();
        btnCompleteProfile = new javax.swing.JButton();
        progressProfile = new javax.swing.JProgressBar();
        pnlPrescription = new javax.swing.JPanel();
        lblPrescription = new javax.swing.JLabel();
        pnlTotalVisits = new javax.swing.JPanel();
        lblTotalVisits = new javax.swing.JLabel();
        pnlRecentActivity = new javax.swing.JPanel();
        lblPendingFeedback = new javax.swing.JLabel();
        btnGiveFeedback = new javax.swing.JButton();
        feedback = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        tabbedFeedback = new javax.swing.JTabbedPane();
        pnlDoctorFeedback6 = new javax.swing.JPanel();
        jLabel41 = new javax.swing.JLabel();
        cmbAppointment = new javax.swing.JComboBox<>();
        jLabel42 = new javax.swing.JLabel();
        lblDoctorFeedback = new javax.swing.JLabel();
        jLabel43 = new javax.swing.JLabel();
        cmbDoctorRating = new javax.swing.JComboBox<>();
        jLabel44 = new javax.swing.JLabel();
        btnSubmitDocFeedback = new javax.swing.JButton();
        btnClearDocFeedback = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDoctorComment = new javax.swing.JTextArea();
        pnlClinicFeedback = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        cmbClinicVisit = new javax.swing.JComboBox<>();
        jLabel46 = new javax.swing.JLabel();
        lblClinic = new javax.swing.JLabel();
        jLabel47 = new javax.swing.JLabel();
        cmbClinicRating = new javax.swing.JComboBox<>();
        jLabel48 = new javax.swing.JLabel();
        btnSubmitClinicFeedback = new javax.swing.JButton();
        btnClearClinicFeedback = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtClinicComment = new javax.swing.JTextArea();
        appointment = new javax.swing.JPanel();
        tabbedAppointment = new javax.swing.JTabbedPane();
        pnlMyAppointment = new javax.swing.JPanel();
        scrMyAppointment = new javax.swing.JScrollPane();
        tblAppointments = new javax.swing.JTable();
        btnReschedule = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        jLabel52 = new javax.swing.JLabel();
        pnlBookAppointment = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        jLabel51 = new javax.swing.JLabel();
        cmbDoctor = new javax.swing.JComboBox<>();
        cmbSpeciality = new javax.swing.JComboBox<>();
        btnSearch = new javax.swing.JButton();
        scrAvailableSlots = new javax.swing.JScrollPane();
        tblAvailableSlots = new javax.swing.JTable();
        btnBook = new javax.swing.JButton();
        spnAppointmentDate = new javax.swing.JSpinner();
        lblConsultationBaseFee = new javax.swing.JLabel();
        pnlBookCheckUp = new javax.swing.JPanel();
        jLabel84 = new javax.swing.JLabel();
        cmbCheckup = new javax.swing.JComboBox<>();
        jLabel91 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        txtCheckupDescription = new javax.swing.JTextArea();
        jLabel92 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        txtCheckupAssessments = new javax.swing.JTextArea();
        jLabel93 = new javax.swing.JLabel();
        lblCheckupCategory = new javax.swing.JLabel();
        jLabel94 = new javax.swing.JLabel();
        lblCheckupFee = new javax.swing.JLabel();
        jLabel95 = new javax.swing.JLabel();
        lblCheckupDuration = new javax.swing.JLabel();
        jLabel96 = new javax.swing.JLabel();
        cmbCheckupDoctor = new javax.swing.JComboBox<>();
        jLabel97 = new javax.swing.JLabel();
        spnCheckupDate = new javax.swing.JSpinner();
        btnCheckupSearch = new javax.swing.JButton();
        scrCheckupSlots = new javax.swing.JScrollPane();
        tblCheckupSlots = new javax.swing.JTable();
        btnCheckupBook = new javax.swing.JButton();
        pnDoctor = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        jLabel83 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        doctorList = new javax.swing.JList<>();
        medicalHistory = new javax.swing.JPanel();
        btnClear = new javax.swing.JButton();
        btnSearchMH = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cmbDoctorMH = new javax.swing.JComboBox<>();
        scrMedicalHisotry = new javax.swing.JScrollPane();
        tblMedicalHistory = new javax.swing.JTable();
        btnViewDetails = new javax.swing.JButton();
        scrHistoryDetails = new javax.swing.JScrollPane();
        pnlHistoryDetailsContent = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblHistoryId = new javax.swing.JLabel();
        jLabel53 = new javax.swing.JLabel();
        lblDoctor = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
        lblDate = new javax.swing.JLabel();
        jLabel55 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        jLabel57 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        jLabel81 = new javax.swing.JLabel();
        jLabel82 = new javax.swing.JLabel();
        lblBloodPressure = new javax.swing.JLabel();
        lblTemperature = new javax.swing.JLabel();
        lblHeartRate = new javax.swing.JLabel();
        scrNotes = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();
        lblRx = new javax.swing.JLabel();
        lblSig = new javax.swing.JLabel();
        lblDisp = new javax.swing.JLabel();
        lblRefill = new javax.swing.JLabel();
        jLabel58 = new javax.swing.JLabel();
        spnFromDate = new javax.swing.JSpinner();
        spnToDate = new javax.swing.JSpinner();
        profile = new javax.swing.JPanel();
        pnlPersonalInfo1 = new javax.swing.JPanel();
        jLabel59 = new javax.swing.JLabel();
        jLabel60 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        jLabel62 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        jLabel64 = new javax.swing.JLabel();
        lblICNum = new javax.swing.JLabel();
        lblGender = new javax.swing.JLabel();
        lblUserID = new javax.swing.JLabel();
        lblDOB = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel65 = new javax.swing.JLabel();
        pnlContactInfo = new javax.swing.JPanel();
        jLabel66 = new javax.swing.JLabel();
        jLabel67 = new javax.swing.JLabel();
        jLabel68 = new javax.swing.JLabel();
        jLabel69 = new javax.swing.JLabel();
        txtPhoneNum = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtEmergencyNum = new javax.swing.JTextField();
        pnpMedicalInfo = new javax.swing.JPanel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        txtAllergies = new javax.swing.JTextField();
        cmbBloodType = new javax.swing.JComboBox<>();
        pnlAddressInfo = new javax.swing.JPanel();
        jLabel73 = new javax.swing.JLabel();
        jLabel74 = new javax.swing.JLabel();
        txtStreet = new javax.swing.JTextField();
        jLabel75 = new javax.swing.JLabel();
        txtPostcode = new javax.swing.JTextField();
        jLabel76 = new javax.swing.JLabel();
        txtCity = new javax.swing.JTextField();
        jLabel77 = new javax.swing.JLabel();
        txtState = new javax.swing.JTextField();
        btnEdit = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();
        btnCancelChanges = new javax.swing.JButton();
        btnChangePw = new javax.swing.JButton();

        ChangePwDialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        ChangePwDialog.setUndecorated(true);

        jPanel25.setBackground(new java.awt.Color(235, 243, 248));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Change Password", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(31, 78, 121));
        jLabel13.setText("Old Password:");

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(31, 78, 121));
        jLabel32.setText("New Password:");

        txtOldPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        txtNewPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnSavePassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSavePassword.setText("Save");
        btnSavePassword.addActionListener(this::btnSavePasswordActionPerformed);

        btnCancelPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelPassword.setText("Cancel");
        btnCancelPassword.addActionListener(this::btnCancelPasswordActionPerformed);

        lb_old_pwd_icon.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_old_pwd_icon.setForeground(new java.awt.Color(0, 102, 102));
        lb_old_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_old_pwd_icon.setText("Show");
        lb_old_pwd_icon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_old_pwd_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_old_pwd_iconMouseClicked(evt);
            }
        });

        lb_new_pwd_icon.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_new_pwd_icon.setForeground(new java.awt.Color(0, 102, 102));
        lb_new_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_new_pwd_icon.setText("Show");
        lb_new_pwd_icon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_new_pwd_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_new_pwd_iconMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtOldPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_old_pwd_icon))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtNewPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_new_pwd_icon))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnSavePassword)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCancelPassword)))
                .addGap(29, 29, 29))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel13)
                        .addComponent(txtOldPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_old_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel32)
                        .addComponent(txtNewPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_new_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 46, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSavePassword)
                    .addComponent(btnCancelPassword))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 398, Short.MAX_VALUE)
            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel25Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 263, Short.MAX_VALUE)
            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel25Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        javax.swing.GroupLayout ChangePwDialogLayout = new javax.swing.GroupLayout(ChangePwDialog.getContentPane());
        ChangePwDialog.getContentPane().setLayout(ChangePwDialogLayout);
        ChangePwDialogLayout.setHorizontalGroup(
            ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangePwDialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        ChangePwDialogLayout.setVerticalGroup(
            ChangePwDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangePwDialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jScrollPane4.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        lblAppDoctorName.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblAppDoctorName.setForeground(new java.awt.Color(0, 102, 204));
        lblAppDoctorName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAppDoctorName.setText("Doctor Name");

        jLabel85.setForeground(new java.awt.Color(0, 0, 0));
        jLabel85.setText("Email:");

        jLabel86.setForeground(new java.awt.Color(0, 0, 0));
        jLabel86.setText("Phone Number:");

        jLabel87.setForeground(new java.awt.Color(0, 0, 0));
        jLabel87.setText("Biography:");

        jLabel88.setForeground(new java.awt.Color(0, 0, 0));
        jLabel88.setText("Qualifications:");

        jLabel89.setForeground(new java.awt.Color(0, 0, 0));
        jLabel89.setText("Employee ID:");

        jLabel90.setForeground(new java.awt.Color(0, 0, 0));
        jLabel90.setText("Department:");

        lblAppDoctorId.setForeground(new java.awt.Color(0, 0, 0));
        lblAppDoctorId.setText("DT000");

        lblAppDoctorDepartment.setForeground(new java.awt.Color(0, 0, 0));
        lblAppDoctorDepartment.setText("DT000");

        lblAppDoctorEmail.setForeground(new java.awt.Color(0, 0, 0));
        lblAppDoctorEmail.setText("DT000");

        lblAppDoctorPhoneNum.setForeground(new java.awt.Color(0, 0, 0));
        lblAppDoctorPhoneNum.setText("DT000");

        lblAppDoctorBio.setForeground(new java.awt.Color(0, 0, 0));
        lblAppDoctorBio.setText("DT000");

        jScrollPane5.setBorder(null);
        jScrollPane5.setForeground(new java.awt.Color(0, 0, 0));
        jScrollPane5.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane5.setEnabled(false);

        taAppDoctorQualifications.setEditable(false);
        taAppDoctorQualifications.setBackground(new java.awt.Color(255, 255, 255));
        taAppDoctorQualifications.setColumns(20);
        taAppDoctorQualifications.setForeground(new java.awt.Color(0, 0, 0));
        taAppDoctorQualifications.setLineWrap(true);
        taAppDoctorQualifications.setRows(2);
        taAppDoctorQualifications.setText("DT000");
        taAppDoctorQualifications.setWrapStyleWord(true);
        taAppDoctorQualifications.setBorder(null);
        taAppDoctorQualifications.setFocusable(false);
        jScrollPane5.setViewportView(taAppDoctorQualifications);

        lblAppDoctorPic.setText("jLabel16");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel85, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel87, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel89, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel90, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lblAppDoctorBio, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAppDoctorPhoneNum, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAppDoctorEmail, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAppDoctorId, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAppDoctorDepartment, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 333, Short.MAX_VALUE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(116, 116, 116)
                        .addComponent(lblAppDoctorName, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(191, 191, 191)
                        .addComponent(lblAppDoctorPic, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblAppDoctorPic, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAppDoctorName, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel89, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblAppDoctorId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel90)
                    .addComponent(lblAppDoctorDepartment))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel85)
                    .addComponent(lblAppDoctorEmail))
                .addGap(12, 12, 12)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel86)
                    .addComponent(lblAppDoctorPhoneNum))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel87)
                    .addComponent(lblAppDoctorBio))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel88))
                .addGap(24, 24, 24))
        );

        jScrollPane4.setViewportView(jPanel3);

        javax.swing.GroupLayout doctorListDialogLayout = new javax.swing.GroupLayout(doctorListDialog.getContentPane());
        doctorListDialog.getContentPane().setLayout(doctorListDialogLayout);
        doctorListDialogLayout.setHorizontalGroup(
            doctorListDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        doctorListDialogLayout.setVerticalGroup(
            doctorListDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

        lblHome.setBackground(new java.awt.Color(60, 109, 156));
        lblHome.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblHome.setForeground(new java.awt.Color(255, 255, 255));
        lblHome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHome.setText("Home");
        lblHome.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblHome.setOpaque(true);
        lblHome.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblHomeMouseClicked(evt);
            }
        });

        lblAppointment.setBackground(new java.awt.Color(60, 109, 156));
        lblAppointment.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblAppointment.setForeground(new java.awt.Color(255, 255, 255));
        lblAppointment.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAppointment.setText("Appointment");
        lblAppointment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblAppointment.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblAppointmentMouseClicked(evt);
            }
        });

        lblHistory.setBackground(new java.awt.Color(60, 109, 156));
        lblHistory.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblHistory.setForeground(new java.awt.Color(255, 255, 255));
        lblHistory.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHistory.setText("Medical History");
        lblHistory.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblHistory.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblHistoryMouseClicked(evt);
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

        lblFeedback.setBackground(new java.awt.Color(60, 109, 156));
        lblFeedback.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lblFeedback.setForeground(new java.awt.Color(255, 255, 255));
        lblFeedback.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFeedback.setText("Feedback");
        lblFeedback.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblFeedback.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblFeedbackMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout side_navLayout = new javax.swing.GroupLayout(side_nav);
        side_nav.setLayout(side_navLayout);
        side_navLayout.setHorizontalGroup(
            side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblHome, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblAppointment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblHistory, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
            .addComponent(lblProfile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblFeedback, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(side_navLayout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_logout)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        side_navLayout.setVerticalGroup(
            side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_navLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblHome, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblHistory, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 174, Short.MAX_VALUE)
                .addGroup(side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_logout)
                    .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(59, 59, 59))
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

        home.setBackground(new java.awt.Color(202, 219, 231));
        home.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(13, 59, 102));
        lblWelcome.setText("Welcome");
        home.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 600, -1));

        pnlUpcomingAppointment.setBackground(new java.awt.Color(255, 255, 255));
        pnlUpcomingAppointment.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 220, 229)));
        pnlUpcomingAppointment.setForeground(new java.awt.Color(255, 255, 255));
        pnlUpcomingAppointment.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 102, 102));
        jLabel6.setText("Time:");
        pnlUpcomingAppointment.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 33, 37, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 102, 102));
        jLabel7.setText("Doctor:");
        pnlUpcomingAppointment.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 59, -1, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 102, 102));
        jLabel8.setText("Status:");
        pnlUpcomingAppointment.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 85, -1, -1));

        lblViewDetails.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblViewDetails.setForeground(new java.awt.Color(0, 102, 153));
        lblViewDetails.setText("View Details");
        lblViewDetails.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblViewDetails.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblViewDetailsMouseClicked(evt);
            }
        });
        pnlUpcomingAppointment.add(lblViewDetails, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 100, -1, -1));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 102, 102));
        jLabel14.setText("Date: ");
        pnlUpcomingAppointment.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, -1, -1));

        lblAppointmentDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAppointmentDate.setForeground(new java.awt.Color(0, 102, 102));
        pnlUpcomingAppointment.add(lblAppointmentDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 7, 210, 20));

        lblAppointmentTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAppointmentTime.setForeground(new java.awt.Color(0, 102, 102));
        pnlUpcomingAppointment.add(lblAppointmentTime, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 33, 280, 20));

        lblDoctorName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDoctorName.setForeground(new java.awt.Color(0, 102, 102));
        pnlUpcomingAppointment.add(lblDoctorName, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 59, 240, 20));

        lblStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(0, 102, 102));
        pnlUpcomingAppointment.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 85, 260, 20));

        home.add(pnlUpcomingAppointment, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 760, 120));

        btnViewPrescription.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnViewPrescription.setForeground(new java.awt.Color(0, 102, 153));
        btnViewPrescription.setText("View Prescription");
        btnViewPrescription.setBorder(null);
        btnViewPrescription.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnViewPrescription.setPreferredSize(new java.awt.Dimension(125, 28));
        btnViewPrescription.addActionListener(this::btnViewPrescriptionActionPerformed);
        home.add(btnViewPrescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 80, 138, -1));

        btnBookAppointment.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBookAppointment.setForeground(new java.awt.Color(0, 102, 153));
        btnBookAppointment.setText("Book Appointment");
        btnBookAppointment.setBorder(null);
        btnBookAppointment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBookAppointment.setPreferredSize(new java.awt.Dimension(125, 28));
        btnBookAppointment.addActionListener(this::btnBookAppointmentActionPerformed);
        home.add(btnBookAppointment, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 140, -1));

        lblQuickAccess.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblQuickAccess.setForeground(new java.awt.Color(60, 109, 156));
        lblQuickAccess.setText("Quick Access");
        home.add(lblQuickAccess, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 130, -1));

        lblUpcomingAppointment.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblUpcomingAppointment.setForeground(new java.awt.Color(60, 109, 156));
        lblUpcomingAppointment.setText("Upcoming Appointment");
        home.add(lblUpcomingAppointment, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 238, -1));

        pnlLastVisit.setBackground(new java.awt.Color(255, 255, 255));

        lblLastVisit.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblLastVisit.setForeground(new java.awt.Color(0, 102, 102));

        javax.swing.GroupLayout pnlLastVisitLayout = new javax.swing.GroupLayout(pnlLastVisit);
        pnlLastVisit.setLayout(pnlLastVisitLayout);
        pnlLastVisitLayout.setHorizontalGroup(
            pnlLastVisitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlLastVisitLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLastVisit, javax.swing.GroupLayout.DEFAULT_SIZE, 224, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlLastVisitLayout.setVerticalGroup(
            pnlLastVisitLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblLastVisit, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
        );

        home.add(pnlLastVisit, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 400, 236, 40));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(60, 109, 156));
        jLabel9.setText("Pending Feedback");
        home.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 450, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(60, 109, 156));
        jLabel10.setText("Total Visits");
        home.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 280, -1, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(60, 109, 156));
        jLabel11.setText("Last Visit");
        home.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 370, -1, -1));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(60, 109, 156));
        jLabel12.setText("Latest Prescription");
        home.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, -1, -1));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(60, 109, 156));
        jLabel15.setText("Profile Completion");
        home.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 280, -1, -1));

        pnlProfileCompletion.setBackground(new java.awt.Color(255, 255, 255));

        btnCompleteProfile.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCompleteProfile.setForeground(new java.awt.Color(0, 102, 153));
        btnCompleteProfile.setText("Complete");
        btnCompleteProfile.setBorder(null);
        btnCompleteProfile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCompleteProfile.setPreferredSize(new java.awt.Dimension(125, 28));
        btnCompleteProfile.addActionListener(this::btnCompleteProfileActionPerformed);

        progressProfile.setStringPainted(true);

        javax.swing.GroupLayout pnlProfileCompletionLayout = new javax.swing.GroupLayout(pnlProfileCompletion);
        pnlProfileCompletion.setLayout(pnlProfileCompletionLayout);
        pnlProfileCompletionLayout.setHorizontalGroup(
            pnlProfileCompletionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlProfileCompletionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlProfileCompletionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlProfileCompletionLayout.createSequentialGroup()
                        .addGap(0, 103, Short.MAX_VALUE)
                        .addComponent(btnCompleteProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(progressProfile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlProfileCompletionLayout.setVerticalGroup(
            pnlProfileCompletionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlProfileCompletionLayout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(progressProfile, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCompleteProfile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        home.add(pnlProfileCompletion, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 310, 200, 127));

        pnlPrescription.setBackground(new java.awt.Color(255, 255, 255));

        lblPrescription.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrescription.setForeground(new java.awt.Color(0, 102, 102));

        javax.swing.GroupLayout pnlPrescriptionLayout = new javax.swing.GroupLayout(pnlPrescription);
        pnlPrescription.setLayout(pnlPrescriptionLayout);
        pnlPrescriptionLayout.setHorizontalGroup(
            pnlPrescriptionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrescriptionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPrescription, javax.swing.GroupLayout.DEFAULT_SIZE, 224, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlPrescriptionLayout.setVerticalGroup(
            pnlPrescriptionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrescriptionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPrescription, javax.swing.GroupLayout.DEFAULT_SIZE, 115, Short.MAX_VALUE)
                .addContainerGap())
        );

        home.add(pnlPrescription, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 310, 236, 127));

        pnlTotalVisits.setBackground(new java.awt.Color(255, 255, 255));

        lblTotalVisits.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTotalVisits.setForeground(new java.awt.Color(0, 102, 102));

        javax.swing.GroupLayout pnlTotalVisitsLayout = new javax.swing.GroupLayout(pnlTotalVisits);
        pnlTotalVisits.setLayout(pnlTotalVisitsLayout);
        pnlTotalVisitsLayout.setHorizontalGroup(
            pnlTotalVisitsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTotalVisits, javax.swing.GroupLayout.DEFAULT_SIZE, 236, Short.MAX_VALUE)
        );
        pnlTotalVisitsLayout.setVerticalGroup(
            pnlTotalVisitsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTotalVisits, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
        );

        home.add(pnlTotalVisits, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 310, 236, 40));

        pnlRecentActivity.setBackground(new java.awt.Color(255, 255, 255));

        lblPendingFeedback.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblPendingFeedback.setForeground(new java.awt.Color(0, 102, 102));

        btnGiveFeedback.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGiveFeedback.setForeground(new java.awt.Color(0, 102, 153));
        btnGiveFeedback.setText("Give Feedback");
        btnGiveFeedback.setBorder(null);
        btnGiveFeedback.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGiveFeedback.setPreferredSize(new java.awt.Dimension(125, 28));
        btnGiveFeedback.addActionListener(this::btnGiveFeedbackActionPerformed);

        javax.swing.GroupLayout pnlRecentActivityLayout = new javax.swing.GroupLayout(pnlRecentActivity);
        pnlRecentActivity.setLayout(pnlRecentActivityLayout);
        pnlRecentActivityLayout.setHorizontalGroup(
            pnlRecentActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecentActivityLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPendingFeedback, javax.swing.GroupLayout.DEFAULT_SIZE, 617, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGiveFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlRecentActivityLayout.setVerticalGroup(
            pnlRecentActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlRecentActivityLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRecentActivityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlRecentActivityLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnGiveFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblPendingFeedback, javax.swing.GroupLayout.DEFAULT_SIZE, 78, Short.MAX_VALUE))
                .addContainerGap())
        );

        home.add(pnlRecentActivity, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 480, 760, 90));

        card_layout_container.add(home, "home");

        feedback.setBackground(new java.awt.Color(202, 219, 231));

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(13, 59, 102));
        jLabel28.setText("Feedback");

        tabbedFeedback.setBackground(new java.awt.Color(255, 255, 255));
        tabbedFeedback.setForeground(new java.awt.Color(0, 102, 153));
        tabbedFeedback.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        pnlDoctorFeedback6.setBackground(new java.awt.Color(255, 255, 255));

        jLabel41.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel41.setForeground(new java.awt.Color(0, 102, 153));
        jLabel41.setText("Select Appointment:");

        cmbAppointment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Appointment" }));
        cmbAppointment.addActionListener(this::cmbAppointmentActionPerformed);

        jLabel42.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(0, 102, 153));
        jLabel42.setText("Doctor:");

        lblDoctorFeedback.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDoctorFeedback.setText("-");

        jLabel43.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(0, 102, 153));
        jLabel43.setText("Rating:");

        cmbDoctorRating.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Rating", "1", "2", "3", "4", "5" }));

        jLabel44.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(0, 102, 153));
        jLabel44.setText("Comment:");

        btnSubmitDocFeedback.setText("Submit");
        btnSubmitDocFeedback.addActionListener(this::btnSubmitDocFeedbackActionPerformed);

        btnClearDocFeedback.setText("Clear");
        btnClearDocFeedback.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClearDocFeedback.addActionListener(this::btnClearDocFeedbackActionPerformed);

        txtDoctorComment.setColumns(20);
        txtDoctorComment.setLineWrap(true);
        txtDoctorComment.setRows(5);
        txtDoctorComment.setWrapStyleWord(true);
        jScrollPane2.setViewportView(txtDoctorComment);

        javax.swing.GroupLayout pnlDoctorFeedback6Layout = new javax.swing.GroupLayout(pnlDoctorFeedback6);
        pnlDoctorFeedback6.setLayout(pnlDoctorFeedback6Layout);
        pnlDoctorFeedback6Layout.setHorizontalGroup(
            pnlDoctorFeedback6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDoctorFeedback6Layout.createSequentialGroup()
                .addGap(191, 191, 191)
                .addComponent(btnSubmitDocFeedback)
                .addGap(160, 160, 160)
                .addComponent(btnClearDocFeedback)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDoctorFeedback6Layout.createSequentialGroup()
                .addGap(0, 19, Short.MAX_VALUE)
                .addGroup(pnlDoctorFeedback6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbDoctorRating, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlDoctorFeedback6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblDoctorFeedback, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbAppointment, javax.swing.GroupLayout.Alignment.LEADING, 0, 326, Short.MAX_VALUE)))
                .addGap(19, 19, 19))
        );
        pnlDoctorFeedback6Layout.setVerticalGroup(
            pnlDoctorFeedback6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDoctorFeedback6Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel41)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel42)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDoctorFeedback)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel43)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbDoctorRating, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel44)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDoctorFeedback6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnClearDocFeedback)
                    .addComponent(btnSubmitDocFeedback))
                .addGap(30, 30, 30))
        );

        tabbedFeedback.addTab("Doctor Feedback", pnlDoctorFeedback6);

        pnlClinicFeedback.setBackground(new java.awt.Color(255, 255, 255));

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(0, 102, 153));
        jLabel45.setText("Select Completed Visit:");

        cmbClinicVisit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Visit" }));
        cmbClinicVisit.addActionListener(this::cmbClinicVisitActionPerformed);

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(0, 102, 153));
        jLabel46.setText("Visit Details:");

        lblClinic.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblClinic.setText("-");

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(0, 102, 153));
        jLabel47.setText("Rating:");

        cmbClinicRating.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Rating", "1", "2", "3", "4", "5" }));

        jLabel48.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel48.setForeground(new java.awt.Color(0, 102, 153));
        jLabel48.setText("Comment:");

        btnSubmitClinicFeedback.setText("Submit");
        btnSubmitClinicFeedback.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSubmitClinicFeedback.addActionListener(this::btnSubmitClinicFeedbackActionPerformed);

        btnClearClinicFeedback.setText("Clear");
        btnClearClinicFeedback.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClearClinicFeedback.addActionListener(this::btnClearClinicFeedbackActionPerformed);

        txtClinicComment.setColumns(20);
        txtClinicComment.setLineWrap(true);
        txtClinicComment.setRows(5);
        txtClinicComment.setWrapStyleWord(true);
        jScrollPane3.setViewportView(txtClinicComment);

        javax.swing.GroupLayout pnlClinicFeedbackLayout = new javax.swing.GroupLayout(pnlClinicFeedback);
        pnlClinicFeedback.setLayout(pnlClinicFeedbackLayout);
        pnlClinicFeedbackLayout.setHorizontalGroup(
            pnlClinicFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClinicFeedbackLayout.createSequentialGroup()
                .addGap(191, 191, 191)
                .addComponent(btnSubmitClinicFeedback)
                .addGap(160, 160, 160)
                .addComponent(btnClearClinicFeedback)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClinicFeedbackLayout.createSequentialGroup()
                .addGap(0, 19, Short.MAX_VALUE)
                .addGroup(pnlClinicFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 701, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel48, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbClinicRating, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlClinicFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblClinic, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cmbClinicVisit, javax.swing.GroupLayout.Alignment.LEADING, 0, 326, Short.MAX_VALUE)))
                .addGap(18, 18, 18))
        );
        pnlClinicFeedbackLayout.setVerticalGroup(
            pnlClinicFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClinicFeedbackLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel45)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbClinicVisit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel46)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblClinic)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel47)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbClinicRating, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel48)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlClinicFeedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnClearClinicFeedback)
                    .addComponent(btnSubmitClinicFeedback))
                .addGap(30, 30, 30))
        );

        tabbedFeedback.addTab("Clinic Visit Feedback", pnlClinicFeedback);

        javax.swing.GroupLayout feedbackLayout = new javax.swing.GroupLayout(feedback);
        feedback.setLayout(feedbackLayout);
        feedbackLayout.setHorizontalGroup(
            feedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(feedbackLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(feedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tabbedFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 738, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(36, Short.MAX_VALUE))
        );
        feedbackLayout.setVerticalGroup(
            feedbackLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(feedbackLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabbedFeedback, javax.swing.GroupLayout.PREFERRED_SIZE, 501, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(49, Short.MAX_VALUE))
        );

        card_layout_container.add(feedback, "feedback");

        appointment.setBackground(new java.awt.Color(202, 219, 231));

        tabbedAppointment.setBackground(new java.awt.Color(255, 255, 255));
        tabbedAppointment.setForeground(new java.awt.Color(0, 102, 153));
        tabbedAppointment.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        pnlMyAppointment.setBackground(new java.awt.Color(255, 255, 255));

        tblAppointments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Doctor", "Speciality", "Date", "Time", "Status", "Type"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrMyAppointment.setViewportView(tblAppointments);
        if (tblAppointments.getColumnModel().getColumnCount() > 0) {
            tblAppointments.getColumnModel().getColumn(0).setResizable(false);
            tblAppointments.getColumnModel().getColumn(0).setPreferredWidth(40);
            tblAppointments.getColumnModel().getColumn(1).setResizable(false);
            tblAppointments.getColumnModel().getColumn(1).setPreferredWidth(80);
            tblAppointments.getColumnModel().getColumn(2).setResizable(false);
            tblAppointments.getColumnModel().getColumn(3).setResizable(false);
            tblAppointments.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblAppointments.getColumnModel().getColumn(4).setResizable(false);
            tblAppointments.getColumnModel().getColumn(4).setPreferredWidth(140);
            tblAppointments.getColumnModel().getColumn(5).setResizable(false);
            tblAppointments.getColumnModel().getColumn(5).setPreferredWidth(80);
            tblAppointments.getColumnModel().getColumn(6).setResizable(false);
            tblAppointments.getColumnModel().getColumn(6).setPreferredWidth(90);
        }

        btnReschedule.setText("Reschedule");
        btnReschedule.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnReschedule.setPreferredSize(new java.awt.Dimension(96, 23));
        btnReschedule.addActionListener(this::btnRescheduleActionPerformed);

        btnCancel.setText("Cancel");
        btnCancel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancel.setPreferredSize(new java.awt.Dimension(96, 23));
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        jLabel52.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel52.setForeground(new java.awt.Color(13, 59, 102));
        jLabel52.setText("Appointments");

        javax.swing.GroupLayout pnlMyAppointmentLayout = new javax.swing.GroupLayout(pnlMyAppointment);
        pnlMyAppointment.setLayout(pnlMyAppointmentLayout);
        pnlMyAppointmentLayout.setHorizontalGroup(
            pnlMyAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMyAppointmentLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnReschedule, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(89, 89, 89)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(251, 251, 251))
            .addGroup(pnlMyAppointmentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel52, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(457, Short.MAX_VALUE))
            .addGroup(pnlMyAppointmentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(scrMyAppointment)
                .addContainerGap())
        );
        pnlMyAppointmentLayout.setVerticalGroup(
            pnlMyAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMyAppointmentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel52)
                .addGap(18, 18, 18)
                .addComponent(scrMyAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 376, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlMyAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnReschedule, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabbedAppointment.addTab("My Appointment", pnlMyAppointment);

        pnlBookAppointment.setBackground(new java.awt.Color(255, 255, 255));

        jLabel49.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(0, 102, 153));
        jLabel49.setText("Speciality:");

        jLabel50.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel50.setForeground(new java.awt.Color(0, 102, 153));
        jLabel50.setText("Doctor: ");

        jLabel51.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel51.setForeground(new java.awt.Color(0, 102, 153));
        jLabel51.setText("Date:");

        cmbDoctor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Doctor" }));

        cmbSpeciality.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Speciality" }));
        cmbSpeciality.addActionListener(this::cmbSpecialityActionPerformed);

        btnSearch.setText("Search");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        tblAvailableSlots.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Slot ID", "Doctor", "Speciality", "Date", "Time"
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
        scrAvailableSlots.setViewportView(tblAvailableSlots);

        btnBook.setText("Book");
        btnBook.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBook.addActionListener(this::btnBookActionPerformed);

        lblConsultationBaseFee.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblConsultationBaseFee.setForeground(new java.awt.Color(0, 0, 0));
        lblConsultationBaseFee.setText("* Consultation Base Fee: RM");

        javax.swing.GroupLayout pnlBookAppointmentLayout = new javax.swing.GroupLayout(pnlBookAppointment);
        pnlBookAppointment.setLayout(pnlBookAppointmentLayout);
        pnlBookAppointmentLayout.setHorizontalGroup(
            pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookAppointmentLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBookAppointmentLayout.createSequentialGroup()
                        .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel51, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel50, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel49, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbDoctor, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbSpeciality, 0, 184, Short.MAX_VALUE)
                            .addComponent(spnAppointmentDate))
                        .addGap(18, 18, 18)
                        .addComponent(btnSearch)
                        .addContainerGap(344, Short.MAX_VALUE))
                    .addGroup(pnlBookAppointmentLayout.createSequentialGroup()
                        .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(pnlBookAppointmentLayout.createSequentialGroup()
                                .addComponent(lblConsultationBaseFee, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnBook, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(scrAvailableSlots, javax.swing.GroupLayout.PREFERRED_SIZE, 709, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        pnlBookAppointmentLayout.setVerticalGroup(
            pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookAppointmentLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel49)
                    .addComponent(cmbSpeciality, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel50)
                    .addComponent(cmbDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel51)
                    .addComponent(btnSearch)
                    .addComponent(spnAppointmentDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrAvailableSlots, javax.swing.GroupLayout.DEFAULT_SIZE, 358, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(pnlBookAppointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnBook)
                    .addComponent(lblConsultationBaseFee))
                .addGap(31, 31, 31))
        );

        tabbedAppointment.addTab("Book Appointment", pnlBookAppointment);

        pnlBookCheckUp.setBackground(new java.awt.Color(255, 255, 255));

        jLabel84.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel84.setForeground(new java.awt.Color(0, 102, 153));
        jLabel84.setText("Checkup:");

        cmbCheckup.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Checkup" }));
        cmbCheckup.addActionListener(this::cmbCheckupActionPerformed);

        jLabel91.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel91.setForeground(new java.awt.Color(0, 102, 153));
        jLabel91.setText("Description:");

        txtCheckupDescription.setEditable(false);
        txtCheckupDescription.setBackground(new java.awt.Color(255, 255, 255));
        txtCheckupDescription.setColumns(20);
        txtCheckupDescription.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckupDescription.setLineWrap(true);
        txtCheckupDescription.setRows(3);
        txtCheckupDescription.setWrapStyleWord(true);
        jScrollPane6.setViewportView(txtCheckupDescription);

        jLabel92.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel92.setForeground(new java.awt.Color(0, 102, 153));
        jLabel92.setText("Assessments:");

        txtCheckupAssessments.setEditable(false);
        txtCheckupAssessments.setBackground(new java.awt.Color(255, 255, 255));
        txtCheckupAssessments.setColumns(20);
        txtCheckupAssessments.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckupAssessments.setLineWrap(true);
        txtCheckupAssessments.setRows(3);
        txtCheckupAssessments.setWrapStyleWord(true);
        jScrollPane7.setViewportView(txtCheckupAssessments);

        jLabel93.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel93.setForeground(new java.awt.Color(0, 102, 153));
        jLabel93.setText("Category:");

        lblCheckupCategory.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCheckupCategory.setForeground(new java.awt.Color(0, 102, 153));
        lblCheckupCategory.setText("-");

        jLabel94.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel94.setForeground(new java.awt.Color(0, 102, 153));
        jLabel94.setText("Fee: ");

        lblCheckupFee.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCheckupFee.setForeground(new java.awt.Color(0, 102, 153));
        lblCheckupFee.setText("-");

        jLabel95.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel95.setForeground(new java.awt.Color(0, 102, 153));
        jLabel95.setText("Duration:");

        lblCheckupDuration.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCheckupDuration.setForeground(new java.awt.Color(0, 102, 153));
        lblCheckupDuration.setText("-");

        jLabel96.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel96.setForeground(new java.awt.Color(0, 102, 153));
        jLabel96.setText("Doctor:");

        cmbCheckupDoctor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Doctor" }));

        jLabel97.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel97.setForeground(new java.awt.Color(0, 102, 153));
        jLabel97.setText("Date:");

        btnCheckupSearch.setText("Search");
        btnCheckupSearch.addActionListener(this::btnCheckupSearchActionPerformed);

        tblCheckupSlots.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Slot ID", "Doctor", "Speciality", "Date", "Time"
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
        tblCheckupSlots.getTableHeader().setResizingAllowed(false);
        tblCheckupSlots.getTableHeader().setReorderingAllowed(false);
        scrCheckupSlots.setViewportView(tblCheckupSlots);
        if (tblCheckupSlots.getColumnModel().getColumnCount() > 0) {
            tblCheckupSlots.getColumnModel().getColumn(0).setResizable(false);
            tblCheckupSlots.getColumnModel().getColumn(1).setResizable(false);
            tblCheckupSlots.getColumnModel().getColumn(2).setResizable(false);
            tblCheckupSlots.getColumnModel().getColumn(3).setResizable(false);
            tblCheckupSlots.getColumnModel().getColumn(4).setResizable(false);
        }

        btnCheckupBook.setText("Book");
        btnCheckupBook.addActionListener(this::btnCheckupBookActionPerformed);

        javax.swing.GroupLayout pnlBookCheckUpLayout = new javax.swing.GroupLayout(pnlBookCheckUp);
        pnlBookCheckUp.setLayout(pnlBookCheckUpLayout);
        pnlBookCheckUpLayout.setHorizontalGroup(
            pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnCheckupBook)
                    .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(scrCheckupSlots, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel95, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblCheckupDuration, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel94, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblCheckupFee, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel92, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 615, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel91, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 615, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel84, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cmbCheckup, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addComponent(jLabel93, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblCheckupCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                            .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                                    .addComponent(jLabel97, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(spnCheckupDate))
                                .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                                    .addComponent(jLabel96, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cmbCheckupDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(18, 18, 18)
                            .addComponent(btnCheckupSearch))))
                .addContainerGap(10, Short.MAX_VALUE))
        );
        pnlBookCheckUpLayout.setVerticalGroup(
            pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBookCheckUpLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel84)
                    .addComponent(cmbCheckup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel91)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel93)
                    .addComponent(lblCheckupCategory))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel92)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel94)
                    .addComponent(lblCheckupFee))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel95)
                    .addComponent(lblCheckupDuration))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel96)
                    .addComponent(cmbCheckupDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlBookCheckUpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel97)
                    .addComponent(spnCheckupDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCheckupSearch))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrCheckupSlots, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnCheckupBook)
                .addContainerGap(28, Short.MAX_VALUE))
        );

        tabbedAppointment.addTab("Book Checkup", pnlBookCheckUp);

        pnDoctor.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pnDoctor.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel83.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel83.setForeground(new java.awt.Color(0, 0, 0));
        jLabel83.setText("Find the Right Doctor for You!");

        doctorList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        doctorList.setFixedCellHeight(25);
        doctorList.addListSelectionListener(this::doctorListValueChanged);
        jScrollPane1.setViewportView(doctorList);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel83, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 705, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel83, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 422, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(317, Short.MAX_VALUE))
        );

        pnDoctor.setViewportView(jPanel2);

        tabbedAppointment.addTab("Doctors", pnDoctor);

        javax.swing.GroupLayout appointmentLayout = new javax.swing.GroupLayout(appointment);
        appointment.setLayout(appointmentLayout);
        appointmentLayout.setHorizontalGroup(
            appointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, appointmentLayout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addComponent(tabbedAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 749, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33))
        );
        appointmentLayout.setVerticalGroup(
            appointmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(appointmentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabbedAppointment, javax.swing.GroupLayout.PREFERRED_SIZE, 569, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(45, Short.MAX_VALUE))
        );

        card_layout_container.add(appointment, "appointment");

        medicalHistory.setBackground(new java.awt.Color(202, 219, 231));

        btnClear.setText("Clear");
        btnClear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClear.addActionListener(this::btnClearActionPerformed);

        btnSearchMH.setText("Search");
        btnSearchMH.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearchMH.addActionListener(this::btnSearchMHActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 102));
        jLabel1.setText("Medical History");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 102, 153));
        jLabel2.setText("From Date:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 102, 153));
        jLabel3.setText("To Date:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 102, 153));
        jLabel4.setText("Doctor:");

        cmbDoctorMH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Doctors" }));

        tblMedicalHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "History ID", "Doctor", "Date & Time", "Notes"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrMedicalHisotry.setViewportView(tblMedicalHistory);

        btnViewDetails.setText("View Details");
        btnViewDetails.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnViewDetails.addActionListener(this::btnViewDetailsActionPerformed);

        scrHistoryDetails.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlHistoryDetailsContent.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistoryDetailsContent.setForeground(new java.awt.Color(255, 255, 255));
        pnlHistoryDetailsContent.setPreferredSize(new java.awt.Dimension(760, 350));

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 102, 153));
        jLabel5.setText("History ID:");

        lblHistoryId.setBackground(new java.awt.Color(255, 255, 255));
        lblHistoryId.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblHistoryId.setForeground(new java.awt.Color(0, 102, 153));
        lblHistoryId.setText("-");

        jLabel53.setBackground(new java.awt.Color(255, 255, 255));
        jLabel53.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel53.setForeground(new java.awt.Color(0, 102, 153));
        jLabel53.setText("Doctor:");

        lblDoctor.setBackground(new java.awt.Color(255, 255, 255));
        lblDoctor.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDoctor.setForeground(new java.awt.Color(0, 102, 153));
        lblDoctor.setText("-");

        jLabel54.setBackground(new java.awt.Color(255, 255, 255));
        jLabel54.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel54.setForeground(new java.awt.Color(0, 102, 153));
        jLabel54.setText("Date & Time:");

        lblDate.setBackground(new java.awt.Color(255, 255, 255));
        lblDate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDate.setForeground(new java.awt.Color(0, 102, 153));
        lblDate.setText("-");

        jLabel55.setBackground(new java.awt.Color(255, 255, 255));
        jLabel55.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel55.setForeground(new java.awt.Color(0, 102, 153));
        jLabel55.setText("Blood Pressure:");

        jLabel56.setBackground(new java.awt.Color(255, 255, 255));
        jLabel56.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel56.setForeground(new java.awt.Color(0, 102, 153));
        jLabel56.setText("Temperature:");

        jLabel57.setBackground(new java.awt.Color(255, 255, 255));
        jLabel57.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel57.setForeground(new java.awt.Color(0, 102, 153));
        jLabel57.setText("Heart Rate:");

        jLabel78.setBackground(new java.awt.Color(255, 255, 255));
        jLabel78.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel78.setForeground(new java.awt.Color(0, 102, 153));
        jLabel78.setText("Notes:");

        jLabel79.setBackground(new java.awt.Color(255, 255, 255));
        jLabel79.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(0, 102, 153));
        jLabel79.setText("Rx:");

        jLabel80.setBackground(new java.awt.Color(255, 255, 255));
        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel80.setForeground(new java.awt.Color(0, 102, 153));
        jLabel80.setText("Sig:");

        jLabel81.setBackground(new java.awt.Color(255, 255, 255));
        jLabel81.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel81.setForeground(new java.awt.Color(0, 102, 153));
        jLabel81.setText("Disp:");

        jLabel82.setBackground(new java.awt.Color(255, 255, 255));
        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(0, 102, 153));
        jLabel82.setText("Refill:");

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
        scrNotes.setViewportView(txtNotes);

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

        javax.swing.GroupLayout pnlHistoryDetailsContentLayout = new javax.swing.GroupLayout(pnlHistoryDetailsContent);
        pnlHistoryDetailsContent.setLayout(pnlHistoryDetailsContentLayout);
        pnlHistoryDetailsContentLayout.setHorizontalGroup(
            pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel53, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblHistoryId, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDoctor, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addComponent(jLabel54, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDate, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addComponent(jLabel55, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblBloodPressure, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addComponent(jLabel56, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblTemperature, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHistoryDetailsContentLayout.createSequentialGroup()
                        .addComponent(jLabel57, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblHeartRate, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(462, 462, 462))
                    .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContentLayout.createSequentialGroup()
                            .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblRefill, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContentLayout.createSequentialGroup()
                            .addComponent(jLabel81, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblDisp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContentLayout.createSequentialGroup()
                            .addComponent(jLabel80, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblSig, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlHistoryDetailsContentLayout.createSequentialGroup()
                            .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblRx, javax.swing.GroupLayout.PREFERRED_SIZE, 477, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHistoryDetailsContentLayout.setVerticalGroup(
            pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryDetailsContentLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(lblHistoryId))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel53)
                    .addComponent(lblDoctor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel54)
                    .addComponent(lblDate))
                .addGap(18, 18, 18)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel55)
                    .addComponent(lblBloodPressure))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel56)
                    .addComponent(lblTemperature))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel57)
                    .addComponent(lblHeartRate))
                .addGap(18, 18, 18)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel78)
                    .addComponent(scrNotes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel79)
                    .addComponent(lblRx))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel80)
                    .addComponent(lblSig))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel81)
                    .addComponent(lblDisp))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlHistoryDetailsContentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel82)
                    .addComponent(lblRefill))
                .addGap(110, 110, 110))
        );

        scrHistoryDetails.setViewportView(pnlHistoryDetailsContent);

        jLabel58.setBackground(new java.awt.Color(255, 255, 255));
        jLabel58.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel58.setForeground(new java.awt.Color(0, 102, 153));
        jLabel58.setText("Record Details");

        javax.swing.GroupLayout medicalHistoryLayout = new javax.swing.GroupLayout(medicalHistory);
        medicalHistory.setLayout(medicalHistoryLayout);
        medicalHistoryLayout.setHorizontalGroup(
            medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(medicalHistoryLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel58, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(medicalHistoryLayout.createSequentialGroup()
                        .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(37, 37, 37)
                        .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbDoctorMH, 0, 193, Short.MAX_VALUE)
                            .addComponent(spnFromDate)
                            .addComponent(spnToDate))
                        .addGap(18, 18, 18)
                        .addComponent(btnSearchMH)
                        .addGap(18, 18, 18)
                        .addComponent(btnClear))
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(medicalHistoryLayout.createSequentialGroup()
                        .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(scrHistoryDetails, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(scrMedicalHisotry, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 659, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnViewDetails)))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        medicalHistoryLayout.setVerticalGroup(
            medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, medicalHistoryLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(spnFromDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(spnToDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbDoctorMH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnClear)
                    .addComponent(btnSearchMH))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(medicalHistoryLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrMedicalHisotry, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnViewDetails, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel58)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrHistoryDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70))
        );

        card_layout_container.add(medicalHistory, "medicalHistory");

        profile.setBackground(new java.awt.Color(202, 219, 231));

        pnlPersonalInfo1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel59.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel59.setForeground(new java.awt.Color(0, 102, 153));
        jLabel59.setText("User ID:");

        jLabel60.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel60.setForeground(new java.awt.Color(0, 102, 153));
        jLabel60.setText("Name:");

        jLabel61.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel61.setForeground(new java.awt.Color(0, 102, 153));
        jLabel61.setText("IC Number:");

        jLabel62.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel62.setForeground(new java.awt.Color(0, 102, 153));
        jLabel62.setText("Gender:");

        jLabel63.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel63.setForeground(new java.awt.Color(0, 102, 153));
        jLabel63.setText("Date of Birth:");

        jLabel64.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel64.setForeground(new java.awt.Color(0, 102, 204));
        jLabel64.setText("Personal Information");

        lblICNum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblICNum.setForeground(new java.awt.Color(0, 102, 153));
        lblICNum.setText("-");

        lblGender.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblGender.setForeground(new java.awt.Color(0, 102, 153));
        lblGender.setText("-");

        lblUserID.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblUserID.setForeground(new java.awt.Color(0, 102, 153));
        lblUserID.setText("-");

        lblDOB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDOB.setForeground(new java.awt.Color(0, 102, 153));
        lblDOB.setText("-");

        txtName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtName.setForeground(new java.awt.Color(0, 102, 153));

        javax.swing.GroupLayout pnlPersonalInfo1Layout = new javax.swing.GroupLayout(pnlPersonalInfo1);
        pnlPersonalInfo1.setLayout(pnlPersonalInfo1Layout);
        pnlPersonalInfo1Layout.setHorizontalGroup(
            pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPersonalInfo1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel64, javax.swing.GroupLayout.PREFERRED_SIZE, 287, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlPersonalInfo1Layout.createSequentialGroup()
                        .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel62, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel63, javax.swing.GroupLayout.DEFAULT_SIZE, 126, Short.MAX_VALUE)
                            .addComponent(jLabel61, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel60, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel59, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblICNum, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblGender, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblUserID, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblDOB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtName, javax.swing.GroupLayout.DEFAULT_SIZE, 254, Short.MAX_VALUE))))
                .addContainerGap(334, Short.MAX_VALUE))
        );
        pnlPersonalInfo1Layout.setVerticalGroup(
            pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPersonalInfo1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel64)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel59)
                    .addComponent(lblUserID))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel60)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel61)
                    .addComponent(lblICNum))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblGender)
                    .addComponent(jLabel62, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPersonalInfo1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDOB)
                    .addComponent(jLabel63))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jLabel65.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel65.setForeground(new java.awt.Color(13, 59, 102));
        jLabel65.setText("Profile");

        pnlContactInfo.setBackground(new java.awt.Color(255, 255, 255));

        jLabel66.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel66.setForeground(new java.awt.Color(0, 102, 153));
        jLabel66.setText("Email:");

        jLabel67.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel67.setForeground(new java.awt.Color(0, 102, 153));
        jLabel67.setText("Phone Number:");

        jLabel68.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel68.setForeground(new java.awt.Color(0, 102, 153));
        jLabel68.setText("Emergency Number:");

        jLabel69.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel69.setForeground(new java.awt.Color(0, 102, 204));
        jLabel69.setText("Contact Information");

        txtPhoneNum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPhoneNum.setForeground(new java.awt.Color(0, 102, 153));

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail.setForeground(new java.awt.Color(0, 102, 153));

        txtEmergencyNum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmergencyNum.setForeground(new java.awt.Color(0, 102, 153));

        javax.swing.GroupLayout pnlContactInfoLayout = new javax.swing.GroupLayout(pnlContactInfo);
        pnlContactInfo.setLayout(pnlContactInfoLayout);
        pnlContactInfoLayout.setHorizontalGroup(
            pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContactInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel69, javax.swing.GroupLayout.PREFERRED_SIZE, 287, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlContactInfoLayout.createSequentialGroup()
                        .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel68, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel67, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel66, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtPhoneNum)
                            .addComponent(txtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 254, Short.MAX_VALUE)
                            .addComponent(txtEmergencyNum))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlContactInfoLayout.setVerticalGroup(
            pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlContactInfoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel69)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel66)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPhoneNum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel67))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlContactInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel68)
                    .addComponent(txtEmergencyNum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(52, 52, 52))
        );

        pnpMedicalInfo.setBackground(new java.awt.Color(255, 255, 255));

        jLabel70.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel70.setForeground(new java.awt.Color(0, 102, 153));
        jLabel70.setText("Blood Type:");

        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel71.setForeground(new java.awt.Color(0, 102, 153));
        jLabel71.setText("Allergies:");

        jLabel72.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel72.setForeground(new java.awt.Color(0, 102, 204));
        jLabel72.setText("Medical Information");

        txtAllergies.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAllergies.setForeground(new java.awt.Color(0, 102, 153));

        cmbBloodType.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbBloodType.setForeground(new java.awt.Color(0, 102, 153));
        cmbBloodType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Blood Type", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-" }));

        javax.swing.GroupLayout pnpMedicalInfoLayout = new javax.swing.GroupLayout(pnpMedicalInfo);
        pnpMedicalInfo.setLayout(pnpMedicalInfoLayout);
        pnpMedicalInfoLayout.setHorizontalGroup(
            pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnpMedicalInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel72, javax.swing.GroupLayout.PREFERRED_SIZE, 287, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnpMedicalInfoLayout.createSequentialGroup()
                        .addGroup(pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel71, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel70, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 138, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtAllergies)
                            .addComponent(cmbBloodType, 0, 254, Short.MAX_VALUE))))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnpMedicalInfoLayout.setVerticalGroup(
            pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnpMedicalInfoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel72)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel70)
                    .addComponent(cmbBloodType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnpMedicalInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAllergies, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel71))
                .addGap(96, 96, 96))
        );

        pnlAddressInfo.setBackground(new java.awt.Color(255, 255, 255));

        jLabel73.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel73.setForeground(new java.awt.Color(0, 102, 204));
        jLabel73.setText("Address Information");

        jLabel74.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel74.setForeground(new java.awt.Color(0, 102, 153));
        jLabel74.setText("Street:");

        txtStreet.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtStreet.setForeground(new java.awt.Color(0, 102, 153));

        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel75.setForeground(new java.awt.Color(0, 102, 153));
        jLabel75.setText("Postcode:");

        txtPostcode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPostcode.setForeground(new java.awt.Color(0, 102, 153));

        jLabel76.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel76.setForeground(new java.awt.Color(0, 102, 153));
        jLabel76.setText("City:");

        txtCity.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCity.setForeground(new java.awt.Color(0, 102, 153));

        jLabel77.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel77.setForeground(new java.awt.Color(0, 102, 153));
        jLabel77.setText("State:");

        txtState.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtState.setForeground(new java.awt.Color(0, 102, 153));

        javax.swing.GroupLayout pnlAddressInfoLayout = new javax.swing.GroupLayout(pnlAddressInfo);
        pnlAddressInfo.setLayout(pnlAddressInfoLayout);
        pnlAddressInfoLayout.setHorizontalGroup(
            pnlAddressInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAddressInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAddressInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlAddressInfoLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(pnlAddressInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel74, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel73, javax.swing.GroupLayout.DEFAULT_SIZE, 287, Short.MAX_VALUE)))
                    .addGroup(pnlAddressInfoLayout.createSequentialGroup()
                        .addGroup(pnlAddressInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel75, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel77, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtStreet, javax.swing.GroupLayout.DEFAULT_SIZE, 262, Short.MAX_VALUE)
                            .addComponent(txtPostcode)
                            .addComponent(txtCity)
                            .addComponent(txtState))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        pnlAddressInfoLayout.setVerticalGroup(
            pnlAddressInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAddressInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel73)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel74)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStreet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel75)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPostcode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel76)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel77)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtState, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(0, 102, 153));
        btnEdit.setText("Edit Profile");
        btnEdit.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnSave.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSave.setForeground(new java.awt.Color(0, 102, 153));
        btnSave.setText("Save Changes");
        btnSave.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSave.addActionListener(this::btnSaveActionPerformed);

        btnCancelChanges.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelChanges.setForeground(new java.awt.Color(0, 102, 153));
        btnCancelChanges.setText("Cancel Changes");
        btnCancelChanges.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelChanges.addActionListener(this::btnCancelChangesActionPerformed);

        btnChangePw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnChangePw.setForeground(new java.awt.Color(0, 102, 153));
        btnChangePw.setText("Change Password");
        btnChangePw.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnChangePw.addActionListener(this::btnChangePwActionPerformed);

        javax.swing.GroupLayout profileLayout = new javax.swing.GroupLayout(profile);
        profile.setLayout(profileLayout);
        profileLayout.setHorizontalGroup(
            profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(profileLayout.createSequentialGroup()
                .addGroup(profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(profileLayout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(profileLayout.createSequentialGroup()
                                .addGroup(profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(pnlContactInfo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(pnpMedicalInfo, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(pnlAddressInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel65, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlPersonalInfo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(profileLayout.createSequentialGroup()
                        .addGap(98, 98, 98)
                        .addComponent(btnEdit)
                        .addGap(60, 60, 60)
                        .addComponent(btnSave)
                        .addGap(50, 50, 50)
                        .addComponent(btnCancelChanges)
                        .addGap(53, 53, 53)
                        .addComponent(btnChangePw)))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        profileLayout.setVerticalGroup(
            profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(profileLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel65)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlPersonalInfo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(profileLayout.createSequentialGroup()
                        .addComponent(pnlContactInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnpMedicalInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlAddressInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEdit)
                    .addComponent(btnSave)
                    .addComponent(btnCancelChanges)
                    .addComponent(btnChangePw))
                .addContainerGap(68, Short.MAX_VALUE))
        );

        card_layout_container.add(profile, "profile");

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

    private void lblHomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblHomeMouseClicked
        loadProfileCompletion();
        loadPendingFeedback();
        loadUpcomingAppointment();
        loadTotalVisits();
        loadLastVisits();
        loadLatestPrescription();
        CardLayout homeCard = (CardLayout) card_layout_container.getLayout();
        homeCard.show(card_layout_container, "home");
        NavigationHandler.activeLabel(lblHome, navigationLabels);
    }//GEN-LAST:event_lblHomeMouseClicked

    private void lblAppointmentMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblAppointmentMouseClicked
        loadAppointmentSpecialities();
        loadAllAvailableSlots();
        loadPatientAppointments();
        loadActiveCheckups();
        CardLayout appointmentCard = (CardLayout) card_layout_container.getLayout();
        appointmentCard.show(card_layout_container, "appointment");
        NavigationHandler.activeLabel(lblAppointment, navigationLabels);
    }//GEN-LAST:event_lblAppointmentMouseClicked

    private void lblFeedbackMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblFeedbackMouseClicked
        loadFeedbackAppointments();
        loadClinicVisits();
        CardLayout feedbackCard = (CardLayout) card_layout_container.getLayout();
        feedbackCard.show(card_layout_container, "feedback");
        NavigationHandler.activeLabel(lblFeedback, navigationLabels);
    }//GEN-LAST:event_lblFeedbackMouseClicked

    private void lblHistoryMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblHistoryMouseClicked
        loadHistoryDoctors();
        loadMedicalHistory();
        CardLayout historyCard = (CardLayout) card_layout_container.getLayout();
        historyCard.show(card_layout_container, "medicalHistory");
        NavigationHandler.activeLabel(lblHistory, navigationLabels);
    }//GEN-LAST:event_lblHistoryMouseClicked

    private void btnViewDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewDetailsActionPerformed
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
    }//GEN-LAST:event_btnViewDetailsActionPerformed

    private void lblProfileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblProfileMouseClicked
        loadProfile();
        setEditMode(false);
        CardLayout profileCard = (CardLayout) card_layout_container.getLayout();
        profileCard.show(card_layout_container, "profile");
        NavigationHandler.activeLabel(lblProfile, navigationLabels);
    }//GEN-LAST:event_lblProfileMouseClicked

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String name = txtName.getText();
        String email = txtEmail.getText();
        String phoneNum = txtPhoneNum.getText();
        String emergencyPhoneNum = txtEmergencyNum.getText();
        
        String street = txtStreet.getText();
        String postcode = txtPostcode.getText();
        String city = txtCity.getText();
        String state = txtState.getText();
        
        String bloodType;
        if(cmbBloodType.getSelectedIndex() == 0){
            bloodType = "-";
        }else{
            bloodType = cmbBloodType.getSelectedItem().toString();
        }
        String allergies = txtAllergies.getText();
        
        try{
            currentPatient.updateProfile(name, email, phoneNum, emergencyPhoneNum, street, postcode, city, state, bloodType, allergies);
            loadProfile();
            loadProfileCompletion();
            setEditMode(false);
            
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        setEditMode(true);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookActionPerformed
        int selectedRow = tblAvailableSlots.getSelectedRow();   
        if(selectedRow == -1){
            JOptionPane.showMessageDialog(this, "Please select an available slot");
            return;
        }
        
        int modelRow = tblAvailableSlots.convertRowIndexToModel(selectedRow);
        String slotId = tblAvailableSlots.getModel().getValueAt(modelRow, 0).toString();
        
        try{
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to book " + slotId +"?", "Booking Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if(choice != JOptionPane.YES_OPTION){
                return;
            }
            
            boolean booked = appointmentObj.bookAppointment(slotId);
            if(booked){
                JOptionPane.showMessageDialog(this, "Appointment booked successfully");
                loadAllAvailableSlots();
                loadPatientAppointments();
                loadUpcomingAppointment();
            }else{
                JOptionPane.showMessageDialog(this, "This selected slot is no longer available.");
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to book appointment.", "Booking Error",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBookActionPerformed

    private void btnCompleteProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteProfileActionPerformed
        loadProfile();
        CardLayout profileCard = (CardLayout) card_layout_container.getLayout();
        profileCard.show(card_layout_container, "profile");
    }//GEN-LAST:event_btnCompleteProfileActionPerformed

    private void cmbAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAppointmentActionPerformed
        int selectedIndex = cmbAppointment.getSelectedIndex();
        if(selectedIndex <= 0){
            lblDoctorFeedback.setText("-");
            return;
        }
        
        String appointmentId = feedbackAppointments.get(selectedIndex -1)[0];
        
        try{
            String doctorName = feedbackObj.getDoctorNameByAppointment(appointmentId);
            if(doctorName == null){
                lblDoctorFeedback.setText("Unavailable");
            }else{
                lblDoctorFeedback.setText("DR. " + doctorName);
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this,"Unable to load doctor.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_cmbAppointmentActionPerformed

    private void btnSubmitDocFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitDocFeedbackActionPerformed
        int selectedIndex = cmbAppointment.getSelectedIndex();
        if(selectedIndex <= 0){
            JOptionPane.showMessageDialog(this, "Please select an appointment");
            return;
        }
        String appointmentId = feedbackAppointments.get(selectedIndex -1)[0];
        
        if(cmbDoctorRating.getSelectedIndex() == 0){
            JOptionPane.showMessageDialog(this, "Please select a rating.");
            return;
        }
        
        int rating = Integer.parseInt(cmbDoctorRating.getSelectedItem().toString());
        String comment = txtDoctorComment.getText();
        
        try{
            boolean submitted = feedbackObj.submitDoctorFeedback(appointmentId, rating, comment);
            if(submitted){
                clearDoctorFeedbackForm();
                loadFeedbackAppointments();
                loadPendingFeedback();
            }else{
                JOptionPane.showMessageDialog(this, "Unable to submit feedback.");
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to save feedback.", "Submission Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSubmitDocFeedbackActionPerformed

    private void btnClearClinicFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearClinicFeedbackActionPerformed
            if(confirmClearFeedback()){
                clearClinicFeedbackForm();
            }
    }//GEN-LAST:event_btnClearClinicFeedbackActionPerformed

    private void btnClearDocFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearDocFeedbackActionPerformed
        if(confirmClearFeedback()){
            clearDoctorFeedbackForm();
        }
    }//GEN-LAST:event_btnClearDocFeedbackActionPerformed

    private void btnGiveFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGiveFeedbackActionPerformed
        loadFeedbackAppointments();
        loadClinicVisits();
        tabbedFeedback.setSelectedIndex(0);
        
        CardLayout feedbackCard = (CardLayout) card_layout_container.getLayout();
        feedbackCard.show(card_layout_container, "feedback");
    }//GEN-LAST:event_btnGiveFeedbackActionPerformed

    private void cmbClinicVisitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClinicVisitActionPerformed
        int selectedIndex = cmbClinicVisit.getSelectedIndex();
        if(selectedIndex <= 0){
            lblClinic.setText("-");
            return;
        }
        
        String[] appointment = clinicVisits.get(selectedIndex - 1);
        String date = appointment[1];
        String time = appointment[4] + "-" + appointment[5];
        lblClinic.setText("Date: " + date + " | Time: " + time);
    }//GEN-LAST:event_cmbClinicVisitActionPerformed

    private void btnSubmitClinicFeedbackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitClinicFeedbackActionPerformed
        int selectedIndex = cmbClinicVisit.getSelectedIndex();
        if(selectedIndex <= 0){
            JOptionPane.showMessageDialog(this, "Please select a completed visit.");
            return;
        }
        String appointmentId = clinicVisits.get(selectedIndex -1)[0];
        
        if(cmbClinicRating.getSelectedIndex() == 0){
            JOptionPane.showMessageDialog(this, "Please select a rating.");
            return;
        }
        
        int rating = Integer.parseInt(cmbClinicRating.getSelectedItem().toString());
        String comment = txtClinicComment.getText();
        try{
            boolean submitted = feedbackObj.submitClinicVisitFeedback(appointmentId, rating, comment);
            if(submitted){
                clearClinicFeedbackForm();
                loadClinicVisits();
                loadPendingFeedback();
            }else{
                JOptionPane.showMessageDialog(this, "Unable to submit clinic feedback");
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to save clinic visit feedback", "Submission error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSubmitClinicFeedbackActionPerformed

    private void cmbSpecialityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSpecialityActionPerformed
        String selectedSpeciality = (String) cmbSpeciality.getSelectedItem();
        cmbDoctor.removeAllItems();
        cmbDoctor.addItem("Select Doctor");
        if(selectedSpeciality == null || selectedSpeciality.equals("Select Speciality")){
            return;
        }
        
        try{
            ArrayList<String[]> doctors = appointmentObj.getDoctorsBySpeciality(selectedSpeciality);
            for(String[] doctor : doctors){
                cmbDoctor.addItem(doctor[1]);
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load doctors.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_cmbSpecialityActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        String selectedSpeciality = (String) cmbSpeciality.getSelectedItem();
        String selectedDoctor = (String) cmbDoctor.getSelectedItem();
        if(selectedSpeciality == null || selectedSpeciality.equals("Select Speciality")){
            JOptionPane.showMessageDialog(this, "Please select a speciality.");
            return;
        }
        
        if(selectedDoctor == null || selectedDoctor.equals("Select Doctor")){
            JOptionPane.showMessageDialog(this, "Please select a doctor.");
            return;
        }
 
        //manual input
        try{
            spnAppointmentDate.commitEdit();
        }catch(Exception e){
            JOptionPane.showMessageDialog(this, "Please enter a valid date.");
            spnAppointmentDate.setValue(new Date());
            return;
        }
        
                
        Date selectedDate = (Date) spnAppointmentDate.getValue();
        Calendar selectedCalendar = Calendar.getInstance();
        selectedCalendar.setTime(selectedDate);
        selectedCalendar.set(Calendar.HOUR_OF_DAY, 0);
        selectedCalendar.set(Calendar.MINUTE, 0);
        selectedCalendar.set(Calendar.SECOND, 0);
        selectedCalendar.set(Calendar.MILLISECOND, 0);

        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        todayCalendar.set(Calendar.MILLISECOND, 0);
        
        if(selectedCalendar.before(todayCalendar)){
            JOptionPane.showMessageDialog(this, "Past dates cannot be selected.");
            spnAppointmentDate.setValue(new Date());
            return;
        }
        
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = formatter.format(selectedDate);
        
        try{
            ArrayList<String[]> slots = appointmentObj.searchAvailableSlots(selectedSpeciality, selectedDoctor, formattedDate);
            displayAvailableSlots(slots);
            if(slots.isEmpty()){
                JOptionPane.showMessageDialog(this, "No available slots found for the selected filters.");
                spnAppointmentDate.setValue(new Date());
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to search available slots.", "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnRescheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRescheduleActionPerformed
        int selectedRow = tblAppointments.getSelectedRow();
        
        if(selectedRow == -1){
            JOptionPane.showMessageDialog(this, "Please select an appointment to reschedule.");
            return;
        }
        
        int modelRow = tblAppointments.convertRowIndexToModel(selectedRow);

        String oldSlotId = tblAppointments.getModel().getValueAt(modelRow, 0).toString();
        String doctor = tblAppointments.getModel().getValueAt(modelRow, 1).toString();
        String date = tblAppointments.getModel().getValueAt(modelRow, 3).toString();
        String time = tblAppointments.getModel().getValueAt(modelRow, 4).toString();
        String status = tblAppointments.getModel().getValueAt(modelRow, 5).toString();
        String appointmentType = tblAppointments.getModel().getValueAt(modelRow, 6).toString();

       if (!status.equalsIgnoreCase("Pending")){
           JOptionPane.showMessageDialog(this,"Only pending appointments can be rescheduled.");
           return;
       }
       
       RescheduleDialog dialog = new RescheduleDialog(this, true, currentPatientId, oldSlotId, doctor, date, time,appointmentType);
       dialog.setVisible(true);
       if(dialog.isRescheduled()){
           loadAllAvailableSlots();
           loadPatientAppointments();
           loadUpcomingAppointment();
       }
    }//GEN-LAST:event_btnRescheduleActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        int selectedRow = tblAppointments.getSelectedRow();
        
        if(selectedRow == -1){
            JOptionPane.showMessageDialog(this, "Please select an appointment to cancel.");
            return;
        }
        
        int modelRow = tblAppointments.convertRowIndexToModel(selectedRow);

        String slotId = tblAppointments.getModel().getValueAt(modelRow, 0).toString();
        String doctor = tblAppointments.getModel().getValueAt(modelRow, 1).toString();
        String date = tblAppointments.getModel().getValueAt(modelRow, 3).toString();
        String time = tblAppointments.getModel().getValueAt(modelRow, 4).toString();
        String status = tblAppointments.getModel().getValueAt(modelRow, 5).toString();

       if (!status.equalsIgnoreCase("Pending")){
           JOptionPane.showMessageDialog(this,"Only pending appointments can be cancelled.");
           return;
       }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Doctor: " + doctor
                +"\nDate: " + date
                +"\nTime: " + time
                +"\n\nAre you sure you want to cancel?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if(confirmation != JOptionPane.YES_OPTION){
            return;
        }
        
        try{
            boolean cancelled = appointmentObj.cancelAppointment(slotId);
            if(cancelled){
                JOptionPane.showMessageDialog(this, "Appointment cancelled successfully.");
                loadPatientAppointments();
                loadAllAvailableSlots();
                loadUpcomingAppointment();
            }else{
                JOptionPane.showMessageDialog(this, "Unable to cancel this appointment.");
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to cancel appointment", "Cancellation Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSearchMHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchMHActionPerformed
        try{
            spnFromDate.commitEdit();
            spnToDate.commitEdit();
        }catch(java.text.ParseException e){
            JOptionPane.showMessageDialog(this, "Please enter valid dates.");
            configureHistoryDateSpinners();
            return;
        }

        try{
            Date fromDate = (Date)spnFromDate.getValue();
            Date toDate = (Date)spnToDate.getValue();
            
            String doctorId = null;
            int selectedIndex = cmbDoctorMH.getSelectedIndex();
            
            if(selectedIndex > 0){
                doctorId = historyDoctors.get(selectedIndex - 1)[0];
            }
            
            ArrayList<MedicalHistory> results = medicalHistoryObj.searchMedicalHistory(
                fromDate,
                toDate,
                doctorId
            );
            
            displayMedicalHistory(results);
            clearMedicalHistoryDetails();
            
            if(results.isEmpty()){
                JOptionPane.showMessageDialog(this, "No medical history found.");
            }
            
        }catch(IllegalArgumentException e){
            JOptionPane.showMessageDialog(this, e.getMessage());
            configureHistoryDateSpinners();
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to search medical History.", "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSearchMHActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        configureHistoryDateSpinners();
        if(cmbDoctorMH.getItemCount() > 0){
            cmbDoctorMH.setSelectedIndex(0);
        }
        
        loadMedicalHistory();
        clearMedicalHistoryDetails();
    }//GEN-LAST:event_btnClearActionPerformed

    private void lb_logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_logoutMouseClicked
        int logout = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Log Out", JOptionPane.YES_NO_OPTION);
        if (logout == JOptionPane.YES_OPTION) {
            this.dispose();
            login_page login = new login_page();
            login.selectRole("patient");
            login.setVisible(true);
        } else {
            return;
        }
    }//GEN-LAST:event_lb_logoutMouseClicked

    private void btnCancelChangesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelChangesActionPerformed
        int choice = JOptionPane.showConfirmDialog(this, "Discard all unsaved changes?", "Confirm Cancel", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if(choice == JOptionPane.YES_OPTION){
            loadProfile();
            setEditMode(false);
        }
    }//GEN-LAST:event_btnCancelChangesActionPerformed

    private void btnBookAppointmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookAppointmentActionPerformed
        loadAppointmentSpecialities();
        loadAllAvailableSlots();
        loadPatientAppointments();
        CardLayout appointmentCard = (CardLayout) card_layout_container.getLayout();
        appointmentCard.show(card_layout_container,"appointment");
        tabbedAppointment.setSelectedComponent(pnlBookAppointment);
        NavigationHandler.activeLabel(lblAppointment, navigationLabels);
    }//GEN-LAST:event_btnBookAppointmentActionPerformed

    private void btnViewPrescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewPrescriptionActionPerformed
        try{
            MedicalHistory prescription = medicalHistoryObj.getLatestPrescription();
            if(prescription == null){
                JOptionPane.showMessageDialog(this, "You have no prescription.", "Prescription", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String details = 
                "Date: "
                + prescription.getDateTime().format(formatter)
                + "\nDoctor: "
                + prescription.getDoctorName()
                + "\n\nRx: "
                + prescription.getRx()
                + "\nSig: "
                + prescription.getSig()
                + "\nDisp: "
                + prescription.getDisp()
                + "\nRefill: "
                + prescription.getRf();
            
            JOptionPane.showMessageDialog(this, details, "Prescription Details", JOptionPane.INFORMATION_MESSAGE);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load prescription.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnViewPrescriptionActionPerformed

    private void lblViewDetailsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblViewDetailsMouseClicked
        loadPatientAppointments();
        if(lblAppointmentDate.getText().equals("-")){
            JOptionPane.showMessageDialog(this, "You have no upcoming appointment.");
            return;
        }
        CardLayout appointmentCard = (CardLayout) card_layout_container.getLayout();
        appointmentCard.show(card_layout_container, "appointment");
        tabbedAppointment.setSelectedComponent(pnlMyAppointment);
        NavigationHandler.activeLabel(lblAppointment, navigationLabels);
        for(int row = 0; row < tblAppointments.getRowCount(); row ++){
            String date = tblAppointments.getValueAt(row, 3).toString();
            String time = tblAppointments.getValueAt(row, 4).toString();
            String status = tblAppointments.getValueAt(row,5).toString();
            if(date.equals(lblAppointmentDate.getText()) && time.equals(lblAppointmentTime.getText()) && status.equals("Pending")){
                tblAppointments.setRowSelectionInterval(row,row);
                tblAppointments.scrollRectToVisible(tblAppointments.getCellRect(row,0,true));
                tblAppointments.requestFocusInWindow();
                break;
            }
        }
    }//GEN-LAST:event_lblViewDetailsMouseClicked

    private void btnChangePwActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePwActionPerformed
        ChangePwDialog.pack();
        ChangePwDialog.setLocationRelativeTo(profile);        
        ChangePwDialog.setVisible(true);
    }//GEN-LAST:event_btnChangePwActionPerformed

    private void btnSavePasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSavePasswordActionPerformed
        String oldPassword = new String(txtOldPassword.getPassword());
        String newPassword = new String(txtNewPassword.getPassword());
        
        try{
            boolean changed = currentPatient.changeAndSavePassword(oldPassword, newPassword);
            if(!changed){
                return;
            }
            
            JOptionPane.showMessageDialog(this, "Password changed successfully.");
            ChangePwDialog.dispose();
            txtOldPassword.setText("");
            txtNewPassword.setText("");
            loadProfile();
            
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btnSavePasswordActionPerformed

    private void btnCancelPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelPasswordActionPerformed
        ChangePwDialog.dispose();
        txtOldPassword.setText("");
        txtNewPassword.setText("");
    }//GEN-LAST:event_btnCancelPasswordActionPerformed

    private void lb_old_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_old_pwd_iconMouseClicked
        pwdIconVisibility(txtOldPassword, lb_old_pwd_icon);
    }//GEN-LAST:event_lb_old_pwd_iconMouseClicked

    private void lb_new_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_new_pwd_iconMouseClicked
        pwdIconVisibility(txtNewPassword, lb_new_pwd_icon);
    }//GEN-LAST:event_lb_new_pwd_iconMouseClicked

    private void doctorListValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_doctorListValueChanged
        if (!evt.getValueIsAdjusting()) {
            String selectedDoctor = doctorList.getSelectedValue();
            try {
                ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
                ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
                if (selectedDoctor != null) {
                    for(String[] doctor : doctors) {
                        for (String[] user : users) {
                            if (doctor[0].equals(user[0]) && doctor[1].equals(selectedDoctor) && !doctor[2].equals("-")) {
                                lblAppDoctorId.setText(doctor[0]);
                                lblAppDoctorName.setText(doctor[1]);
                                lblAppDoctorDepartment.setText(doctor[2]);
                                lblAppDoctorEmail.setText(user[6]);
                                lblAppDoctorPhoneNum.setText(user[7]);
                                lblAppDoctorBio.setText(doctor[3]);
                                taAppDoctorQualifications.setText(doctor[4]);
                                
                                doctorListDialog.pack();
                                
                                File profileFolder = new File("src/images/profilePic");
                                File[] files = profileFolder.listFiles();

                                if(files == null) {
                                    return;
                                }
                                boolean found = false;

                                for (File file : files) {
                                    String filename = file.getName();
                                    if (filename.startsWith(doctor[0] + ".")) {
                                        ProfilePicHandler.uploadProfilePic(file.getAbsolutePath(), lblAppDoctorPic);
                                        found = true;
                                        break;
                                    }
                                }
                                if(!found) {
                                    File defaultImg = new File("src/images/default_profile_pic.png");
                                    if(defaultImg.exists()) {
                                        ProfilePicHandler.uploadProfilePic(defaultImg.getAbsolutePath(), lblAppDoctorPic);
                                    }
                                }
                            }
                            
                        }
                    }
                    
                    doctorListDialog.setLocationRelativeTo(appointment);
                    doctorListDialog.setVisible(true);
                }
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
            
        }
    }//GEN-LAST:event_doctorListValueChanged

    private void btnCheckupSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckupSearchActionPerformed
        displayCheckupSlots(new ArrayList<>());
        btnCheckupBook.setEnabled(false);
        int selectedIndex = cmbCheckup.getSelectedIndex();
        if(selectedIndex <= 0){
            JOptionPane.showMessageDialog(this, "Please select a checkup.");
            return;
        }
        
        String selectedDoctor = (String) cmbCheckupDoctor.getSelectedItem();
        if(selectedDoctor == null || selectedDoctor.equals("Select Doctor")){
            JOptionPane.showMessageDialog(this, "Please select a doctor.");
            return;
        }
        
        String selectedDate = getValidBookingDate(spnCheckupDate);
        if(selectedDate == null){
            return;
        }
        
        Checkup selectedCheckup = activeCheckups.get(selectedIndex - 1);
        try{
            ArrayList<String[]> slots = appointmentObj.searchAvailableCheckupSlots(
                    selectedCheckup.getCheckupCategory(),
                    selectedDoctor,
                    selectedDate,
                    selectedCheckup.getCheckupDuration()
            );
            displayCheckupSlots(slots);
            btnCheckupBook.setEnabled(!slots.isEmpty());
            
            if(slots.isEmpty()){
                JOptionPane.showMessageDialog(this, "No suitable slots were found for this checkup.");
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to search for checkup slots.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCheckupSearchActionPerformed

    private void btnCheckupBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckupBookActionPerformed
        int selectedRow = tblCheckupSlots.getSelectedRow();
        
        if(selectedRow == -1){
            JOptionPane.showMessageDialog(this, "Please select a checkup time.");
            return;
        }
        
        int selectedCheckupIndex = cmbCheckup.getSelectedIndex();
        if(selectedCheckupIndex <= 0){
            JOptionPane.showMessageDialog(this, "Please select a checkup.");
            return;
        }
        
        int modelRow = tblCheckupSlots.convertRowIndexToModel(selectedRow);
        String startingSlotId = tblCheckupSlots.getModel().getValueAt(modelRow, 0).toString();
        String doctor = tblCheckupSlots.getModel().getValueAt(modelRow, 1).toString();
        String appointmentDate = tblCheckupSlots.getModel().getValueAt(modelRow, 3).toString();
        String appointmentTime = tblCheckupSlots.getModel().getValueAt(modelRow, 4).toString();        
        
        Checkup selectedCheckup = activeCheckups.get(selectedCheckupIndex -1);
        
        try{    
            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Checkup: " + selectedCheckup.getCheckupName()
                    + "\nDoctor: " + doctor
                    + "\nDate: " + appointmentDate
                    + "\nTime: " + appointmentTime
                    + "\nDuration: " + selectedCheckup.getCheckupDuration() + " minutes"
                    + "\nFee: " + String.format("RM %.2f", selectedCheckup.getCheckupFee())
                    + "\n\nConfirm this booking?",
                    "Confirm Checkup Booking",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
            );
            
            if(confirmation != JOptionPane.YES_OPTION){
                return;
            }
            
            boolean booked = appointmentObj.bookCheckup(startingSlotId, selectedCheckup);
            if(!booked){
                JOptionPane.showMessageDialog(this, "The required slots are no longer available.");
                displayCheckupSlots(new ArrayList<>());
                btnCheckupBook.setEnabled(false);
                return;
            }
            
            JOptionPane.showMessageDialog(this, "Checkup booked successfully.");
            
            loadAllAvailableSlots();
            loadPatientAppointments();
            loadUpcomingAppointment();
            
            cmbCheckup.setSelectedIndex(0);
            displayCheckupSlots(new ArrayList<>());
            btnCheckupBook.setEnabled(false);
            tabbedAppointment.setSelectedIndex(0);
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to book the checkup.", "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCheckupBookActionPerformed

    private void cmbCheckupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCheckupActionPerformed
        int selectedIndex = cmbCheckup.getSelectedIndex();
        
        txtCheckupDescription.setText("");
        txtCheckupAssessments.setText("");
        lblCheckupCategory.setText("-");
        lblCheckupFee.setText("-");
        lblCheckupDuration.setText("-");
        cmbCheckupDoctor.removeAllItems();
        cmbCheckupDoctor.addItem("Select Doctor");
        
        displayCheckupSlots(new ArrayList<>());
        btnCheckupBook.setEnabled(false);
        if(selectedIndex <= 0){
            return;
        }
        
        Checkup selectedCheckup = activeCheckups.get(selectedIndex - 1);
        txtCheckupDescription.setText(selectedCheckup.getCheckupDesc());
        txtCheckupAssessments.setText(String.join(", ", selectedCheckup.getCheckupAssessment()));
        lblCheckupCategory.setText(selectedCheckup.getCheckupCategory());
        lblCheckupFee.setText(String.format("RM %.2f", selectedCheckup.getCheckupFee()));
        lblCheckupDuration.setText(selectedCheckup.getCheckupDuration() + " minutes");
        try{
            ArrayList<String[]> doctors = appointmentObj.getDoctorsBySpeciality(selectedCheckup.getCheckupCategory());
            for(String[] doctor : doctors){
                cmbCheckupDoctor.addItem(doctor[1]);
            }
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Unable to load doctors for this checkup.", "Loading Error", JOptionPane.ERROR_MESSAGE);
        }   
    }//GEN-LAST:event_cmbCheckupActionPerformed

    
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
    private javax.swing.JDialog ChangePwDialog;
    private javax.swing.JPanel appointment;
    private javax.swing.JButton btnBook;
    private javax.swing.JButton btnBookAppointment;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnCancelChanges;
    private javax.swing.JButton btnCancelPassword;
    private javax.swing.JButton btnChangePw;
    private javax.swing.JButton btnCheckupBook;
    private javax.swing.JButton btnCheckupSearch;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnClearClinicFeedback;
    private javax.swing.JButton btnClearDocFeedback;
    private javax.swing.JButton btnCompleteProfile;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnGiveFeedback;
    private javax.swing.JButton btnReschedule;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSavePassword;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnSearchMH;
    private javax.swing.JButton btnSubmitClinicFeedback;
    private javax.swing.JButton btnSubmitDocFeedback;
    private javax.swing.JButton btnViewDetails;
    private javax.swing.JButton btnViewPrescription;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JComboBox<String> cmbAppointment;
    private javax.swing.JComboBox<String> cmbBloodType;
    private javax.swing.JComboBox<String> cmbCheckup;
    private javax.swing.JComboBox<String> cmbCheckupDoctor;
    private javax.swing.JComboBox<String> cmbClinicRating;
    private javax.swing.JComboBox<String> cmbClinicVisit;
    private javax.swing.JComboBox<String> cmbDoctor;
    private javax.swing.JComboBox<String> cmbDoctorMH;
    private javax.swing.JComboBox<String> cmbDoctorRating;
    private javax.swing.JComboBox<String> cmbSpeciality;
    private javax.swing.JList<String> doctorList;
    private javax.swing.JDialog doctorListDialog;
    private javax.swing.JPanel feedback;
    private javax.swing.JPanel home;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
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
    private javax.swing.JLabel jLabel89;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JLabel jLabel97;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_logout;
    private javax.swing.JLabel lb_new_pwd_icon;
    private javax.swing.JLabel lb_old_pwd_icon;
    private javax.swing.JLabel lblAppDoctorBio;
    private javax.swing.JLabel lblAppDoctorDepartment;
    private javax.swing.JLabel lblAppDoctorEmail;
    private javax.swing.JLabel lblAppDoctorId;
    private javax.swing.JLabel lblAppDoctorName;
    private javax.swing.JLabel lblAppDoctorPhoneNum;
    private javax.swing.JLabel lblAppDoctorPic;
    private javax.swing.JLabel lblAppointment;
    private javax.swing.JLabel lblAppointmentDate;
    private javax.swing.JLabel lblAppointmentTime;
    private javax.swing.JLabel lblBloodPressure;
    private javax.swing.JLabel lblCheckupCategory;
    private javax.swing.JLabel lblCheckupDuration;
    private javax.swing.JLabel lblCheckupFee;
    private javax.swing.JLabel lblClinic;
    private javax.swing.JLabel lblConsultationBaseFee;
    private javax.swing.JLabel lblDOB;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDisp;
    private javax.swing.JLabel lblDoctor;
    private javax.swing.JLabel lblDoctorFeedback;
    private javax.swing.JLabel lblDoctorName;
    private javax.swing.JLabel lblFeedback;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblHeartRate;
    private javax.swing.JLabel lblHistory;
    private javax.swing.JLabel lblHistoryId;
    private javax.swing.JLabel lblHome;
    private javax.swing.JLabel lblICNum;
    private javax.swing.JLabel lblLastVisit;
    private javax.swing.JLabel lblPendingFeedback;
    private javax.swing.JLabel lblPrescription;
    private javax.swing.JLabel lblProfile;
    private javax.swing.JLabel lblQuickAccess;
    private javax.swing.JLabel lblRefill;
    private javax.swing.JLabel lblRx;
    private javax.swing.JLabel lblSig;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTemperature;
    private javax.swing.JLabel lblTotalVisits;
    private javax.swing.JLabel lblUpcomingAppointment;
    private javax.swing.JLabel lblUserID;
    private javax.swing.JLabel lblViewDetails;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon;
    private javax.swing.JPanel main_bg;
    private javax.swing.JPanel medicalHistory;
    private javax.swing.JScrollPane pnDoctor;
    private javax.swing.JPanel pnlAddressInfo;
    private javax.swing.JPanel pnlBookAppointment;
    private javax.swing.JPanel pnlBookCheckUp;
    private javax.swing.JPanel pnlClinicFeedback;
    private javax.swing.JPanel pnlContactInfo;
    private javax.swing.JPanel pnlDoctorFeedback6;
    private javax.swing.JPanel pnlHistoryDetailsContent;
    private javax.swing.JPanel pnlLastVisit;
    private javax.swing.JPanel pnlMyAppointment;
    private javax.swing.JPanel pnlPersonalInfo1;
    private javax.swing.JPanel pnlPrescription;
    private javax.swing.JPanel pnlProfileCompletion;
    private javax.swing.JPanel pnlRecentActivity;
    private javax.swing.JPanel pnlTotalVisits;
    private javax.swing.JPanel pnlUpcomingAppointment;
    private javax.swing.JPanel pnpMedicalInfo;
    private javax.swing.JPanel profile;
    private javax.swing.JProgressBar progressProfile;
    private javax.swing.JScrollPane scrAvailableSlots;
    private javax.swing.JScrollPane scrCheckupSlots;
    private javax.swing.JScrollPane scrHistoryDetails;
    private javax.swing.JScrollPane scrMedicalHisotry;
    private javax.swing.JScrollPane scrMyAppointment;
    private javax.swing.JScrollPane scrNotes;
    private javax.swing.JPanel side_nav;
    private javax.swing.JSpinner spnAppointmentDate;
    private javax.swing.JSpinner spnCheckupDate;
    private javax.swing.JSpinner spnFromDate;
    private javax.swing.JSpinner spnToDate;
    private javax.swing.JTextArea taAppDoctorQualifications;
    private javax.swing.JTabbedPane tabbedAppointment;
    private javax.swing.JTabbedPane tabbedFeedback;
    private javax.swing.JTable tblAppointments;
    private javax.swing.JTable tblAvailableSlots;
    private javax.swing.JTable tblCheckupSlots;
    private javax.swing.JTable tblMedicalHistory;
    private javax.swing.JTextField txtAllergies;
    private javax.swing.JTextArea txtCheckupAssessments;
    private javax.swing.JTextArea txtCheckupDescription;
    private javax.swing.JTextField txtCity;
    private javax.swing.JTextArea txtClinicComment;
    private javax.swing.JTextArea txtDoctorComment;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEmergencyNum;
    private javax.swing.JTextField txtName;
    private javax.swing.JPasswordField txtNewPassword;
    private javax.swing.JTextArea txtNotes;
    private javax.swing.JPasswordField txtOldPassword;
    private javax.swing.JTextField txtPhoneNum;
    private javax.swing.JTextField txtPostcode;
    private javax.swing.JTextField txtState;
    private javax.swing.JTextField txtStreet;
    // End of variables declaration//GEN-END:variables
}
