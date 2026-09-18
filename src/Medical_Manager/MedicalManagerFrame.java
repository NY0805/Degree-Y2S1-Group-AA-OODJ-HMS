/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Medical_Manager;

import model.ShiftRoster;
import handler.LeaveRequestHandler;
import model.Department;
import model.Checkup;
import model.Assessment;
import Doctor.Doctor;
import FileExport.ReportExporter;
import handler.ReportHandler;
import FileExport.ShiftExporter;
import Main.login_page;
import com.formdev.flatlaf.FlatLightLaf;
import handler.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.FilePath;
import util.*;


public class MedicalManagerFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MedicalManagerFrame.class.getName());

    public static final int FRAME_WIDTH = 1028;
    public static final int FRAME_HEIGHT = 620;
    
    private String selectedDepartmentId, selectedShiftId, selectedAssessmentId, selectedCheckupId, selectedRequestId;
    
    private JLabel[] navigationLabels;
    
    private Department departmentObj;
    private ShiftRoster shiftRosterObj;
    private Checkup checkupObj;
    private Assessment assessmentObj;
    private LeaveRequestHandler leaveRequestObj;
    private ReportHandler reportHandler;
    private FilterFunction departmentFilter;
    private FilterFunction shiftRosterFilter;
    private FilterFunction checkupFilter;
    private FilterFunction assessmentFilter;
    private FilterFunction leaveRequestFilter;
    private FilterFunction transactionFilter;
    
    private LocalDate today = LocalDate.now();
    private LocalDate currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
    private LocalDate currentWeekEnd = currentWeekStart.plusDays(6);;
    
    private MedicalManager currentManager;
    private String currentManagerId;
    
    private ImageIcon showPwdIcon = new ImageIcon("src/images/show_pwd.png");
    private ImageIcon hidePwdIcon = new ImageIcon("src/images/hide_pwd.png");
    private boolean showPassword = false;
    private boolean labelClickable = false;
    
    //constructor
    public MedicalManagerFrame(String id) throws IOException {        
        initComponents();       

        this.currentManagerId = id;
        
        //activate navigation tab
        this.navigationLabels = new JLabel[]{lb_department, lb_shift_roster, lb_assessment, lb_leave_request, lb_report, lb_profile};     
        
        //initialize design of toggle button in report panel
        btn_toggle_revenue.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn_toggle_expenses.setUI(new javax.swing.plaf.basic.BasicButtonUI());       
        
        setProfileEditMode(false);
        selectTableRowToDisplay();
        searchBarAutoSearch();        
        
        //window settings      
        setLocationRelativeTo(null); // set the window to center        
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        
        //initialize each object
        departmentObj = new Department(table_department_list);
        shiftRosterObj = new ShiftRoster(table_shift_roster, lb_shift_week);
        checkupObj = new Checkup(table_checkup_list);
        assessmentObj = new Assessment(table_ass_list);
        leaveRequestObj = new LeaveRequestHandler(table_leave_request_list);
        reportHandler = new ReportHandler(table_transaction_list);
        
        departmentFilter = new FilterFunction();
        shiftRosterFilter = new FilterFunction();
        checkupFilter = new FilterFunction();
        assessmentFilter = new FilterFunction();
        leaveRequestFilter = new FilterFunction();
        transactionFilter = new FilterFunction();

        // time spinner settings        
        spinner_start_hour.setEditor(new JSpinner.DateEditor(spinner_start_hour, "HH:mm"));
        spinner_end_hour.setEditor(new JSpinner.DateEditor(spinner_end_hour, "HH:mm"));  
        spinner_start_hour1.setEditor(new JSpinner.DateEditor(spinner_start_hour1, "HH:mm"));
        spinner_end_hour1.setEditor(new JSpinner.DateEditor(spinner_end_hour1, "HH:mm"));        
        spinner_shift_schedule_date.setEditor(new JSpinner.DateEditor(spinner_shift_schedule_date, "dd/MM/yyyy, EEEE"));
        spinner_shift_schedule_date1.setEditor(new JSpinner.DateEditor(spinner_shift_schedule_date1, "dd/MM/yyyy, EEEE"));
        spinner_export_shift_startdate.setEditor(new JSpinner.DateEditor(spinner_export_shift_startdate, "dd/MM/yyyy, EEEE"));
        spinner_export_shift_enddate.setEditor(new JSpinner.DateEditor(spinner_export_shift_enddate, "dd/MM/yyyy, EEEE"));

        //hide shift roster / checkup / assessment details initially unless specific row is selected
        modify_shift_pane.setVisible(false);
        
        checkup_details_pane.setVisible(false);
        btn_save_modify_checkup.setVisible(false);
        btn_delete_checkup.setVisible(false);
        btn_cancel_modify_checkup.setVisible(false);
        
        assessment_details_pane.setVisible(false);
        btn_save_modify_assessment.setVisible(false);
        btn_delete_assessment.setVisible(false);
        btn_cancel_modify_assessment.setVisible(false);
               
        //load selection into combobox
        departmentObj.filterDptComboBox(cb_select_dpt_location, "location", currentManagerId);  //department overview        
        departmentObj.filterDptComboBox(cb_export_shift_dpt, "department", currentManagerId);  //export shift dialog
        shiftRosterObj.filterShiftDoctorComboBox(true, cb_export_shift_doctor, currentManagerId); //export shift dialog
        shiftRosterObj.filterShiftDoctorComboBox(false, cb_add_shift_doctor_assigned, currentManagerId); //add shift dialog
        shiftRosterObj.filterShiftDoctorComboBox(false, cb_modify_shift_doctor_assigned, currentManagerId); //modify shift dialog
        checkupObj.filterCheckupComboBox(cb_checkup_dpt_category, cb_checkup_status, false); //checkup main panel
        checkupObj.filterCheckupComboBox(cb_checkup_category1, cb_checkup_status, true); //mofify checkup panel
        assessmentObj.filterAssComboBox(cb_ass_status);  //assessment main panel
        leaveRequestObj.filterLeaveComboBox(cb_leave_type, cb_leave_request_status);  //leave request panel
        
        //initial table load
        //department
        TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
        departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);
        //shift rosters
        TableLoader shiftTableLoader = new TableLoader(FilePath.SHIFT_ROSTER.get(), table_shift_roster);
        LocalDate[] currentWeek = shiftTableLoader.loadShiftToTable(currentWeekStart, currentWeekEnd, shiftRosterObj, true, currentManagerId);
        currentWeekStart = currentWeek[0];
        currentWeekEnd = currentWeek[1];
        //assessment
        TableLoader assessmentTableLoader = new TableLoader(FilePath.ASSESSMENT.get(), table_ass_list);
        assessmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5);
        //checkup
        TableLoader checkupTableLoader = new TableLoader(FilePath.CHECKUP.get(), table_checkup_list);
        checkupTableLoader.loadDataToTable(null, 0, 1, 3, 5, 6, 7);
        //leave request
        TableLoader leaveTableLoader = new TableLoader(FilePath.LEAVE_REQUEST.get(), table_leave_request_list);
        leaveTableLoader.loadDataToTable(null, 0, 1, 2, 3, 5, 6);
        leaveRequestObj.sortLeaveRequestTable(table_leave_request_list);
        //report
        TableLoader reportTableLoader = new TableLoader(FilePath.FINANCE.get(), table_transaction_list);
        reportTableLoader.loadDataToTable(null, 0, 1, 2, 3, 4, 5);        
        
        //make the window focus panel instead of searchbar
        department_overview.requestFocusInWindow();
        
        //initial load of chart
        LeaveRequestHandler.leaveRequestStatusPieChart(pn_request_status_chart);
        LeaveRequestHandler.leaveRequestTypeBarChart(pn_request_type_chart);
        ReportHandler.revenueSummaryBarChart(pn_summary_chart, true);
        ReportHandler.monthlyRevenueTrendLineChart(pn_monthly_revenue_trend_chart);
        ReportHandler.monthlyPatientVisitLineChart(pn_monthly_patient_visit_chart);
        ReportHandler.appointmentStatusBarChart(pn_appointment_status_chart);
        ReportHandler.ratingOverviewPieChart(pn_rating_overview_chart);
        ReportHandler.doctorPerformanceBarChart(pn_doctor_performance_chart, currentManagerId);
        ReportHandler.patientDistributionBarChart(pn_patient_distribution_chart);
        
        //reset to default settings when switch between JTabbedpane
        assessment_container.addChangeListener(e -> {
            resetToDefaultSettings("checkup");
            resetToDefaultSettings("assessment");
        });        
        report_container.addChangeListener(e -> {
            resetToDefaultSettings("report");
            try {
                ReportHandler.revenueSummaryBarChart(pn_summary_chart, true);
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        });
        
        //send email and open whatsapp
        table_dpt_doctor_list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table_dpt_doctor_list.rowAtPoint(e.getPoint());
                int column = table_dpt_doctor_list.columnAtPoint(e.getPoint());

                if (row != -1) {
                    btn_remove_department_doctor.setEnabled(true);
                } 
                
                if (row >= 0 && column == 2) {
                    String email = table_dpt_doctor_list.getValueAt(row, column).toString();

                    try {
                        Desktop.getDesktop().mail(new URI("mailto:" + email));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Unable to open email application.");
                    }
                }
                if (row >= 0 && column == 3) {
                    String tel = table_dpt_doctor_list.getValueAt(row, column).toString().replaceAll("[^0-9]", "");
                    
                    try {
                        Desktop.getDesktop().browse(new URI("https://wa.me/" + tel));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Unable to open WhatsApp.");
                    }
                }
            }
        });
        
        updatePanelInfo();
    }
    
    //methods
    private void displayProfile() throws IOException {
        currentManager = (MedicalManager)LoginHandler.getUserData(currentManagerId);
        
        if(currentManager == null){
            System.out.println("Manager not found.");
            return;
        }
        
        lb_profile_gender.setText(currentManager.getGender());
        lb_profile_dob.setText(String.valueOf(currentManager.getDob()));
        
        //professional info
        lb_profile_emp_id.setText(currentManager.getUserId());
        tf_profile_name.setText(currentManager.getName());        
        tf_profile_phone.setText(currentManager.getPhoneNum());
        tf_profile_email.setText(currentManager.getEmail());
        ta_biography.setText(currentManager.getBiography());
        lb_qualifications.setText(currentManager.getQualifications());
        
        int doctorManagedNum = 0;
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        for (String[] doctor : doctors) {
            if (doctor[5].equals(currentManagerId)) {
                doctorManagedNum += 1;
            }
        }
        lb_num_doctor_managed.setText(String.valueOf(doctorManagedNum)); 
        
        //account info
        lb_profile_role.setText(currentManager.getRole());
        lb_profile_acc_status.setText(currentManager.getAccountStatus());
        lb_profile_last_login.setText(currentManager.getLastLogin());
        lb_profile_last_pwd_change.setText(currentManager.getLastPwdChange());
        lb_profile_acc_created.setText(currentManager.getAccountCreated());
        
        //profile picture        
        File profileFolder = new File("src/images/profilePic");
        File[] files = profileFolder.listFiles();
        
        if(files == null) {
            return;
        }
        boolean found = false;
        
        for (File file : files) {
            String filename = file.getName();
            if (filename.startsWith(currentManagerId + ".")) {
                ProfileHandler.uploadProfilePic(file.getAbsolutePath(), lb_profile_pic);
                found = true;
                break;
            }
        }
        if(!found) {
            File defaultImg = new File("src/images/default_profile_pic.png");
            if(defaultImg.exists()) {
                ProfileHandler.uploadProfilePic(defaultImg.getAbsolutePath(), lb_profile_pic);
            }
        }
       
    }
    
    private void setProfileEditMode(boolean editable) {
        tf_profile_name.setEditable(editable);
        tf_profile_phone.setEditable(editable);
        tf_profile_email.setEditable(editable);
        ta_biography.setEditable(editable);
        
        tf_profile_name.setFocusable(editable);
        tf_profile_phone.setFocusable(editable);
        tf_profile_email.setFocusable(editable);
        ta_biography.setFocusable(editable);
        
        btn_edit_profile.setEnabled(!editable);
        btn_save_profile.setEnabled(editable);
        btn_cancel_profile_change.setEnabled(editable);
        labelClickable = editable;
        lb_profile_pic.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (editable) {
            tf_profile_name.requestFocusInWindow();
            tf_profile_name.setCaretPosition(tf_profile_name.getText().length());
        }
        if(!editable) {
            lb_profile_pic.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }
    
    private void selectTableRowToDisplay() {        
        table_department_list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = table_department_list.rowAtPoint(e.getPoint());

                    if (selectedRow != -1) {
                        table_department_list.setRowSelectionInterval(selectedRow, selectedRow);
                        try {
                            SearchFunction selectedDepartment = new SearchFunction(FilePath.DEPARTMENT.get(), table_department_list);
                            String[] departmentDisplay = selectedDepartment.searchTableDataById();                        

                            if (departmentDisplay != null) {                                
                                departmentObj.setOriginalData(departmentDisplay);
                                
                                departmentObj.filterDptDoctorComboBox(cb_HOD1, departmentObj.getDptId(), currentManagerId);
                                selectedDepartmentId = departmentObj.getDptId();
                                lb_total_doctor.setText(departmentObj.getTotalDoctor() + " Doctor(s)");
                                dpt_name_title.setText(departmentObj.getDptName());
                                tf_dpt_name1.setText(departmentObj.getDptName());
                                ta_dpt_desc1.setText(departmentObj.getDptDesc());
                                cb_HOD1.setSelectedItem(departmentObj.getHOD());
                                String[] location = departmentObj.getLocation().split(", ");
                                cb_location_block1.setSelectedItem(location[0]);
                                cb_location_level1.setSelectedItem(location[1]);                            
                                String[] time = departmentObj.getOperatingHours().split(" - ");
                                spinner_start_hour1.setValue(new SimpleDateFormat("HH:mm").parse(time[0]));
                                spinner_end_hour1.setValue(new SimpleDateFormat("HH:mm").parse(time[1]));
                                if (departmentObj.getdptStatus().equals("Active")) {
                                    radio_dpt_active1.setSelected(true);
                                } else if (departmentObj.getdptStatus().equals("Inactive")) {
                                    radio_dpt_inactive1.setSelected(true);
                                }
                                
                                lb_add_doctor_department.setText("Add doctor(s) for " + departmentObj.getDptName());

                                TableLoader dptDoctorTable = new TableLoader("src/data/users.txt", table_dpt_doctor_list);
                                dptDoctorTable.loadDoctorToTable(departmentObj.getDptId(), currentManagerId, 0, 2, 6, 7);
                                loadDoctorsToAddIntoDepartment();
                                modify_department_dialog.pack();
                                modify_department_dialog.setVisible(true);
                                
                            }
                        } catch (IOException | ParseException ex) {
                            System.out.println("Error: " + ex.getMessage());
                        }
                    }
                }
            }
        });
        table_shift_roster.addMouseListener(new MouseAdapter() {
            //@Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = table_shift_roster.rowAtPoint(e.getPoint());
                    int selectedColumn = table_shift_roster.columnAtPoint(e.getPoint());

                    if (selectedRow == -1 || selectedColumn == -1  || selectedColumn < 2) {
                        return;                    
                    }

                    try {
                        SearchFunction selectedShift = new SearchFunction(FilePath.SHIFT_ROSTER.get(), table_shift_roster);                        
                        String[] shift = selectedShift.searchShiftTableDataById();

                        if (shift != null) {
                            shiftRosterObj.setOriginalData(shift);

                            selectedShiftId = shiftRosterObj.getShiftId();
                            cb_shift_type1.setSelectedItem(shiftRosterObj.getShiftType());
                            lb_working_hour1.setText(shiftRosterObj.getshiftHours());
                            SimpleDateFormat scheduleDateFormat = new SimpleDateFormat("dd/MM/yyyy, EEEE");
                            Date scheduleDate = scheduleDateFormat.parse(shiftRosterObj.getShiftScheduleDate());                        
                            spinner_shift_schedule_date1.setValue(scheduleDate);
                            lb_modify_shift_department.setText(shiftRosterObj.getShiftDepartment());
                            cb_modify_shift_doctor_assigned.setSelectedItem(shiftRosterObj.getShiftDoctorId() + " - " + shiftRosterObj.getShiftDoctorAssigned());        

                            modify_shift_pane.setVisible(true);
                        }
                    } catch (IOException | ParseException ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                }
            }
        });
        table_checkup_list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = table_checkup_list.rowAtPoint(e.getPoint());
                    if (selectedRow != -1) {
                        try {
                            SearchFunction selectedCheckup = new SearchFunction(FilePath.CHECKUP.get(), table_checkup_list);
                            String[] checkup = selectedCheckup.searchTableDataById();

                            if (checkup != null) {
                                checkupObj.setOriginalData(checkup);

                                selectedCheckupId = checkupObj.getCheckupId();
                                tf_checkup_name1.setText(checkupObj.getCheckupName());
                                ta_checkup_desc1.setText(checkupObj.getCheckupDesc());
                                cb_checkup_category1.setSelectedItem(checkupObj.getCheckupCategory());

                                Checkup checkupToModify = new Checkup(ass_grid1, lb_checkup_fee1, lb_checkup_duration1);
                                try {
                                    checkupToModify.retrieveAssessment();
                                } catch (IOException ex) {
                                    System.out.println("Error: " + ex.getMessage());
                                }

                                ArrayList<String> selectedAssessments = checkupObj.getCheckupAssessment();
                                for (Component chkboxContainer : ass_grid1.getComponents()) {
                                    if (chkboxContainer instanceof JPanel checkboxPanel) {
                                        for (Component chkbox : checkboxPanel.getComponents()) {
                                            if (chkbox instanceof JCheckBox checkBox) {
                                                for (String selected : selectedAssessments) {
                                                    if (checkBox.getText().equals(selected)) {
                                                        checkBox.setSelected(true);
                                                        break; //once the matching name is found, stop searching for that checkbox
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (checkupObj.getcheckupStatus().equals("Active")) {
                                    radio_modify_checkup_active.setSelected(true);
                                } else {
                                    radio_modify_checkup_inactive.setSelected(true);
                                }

                                checkup_details_pane.setVisible(true);
                                btn_save_modify_checkup.setVisible(true);
                                btn_delete_checkup.setVisible(true);
                                btn_cancel_modify_checkup.setVisible(true);
                            }
                        } catch (IOException ex) {
                            System.out.println("Error: " + ex.getMessage());
                        }
                    }
                }
            }
        });
        table_ass_list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = table_ass_list.getSelectedRow();

                    if (selectedRow != -1) {
                        try {
                            SearchFunction selectedAssessment = new SearchFunction(FilePath.ASSESSMENT.get(), table_ass_list);
                            String[] assessment = selectedAssessment.searchTableDataById();

                            if (assessment != null) {
                                assessmentObj.setOriginalData(assessment);

                                selectedAssessmentId = assessmentObj.getAssId();
                                tf_ass_name1.setText(assessmentObj.getAssName());
                                ta_ass_desc1.setText(assessmentObj.getAssDesc());
                                spinner_ass_fee1.setValue(assessmentObj.getAssFee());
                                spinner_ass_duration1.setValue(assessmentObj.getAssDuration());
                                if (assessmentObj.getAssStatus().equals("Active")) {
                                    radio_ass_status_active1.setSelected(true);
                                } else {
                                    radio_ass_status_inactive1.setSelected(true);
                                }

                                assessment_details_pane.setVisible(true);
                                btn_save_modify_assessment.setVisible(true);
                                btn_delete_assessment.setVisible(true);
                                btn_cancel_modify_assessment.setVisible(true);
                            }
                        } catch (IOException ex) {
                            System.out.println("Error: " + ex.getMessage());
                        }
                    }
                }
            }
        });
        table_leave_request_list.addMouseListener(new MouseAdapter() {
                //@Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 1) {
                        int selectedRow = table_leave_request_list.getSelectedRow();

                        if (selectedRow != -1) {
                            try {
                                SearchFunction selectedRequest = new SearchFunction(FilePath.LEAVE_REQUEST.get(), table_leave_request_list);
                                String[] request = selectedRequest.searchTableDataById();

                                if (request != null) {
                                    selectedRequestId = request[0];
                                    TitledBorder border = (TitledBorder) pn_request_details.getBorder();
                                    border.setTitle(" " + request[1] + " ");                            
                                    lb_leave_type.setText(request[2]);
                                    lb_request_date.setText(request[3]);
                                    ta_leave_desc.setText(request[4]);
                                    lb_days.setText(request[5]);

                                    if (request[6].equals("Approved")) {
                                        radio_leave_approve.setSelected(true);
                                    } else if (request[6].equals("Rejected")) {
                                        radio_leave_reject.setSelected(true);
                                    } else {
                                        leave_approval_status.clearSelection();
                                    }

                                    leave_approval_dialog.pack();
                                    leave_approval_dialog.setLocationRelativeTo(leave_request);                            
                                    leave_approval_dialog.setVisible(true);
                                }
                            } catch (IOException ex) {
                                System.out.println("Error: " + ex.getMessage());
                            }
                        }
                    }
                }
            });        
    }
    
    private void searchBarAutoSearch() {
        dpt_search.getDocument().addDocumentListener(new DocumentListener() {
            private void search() {
                departmentFilter.setSearchFilter(dpt_search, departmentObj.getDptTableSorter());
            }
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });
        shift_search.getDocument().addDocumentListener(new DocumentListener() {
            private void search() {
                shiftRosterFilter.setSearchFilter(shift_search, shiftRosterObj.getShiftTableSorter());
            }
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });
        checkup_search.getDocument().addDocumentListener(new DocumentListener() {
            private void search() {
                checkupFilter.setSearchFilter(checkup_search, checkupObj.getCheckupTableSorter());
            }
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });
        assessment_search.getDocument().addDocumentListener(new DocumentListener() {
            private void search() {
                assessmentFilter.setSearchFilter(assessment_search, assessmentObj.getAssessmentTableSorter());
            }
            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });
    }
    
    private void updatePanelInfo() throws IOException {
        // update department name title - Modidy Department Dialog
        tf_dpt_name.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            private void updateLabel() {
                dpt_name_title.setText(tf_dpt_name.getText());
            }
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateLabel();                
            }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateLabel();
            }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateLabel();
            }
        });   
        
        //update total patients - Department tab
        ArrayList<String[]> patientvisit = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        ArrayList<String[]> patientId = new ArrayList<>();
        for (String[] history : patientvisit) {
            if (!patientId.contains(history[1])) {                
                patientId.add(history);
            }
        }
        lb_total_patient.setText(String.valueOf(patientId.size()));
        
        //update total department - Department tab
        lb_total_dpt.setText(String.valueOf(table_department_list.getRowCount()));

        //update total doctor card - Department tab
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        int totalDoctors = 0;
        for (int i = 0; i < doctors.size(); i++) {
            totalDoctors += 1;
        }
        lb_dpt_total_doctor.setText(String.valueOf(totalDoctors));
        
        //update doctor's department based on doctor selection - Add Shift Dialog
        cb_add_shift_doctor_assigned.addActionListener(e -> {
            try {
                ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
                ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
                for (String[] doctor : doctorList) {
                    String selectedDoctor = cb_add_shift_doctor_assigned.getSelectedItem().toString();
                    if (selectedDoctor.equals("Select Doctor")) {
                        lb_add_shift_department.setText("-");
                    } else {
                        if (doctor[1].equals(selectedDoctor.split("-")[1].trim())) {
                            for (String[] dpt : departments) {
                                if (doctor[2].equals(dpt[0])) {
                                    lb_add_shift_department.setText(dpt[1]);
                                    break;
                                }
                            }
                            
                        }
                    }
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        });
        
        //update doctor's department based on doctor selection - Modify Shift Panel
        cb_modify_shift_doctor_assigned.addActionListener(e -> {
            try {
                ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
                ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
                for (String[] doctor : doctorList) {
                    String selectedDoctor = cb_modify_shift_doctor_assigned.getSelectedItem().toString();
                    if (selectedDoctor.equals("Select Doctor")) {
                        lb_modify_shift_department.setText("-");
                    } else {
                        if (doctor[1].equals(selectedDoctor.split("-")[1].trim())) {
                            for (String[] dpt : departments) {
                                if (doctor[2].equals(dpt[0])) {
                                    lb_modify_shift_department.setText(dpt[1]);
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        });
        
        //update today's patient - Hospital Metrics
        ArrayList<String[]> medicalHistory = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        int patient = 0;
        for (String[] history : medicalHistory) {
            if (history[3].equals(LocalDate.now().toString())) {                
                patient += 1;
            }
        }
        lb_today_patients.setText(String.valueOf(patient));
        
        //update today's appointments - Hospital Metrics
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        int todayAppointments = 0;
        for (String[] appointment : appointments) {            
            if (appointment[1].equals(String.valueOf(today))) {
                todayAppointments += 1;
            }
        }
        lb_today_appointment.setText(String.valueOf(todayAppointments));
    }
    
    private void pwdIconVisibility(JPasswordField passwordField, JLabel iconLabel) {
        if (showPassword) {
            passwordField.setEchoChar('•');
            iconLabel.setIcon(hidePwdIcon);
            showPassword = false;
        } else {
            passwordField.setEchoChar((char) 0);
            iconLabel.setIcon(showPwdIcon);
            showPassword = true;
        }
    }

    private void resetToDefaultSettings(String target) {
        switch (target) {
            case "department" -> {
                tf_dpt_name.setText("");
                ta_dpt_desc.setText("");
                cb_location_block.setSelectedIndex(0);
                cb_location_level.setSelectedIndex(0);
                spinner_start_hour.setValue(new Date());
                spinner_end_hour.setValue(new Date());
                radio_dpt_active.setSelected(true);
                
                dpt_search.setText("");
                cb_select_dpt_location.setSelectedIndex(0);
                table_dpt_list_scrollpane.getVerticalScrollBar().setValue(0);
                dpt_modify_pane.getVerticalScrollBar().setValue(0);
                btn_remove_department_doctor.setEnabled(false);
                
            }
            case "shift" -> {
                cb_shift_type.setSelectedIndex(0);
                lb_add_shift_department.setText("-");
                lb_working_hour.setText("-");
                cb_add_shift_doctor_assigned.setSelectedIndex(0);
                spinner_shift_schedule_date.setValue(new Date());
                
                shift_search.setText("");
                modify_shift_pane.setVisible(false);
                table_shift_roster_scrollpane.getVerticalScrollBar().setValue(0);
            }
            case "export_shift" -> {
                cb_export_shift_dpt.setSelectedIndex(0);
                cb_export_shift_doctor.setSelectedIndex(0);
                cb_export_shift_type.setSelectedIndex(0);
                spinner_export_shift_startdate.setValue(new Date());
                spinner_export_shift_enddate.setValue(new Date());
            }
            case "checkup" -> {
                tf_checkup_name.setText("");
                ta_checkup_desc.setText("");
                cb_checkup_dpt_category.setSelectedIndex(0);
                for (Component chkboxContainer : ass_grid.getComponents()) {
                    if (chkboxContainer instanceof JPanel checkboxPanel) {
                        for (Component chkbox : checkboxPanel.getComponents()) {
                            if (chkbox instanceof JCheckBox checkBox) {
                                checkBox.setSelected(false);                        }
                        }                
                    }
                }
                radio_ass_status_active.setSelected(true);
                
                checkup_search.setText("");
                cb_checkup_dpt_category.setSelectedIndex(0);
                cb_checkup_status.setSelectedIndex(0);
                
                checkup_details_pane.setVisible(false);
                table_checkup_scrollpane.getVerticalScrollBar().setValue(0);
                checkup_add_pane.getVerticalScrollBar().setValue(0);
                checkup_assessment_scrollpane.getVerticalScrollBar().setValue(0);
                add_checkup_scrollpane.getVerticalScrollBar().setValue(0);
                btn_save_modify_checkup.setVisible(false);
                btn_delete_checkup.setVisible(false);
                btn_cancel_modify_checkup.setVisible(false);
            }
            case "assessment" -> {
                tf_ass_name.setText("");
                ta_ass_desc.setText("");
                spinner_ass_fee.setValue(0.00);
                spinner_ass_duration.setValue(0);
                radio_ass_status_active.setSelected(true);
                
                assessment_search.setText("");
                cb_ass_status.setSelectedIndex(0);
                
                assessment_details_pane.setVisible(false);
                table_ass_scrollpane.getVerticalScrollBar().setValue(0);
                assessment_add_pane.getVerticalScrollBar().setValue(0);
                btn_save_modify_assessment.setVisible(false);
                btn_delete_assessment.setVisible(false);
                btn_cancel_modify_assessment.setVisible(false);
            }
            case "leave" -> {
                cb_leave_type.setSelectedIndex(0);
                cb_leave_request_status.setSelectedIndex(0);
                leave_request_scrollpane.getVerticalScrollBar().setValue(0);
                table_leave_scrollpane.getVerticalScrollBar().setValue(0);
            }
            case "report" -> {                
                cb_transaction_type.setSelectedIndex(0);
                report_scrollpane.getVerticalScrollBar().setValue(0);
            }
            case "export_report" -> {
                checkbox_transaction_records.setSelected(true);
                checkbox_revenue_summary.setSelected(true);
                checkbox_monthly_revenue_trend.setSelected(true);
            try {
                ReportHandler.revenueSummaryBarChart(pn_summary_chart, true);
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
            }
        }
    }
    
    private void loadDoctorsToAddIntoDepartment() {
        pn_add_doctor_checkbox.removeAll();

        try {
            for (String[] doctor : departmentObj.getDoctorsWithoutDepartement(currentManagerId)) {
                JCheckBox checkBox = new JCheckBox(doctor[1]);
                checkBox.putClientProperty("doctorId", doctor[0]);
                pn_add_doctor_checkbox.add(checkBox);
            }

            pn_add_doctor_checkbox.revalidate();
            pn_add_doctor_checkbox.repaint();  
            
            btn_add_department_doctor.setEnabled(pn_add_doctor_checkbox.getComponentCount() > 0);

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        assessment_status = new javax.swing.ButtonGroup();
        checkup_status = new javax.swing.ButtonGroup();
        revenue_summary_toggle = new javax.swing.ButtonGroup();
        leave_approval_status = new javax.swing.ButtonGroup();
        department_status = new javax.swing.ButtonGroup();
        add_shift_dialog = new javax.swing.JDialog();
        add_shift = new javax.swing.JPanel();
        btn_save_add_shift = new javax.swing.JButton();
        btn_back_add_shift = new javax.swing.JButton();
        jPanel38 = new javax.swing.JPanel();
        jLabel145 = new javax.swing.JLabel();
        jLabel146 = new javax.swing.JLabel();
        jLabel147 = new javax.swing.JLabel();
        jLabel149 = new javax.swing.JLabel();
        jLabel151 = new javax.swing.JLabel();
        cb_shift_type = new javax.swing.JComboBox<>();
        spinner_shift_schedule_date = new javax.swing.JSpinner();
        cb_add_shift_doctor_assigned = new javax.swing.JComboBox<>();
        lb_add_shift_department = new javax.swing.JLabel();
        lb_working_hour = new javax.swing.JLabel();
        add_department_dialog = new javax.swing.JDialog();
        department_details = new javax.swing.JPanel();
        btn_back_add_dpt = new javax.swing.JButton();
        btn_save_add_dpt = new javax.swing.JButton();
        pn_dpt_details = new javax.swing.JPanel();
        lb_dpt_name = new javax.swing.JLabel();
        lb_location = new javax.swing.JLabel();
        lb_operating_hours = new javax.swing.JLabel();
        spinner_start_hour = new javax.swing.JSpinner();
        lb_to = new javax.swing.JLabel();
        spinner_end_hour = new javax.swing.JSpinner();
        tf_dpt_name = new javax.swing.JTextField();
        lb_dpt_name2 = new javax.swing.JLabel();
        jScrollPane12 = new javax.swing.JScrollPane();
        ta_dpt_desc = new javax.swing.JTextArea();
        cb_location_block = new javax.swing.JComboBox<>();
        cb_location_level = new javax.swing.JComboBox<>();
        lb_location2 = new javax.swing.JLabel();
        radio_dpt_active = new javax.swing.JRadioButton();
        radio_dpt_inactive = new javax.swing.JRadioButton();
        modify_department_dialog = new javax.swing.JDialog();
        dpt_modify_pane = new javax.swing.JScrollPane();
        department_details1 = new javax.swing.JPanel();
        dpt_name_title = new javax.swing.JLabel();
        btn_back_modify_dpt = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        ta_dpt_desc1 = new javax.swing.JTextArea();
        lb_name3 = new javax.swing.JLabel();
        shift_table_container1 = new javax.swing.JScrollPane();
        table_dpt_doctor_list = new javax.swing.JTable();
        btn_save_modify_dpt = new javax.swing.JButton();
        pn_dpt_details1 = new javax.swing.JPanel();
        lb_dpt_name1 = new javax.swing.JLabel();
        lb_HOD1 = new javax.swing.JLabel();
        lb_location1 = new javax.swing.JLabel();
        lb_operating_hours1 = new javax.swing.JLabel();
        spinner_start_hour1 = new javax.swing.JSpinner();
        lb_to1 = new javax.swing.JLabel();
        spinner_end_hour1 = new javax.swing.JSpinner();
        cb_HOD1 = new javax.swing.JComboBox<>();
        tf_dpt_name1 = new javax.swing.JTextField();
        cb_location_block1 = new javax.swing.JComboBox<>();
        cb_location_level1 = new javax.swing.JComboBox<>();
        radio_dpt_active1 = new javax.swing.JRadioButton();
        lb_location3 = new javax.swing.JLabel();
        radio_dpt_inactive1 = new javax.swing.JRadioButton();
        lb_total_doctor = new javax.swing.JLabel();
        btn_delete_dpt = new javax.swing.JButton();
        btn_add_department_doctor = new javax.swing.JButton();
        btn_remove_department_doctor = new javax.swing.JButton();
        add_checkup_dialog = new javax.swing.JDialog();
        checkup_add_pane = new javax.swing.JScrollPane();
        checkup_details = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        jLabel132 = new javax.swing.JLabel();
        tf_checkup_name = new javax.swing.JTextField();
        jLabel133 = new javax.swing.JLabel();
        jScrollPane17 = new javax.swing.JScrollPane();
        ta_checkup_desc = new javax.swing.JTextArea();
        jPanel50 = new javax.swing.JPanel();
        jPanel49 = new javax.swing.JPanel();
        jLabel134 = new javax.swing.JLabel();
        add_checkup_scrollpane = new javax.swing.JScrollPane();
        ass_grid = new javax.swing.JPanel();
        jSeparator6 = new javax.swing.JSeparator();
        jLabel111 = new javax.swing.JLabel();
        jLabel121 = new javax.swing.JLabel();
        lb_checkup_fee = new javax.swing.JLabel();
        jLabel115 = new javax.swing.JLabel();
        lb_checkup_duration = new javax.swing.JLabel();
        jLabel120 = new javax.swing.JLabel();
        radio_add_checkup_inactive = new javax.swing.JRadioButton();
        radio_add_checkup_active = new javax.swing.JRadioButton();
        jLabel114 = new javax.swing.JLabel();
        jLabel125 = new javax.swing.JLabel();
        cb_checkup_category = new javax.swing.JComboBox<>();
        btn_save_add_checkup2 = new javax.swing.JButton();
        btn_back_add_checkup2 = new javax.swing.JButton();
        add_assessment_dialog = new javax.swing.JDialog();
        assessment_add_pane = new javax.swing.JScrollPane();
        assessment_details = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel122 = new javax.swing.JLabel();
        jLabel124 = new javax.swing.JLabel();
        jLabel126 = new javax.swing.JLabel();
        jLabel127 = new javax.swing.JLabel();
        tf_ass_name = new javax.swing.JTextField();
        radio_ass_status_inactive = new javax.swing.JRadioButton();
        jLabel129 = new javax.swing.JLabel();
        jScrollPane14 = new javax.swing.JScrollPane();
        ta_ass_desc = new javax.swing.JTextArea();
        radio_ass_status_active = new javax.swing.JRadioButton();
        spinner_ass_fee = new javax.swing.JSpinner();
        spinner_ass_duration = new javax.swing.JSpinner();
        btn_save_add_assessment = new javax.swing.JButton();
        btn_back_add_assessment = new javax.swing.JButton();
        leave_approval_dialog = new javax.swing.JDialog();
        leave_request_details = new javax.swing.JPanel();
        btn_back_leave_approval = new javax.swing.JButton();
        btn_save_leave_approval = new javax.swing.JButton();
        pn_request_details = new javax.swing.JPanel();
        lb_dpt_name3 = new javax.swing.JLabel();
        lb_operating_hours2 = new javax.swing.JLabel();
        lb_dpt_name4 = new javax.swing.JLabel();
        lb_dpt_name5 = new javax.swing.JLabel();
        lb_request_date = new javax.swing.JLabel();
        lb_leave_type = new javax.swing.JLabel();
        lb_days = new javax.swing.JLabel();
        lb_status = new javax.swing.JLabel();
        radio_leave_approve = new javax.swing.JRadioButton();
        radio_leave_reject = new javax.swing.JRadioButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        ta_leave_desc = new javax.swing.JTextArea();
        lb_leave_desc = new javax.swing.JLabel();
        change_password_dialog = new javax.swing.JDialog();
        jPanel25 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        tf_old_pwd = new javax.swing.JPasswordField();
        tf_new_pwd = new javax.swing.JPasswordField();
        btn_save_change_pwd = new javax.swing.JButton();
        btn_cancel_change_pwd = new javax.swing.JButton();
        lb_old_pwd_icon = new javax.swing.JLabel();
        lb_new_pwd_icon = new javax.swing.JLabel();
        export_shift_dialog = new javax.swing.JDialog();
        jPanel18 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        cb_export_shift_dpt = new javax.swing.JComboBox<>();
        jLabel40 = new javax.swing.JLabel();
        cb_export_shift_doctor = new javax.swing.JComboBox<>();
        jLabel44 = new javax.swing.JLabel();
        cb_export_shift_type = new javax.swing.JComboBox<>();
        jLabel46 = new javax.swing.JLabel();
        jLabel47 = new javax.swing.JLabel();
        btn_confirm_shift_cancel = new javax.swing.JButton();
        btn_confirm_shift_export = new javax.swing.JButton();
        spinner_export_shift_startdate = new javax.swing.JSpinner();
        spinner_export_shift_enddate = new javax.swing.JSpinner();
        export_report_dialog = new javax.swing.JDialog();
        jPanel22 = new javax.swing.JPanel();
        jLabel51 = new javax.swing.JLabel();
        btn_confirm_report_cancel = new javax.swing.JButton();
        btn_confirm_report_export = new javax.swing.JButton();
        checkbox_transaction_records = new javax.swing.JCheckBox();
        checkbox_revenue_summary = new javax.swing.JCheckBox();
        checkbox_monthly_revenue_trend = new javax.swing.JCheckBox();
        add_doctor_to_department_dialog = new javax.swing.JDialog();
        jPanel23 = new javax.swing.JPanel();
        btn_cancel_add_doctor = new javax.swing.JButton();
        btn_confirm_add_doctor = new javax.swing.JButton();
        lb_add_doctor_department = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        pn_add_doctor_checkbox = new javax.swing.JPanel();
        jCheckBox2 = new javax.swing.JCheckBox();
        jCheckBox3 = new javax.swing.JCheckBox();
        jCheckBox4 = new javax.swing.JCheckBox();
        main_bg = new javax.swing.JPanel();
        side_nav = new javax.swing.JPanel();
        logout_icon = new javax.swing.JLabel();
        lb_logout = new javax.swing.JLabel();
        lb_department = new javax.swing.JLabel();
        lb_shift_roster = new javax.swing.JLabel();
        lb_assessment = new javax.swing.JLabel();
        lb_leave_request = new javax.swing.JLabel();
        lb_report = new javax.swing.JLabel();
        lb_profile = new javax.swing.JLabel();
        logo_panel = new javax.swing.JPanel();
        lb_HMS = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        card_layout_container = new javax.swing.JPanel();
        department = new javax.swing.JPanel();
        dpt_base_pane = new javax.swing.JScrollPane();
        department_overview = new javax.swing.JPanel();
        btn_create_dpt = new javax.swing.JButton();
        total_doctor = new javax.swing.JPanel();
        jLabel110 = new javax.swing.JLabel();
        lb_dpt_total_doctor = new javax.swing.JLabel();
        total_patient = new javax.swing.JPanel();
        jLabel106 = new javax.swing.JLabel();
        lb_total_patient = new javax.swing.JLabel();
        total_departmnet = new javax.swing.JPanel();
        jLabel112 = new javax.swing.JLabel();
        lb_total_dpt = new javax.swing.JLabel();
        table_dpt_list_scrollpane = new javax.swing.JScrollPane();
        table_department_list = new javax.swing.JTable();
        dpt_search = new javax.swing.JTextField();
        cb_select_dpt_location = new javax.swing.JComboBox<>();
        jLabel34 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        cb_dpt_status = new javax.swing.JComboBox<>();
        shift_roster = new javax.swing.JPanel();
        jScrollPane = new javax.swing.JScrollPane();
        jPanel47 = new javax.swing.JPanel();
        btn_add_shift = new javax.swing.JButton();
        shift_search = new javax.swing.JTextField();
        table_shift_roster_scrollpane = new javax.swing.JScrollPane();
        table_shift_roster = new javax.swing.JTable();
        lb_right_arrow = new javax.swing.JLabel();
        lb_left_arrow = new javax.swing.JLabel();
        lb_shift_week = new javax.swing.JLabel();
        modify_shift_pane = new javax.swing.JPanel();
        jLabel157 = new javax.swing.JLabel();
        jLabel158 = new javax.swing.JLabel();
        jLabel159 = new javax.swing.JLabel();
        jLabel161 = new javax.swing.JLabel();
        jLabel162 = new javax.swing.JLabel();
        cb_shift_type1 = new javax.swing.JComboBox<>();
        spinner_shift_schedule_date1 = new javax.swing.JSpinner();
        cb_modify_shift_doctor_assigned = new javax.swing.JComboBox<>();
        btn_save_modify_shift = new javax.swing.JButton();
        lb_modify_shift_department = new javax.swing.JLabel();
        lb_working_hour1 = new javax.swing.JLabel();
        btn_cancel_shift = new javax.swing.JButton();
        btn_delete_shift = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        btn_export_shift = new javax.swing.JButton();
        assessment = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        assessment_scrollpane = new javax.swing.JScrollPane();
        jPanel19 = new javax.swing.JPanel();
        assessment_container = new javax.swing.JTabbedPane();
        tab_checkup = new javax.swing.JPanel();
        checkup_search = new javax.swing.JTextField();
        btn_create_checkup = new javax.swing.JButton();
        cb_checkup_dpt_category = new javax.swing.JComboBox<>();
        table_checkup_scrollpane = new javax.swing.JScrollPane();
        table_checkup_list = new javax.swing.JTable();
        checkup_details_pane = new javax.swing.JPanel();
        jLabel135 = new javax.swing.JLabel();
        tf_checkup_name1 = new javax.swing.JTextField();
        jLabel136 = new javax.swing.JLabel();
        jScrollPane18 = new javax.swing.JScrollPane();
        ta_checkup_desc1 = new javax.swing.JTextArea();
        jPanel51 = new javax.swing.JPanel();
        jPanel52 = new javax.swing.JPanel();
        jLabel137 = new javax.swing.JLabel();
        checkup_assessment_scrollpane = new javax.swing.JScrollPane();
        ass_grid1 = new javax.swing.JPanel();
        jSeparator7 = new javax.swing.JSeparator();
        jLabel117 = new javax.swing.JLabel();
        jLabel138 = new javax.swing.JLabel();
        lb_checkup_fee1 = new javax.swing.JLabel();
        jLabel119 = new javax.swing.JLabel();
        lb_checkup_duration1 = new javax.swing.JLabel();
        jLabel139 = new javax.swing.JLabel();
        radio_modify_checkup_inactive = new javax.swing.JRadioButton();
        radio_modify_checkup_active = new javax.swing.JRadioButton();
        jLabel140 = new javax.swing.JLabel();
        jLabel141 = new javax.swing.JLabel();
        cb_checkup_category1 = new javax.swing.JComboBox<>();
        btn_save_modify_checkup = new javax.swing.JButton();
        cb_checkup_status = new javax.swing.JComboBox<>();
        btn_delete_checkup = new javax.swing.JButton();
        btn_cancel_modify_checkup = new javax.swing.JButton();
        jLabel37 = new javax.swing.JLabel();
        tab_assessment = new javax.swing.JPanel();
        btn_create_assessment = new javax.swing.JButton();
        assessment_search = new javax.swing.JTextField();
        table_ass_scrollpane = new javax.swing.JScrollPane();
        table_ass_list = new javax.swing.JTable();
        assessment_details_pane = new javax.swing.JPanel();
        jLabel75 = new javax.swing.JLabel();
        jLabel91 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        ta_ass_desc1 = new javax.swing.JTextArea();
        tf_ass_name1 = new javax.swing.JTextField();
        jLabel93 = new javax.swing.JLabel();
        radio_ass_status_active1 = new javax.swing.JRadioButton();
        radio_ass_status_inactive1 = new javax.swing.JRadioButton();
        jLabel82 = new javax.swing.JLabel();
        jLabel95 = new javax.swing.JLabel();
        spinner_ass_fee1 = new javax.swing.JSpinner();
        spinner_ass_duration1 = new javax.swing.JSpinner();
        btn_save_modify_assessment = new javax.swing.JButton();
        cb_ass_status = new javax.swing.JComboBox<>();
        btn_delete_assessment = new javax.swing.JButton();
        btn_cancel_modify_assessment = new javax.swing.JButton();
        jLabel38 = new javax.swing.JLabel();
        leave_request = new javax.swing.JPanel();
        leave_request_scrollpane = new javax.swing.JScrollPane();
        leave_request_pane = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        pn_request_status_chart = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        table_leave_scrollpane = new javax.swing.JScrollPane();
        table_leave_request_list = new javax.swing.JTable();
        jLabel31 = new javax.swing.JLabel();
        pn_request_type_chart = new javax.swing.JPanel();
        cb_leave_request_status = new javax.swing.JComboBox<>();
        cb_leave_type = new javax.swing.JComboBox<>();
        lb_total_request = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jLabel42 = new javax.swing.JLabel();
        report = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        report_scrollpane = new javax.swing.JScrollPane();
        jPanel21 = new javax.swing.JPanel();
        report_container = new javax.swing.JTabbedPane();
        transaction = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        pn_summary_chart = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        lb_expenses_to_date = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lb_revenue_today = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lb_revenue_to_date = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        pn_monthly_revenue_trend_chart = new javax.swing.JPanel();
        jPanel36 = new javax.swing.JPanel();
        btn_toggle_revenue = new javax.swing.JToggleButton();
        btn_toggle_expenses = new javax.swing.JToggleButton();
        btn_export_transaction = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_transaction_list = new javax.swing.JTable();
        cb_transaction_type = new javax.swing.JComboBox<>();
        hospital_metrics = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        lb_today_patients = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        lb_today_appointment = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        pn_monthly_patient_visit_chart = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        pn_rating_overview_chart = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        pn_appointment_status_chart = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        pn_doctor_performance_chart = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        pn_patient_distribution_chart = new javax.swing.JPanel();
        btn_export_hospital_metrics = new javax.swing.JButton();
        profile = new javax.swing.JPanel();
        profile_scrollpane = new javax.swing.JScrollPane();
        jPanel26 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel69 = new javax.swing.JLabel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        lb_profile_role = new javax.swing.JLabel();
        lb_profile_last_login = new javax.swing.JLabel();
        lb_profile_last_pwd_change = new javax.swing.JLabel();
        lb_profile_acc_status = new javax.swing.JLabel();
        lb_profile_acc_created = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jLabel80 = new javax.swing.JLabel();
        jLabel83 = new javax.swing.JLabel();
        lb_qualifications = new javax.swing.JLabel();
        lb_num_doctor_managed = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        ta_biography = new javax.swing.JTextArea();
        jLabel77 = new javax.swing.JLabel();
        lb_profile_emp_id = new javax.swing.JLabel();
        jLabel76 = new javax.swing.JLabel();
        tf_profile_name = new javax.swing.JTextField();
        jLabel88 = new javax.swing.JLabel();
        tf_profile_email = new javax.swing.JTextField();
        jLabel86 = new javax.swing.JLabel();
        tf_profile_phone = new javax.swing.JTextField();
        btn_edit_profile = new javax.swing.JButton();
        btn_save_profile = new javax.swing.JButton();
        btn_cancel_profile_change = new javax.swing.JButton();
        btn_change_password = new javax.swing.JButton();
        jLabel45 = new javax.swing.JLabel();
        lb_profile_pic = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        lb_profile_gender = new javax.swing.JLabel();
        jLabel87 = new javax.swing.JLabel();
        lb_profile_dob = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();

        add_shift_dialog.setBounds(new java.awt.Rectangle(0, 0, 0, 0));
        add_shift_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        add_shift_dialog.setName("add_shift_dialog"); // NOI18N
        add_shift_dialog.setUndecorated(true);
        add_shift_dialog.setResizable(false);

        add_shift.setBackground(new java.awt.Color(235, 243, 248));
        add_shift.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(241, 241, 241), 1, true));

        btn_save_add_shift.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_add_shift.setText("Save");
        btn_save_add_shift.addActionListener(this::btn_save_add_shiftActionPerformed);

        btn_back_add_shift.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_add_shift.setText("Back");
        btn_back_add_shift.addActionListener(this::btn_back_add_shiftActionPerformed);

        jPanel38.setBackground(new java.awt.Color(235, 243, 248));
        jPanel38.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Add Shift ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel38.setForeground(new java.awt.Color(31, 78, 121));
        jPanel38.setPreferredSize(new java.awt.Dimension(353, 242));

        jLabel145.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel145.setForeground(new java.awt.Color(31, 78, 121));
        jLabel145.setText("Department:");

        jLabel146.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel146.setForeground(new java.awt.Color(31, 78, 121));
        jLabel146.setText("Shift Type:");

        jLabel147.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel147.setForeground(new java.awt.Color(31, 78, 121));
        jLabel147.setText("Doctor:");

        jLabel149.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel149.setForeground(new java.awt.Color(31, 78, 121));
        jLabel149.setText("Working Hour:");

        jLabel151.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel151.setForeground(new java.awt.Color(31, 78, 121));
        jLabel151.setText("Scheduled Date:");

        cb_shift_type.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_shift_type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Morning", "Afternoon", "Night", "Leave" }));
        cb_shift_type.addActionListener(this::cb_shift_typeActionPerformed);

        spinner_shift_schedule_date.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_shift_schedule_date.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_WEEK));

        cb_add_shift_doctor_assigned.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_add_shift_doctor_assigned.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "James", "Emily", "Ben" }));

        lb_add_shift_department.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_add_shift_department.setForeground(new java.awt.Color(0, 0, 0));

        lb_working_hour.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_working_hour.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel38Layout = new javax.swing.GroupLayout(jPanel38);
        jPanel38.setLayout(jPanel38Layout);
        jPanel38Layout.setHorizontalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel38Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel38Layout.createSequentialGroup()
                        .addComponent(jLabel147, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cb_add_shift_doctor_assigned, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel38Layout.createSequentialGroup()
                        .addComponent(jLabel146, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cb_shift_type, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel38Layout.createSequentialGroup()
                        .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel145, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel151, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel149, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lb_add_shift_department, javax.swing.GroupLayout.DEFAULT_SIZE, 204, Short.MAX_VALUE)
                            .addComponent(lb_working_hour, javax.swing.GroupLayout.DEFAULT_SIZE, 204, Short.MAX_VALUE)
                            .addComponent(spinner_shift_schedule_date))))
                .addGap(365, 365, 365))
        );
        jPanel38Layout.setVerticalGroup(
            jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel38Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel146)
                    .addComponent(cb_shift_type, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_add_shift_doctor_assigned, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel147))
                .addGap(18, 18, 18)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lb_add_shift_department, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel145))
                .addGap(18, 18, 18)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel149)
                    .addComponent(lb_working_hour, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel38Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel151)
                    .addComponent(spinner_shift_schedule_date, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(28, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout add_shiftLayout = new javax.swing.GroupLayout(add_shift);
        add_shift.setLayout(add_shiftLayout);
        add_shiftLayout.setHorizontalGroup(
            add_shiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(add_shiftLayout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(add_shiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(add_shiftLayout.createSequentialGroup()
                        .addComponent(btn_save_add_shift)
                        .addGap(18, 18, 18)
                        .addComponent(btn_back_add_shift))
                    .addComponent(jPanel38, javax.swing.GroupLayout.PREFERRED_SIZE, 383, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        add_shiftLayout.setVerticalGroup(
            add_shiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(add_shiftLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel38, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(add_shiftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_save_add_shift)
                    .addComponent(btn_back_add_shift))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout add_shift_dialogLayout = new javax.swing.GroupLayout(add_shift_dialog.getContentPane());
        add_shift_dialog.getContentPane().setLayout(add_shift_dialogLayout);
        add_shift_dialogLayout.setHorizontalGroup(
            add_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(add_shift, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        add_shift_dialogLayout.setVerticalGroup(
            add_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(add_shift, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        add_department_dialog.setBounds(new java.awt.Rectangle(0, 0, 0, 0));
        add_department_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        add_department_dialog.setUndecorated(true);

        department_details.setBackground(new java.awt.Color(235, 243, 248));
        department_details.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(255, 255, 255), new java.awt.Color(204, 204, 204)));
        department_details.setMinimumSize(new java.awt.Dimension(655, 405));
        department_details.setPreferredSize(new java.awt.Dimension(655, 405));

        btn_back_add_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_add_dpt.setText("Back");
        btn_back_add_dpt.addActionListener(this::btn_back_add_dpt_departmentActionPerformed);

        btn_save_add_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_add_dpt.setText("Save");
        btn_save_add_dpt.addActionListener(this::btn_save_add_dptActionPerformed);

        pn_dpt_details.setBackground(new java.awt.Color(235, 243, 248));
        pn_dpt_details.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Department Details ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(31, 78, 121))); // NOI18N

        lb_dpt_name.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name.setText("Department Name:");

        lb_location.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_location.setForeground(new java.awt.Color(31, 78, 121));
        lb_location.setText("Location:");

        lb_operating_hours.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_operating_hours.setForeground(new java.awt.Color(31, 78, 121));
        lb_operating_hours.setText("Operating Hours:");

        spinner_start_hour.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_start_hour.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.MINUTE));
        spinner_start_hour.setMinimumSize(new java.awt.Dimension(106, 31));
        spinner_start_hour.setPreferredSize(new java.awt.Dimension(121, 31));

        lb_to.setForeground(new java.awt.Color(0, 0, 0));
        lb_to.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_to.setText("TO");

        spinner_end_hour.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_end_hour.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR));
        spinner_end_hour.setMinimumSize(new java.awt.Dimension(106, 31));
        spinner_end_hour.setPreferredSize(new java.awt.Dimension(121, 31));

        tf_dpt_name.setBackground(new java.awt.Color(255, 255, 255));
        tf_dpt_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_dpt_name.setForeground(new java.awt.Color(0, 0, 0));

        lb_dpt_name2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name2.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name2.setText("Description:");

        ta_dpt_desc.setColumns(20);
        ta_dpt_desc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_dpt_desc.setLineWrap(true);
        ta_dpt_desc.setRows(3);
        ta_dpt_desc.setWrapStyleWord(true);
        jScrollPane12.setViewportView(ta_dpt_desc);

        cb_location_block.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_location_block.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Block A", "Block B", "Block C", "Block D" }));

        cb_location_level.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_location_level.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Level 3", "Level 4", "Level 5", "Level 6" }));

        lb_location2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_location2.setForeground(new java.awt.Color(31, 78, 121));
        lb_location2.setText("Status:");

        department_status.add(radio_dpt_active);
        radio_dpt_active.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_dpt_active.setForeground(new java.awt.Color(0, 0, 0));
        radio_dpt_active.setSelected(true);
        radio_dpt_active.setText("Active");

        department_status.add(radio_dpt_inactive);
        radio_dpt_inactive.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_dpt_inactive.setForeground(new java.awt.Color(0, 0, 0));
        radio_dpt_inactive.setText("Inactive");

        javax.swing.GroupLayout pn_dpt_detailsLayout = new javax.swing.GroupLayout(pn_dpt_details);
        pn_dpt_details.setLayout(pn_dpt_detailsLayout);
        pn_dpt_detailsLayout.setHorizontalGroup(
            pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                        .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lb_dpt_name, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lb_dpt_name2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38)
                        .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(tf_dpt_name)
                            .addComponent(jScrollPane12, javax.swing.GroupLayout.DEFAULT_SIZE, 378, Short.MAX_VALUE)))
                    .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                        .addComponent(lb_location, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(38, 38, 38)
                        .addComponent(cb_location_block, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cb_location_level, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pn_dpt_detailsLayout.createSequentialGroup()
                        .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lb_operating_hours, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lb_location2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(38, 38, 38)
                        .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                                .addComponent(spinner_start_hour, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(52, 52, 52)
                                .addComponent(lb_to, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(50, 50, 50)
                                .addComponent(spinner_end_hour, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                                .addComponent(radio_dpt_active, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(radio_dpt_inactive, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(79, 79, 79)))))
                .addContainerGap(27, Short.MAX_VALUE))
        );
        pn_dpt_detailsLayout.setVerticalGroup(
            pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_dpt_detailsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_dpt_name)
                    .addComponent(tf_dpt_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_dpt_name2)
                    .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_location)
                    .addComponent(cb_location_block, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cb_location_level, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_operating_hours)
                    .addComponent(spinner_start_hour, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_to, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spinner_end_hour, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_location2)
                    .addComponent(radio_dpt_active)
                    .addComponent(radio_dpt_inactive))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout department_detailsLayout = new javax.swing.GroupLayout(department_details);
        department_details.setLayout(department_detailsLayout);
        department_detailsLayout.setHorizontalGroup(
            department_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(department_detailsLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(department_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(department_detailsLayout.createSequentialGroup()
                        .addComponent(btn_save_add_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_back_add_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pn_dpt_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        department_detailsLayout.setVerticalGroup(
            department_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(department_detailsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pn_dpt_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addGroup(department_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_back_add_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_save_add_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout add_department_dialogLayout = new javax.swing.GroupLayout(add_department_dialog.getContentPane());
        add_department_dialog.getContentPane().setLayout(add_department_dialogLayout);
        add_department_dialogLayout.setHorizontalGroup(
            add_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(add_department_dialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(department_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        add_department_dialogLayout.setVerticalGroup(
            add_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(department_details, javax.swing.GroupLayout.DEFAULT_SIZE, 438, Short.MAX_VALUE)
        );

        modify_department_dialog.setAutoRequestFocus(false);
        modify_department_dialog.setBounds(new java.awt.Rectangle(483, 110, 0, 0));
        modify_department_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        modify_department_dialog.setUndecorated(true);

        dpt_modify_pane.setBorder(null);
        dpt_modify_pane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        dpt_modify_pane.setHorizontalScrollBar(null);
        dpt_modify_pane.setInheritsPopupMenu(true);
        dpt_modify_pane.setViewportView(null);

        department_details1.setBackground(new java.awt.Color(255, 255, 255));
        department_details1.setMinimumSize(new java.awt.Dimension(680, 676));

        dpt_name_title.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        dpt_name_title.setForeground(new java.awt.Color(31, 78, 121));

        btn_back_modify_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_modify_dpt.setText("Back");
        btn_back_modify_dpt.addActionListener(this::btn_back_modify_dpt_departmentActionPerformed);

        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ta_dpt_desc1.setBackground(new java.awt.Color(227, 227, 227));
        ta_dpt_desc1.setColumns(20);
        ta_dpt_desc1.setForeground(new java.awt.Color(0, 0, 0));
        ta_dpt_desc1.setLineWrap(true);
        ta_dpt_desc1.setRows(3);
        ta_dpt_desc1.setWrapStyleWord(true);
        ta_dpt_desc1.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 10, 5, 10));
        jScrollPane2.setViewportView(ta_dpt_desc1);

        lb_name3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lb_name3.setForeground(new java.awt.Color(31, 78, 121));
        lb_name3.setText("Department Doctor List");

        table_dpt_doctor_list.setForeground(new java.awt.Color(0, 0, 0));
        table_dpt_doctor_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Doctor", "Email", "Phone Number"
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
        table_dpt_doctor_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_dpt_doctor_list.setRowHeight(25);
        table_dpt_doctor_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_dpt_doctor_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_dpt_doctor_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        shift_table_container1.setViewportView(table_dpt_doctor_list);
        if (table_dpt_doctor_list.getColumnModel().getColumnCount() > 0) {
            table_dpt_doctor_list.getColumnModel().getColumn(0).setResizable(false);
            table_dpt_doctor_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_dpt_doctor_list.getColumnModel().getColumn(1).setResizable(false);
            table_dpt_doctor_list.getColumnModel().getColumn(1).setPreferredWidth(200);
            table_dpt_doctor_list.getColumnModel().getColumn(2).setResizable(false);
            table_dpt_doctor_list.getColumnModel().getColumn(3).setResizable(false);
        }
        table_dpt_doctor_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_dpt_doctor_list.getTableHeader().setForeground(new Color(187,214,233));
        table_dpt_doctor_list.getTableHeader().setFont(
            table_dpt_doctor_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        btn_save_modify_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_modify_dpt.setText("Save");
        btn_save_modify_dpt.addActionListener(this::btn_save_modify_dptActionPerformed);

        pn_dpt_details1.setBackground(new java.awt.Color(255, 255, 255));
        pn_dpt_details1.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Department Details ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(31, 78, 121))); // NOI18N

        lb_dpt_name1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name1.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name1.setText("Department Name:");

        lb_HOD1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_HOD1.setForeground(new java.awt.Color(31, 78, 121));
        lb_HOD1.setText("Head of Department:");

        lb_location1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_location1.setForeground(new java.awt.Color(31, 78, 121));
        lb_location1.setText("Location:");

        lb_operating_hours1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_operating_hours1.setForeground(new java.awt.Color(31, 78, 121));
        lb_operating_hours1.setText("Operating Hours:");

        spinner_start_hour1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_start_hour1.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.MINUTE));
        spinner_start_hour1.setMinimumSize(new java.awt.Dimension(106, 31));
        spinner_start_hour1.setPreferredSize(new java.awt.Dimension(106, 31));

        lb_to1.setForeground(new java.awt.Color(0, 0, 0));
        lb_to1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_to1.setText("TO");

        spinner_end_hour1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_end_hour1.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR));
        spinner_end_hour1.setMinimumSize(new java.awt.Dimension(106, 31));
        spinner_end_hour1.setPreferredSize(new java.awt.Dimension(106, 31));

        cb_HOD1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_HOD1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Peter", "James", "Lily", "Emily" }));

        tf_dpt_name1.setBackground(new java.awt.Color(255, 255, 255));
        tf_dpt_name1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_dpt_name1.setForeground(new java.awt.Color(0, 0, 0));

        cb_location_block1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_location_block1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Block A", "Block B", "Block C", "Block D" }));

        cb_location_level1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_location_level1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Level 3", "Level 4", "Level 5", "Level 6" }));

        department_status.add(radio_dpt_active1);
        radio_dpt_active1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_dpt_active1.setForeground(new java.awt.Color(0, 0, 0));
        radio_dpt_active1.setText("Active");

        lb_location3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_location3.setForeground(new java.awt.Color(31, 78, 121));
        lb_location3.setText("Status:");

        department_status.add(radio_dpt_inactive1);
        radio_dpt_inactive1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_dpt_inactive1.setForeground(new java.awt.Color(0, 0, 0));
        radio_dpt_inactive1.setText("Inactive");

        javax.swing.GroupLayout pn_dpt_details1Layout = new javax.swing.GroupLayout(pn_dpt_details1);
        pn_dpt_details1.setLayout(pn_dpt_details1Layout);
        pn_dpt_details1Layout.setHorizontalGroup(
            pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                        .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lb_dpt_name1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(lb_HOD1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lb_location1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(38, 38, 38)
                        .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                                .addComponent(cb_location_block1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cb_location_level1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(tf_dpt_name1)
                            .addComponent(cb_HOD1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                        .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                                .addComponent(lb_operating_hours1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(spinner_start_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lb_to1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pn_dpt_details1Layout.createSequentialGroup()
                                .addComponent(lb_location3, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(radio_dpt_active1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(167, 167, 167)))
                        .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(radio_dpt_inactive1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinner_end_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        pn_dpt_details1Layout.setVerticalGroup(
            pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_dpt_name1)
                    .addComponent(tf_dpt_name1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_dpt_details1Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(lb_HOD1))
                    .addComponent(cb_HOD1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cb_location_block1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cb_location_level1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_location1))
                .addGap(22, 22, 22)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_operating_hours1)
                    .addComponent(spinner_start_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_to1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spinner_end_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_dpt_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_location3)
                    .addComponent(radio_dpt_active1)
                    .addComponent(radio_dpt_inactive1))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        lb_total_doctor.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        lb_total_doctor.setForeground(new java.awt.Color(31, 78, 121));
        lb_total_doctor.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        btn_delete_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_delete_dpt.setText("Delete");
        btn_delete_dpt.addActionListener(this::btn_delete_dptActionPerformed);

        btn_add_department_doctor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_add_department_doctor.setText("Add Doctor");
        btn_add_department_doctor.addActionListener(this::btn_add_department_doctorActionPerformed);

        btn_remove_department_doctor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_remove_department_doctor.setText("Remove Doctor");
        btn_remove_department_doctor.setEnabled(false);
        btn_remove_department_doctor.addActionListener(this::btn_remove_department_doctorActionPerformed);

        javax.swing.GroupLayout department_details1Layout = new javax.swing.GroupLayout(department_details1);
        department_details1.setLayout(department_details1Layout);
        department_details1Layout.setHorizontalGroup(
            department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(department_details1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, department_details1Layout.createSequentialGroup()
                            .addComponent(btn_save_modify_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_delete_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_back_modify_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(shift_table_container1, javax.swing.GroupLayout.DEFAULT_SIZE, 721, Short.MAX_VALUE)
                        .addComponent(jScrollPane2)
                        .addComponent(pn_dpt_details1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lb_name3, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(department_details1Layout.createSequentialGroup()
                            .addComponent(dpt_name_title, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lb_total_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(department_details1Layout.createSequentialGroup()
                        .addComponent(btn_remove_department_doctor)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn_add_department_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        department_details1Layout.setVerticalGroup(
            department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(department_details1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dpt_name_title, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_total_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pn_dpt_details1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_back_modify_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_save_modify_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_delete_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lb_name3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(shift_table_container1, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(department_details1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_add_department_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_remove_department_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(41, Short.MAX_VALUE))
        );

        dpt_modify_pane.setViewportView(department_details1);

        javax.swing.GroupLayout modify_department_dialogLayout = new javax.swing.GroupLayout(modify_department_dialog.getContentPane());
        modify_department_dialog.getContentPane().setLayout(modify_department_dialogLayout);
        modify_department_dialogLayout.setHorizontalGroup(
            modify_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dpt_modify_pane, javax.swing.GroupLayout.DEFAULT_SIZE, 785, Short.MAX_VALUE)
        );
        modify_department_dialogLayout.setVerticalGroup(
            modify_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dpt_modify_pane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 603, Short.MAX_VALUE)
        );

        add_checkup_dialog.setBounds(new java.awt.Rectangle(482, 110, 0, 0));
        add_checkup_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        add_checkup_dialog.setUndecorated(true);

        checkup_add_pane.setBorder(null);
        checkup_add_pane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        checkup_add_pane.setHorizontalScrollBar(null);
        checkup_add_pane.setInheritsPopupMenu(true);

        checkup_details.setBackground(new java.awt.Color(255, 255, 255));
        checkup_details.setPreferredSize(new java.awt.Dimension(786, 737));

        jPanel33.setBackground(new java.awt.Color(255, 255, 255));
        jPanel33.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Create Checkup ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N

        jLabel132.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel132.setForeground(new java.awt.Color(31, 78, 121));
        jLabel132.setText("Description:");

        tf_checkup_name.setBackground(new java.awt.Color(255, 255, 255));
        tf_checkup_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_checkup_name.setForeground(new java.awt.Color(0, 0, 0));

        jLabel133.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel133.setForeground(new java.awt.Color(31, 78, 121));
        jLabel133.setText("Name:");

        jScrollPane17.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ta_checkup_desc.setBackground(new java.awt.Color(255, 255, 255));
        ta_checkup_desc.setColumns(20);
        ta_checkup_desc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_checkup_desc.setForeground(new java.awt.Color(0, 0, 0));
        ta_checkup_desc.setLineWrap(true);
        ta_checkup_desc.setRows(2);
        ta_checkup_desc.setWrapStyleWord(true);
        ta_checkup_desc.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        jScrollPane17.setViewportView(ta_checkup_desc);

        jPanel50.setBackground(new java.awt.Color(255, 255, 255));

        jPanel49.setBackground(new java.awt.Color(31, 78, 121));

        jLabel134.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel134.setForeground(new java.awt.Color(255, 255, 255));
        jLabel134.setText("Assessment:");

        javax.swing.GroupLayout jPanel49Layout = new javax.swing.GroupLayout(jPanel49);
        jPanel49.setLayout(jPanel49Layout);
        jPanel49Layout.setHorizontalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel49Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel134, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel49Layout.setVerticalGroup(
            jPanel49Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel134, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        add_checkup_scrollpane.setBorder(null);
        add_checkup_scrollpane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add_checkup_scrollpane.setHorizontalScrollBar(null);
        add_checkup_scrollpane.setPreferredSize(new java.awt.Dimension(714, 145));

        ass_grid.setBackground(new java.awt.Color(255, 255, 255));
        ass_grid.setMinimumSize(new java.awt.Dimension(714, 147));
        ass_grid.setLayout(new java.awt.GridLayout(0, 2));
        add_checkup_scrollpane.setViewportView(ass_grid);

        javax.swing.GroupLayout jPanel50Layout = new javax.swing.GroupLayout(jPanel50);
        jPanel50.setLayout(jPanel50Layout);
        jPanel50Layout.setHorizontalGroup(
            jPanel50Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel49, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(add_checkup_scrollpane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 690, Short.MAX_VALUE)
        );
        jPanel50Layout.setVerticalGroup(
            jPanel50Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel50Layout.createSequentialGroup()
                .addComponent(jPanel49, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(add_checkup_scrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE))
        );

        jSeparator6.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator6.setForeground(new java.awt.Color(0, 0, 0));

        jLabel111.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel111.setForeground(new java.awt.Color(31, 78, 121));
        jLabel111.setText("Fee:");

        jLabel121.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel121.setForeground(new java.awt.Color(31, 78, 121));
        jLabel121.setText("RM");

        lb_checkup_fee.setBackground(new java.awt.Color(255, 255, 255));
        lb_checkup_fee.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_checkup_fee.setForeground(new java.awt.Color(0, 0, 0));
        lb_checkup_fee.setText("0");
        lb_checkup_fee.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6));
        lb_checkup_fee.setOpaque(true);

        jLabel115.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel115.setForeground(new java.awt.Color(31, 78, 121));
        jLabel115.setText("Estimated Duration:");

        lb_checkup_duration.setBackground(new java.awt.Color(255, 255, 255));
        lb_checkup_duration.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_checkup_duration.setForeground(new java.awt.Color(0, 0, 0));
        lb_checkup_duration.setText("0");
        lb_checkup_duration.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6));
        lb_checkup_duration.setOpaque(true);

        jLabel120.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel120.setForeground(new java.awt.Color(31, 78, 121));
        jLabel120.setText("minutes");

        checkup_status.add(radio_add_checkup_inactive);
        radio_add_checkup_inactive.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_add_checkup_inactive.setForeground(new java.awt.Color(0, 0, 0));
        radio_add_checkup_inactive.setText("Inactive");

        checkup_status.add(radio_add_checkup_active);
        radio_add_checkup_active.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_add_checkup_active.setForeground(new java.awt.Color(0, 0, 0));
        radio_add_checkup_active.setSelected(true);
        radio_add_checkup_active.setText("Active");
        radio_add_checkup_active.setContentAreaFilled(false);

        jLabel114.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel114.setForeground(new java.awt.Color(31, 78, 121));
        jLabel114.setText("Status:");

        jLabel125.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel125.setForeground(new java.awt.Color(31, 78, 121));
        jLabel125.setText("Category:");

        cb_checkup_category.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel33Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel33Layout.createSequentialGroup()
                        .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel132, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel133, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel125, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(138, 138, 138)
                        .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane17, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tf_checkup_name, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cb_checkup_category, javax.swing.GroupLayout.PREFERRED_SIZE, 461, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jSeparator6, javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jPanel50, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel33Layout.createSequentialGroup()
                            .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel111, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel33Layout.createSequentialGroup()
                                    .addGap(68, 68, 68)
                                    .addComponent(jLabel121)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(lb_checkup_fee, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel33Layout.createSequentialGroup()
                                    .addComponent(jLabel114, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(radio_add_checkup_active, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(radio_add_checkup_inactive, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel33Layout.createSequentialGroup()
                                    .addGap(232, 232, 232)
                                    .addComponent(jLabel120))
                                .addGroup(jPanel33Layout.createSequentialGroup()
                                    .addComponent(jLabel115)
                                    .addGap(18, 18, 18)
                                    .addComponent(lb_checkup_duration, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(74, 74, 74))))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel33Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel133)
                    .addComponent(tf_checkup_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel132)
                    .addComponent(jScrollPane17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_checkup_category, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel125))
                .addGap(47, 47, 47)
                .addComponent(jPanel50, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel111)
                    .addComponent(jLabel121)
                    .addComponent(lb_checkup_fee)
                    .addComponent(jLabel115)
                    .addComponent(jLabel120)
                    .addComponent(lb_checkup_duration))
                .addGap(18, 18, 18)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel114)
                    .addComponent(radio_add_checkup_active)
                    .addComponent(radio_add_checkup_inactive))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        btn_save_add_checkup2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_add_checkup2.setText("Save");
        btn_save_add_checkup2.addActionListener(this::btn_save_add_checkupActionPerformed);

        btn_back_add_checkup2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_add_checkup2.setText("Back");
        btn_back_add_checkup2.addActionListener(this::btn_back_add_checkupActionPerformed);

        javax.swing.GroupLayout checkup_detailsLayout = new javax.swing.GroupLayout(checkup_details);
        checkup_details.setLayout(checkup_detailsLayout);
        checkup_detailsLayout.setHorizontalGroup(
            checkup_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(checkup_detailsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(checkup_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btn_save_add_checkup2)
                    .addComponent(jPanel33, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_back_add_checkup2))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        checkup_detailsLayout.setVerticalGroup(
            checkup_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, checkup_detailsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btn_back_add_checkup2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel33, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(btn_save_add_checkup2)
                .addContainerGap(48, Short.MAX_VALUE))
        );

        checkup_add_pane.setViewportView(checkup_details);

        javax.swing.GroupLayout add_checkup_dialogLayout = new javax.swing.GroupLayout(add_checkup_dialog.getContentPane());
        add_checkup_dialog.getContentPane().setLayout(add_checkup_dialogLayout);
        add_checkup_dialogLayout.setHorizontalGroup(
            add_checkup_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(checkup_add_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 786, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        add_checkup_dialogLayout.setVerticalGroup(
            add_checkup_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(checkup_add_pane, javax.swing.GroupLayout.DEFAULT_SIZE, 603, Short.MAX_VALUE)
        );

        add_assessment_dialog.setBounds(new java.awt.Rectangle(482, 110, 0, 0));
        add_assessment_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        add_assessment_dialog.setUndecorated(true);

        assessment_add_pane.setBorder(null);
        assessment_add_pane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        assessment_add_pane.setHorizontalScrollBar(null);
        assessment_add_pane.setInheritsPopupMenu(true);

        assessment_details.setBackground(new java.awt.Color(255, 255, 255));
        assessment_details.setMinimumSize(new java.awt.Dimension(680, 603));
        assessment_details.setPreferredSize(new java.awt.Dimension(786, 603));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Create Assessment ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N

        jLabel122.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel122.setForeground(new java.awt.Color(31, 78, 121));
        jLabel122.setText("Fee (RM):");

        jLabel124.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel124.setForeground(new java.awt.Color(31, 78, 121));
        jLabel124.setText("Status:");

        jLabel126.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel126.setForeground(new java.awt.Color(31, 78, 121));
        jLabel126.setText("Estimated Duration (minutes):");

        jLabel127.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel127.setForeground(new java.awt.Color(31, 78, 121));
        jLabel127.setText("Description:");

        tf_ass_name.setBackground(new java.awt.Color(255, 255, 255));
        tf_ass_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_ass_name.setForeground(new java.awt.Color(0, 0, 0));

        assessment_status.add(radio_ass_status_inactive);
        radio_ass_status_inactive.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_ass_status_inactive.setForeground(new java.awt.Color(0, 0, 0));
        radio_ass_status_inactive.setText("Inactive");

        jLabel129.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel129.setForeground(new java.awt.Color(31, 78, 121));
        jLabel129.setText("Name:");

        jScrollPane14.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ta_ass_desc.setBackground(new java.awt.Color(255, 255, 255));
        ta_ass_desc.setColumns(20);
        ta_ass_desc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_ass_desc.setForeground(new java.awt.Color(0, 0, 0));
        ta_ass_desc.setLineWrap(true);
        ta_ass_desc.setRows(2);
        ta_ass_desc.setWrapStyleWord(true);
        ta_ass_desc.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        jScrollPane14.setViewportView(ta_ass_desc);

        assessment_status.add(radio_ass_status_active);
        radio_ass_status_active.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_ass_status_active.setForeground(new java.awt.Color(0, 0, 0));
        radio_ass_status_active.setSelected(true);
        radio_ass_status_active.setText("Active");

        spinner_ass_fee.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_ass_fee.setModel(new javax.swing.SpinnerNumberModel(0.0d, null, null, 0.01d));

        spinner_ass_duration.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_ass_duration.setModel(new javax.swing.SpinnerNumberModel(0, null, null, 10));

        btn_save_add_assessment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_add_assessment.setText("Save");
        btn_save_add_assessment.addActionListener(this::btn_save_add_assessmentActionPerformed);

        btn_back_add_assessment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_add_assessment.setText("Back");
        btn_back_add_assessment.addActionListener(this::btn_back_add_assessmentActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(btn_save_add_assessment)
                        .addGap(18, 18, 18)
                        .addComponent(btn_back_add_assessment))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel127, javax.swing.GroupLayout.DEFAULT_SIZE, 91, Short.MAX_VALUE)
                                .addComponent(jLabel129, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel122, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel126)
                            .addComponent(jLabel124, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(radio_ass_status_active, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(54, 54, 54)
                                .addComponent(radio_ass_status_inactive, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(tf_ass_name)
                                .addComponent(jScrollPane14, javax.swing.GroupLayout.DEFAULT_SIZE, 477, Short.MAX_VALUE)
                                .addComponent(spinner_ass_fee)
                                .addComponent(spinner_ass_duration)))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel129)
                    .addComponent(tf_ass_name, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel127)
                    .addComponent(jScrollPane14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel122)
                    .addComponent(spinner_ass_fee, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel126)
                    .addComponent(spinner_ass_duration, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(radio_ass_status_active)
                    .addComponent(radio_ass_status_inactive)
                    .addComponent(jLabel124))
                .addGap(62, 62, 62)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_save_add_assessment)
                    .addComponent(btn_back_add_assessment))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout assessment_detailsLayout = new javax.swing.GroupLayout(assessment_details);
        assessment_details.setLayout(assessment_detailsLayout);
        assessment_detailsLayout.setHorizontalGroup(
            assessment_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessment_detailsLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(28, Short.MAX_VALUE))
        );
        assessment_detailsLayout.setVerticalGroup(
            assessment_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessment_detailsLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(216, Short.MAX_VALUE))
        );

        assessment_add_pane.setViewportView(assessment_details);

        javax.swing.GroupLayout add_assessment_dialogLayout = new javax.swing.GroupLayout(add_assessment_dialog.getContentPane());
        add_assessment_dialog.getContentPane().setLayout(add_assessment_dialogLayout);
        add_assessment_dialogLayout.setHorizontalGroup(
            add_assessment_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(assessment_add_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 786, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        add_assessment_dialogLayout.setVerticalGroup(
            add_assessment_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(assessment_add_pane)
        );

        leave_approval_dialog.setBounds(new java.awt.Rectangle(0, 0, 0, 0));
        leave_approval_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        leave_approval_dialog.setUndecorated(true);

        leave_request_details.setBackground(new java.awt.Color(235, 243, 248));
        leave_request_details.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED, null, java.awt.Color.lightGray, new java.awt.Color(13, 59, 102), null));
        leave_request_details.setMinimumSize(new java.awt.Dimension(592, 361));
        leave_request_details.setPreferredSize(new java.awt.Dimension(592, 361));

        btn_back_leave_approval.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_back_leave_approval.setText("Back");
        btn_back_leave_approval.addActionListener(this::btn_back_leave_approval_departmentActionPerformed);

        btn_save_leave_approval.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_leave_approval.setText("Save");
        btn_save_leave_approval.addActionListener(this::btn_save_leave_approvalActionPerformed);

        pn_request_details.setBackground(new java.awt.Color(235, 243, 248));
        pn_request_details.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Applicant Name ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(31, 78, 121))); // NOI18N

        lb_dpt_name3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name3.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name3.setText("Leave Type:");

        lb_operating_hours2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_operating_hours2.setForeground(new java.awt.Color(31, 78, 121));
        lb_operating_hours2.setText("Days:");

        lb_dpt_name4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name4.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name4.setText("Description:");

        lb_dpt_name5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_dpt_name5.setForeground(new java.awt.Color(31, 78, 121));
        lb_dpt_name5.setText("Request Date:");

        lb_request_date.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_request_date.setForeground(new java.awt.Color(0, 0, 0));

        lb_leave_type.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_leave_type.setForeground(new java.awt.Color(0, 0, 0));

        lb_days.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_days.setForeground(new java.awt.Color(0, 0, 0));

        lb_status.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lb_status.setForeground(new java.awt.Color(31, 78, 121));
        lb_status.setText("Status:");

        leave_approval_status.add(radio_leave_approve);
        radio_leave_approve.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_leave_approve.setForeground(new java.awt.Color(0, 0, 0));
        radio_leave_approve.setText("Approve");

        leave_approval_status.add(radio_leave_reject);
        radio_leave_reject.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_leave_reject.setForeground(new java.awt.Color(0, 0, 0));
        radio_leave_reject.setText("Reject");

        jScrollPane4.setBorder(null);
        jScrollPane4.setHorizontalScrollBar(null);

        ta_leave_desc.setBackground(new java.awt.Color(235, 243, 248));
        ta_leave_desc.setColumns(20);
        ta_leave_desc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_leave_desc.setLineWrap(true);
        ta_leave_desc.setRows(1);
        ta_leave_desc.setWrapStyleWord(true);
        ta_leave_desc.setBorder(null);
        jScrollPane4.setViewportView(ta_leave_desc);

        javax.swing.GroupLayout pn_request_detailsLayout = new javax.swing.GroupLayout(pn_request_details);
        pn_request_details.setLayout(pn_request_detailsLayout);
        pn_request_detailsLayout.setHorizontalGroup(
            pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_request_detailsLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(lb_status, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_operating_hours2, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_dpt_name3, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_dpt_name4, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_dpt_name5, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pn_request_detailsLayout.createSequentialGroup()
                        .addComponent(radio_leave_approve)
                        .addGap(61, 61, 61)
                        .addComponent(radio_leave_reject))
                    .addComponent(lb_days, javax.swing.GroupLayout.DEFAULT_SIZE, 328, Short.MAX_VALUE)
                    .addComponent(lb_leave_type, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_request_date, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane4))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        pn_request_detailsLayout.setVerticalGroup(
            pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_request_detailsLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_dpt_name3)
                    .addComponent(lb_leave_type, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_dpt_name5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_request_date, javax.swing.GroupLayout.DEFAULT_SIZE, 24, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_dpt_name4)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_operating_hours2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_days, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pn_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_status)
                    .addComponent(radio_leave_approve)
                    .addComponent(radio_leave_reject))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        lb_leave_desc.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_leave_desc.setForeground(new java.awt.Color(0, 0, 0));
        lb_leave_desc.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        javax.swing.GroupLayout leave_request_detailsLayout = new javax.swing.GroupLayout(leave_request_details);
        leave_request_details.setLayout(leave_request_detailsLayout);
        leave_request_detailsLayout.setHorizontalGroup(
            leave_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_request_detailsLayout.createSequentialGroup()
                .addGroup(leave_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(leave_request_detailsLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(pn_request_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(leave_request_detailsLayout.createSequentialGroup()
                        .addGap(271, 271, 271)
                        .addComponent(lb_leave_desc, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_save_leave_approval, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_back_leave_approval, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        leave_request_detailsLayout.setVerticalGroup(
            leave_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_request_detailsLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(pn_request_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(leave_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lb_leave_desc, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(leave_request_detailsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btn_back_leave_approval, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btn_save_leave_approval, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout leave_approval_dialogLayout = new javax.swing.GroupLayout(leave_approval_dialog.getContentPane());
        leave_approval_dialog.getContentPane().setLayout(leave_approval_dialogLayout);
        leave_approval_dialogLayout.setHorizontalGroup(
            leave_approval_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_approval_dialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(leave_request_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        leave_approval_dialogLayout.setVerticalGroup(
            leave_approval_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_approval_dialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(leave_request_details, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        change_password_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        change_password_dialog.setUndecorated(true);

        jPanel25.setBackground(new java.awt.Color(235, 243, 248));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Change Password", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 78, 121));
        jLabel1.setText("Old Password:");

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(31, 78, 121));
        jLabel32.setText("New Password:");

        tf_old_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_old_pwd.setForeground(new java.awt.Color(0, 0, 0));

        tf_new_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_new_pwd.setForeground(new java.awt.Color(0, 0, 0));

        btn_save_change_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_change_pwd.setText("Save");
        btn_save_change_pwd.addActionListener(this::btn_save_change_pwdActionPerformed);

        btn_cancel_change_pwd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel_change_pwd.setText("Cancel");
        btn_cancel_change_pwd.addActionListener(this::btn_cancel_change_pwdActionPerformed);

        lb_old_pwd_icon.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_old_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_old_pwd_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hide_pwd.png"))); // NOI18N
        lb_old_pwd_icon.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_old_pwd_icon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_old_pwd_iconMouseClicked(evt);
            }
        });

        lb_new_pwd_icon.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_new_pwd_icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_new_pwd_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hide_pwd.png"))); // NOI18N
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
                .addContainerGap(24, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(tf_old_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_old_pwd_icon))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(tf_new_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_new_pwd_icon))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btn_save_change_pwd)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn_cancel_change_pwd)))
                .addGap(29, 29, 29))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(tf_old_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_old_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel32)
                        .addComponent(tf_new_pwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_new_pwd_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 46, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_save_change_pwd)
                    .addComponent(btn_cancel_change_pwd))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 377, Short.MAX_VALUE)
            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel25Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 259, Short.MAX_VALUE)
            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel25Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        javax.swing.GroupLayout change_password_dialogLayout = new javax.swing.GroupLayout(change_password_dialog.getContentPane());
        change_password_dialog.getContentPane().setLayout(change_password_dialogLayout);
        change_password_dialogLayout.setHorizontalGroup(
            change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(change_password_dialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        change_password_dialogLayout.setVerticalGroup(
            change_password_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(change_password_dialogLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        export_shift_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        export_shift_dialog.setUndecorated(true);

        jPanel18.setBackground(new java.awt.Color(235, 243, 248));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(31, 78, 121));
        jLabel14.setText("Department:");

        cb_export_shift_dpt.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel40.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(31, 78, 121));
        jLabel40.setText("Doctor:");

        cb_export_shift_doctor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel44.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(31, 78, 121));
        jLabel44.setText("Shift Type:");

        cb_export_shift_type.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_export_shift_type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Shift Type", "Morning", "Afternoon", "Night", "Leave" }));

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(31, 78, 121));
        jLabel46.setText("Start Date:");

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(31, 78, 121));
        jLabel47.setText("End Date:");

        btn_confirm_shift_cancel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_confirm_shift_cancel.setText("Cancel");
        btn_confirm_shift_cancel.addActionListener(this::btn_confirm_shift_cancelActionPerformed);

        btn_confirm_shift_export.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_confirm_shift_export.setText("Export");
        btn_confirm_shift_export.addActionListener(this::btn_confirm_shift_exportActionPerformed);

        spinner_export_shift_startdate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_export_shift_startdate.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_WEEK));

        spinner_export_shift_enddate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_export_shift_enddate.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_WEEK));

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 61, Short.MAX_VALUE)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel18Layout.createSequentialGroup()
                        .addComponent(btn_confirm_shift_export)
                        .addGap(40, 40, 40)
                        .addComponent(btn_confirm_shift_cancel))
                    .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(cb_export_shift_dpt, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cb_export_shift_doctor, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cb_export_shift_type, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(spinner_export_shift_startdate, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
                        .addComponent(spinner_export_shift_enddate)))
                .addGap(27, 27, 27))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(cb_export_shift_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel40)
                    .addComponent(cb_export_shift_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel44)
                    .addComponent(cb_export_shift_type, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel46)
                    .addComponent(spinner_export_shift_startdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel47)
                    .addComponent(spinner_export_shift_enddate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_confirm_shift_cancel)
                    .addComponent(btn_confirm_shift_export))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout export_shift_dialogLayout = new javax.swing.GroupLayout(export_shift_dialog.getContentPane());
        export_shift_dialog.getContentPane().setLayout(export_shift_dialogLayout);
        export_shift_dialogLayout.setHorizontalGroup(
            export_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
            .addGroup(export_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(export_shift_dialogLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        export_shift_dialogLayout.setVerticalGroup(
            export_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
            .addGroup(export_shift_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(export_shift_dialogLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        export_report_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        export_report_dialog.setUndecorated(true);

        jPanel22.setBackground(new java.awt.Color(235, 243, 248));

        jLabel51.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel51.setForeground(new java.awt.Color(31, 78, 121));
        jLabel51.setText("Section to Export:");

        btn_confirm_report_cancel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_confirm_report_cancel.setText("Cancel");
        btn_confirm_report_cancel.addActionListener(this::btn_confirm_report_cancelActionPerformed);

        btn_confirm_report_export.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_confirm_report_export.setText("Export");
        btn_confirm_report_export.addActionListener(this::btn_confirm_report_exportActionPerformed);

        checkbox_transaction_records.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        checkbox_transaction_records.setForeground(new java.awt.Color(0, 0, 0));
        checkbox_transaction_records.setSelected(true);
        checkbox_transaction_records.setText("Transaction Records");
        checkbox_transaction_records.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        checkbox_revenue_summary.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        checkbox_revenue_summary.setForeground(new java.awt.Color(0, 0, 0));
        checkbox_revenue_summary.setSelected(true);
        checkbox_revenue_summary.setText("Revenue Summary (Income & Expenses)");
        checkbox_revenue_summary.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        checkbox_monthly_revenue_trend.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        checkbox_monthly_revenue_trend.setForeground(new java.awt.Color(0, 0, 0));
        checkbox_monthly_revenue_trend.setSelected(true);
        checkbox_monthly_revenue_trend.setText("Monthly Revenue Trend");
        checkbox_monthly_revenue_trend.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel22Layout.createSequentialGroup()
                            .addComponent(btn_confirm_report_export)
                            .addGap(18, 18, 18)
                            .addComponent(btn_confirm_report_cancel))
                        .addGroup(jPanel22Layout.createSequentialGroup()
                            .addComponent(jLabel51, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(116, 116, 116)))
                    .addComponent(checkbox_monthly_revenue_trend, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(checkbox_revenue_summary)
                    .addComponent(checkbox_transaction_records, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel51)
                .addGap(18, 18, 18)
                .addComponent(checkbox_transaction_records)
                .addGap(18, 18, 18)
                .addComponent(checkbox_revenue_summary)
                .addGap(18, 18, 18)
                .addComponent(checkbox_monthly_revenue_trend)
                .addGap(27, 27, 27)
                .addGroup(jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_confirm_report_cancel)
                    .addComponent(btn_confirm_report_export))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout export_report_dialogLayout = new javax.swing.GroupLayout(export_report_dialog.getContentPane());
        export_report_dialog.getContentPane().setLayout(export_report_dialogLayout);
        export_report_dialogLayout.setHorizontalGroup(
            export_report_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        export_report_dialogLayout.setVerticalGroup(
            export_report_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        add_doctor_to_department_dialog.setModalityType(java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        add_doctor_to_department_dialog.setUndecorated(true);

        jPanel23.setBackground(new java.awt.Color(235, 243, 248));

        btn_cancel_add_doctor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel_add_doctor.setText("Cancel");
        btn_cancel_add_doctor.addActionListener(this::btn_cancel_add_doctorActionPerformed);

        btn_confirm_add_doctor.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_confirm_add_doctor.setText("Add");
        btn_confirm_add_doctor.addActionListener(this::btn_confirm_add_doctorActionPerformed);

        lb_add_doctor_department.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lb_add_doctor_department.setForeground(new java.awt.Color(31, 78, 121));
        lb_add_doctor_department.setText("[department]");

        jScrollPane3.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pn_add_doctor_checkbox.setLayout(new javax.swing.BoxLayout(pn_add_doctor_checkbox, javax.swing.BoxLayout.Y_AXIS));

        jCheckBox2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jCheckBox2.setText("jCheckBox2");
        pn_add_doctor_checkbox.add(jCheckBox2);

        jCheckBox3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jCheckBox3.setText("jCheckBox3");
        pn_add_doctor_checkbox.add(jCheckBox3);

        jCheckBox4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jCheckBox4.setText("jCheckBox4");
        pn_add_doctor_checkbox.add(jCheckBox4);

        jScrollPane3.setViewportView(pn_add_doctor_checkbox);

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel23Layout.createSequentialGroup()
                        .addComponent(btn_confirm_add_doctor)
                        .addGap(18, 18, 18)
                        .addComponent(btn_cancel_add_doctor))
                    .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lb_add_doctor_department, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lb_add_doctor_department)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_cancel_add_doctor)
                    .addComponent(btn_confirm_add_doctor))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout add_doctor_to_department_dialogLayout = new javax.swing.GroupLayout(add_doctor_to_department_dialog.getContentPane());
        add_doctor_to_department_dialog.getContentPane().setLayout(add_doctor_to_department_dialogLayout);
        add_doctor_to_department_dialogLayout.setHorizontalGroup(
            add_doctor_to_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        add_doctor_to_department_dialogLayout.setVerticalGroup(
            add_doctor_to_department_dialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/images/logo.png")).getImage());
        setMinimumSize(new java.awt.Dimension(1028, 640));
        setResizable(false);

        main_bg.setBackground(new java.awt.Color(202, 219, 231));
        main_bg.setPreferredSize(new java.awt.Dimension(1028, 620));

        side_nav.setBackground(new java.awt.Color(13, 59, 102));
        side_nav.setPreferredSize(new java.awt.Dimension(228, 575));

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

        lb_department.setBackground(new java.awt.Color(60, 109, 156));
        lb_department.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lb_department.setForeground(new java.awt.Color(255, 255, 255));
        lb_department.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_department.setText("Department");
        lb_department.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_department.setOpaque(true);
        lb_department.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_departmentMouseClicked(evt);
            }
        });

        lb_shift_roster.setBackground(new java.awt.Color(60, 109, 156));
        lb_shift_roster.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lb_shift_roster.setForeground(new java.awt.Color(255, 255, 255));
        lb_shift_roster.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_shift_roster.setText("Shift Roster");
        lb_shift_roster.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_shift_roster.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_shift_rosterMouseClicked(evt);
            }
        });

        lb_assessment.setBackground(new java.awt.Color(60, 109, 156));
        lb_assessment.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lb_assessment.setForeground(new java.awt.Color(255, 255, 255));
        lb_assessment.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_assessment.setText("Assessment");
        lb_assessment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_assessment.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_assessmentMouseClicked(evt);
            }
        });

        lb_leave_request.setBackground(new java.awt.Color(60, 109, 156));
        lb_leave_request.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lb_leave_request.setForeground(new java.awt.Color(255, 255, 255));
        lb_leave_request.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_leave_request.setText("Leave Request");
        lb_leave_request.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_leave_request.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_leave_requestMouseClicked(evt);
            }
        });

        lb_report.setBackground(new java.awt.Color(60, 109, 156));
        lb_report.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lb_report.setForeground(new java.awt.Color(255, 255, 255));
        lb_report.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_report.setText("Report");
        lb_report.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_report.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_reportMouseClicked(evt);
            }
        });

        lb_profile.setBackground(new java.awt.Color(60, 109, 156));
        lb_profile.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        lb_profile.setForeground(new java.awt.Color(255, 255, 255));
        lb_profile.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_profile.setText("Profile");
        lb_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_profile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_profileMouseClicked(evt);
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
            .addComponent(lb_department, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lb_shift_roster, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lb_assessment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lb_report, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lb_leave_request, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lb_profile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        side_navLayout.setVerticalGroup(
            side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(side_navLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lb_department, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_shift_roster, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_assessment, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lb_leave_request, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_report, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_profile, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 146, Short.MAX_VALUE)
                .addGroup(side_navLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lb_logout)
                    .addComponent(logout_icon, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30))
        );

        logo_panel.setBackground(new java.awt.Color(13, 59, 102));
        logo_panel.setPreferredSize(new java.awt.Dimension(228, 65));

        lb_HMS.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_HMS.setForeground(new java.awt.Color(255, 255, 255));
        lb_HMS.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_HMS.setText("HMS");

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo_small.png"))); // NOI18N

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

        department.setMaximumSize(new java.awt.Dimension(800, 620));
        department.setMinimumSize(new java.awt.Dimension(800, 620));
        department.setPreferredSize(new java.awt.Dimension(800, 620));

        dpt_base_pane.setBorder(null);
        dpt_base_pane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        dpt_base_pane.setMaximumSize(new java.awt.Dimension(800, 620));
        dpt_base_pane.setMinimumSize(new java.awt.Dimension(800, 620));
        dpt_base_pane.setPreferredSize(new java.awt.Dimension(800, 620));

        department_overview.setBackground(new java.awt.Color(202, 219, 231));
        department_overview.setMaximumSize(new java.awt.Dimension(800, 620));
        department_overview.setMinimumSize(new java.awt.Dimension(800, 620));

        btn_create_dpt.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_create_dpt.setText("+ Create");
        btn_create_dpt.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_create_dpt.setFocusPainted(false);
        btn_create_dpt.addActionListener(this::btn_create_dptActionPerformed);

        total_doctor.setBackground(new java.awt.Color(59, 122, 153));

        jLabel110.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel110.setForeground(new java.awt.Color(255, 255, 255));
        jLabel110.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel110.setText("Total Doctors");

        lb_dpt_total_doctor.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_dpt_total_doctor.setForeground(new java.awt.Color(255, 255, 255));
        lb_dpt_total_doctor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_dpt_total_doctor.setText("43");

        javax.swing.GroupLayout total_doctorLayout = new javax.swing.GroupLayout(total_doctor);
        total_doctor.setLayout(total_doctorLayout);
        total_doctorLayout.setHorizontalGroup(
            total_doctorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lb_dpt_total_doctor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel110, javax.swing.GroupLayout.DEFAULT_SIZE, 232, Short.MAX_VALUE)
        );
        total_doctorLayout.setVerticalGroup(
            total_doctorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(total_doctorLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel110)
                .addGap(18, 18, 18)
                .addComponent(lb_dpt_total_doctor)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        total_patient.setBackground(new java.awt.Color(59, 122, 153));
        total_patient.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel106.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel106.setForeground(new java.awt.Color(255, 255, 255));
        jLabel106.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel106.setText("Total Patients");

        lb_total_patient.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_total_patient.setForeground(new java.awt.Color(255, 255, 255));
        lb_total_patient.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_total_patient.setText("12");

        javax.swing.GroupLayout total_patientLayout = new javax.swing.GroupLayout(total_patient);
        total_patient.setLayout(total_patientLayout);
        total_patientLayout.setHorizontalGroup(
            total_patientLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lb_total_patient, javax.swing.GroupLayout.DEFAULT_SIZE, 225, Short.MAX_VALUE)
            .addComponent(jLabel106, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        total_patientLayout.setVerticalGroup(
            total_patientLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(total_patientLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel106)
                .addGap(18, 18, 18)
                .addComponent(lb_total_patient)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        total_departmnet.setBackground(new java.awt.Color(59, 122, 153));
        total_departmnet.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel112.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel112.setForeground(new java.awt.Color(255, 255, 255));
        jLabel112.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel112.setText("Total Departments");

        lb_total_dpt.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_total_dpt.setForeground(new java.awt.Color(255, 255, 255));
        lb_total_dpt.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_total_dpt.setText("13");

        javax.swing.GroupLayout total_departmnetLayout = new javax.swing.GroupLayout(total_departmnet);
        total_departmnet.setLayout(total_departmnetLayout);
        total_departmnetLayout.setHorizontalGroup(
            total_departmnetLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lb_total_dpt, javax.swing.GroupLayout.DEFAULT_SIZE, 225, Short.MAX_VALUE)
            .addComponent(jLabel112, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        total_departmnetLayout.setVerticalGroup(
            total_departmnetLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(total_departmnetLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel112)
                .addGap(18, 18, 18)
                .addComponent(lb_total_dpt)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        table_department_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Department", "H.O.D", "Location", "Operating Hours", "No. of Doctors", "Status"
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
        table_department_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_department_list.setRowHeight(25);
        table_department_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_department_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_department_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_department_list.setShowGrid(false);
        table_department_list.getTableHeader().setResizingAllowed(false);
        table_department_list.getTableHeader().setReorderingAllowed(false);
        table_dpt_list_scrollpane.setViewportView(table_department_list);
        if (table_department_list.getColumnModel().getColumnCount() > 0) {
            table_department_list.getColumnModel().getColumn(0).setResizable(false);
            table_department_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_department_list.getColumnModel().getColumn(1).setResizable(false);
            table_department_list.getColumnModel().getColumn(1).setPreferredWidth(180);
            table_department_list.getColumnModel().getColumn(2).setResizable(false);
            table_department_list.getColumnModel().getColumn(2).setPreferredWidth(170);
            table_department_list.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_department_list.getColumnModel().getColumn(3).setResizable(false);
            table_department_list.getColumnModel().getColumn(3).setPreferredWidth(130);
            table_department_list.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_department_list.getColumnModel().getColumn(4).setResizable(false);
            table_department_list.getColumnModel().getColumn(4).setPreferredWidth(170);
            table_department_list.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_department_list.getColumnModel().getColumn(5).setResizable(false);
            table_department_list.getColumnModel().getColumn(5).setPreferredWidth(120);
            table_department_list.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_department_list.getColumnModel().getColumn(6).setResizable(false);
            table_department_list.getColumnModel().getColumn(6).setPreferredWidth(100);
            table_department_list.getColumnModel().getColumn(6).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
        }
        table_department_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_department_list.getTableHeader().setForeground(new Color(187,214,233));
        table_department_list.getTableHeader().setFont(
            table_department_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        dpt_search.setBackground(new java.awt.Color(255, 255, 255));
        dpt_search.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        dpt_search.setForeground(new java.awt.Color(0, 0, 0));
        dpt_search.setMaximumSize(new java.awt.Dimension(253, 31));
        dpt_search.setMinimumSize(new java.awt.Dimension(253, 31));
        dpt_search.setPreferredSize(new java.awt.Dimension(253, 31));
        dpt_search.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                dpt_searchFocusGained(evt);
            }
        });

        cb_select_dpt_location.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_select_dpt_location.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cb_select_dpt_location.addActionListener(this::cb_select_dpt_locationActionPerformed);

        jLabel34.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(31, 78, 121));
        jLabel34.setText("Department Overview");

        jLabel33.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(217, 113, 10));
        jLabel33.setText("* Select a row to view or modify department.");

        cb_dpt_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_dpt_status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status", "Active", "Inactive" }));
        cb_dpt_status.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cb_dpt_status.setPreferredSize(new java.awt.Dimension(86, 31));
        cb_dpt_status.addActionListener(this::cb_dpt_statusActionPerformed);

        javax.swing.GroupLayout department_overviewLayout = new javax.swing.GroupLayout(department_overview);
        department_overview.setLayout(department_overviewLayout);
        department_overviewLayout.setHorizontalGroup(
            department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(department_overviewLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(table_dpt_list_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 731, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, department_overviewLayout.createSequentialGroup()
                            .addComponent(total_patient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(24, 24, 24)
                            .addComponent(total_doctor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(24, 24, 24)
                            .addComponent(total_departmnet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(0, 0, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, department_overviewLayout.createSequentialGroup()
                            .addGroup(department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel33, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, department_overviewLayout.createSequentialGroup()
                                    .addComponent(dpt_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(cb_select_dpt_location, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(cb_dpt_status, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(114, 114, 114)
                                    .addComponent(btn_create_dpt)))
                            .addContainerGap(40, Short.MAX_VALUE)))))
            .addGroup(department_overviewLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel34)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        department_overviewLayout.setVerticalGroup(
            department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, department_overviewLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel34)
                .addGap(18, 18, 18)
                .addGroup(department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(total_patient, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(total_doctor, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(total_departmnet, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(department_overviewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dpt_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cb_select_dpt_location, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cb_dpt_status, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_create_dpt, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel33)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(table_dpt_list_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(61, Short.MAX_VALUE))
        );

        dpt_base_pane.setViewportView(department_overview);

        javax.swing.GroupLayout departmentLayout = new javax.swing.GroupLayout(department);
        department.setLayout(departmentLayout);
        departmentLayout.setHorizontalGroup(
            departmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(departmentLayout.createSequentialGroup()
                .addComponent(dpt_base_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 786, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 14, Short.MAX_VALUE))
        );
        departmentLayout.setVerticalGroup(
            departmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dpt_base_pane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        card_layout_container.add(department, "department");

        shift_roster.setMaximumSize(new java.awt.Dimension(800, 620));
        shift_roster.setMinimumSize(new java.awt.Dimension(800, 620));
        shift_roster.setPreferredSize(new java.awt.Dimension(800, 620));

        jScrollPane.setBorder(null);
        jScrollPane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        jScrollPane.setHorizontalScrollBar(null);

        jPanel47.setBackground(new java.awt.Color(202, 219, 231));
        jPanel47.setMinimumSize(new java.awt.Dimension(790, 620));

        btn_add_shift.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_add_shift.setText("+ Add Shift");
        btn_add_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_add_shift.addActionListener(this::btn_add_shiftActionPerformed);

        shift_search.setBackground(new java.awt.Color(255, 255, 255));
        shift_search.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        shift_search.setForeground(new java.awt.Color(0, 0, 0));
        shift_search.setMaximumSize(new java.awt.Dimension(253, 31));
        shift_search.setMinimumSize(new java.awt.Dimension(253, 31));
        shift_search.setPreferredSize(new java.awt.Dimension(253, 31));

        table_shift_roster.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Employee", "Department", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "ID"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table_shift_roster.setGridColor(new java.awt.Color(203, 203, 203));
        table_shift_roster.setMinimumSize(new java.awt.Dimension(721, 232));
        table_shift_roster.setRowHeight(25);
        table_shift_roster.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_shift_roster.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_shift_roster.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_shift_roster.setShowGrid(false);
        table_shift_roster.getTableHeader().setReorderingAllowed(false);
        table_shift_roster_scrollpane.setViewportView(table_shift_roster);
        if (table_shift_roster.getColumnModel().getColumnCount() > 0) {
            table_shift_roster.getColumnModel().getColumn(0).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(1).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(2).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(3).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(4).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(5).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(6).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(7).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(8).setResizable(false);
            table_shift_roster.getColumnModel().getColumn(9).setMinWidth(0);
            table_shift_roster.getColumnModel().getColumn(9).setPreferredWidth(0);
            table_shift_roster.getColumnModel().getColumn(9).setMaxWidth(0);
        }
        table_shift_roster.getTableHeader().setBackground(new Color(31,78,121));
        table_shift_roster.getTableHeader().setForeground(new Color(187,214,233));
        table_shift_roster.getTableHeader().setFont(
            table_shift_roster.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        lb_right_arrow.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/right_arrowhead.png"))); // NOI18N
        lb_right_arrow.setText("jLabel32");
        lb_right_arrow.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_right_arrow.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_right_arrowMouseClicked(evt);
            }
        });

        lb_left_arrow.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/left_arrowhead.png"))); // NOI18N
        lb_left_arrow.setText("jLabel32");
        lb_left_arrow.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_left_arrow.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_left_arrowMouseClicked(evt);
            }
        });

        lb_shift_week.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        lb_shift_week.setForeground(new java.awt.Color(0, 0, 0));
        lb_shift_week.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_shift_week.setText("Week 20 Aug - 29 Aug");

        modify_shift_pane.setBackground(new java.awt.Color(202, 219, 231));
        modify_shift_pane.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Modify Shift ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        modify_shift_pane.setForeground(new java.awt.Color(31, 78, 121));
        modify_shift_pane.setMinimumSize(new java.awt.Dimension(721, 233));
        modify_shift_pane.setPreferredSize(new java.awt.Dimension(721, 233));

        jLabel157.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel157.setForeground(new java.awt.Color(31, 78, 121));
        jLabel157.setText("Department:");

        jLabel158.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel158.setForeground(new java.awt.Color(31, 78, 121));
        jLabel158.setText("Shift Type:");

        jLabel159.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel159.setForeground(new java.awt.Color(31, 78, 121));
        jLabel159.setText("Doctor Assigned:");

        jLabel161.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel161.setForeground(new java.awt.Color(31, 78, 121));
        jLabel161.setText("Working Hour:");

        jLabel162.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel162.setForeground(new java.awt.Color(31, 78, 121));
        jLabel162.setText("Scheduled Date:");

        cb_shift_type1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_shift_type1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Morning", "Afternoon", "Night", "Leave" }));
        cb_shift_type1.addActionListener(this::cb_shift_type1ActionPerformed);

        spinner_shift_schedule_date1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_shift_schedule_date1.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_WEEK));

        cb_modify_shift_doctor_assigned.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_modify_shift_doctor_assigned.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "James", "Emily", "Ben" }));

        btn_save_modify_shift.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_modify_shift.setText("Save");
        btn_save_modify_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_save_modify_shift.addActionListener(this::btn_save_modify_shiftActionPerformed);

        lb_modify_shift_department.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_modify_shift_department.setForeground(new java.awt.Color(0, 0, 0));

        lb_working_hour1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_working_hour1.setForeground(new java.awt.Color(0, 0, 0));

        btn_cancel_shift.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel_shift.setText("Cancel");
        btn_cancel_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cancel_shift.addActionListener(this::btn_cancel_shiftActionPerformed);

        btn_delete_shift.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_delete_shift.setText("Delete");
        btn_delete_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_delete_shift.addActionListener(this::btn_delete_shiftActionPerformed);

        javax.swing.GroupLayout modify_shift_paneLayout = new javax.swing.GroupLayout(modify_shift_pane);
        modify_shift_pane.setLayout(modify_shift_paneLayout);
        modify_shift_paneLayout.setHorizontalGroup(
            modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                                        .addGap(15, 15, 15)
                                        .addComponent(jLabel158, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, modify_shift_paneLayout.createSequentialGroup()
                                        .addContainerGap()
                                        .addComponent(jLabel157, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(28, 28, 28)
                                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cb_shift_type1, 0, 189, Short.MAX_VALUE)
                                    .addComponent(lb_modify_shift_department, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addComponent(jLabel159)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cb_modify_shift_doctor_assigned, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel162, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel161, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(spinner_shift_schedule_date1)
                            .addComponent(lb_working_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btn_save_modify_shift)
                        .addGap(18, 18, 18)
                        .addComponent(btn_delete_shift)
                        .addGap(18, 18, 18)
                        .addComponent(btn_cancel_shift)))
                .addGap(22, 22, 22))
        );
        modify_shift_paneLayout.setVerticalGroup(
            modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(modify_shift_paneLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                        .addComponent(jLabel161)
                        .addGap(18, 18, 18)
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(spinner_shift_schedule_date1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel162)))
                    .addComponent(lb_working_hour1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(modify_shift_paneLayout.createSequentialGroup()
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel158)
                            .addComponent(cb_shift_type1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cb_modify_shift_doctor_assigned, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel159))
                        .addGap(24, 24, 24)
                        .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel157)
                            .addComponent(lb_modify_shift_department, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(modify_shift_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_cancel_shift)
                    .addComponent(btn_delete_shift)
                    .addComponent(btn_save_modify_shift))
                .addGap(26, 26, 26))
        );

        jLabel35.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(217, 113, 10));
        jLabel35.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        jLabel35.setText("* Select a cell to view or modify shift.");

        jLabel36.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(31, 78, 121));
        jLabel36.setText("Shift Roster");

        btn_export_shift.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_export_shift.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/export_icon.png"))); // NOI18N
        btn_export_shift.setText("Export");
        btn_export_shift.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_export_shift.addActionListener(this::btn_export_shiftActionPerformed);

        javax.swing.GroupLayout jPanel47Layout = new javax.swing.GroupLayout(jPanel47);
        jPanel47.setLayout(jPanel47Layout);
        jPanel47Layout.setHorizontalGroup(
            jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel47Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(table_shift_roster_scrollpane)
                    .addComponent(modify_shift_pane, javax.swing.GroupLayout.DEFAULT_SIZE, 741, Short.MAX_VALUE)
                    .addGroup(jPanel47Layout.createSequentialGroup()
                        .addComponent(lb_left_arrow, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lb_shift_week, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lb_right_arrow, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel47Layout.createSequentialGroup()
                        .addComponent(jLabel36)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel47Layout.createSequentialGroup()
                        .addComponent(shift_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_add_shift)
                        .addGap(18, 18, 18)
                        .addComponent(btn_export_shift)))
                .addGap(27, 27, 27))
        );
        jPanel47Layout.setVerticalGroup(
            jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel47Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel36)
                .addGap(10, 10, 10)
                .addGroup(jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(shift_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(btn_add_shift, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_export_shift, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel35, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lb_shift_week, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lb_left_arrow, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lb_right_arrow)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(table_shift_roster_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(modify_shift_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        jScrollPane.setViewportView(jPanel47);

        javax.swing.GroupLayout shift_rosterLayout = new javax.swing.GroupLayout(shift_roster);
        shift_roster.setLayout(shift_rosterLayout);
        shift_rosterLayout.setHorizontalGroup(
            shift_rosterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
            .addGroup(shift_rosterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(shift_rosterLayout.createSequentialGroup()
                    .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 786, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 14, Short.MAX_VALUE)))
        );
        shift_rosterLayout.setVerticalGroup(
            shift_rosterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 620, Short.MAX_VALUE)
            .addGroup(shift_rosterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jScrollPane))
        );

        card_layout_container.add(shift_roster, "shift_roster");

        assessment.setBackground(new java.awt.Color(202, 219, 231));

        jLabel39.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(31, 78, 121));
        jLabel39.setText("Assessment Management");

        assessment_scrollpane.setHorizontalScrollBar(null);

        assessment_container.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        assessment_container.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        assessment_container.setMinimumSize(new java.awt.Dimension(800, 620));
        assessment_container.setOpaque(true);
        assessment_container.setPreferredSize(new java.awt.Dimension(800, 620));

        tab_checkup.setBackground(new java.awt.Color(202, 219, 231));

        checkup_search.setBackground(new java.awt.Color(255, 255, 255));
        checkup_search.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        checkup_search.setForeground(new java.awt.Color(0, 0, 0));
        checkup_search.setMaximumSize(new java.awt.Dimension(253, 31));
        checkup_search.setMinimumSize(new java.awt.Dimension(253, 31));
        checkup_search.setPreferredSize(new java.awt.Dimension(253, 31));

        btn_create_checkup.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_create_checkup.setText("+ Create Check-Up");
        btn_create_checkup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_create_checkup.setRequestFocusEnabled(false);
        btn_create_checkup.addActionListener(this::btn_create_checkupActionPerformed);

        cb_checkup_dpt_category.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Department" }));
        cb_checkup_dpt_category.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cb_checkup_dpt_category.setPreferredSize(new java.awt.Dimension(86, 31));
        cb_checkup_dpt_category.addActionListener(this::cb_checkup_dpt_categoryActionPerformed);

        table_checkup_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Category", "Fee (RM)", "Duration (minutes)", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        table_checkup_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_checkup_list.setRowHeight(25);
        table_checkup_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_checkup_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_checkup_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_checkup_list.getTableHeader().setReorderingAllowed(false);
        table_checkup_scrollpane.setViewportView(table_checkup_list);
        if (table_checkup_list.getColumnModel().getColumnCount() > 0) {
            table_checkup_list.getColumnModel().getColumn(0).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(0).setPreferredWidth(50);
            table_checkup_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_checkup_list.getColumnModel().getColumn(1).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(1).setPreferredWidth(180);
            table_checkup_list.getColumnModel().getColumn(2).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(2).setPreferredWidth(150);
            table_checkup_list.getColumnModel().getColumn(3).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(3).setPreferredWidth(50);
            table_checkup_list.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_checkup_list.getColumnModel().getColumn(4).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(4).setPreferredWidth(100);
            table_checkup_list.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_checkup_list.getColumnModel().getColumn(5).setResizable(false);
            table_checkup_list.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
        }
        table_checkup_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_checkup_list.getTableHeader().setForeground(new Color(187,214,233));
        table_checkup_list.getTableHeader().setFont(
            table_checkup_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        checkup_details_pane.setBackground(new java.awt.Color(202, 219, 231));
        checkup_details_pane.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Checkup Details ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        checkup_details_pane.setForeground(new java.awt.Color(31, 78, 121));
        checkup_details_pane.setMaximumSize(new java.awt.Dimension(731, 596));
        checkup_details_pane.setMinimumSize(new java.awt.Dimension(731, 596));
        checkup_details_pane.setPreferredSize(new java.awt.Dimension(731, 596));

        jLabel135.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel135.setForeground(new java.awt.Color(31, 78, 121));
        jLabel135.setText("Description:");

        tf_checkup_name1.setBackground(new java.awt.Color(255, 255, 255));
        tf_checkup_name1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_checkup_name1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel136.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel136.setForeground(new java.awt.Color(31, 78, 121));
        jLabel136.setText("Name:");

        jScrollPane18.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ta_checkup_desc1.setBackground(new java.awt.Color(255, 255, 255));
        ta_checkup_desc1.setColumns(20);
        ta_checkup_desc1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_checkup_desc1.setForeground(new java.awt.Color(0, 0, 0));
        ta_checkup_desc1.setLineWrap(true);
        ta_checkup_desc1.setRows(2);
        ta_checkup_desc1.setWrapStyleWord(true);
        ta_checkup_desc1.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        jScrollPane18.setViewportView(ta_checkup_desc1);

        jPanel51.setBackground(new java.awt.Color(202, 219, 231));

        jPanel52.setBackground(new java.awt.Color(31, 78, 121));

        jLabel137.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel137.setForeground(new java.awt.Color(255, 255, 255));
        jLabel137.setText("Assessment:");

        javax.swing.GroupLayout jPanel52Layout = new javax.swing.GroupLayout(jPanel52);
        jPanel52.setLayout(jPanel52Layout);
        jPanel52Layout.setHorizontalGroup(
            jPanel52Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel52Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel137, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel52Layout.setVerticalGroup(
            jPanel52Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel137, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        checkup_assessment_scrollpane.setBorder(null);
        checkup_assessment_scrollpane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        checkup_assessment_scrollpane.setHorizontalScrollBar(null);
        checkup_assessment_scrollpane.setPreferredSize(new java.awt.Dimension(714, 145));

        ass_grid1.setBackground(new java.awt.Color(202, 219, 231));
        ass_grid1.setMinimumSize(new java.awt.Dimension(714, 147));
        ass_grid1.setLayout(new java.awt.GridLayout(0, 2));
        checkup_assessment_scrollpane.setViewportView(ass_grid1);

        javax.swing.GroupLayout jPanel51Layout = new javax.swing.GroupLayout(jPanel51);
        jPanel51.setLayout(jPanel51Layout);
        jPanel51Layout.setHorizontalGroup(
            jPanel51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel52, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(checkup_assessment_scrollpane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 690, Short.MAX_VALUE)
        );
        jPanel51Layout.setVerticalGroup(
            jPanel51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel51Layout.createSequentialGroup()
                .addComponent(jPanel52, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(checkup_assessment_scrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE))
        );

        jSeparator7.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator7.setForeground(new java.awt.Color(0, 0, 0));

        jLabel117.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel117.setForeground(new java.awt.Color(31, 78, 121));
        jLabel117.setText("Fee:");

        jLabel138.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel138.setForeground(new java.awt.Color(31, 78, 121));
        jLabel138.setText("RM");

        lb_checkup_fee1.setBackground(new java.awt.Color(202, 219, 231));
        lb_checkup_fee1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_checkup_fee1.setForeground(new java.awt.Color(0, 0, 0));
        lb_checkup_fee1.setText("0");
        lb_checkup_fee1.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6));
        lb_checkup_fee1.setOpaque(true);

        jLabel119.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel119.setForeground(new java.awt.Color(31, 78, 121));
        jLabel119.setText("Estimated Duration:");

        lb_checkup_duration1.setBackground(new java.awt.Color(202, 219, 231));
        lb_checkup_duration1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_checkup_duration1.setForeground(new java.awt.Color(0, 0, 0));
        lb_checkup_duration1.setText("0");
        lb_checkup_duration1.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6));
        lb_checkup_duration1.setOpaque(true);

        jLabel139.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel139.setForeground(new java.awt.Color(31, 78, 121));
        jLabel139.setText("minutes");

        checkup_status.add(radio_modify_checkup_inactive);
        radio_modify_checkup_inactive.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_modify_checkup_inactive.setForeground(new java.awt.Color(0, 0, 0));
        radio_modify_checkup_inactive.setText("Inactive");

        checkup_status.add(radio_modify_checkup_active);
        radio_modify_checkup_active.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_modify_checkup_active.setForeground(new java.awt.Color(0, 0, 0));
        radio_modify_checkup_active.setText("Active");

        jLabel140.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel140.setForeground(new java.awt.Color(31, 78, 121));
        jLabel140.setText("Status:");

        jLabel141.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel141.setForeground(new java.awt.Color(31, 78, 121));
        jLabel141.setText("Category:");

        cb_checkup_category1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        javax.swing.GroupLayout checkup_details_paneLayout = new javax.swing.GroupLayout(checkup_details_pane);
        checkup_details_pane.setLayout(checkup_details_paneLayout);
        checkup_details_paneLayout.setHorizontalGroup(
            checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(checkup_details_paneLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, checkup_details_paneLayout.createSequentialGroup()
                        .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel135, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel136, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel141, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(138, 138, 138)
                        .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane18, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tf_checkup_name1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cb_checkup_category1, javax.swing.GroupLayout.PREFERRED_SIZE, 461, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jSeparator7, javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jPanel51, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, checkup_details_paneLayout.createSequentialGroup()
                            .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel117, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(checkup_details_paneLayout.createSequentialGroup()
                                    .addGap(68, 68, 68)
                                    .addComponent(jLabel138)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(lb_checkup_fee1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(checkup_details_paneLayout.createSequentialGroup()
                                    .addComponent(jLabel140, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(radio_modify_checkup_active, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(radio_modify_checkup_inactive, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(checkup_details_paneLayout.createSequentialGroup()
                                    .addGap(232, 232, 232)
                                    .addComponent(jLabel139))
                                .addGroup(checkup_details_paneLayout.createSequentialGroup()
                                    .addComponent(jLabel119)
                                    .addGap(18, 18, 18)
                                    .addComponent(lb_checkup_duration1, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(74, 74, 74))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        checkup_details_paneLayout.setVerticalGroup(
            checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(checkup_details_paneLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel136)
                    .addComponent(tf_checkup_name1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel135)
                    .addComponent(jScrollPane18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_checkup_category1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel141))
                .addGap(23, 23, 23)
                .addComponent(jPanel51, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel117)
                    .addComponent(jLabel138)
                    .addComponent(lb_checkup_fee1)
                    .addComponent(jLabel119)
                    .addComponent(jLabel139)
                    .addComponent(lb_checkup_duration1))
                .addGap(18, 18, 18)
                .addGroup(checkup_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel140)
                    .addComponent(radio_modify_checkup_active)
                    .addComponent(radio_modify_checkup_inactive))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btn_save_modify_checkup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_modify_checkup.setText("Save");
        btn_save_modify_checkup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_save_modify_checkup.addActionListener(this::btn_save_modify_checkupActionPerformed);

        cb_checkup_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_checkup_status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status" }));
        cb_checkup_status.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cb_checkup_status.setPreferredSize(new java.awt.Dimension(86, 31));
        cb_checkup_status.addActionListener(this::cb_checkup_statusActionPerformed);

        btn_delete_checkup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_delete_checkup.setText("Delete");
        btn_delete_checkup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_delete_checkup.addActionListener(this::btn_delete_checkupActionPerformed);

        btn_cancel_modify_checkup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel_modify_checkup.setText("Cancel");
        btn_cancel_modify_checkup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cancel_modify_checkup.addActionListener(this::btn_cancel_modify_checkupActionPerformed);

        jLabel37.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(217, 113, 10));
        jLabel37.setText("* Select a row to view or modify checkup.");

        javax.swing.GroupLayout tab_checkupLayout = new javax.swing.GroupLayout(tab_checkup);
        tab_checkup.setLayout(tab_checkupLayout);
        tab_checkupLayout.setHorizontalGroup(
            tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab_checkupLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 388, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(tab_checkupLayout.createSequentialGroup()
                            .addComponent(btn_save_modify_checkup)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_delete_checkup)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_cancel_modify_checkup))
                        .addComponent(checkup_details_pane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(tab_checkupLayout.createSequentialGroup()
                            .addComponent(checkup_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(cb_checkup_dpt_category, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(12, 12, 12)
                            .addComponent(cb_checkup_status, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(55, 55, 55)
                            .addComponent(btn_create_checkup))
                        .addComponent(table_checkup_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 731, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(47, Short.MAX_VALUE))
        );
        tab_checkupLayout.setVerticalGroup(
            tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab_checkupLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(checkup_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cb_checkup_status, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_create_checkup, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cb_checkup_dpt_category, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addComponent(jLabel37)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(table_checkup_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(checkup_details_pane, javax.swing.GroupLayout.PREFERRED_SIZE, 568, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(tab_checkupLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_save_modify_checkup)
                    .addComponent(btn_delete_checkup)
                    .addComponent(btn_cancel_modify_checkup))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        assessment_container.addTab("Checkup", tab_checkup);

        tab_assessment.setBackground(new java.awt.Color(202, 219, 231));

        btn_create_assessment.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_create_assessment.setText("+ Create Assessment");
        btn_create_assessment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_create_assessment.setRequestFocusEnabled(false);
        btn_create_assessment.addActionListener(this::btn_create_assessmentActionPerformed);

        assessment_search.setBackground(new java.awt.Color(255, 255, 255));
        assessment_search.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        assessment_search.setForeground(new java.awt.Color(0, 0, 0));
        assessment_search.setPreferredSize(new java.awt.Dimension(253, 31));

        table_ass_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Fee (RM)", "Duration (minutes)", "Status"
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
        table_ass_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_ass_list.setRowHeight(25);
        table_ass_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_ass_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_ass_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_ass_list.getTableHeader().setReorderingAllowed(false);
        table_ass_scrollpane.setViewportView(table_ass_list);
        if (table_ass_list.getColumnModel().getColumnCount() > 0) {
            table_ass_list.getColumnModel().getColumn(0).setResizable(false);
            table_ass_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_ass_list.getColumnModel().getColumn(1).setResizable(false);
            table_ass_list.getColumnModel().getColumn(1).setPreferredWidth(180);
            table_ass_list.getColumnModel().getColumn(2).setResizable(false);
            table_ass_list.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_ass_list.getColumnModel().getColumn(3).setResizable(false);
            table_ass_list.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_ass_list.getColumnModel().getColumn(4).setResizable(false);
            table_ass_list.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
        }
        table_ass_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_ass_list.getTableHeader().setForeground(new Color(187,214,233));
        table_ass_list.getTableHeader().setFont(
            table_ass_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        assessment_details_pane.setBackground(new java.awt.Color(202, 219, 231));
        assessment_details_pane.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Assessment Details ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        assessment_details_pane.setForeground(new java.awt.Color(31, 78, 121));

        jLabel75.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel75.setForeground(new java.awt.Color(31, 78, 121));
        jLabel75.setText("Name:");

        jLabel91.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel91.setForeground(new java.awt.Color(31, 78, 121));
        jLabel91.setText("Description:");

        jScrollPane7.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        ta_ass_desc1.setBackground(new java.awt.Color(255, 255, 255));
        ta_ass_desc1.setColumns(20);
        ta_ass_desc1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        ta_ass_desc1.setForeground(new java.awt.Color(0, 0, 0));
        ta_ass_desc1.setLineWrap(true);
        ta_ass_desc1.setRows(2);
        ta_ass_desc1.setWrapStyleWord(true);
        ta_ass_desc1.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));
        jScrollPane7.setViewportView(ta_ass_desc1);

        tf_ass_name1.setBackground(new java.awt.Color(255, 255, 255));
        tf_ass_name1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_ass_name1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel93.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel93.setForeground(new java.awt.Color(31, 78, 121));
        jLabel93.setText("Status:");

        assessment_status.add(radio_ass_status_active1);
        radio_ass_status_active1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_ass_status_active1.setForeground(new java.awt.Color(0, 0, 0));
        radio_ass_status_active1.setText("Active");

        assessment_status.add(radio_ass_status_inactive1);
        radio_ass_status_inactive1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        radio_ass_status_inactive1.setForeground(new java.awt.Color(0, 0, 0));
        radio_ass_status_inactive1.setText("Inactive");

        jLabel82.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel82.setForeground(new java.awt.Color(31, 78, 121));
        jLabel82.setText("Fee (RM):");

        jLabel95.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel95.setForeground(new java.awt.Color(31, 78, 121));
        jLabel95.setText("Estimated Duration (minutes):");

        spinner_ass_fee1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_ass_fee1.setModel(new javax.swing.SpinnerNumberModel(0.0d, null, null, 1.0d));

        spinner_ass_duration1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spinner_ass_duration1.setModel(new javax.swing.SpinnerNumberModel(0, null, null, 10));

        javax.swing.GroupLayout assessment_details_paneLayout = new javax.swing.GroupLayout(assessment_details_pane);
        assessment_details_pane.setLayout(assessment_details_paneLayout);
        assessment_details_paneLayout.setHorizontalGroup(
            assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessment_details_paneLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, assessment_details_paneLayout.createSequentialGroup()
                        .addComponent(jLabel75, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tf_ass_name1, javax.swing.GroupLayout.PREFERRED_SIZE, 474, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(21, 21, 21))
                    .addGroup(assessment_details_paneLayout.createSequentialGroup()
                        .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel93, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel91, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel82, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel95, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(spinner_ass_fee1)
                                .addComponent(jScrollPane7, javax.swing.GroupLayout.DEFAULT_SIZE, 474, Short.MAX_VALUE)
                                .addComponent(spinner_ass_duration1))
                            .addGroup(assessment_details_paneLayout.createSequentialGroup()
                                .addComponent(radio_ass_status_active1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(52, 52, 52)
                                .addComponent(radio_ass_status_inactive1, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        assessment_details_paneLayout.setVerticalGroup(
            assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessment_details_paneLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel75)
                    .addComponent(tf_ass_name1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel91)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(spinner_ass_fee1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel82))
                .addGap(18, 18, 18)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel95)
                    .addComponent(spinner_ass_duration1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(assessment_details_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel93)
                    .addComponent(radio_ass_status_active1)
                    .addComponent(radio_ass_status_inactive1))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        btn_save_modify_assessment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_save_modify_assessment.setText("Save");
        btn_save_modify_assessment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_save_modify_assessment.addActionListener(this::btn_save_modify_assessmentActionPerformed);

        cb_ass_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_ass_status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status" }));
        cb_ass_status.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cb_ass_status.setPreferredSize(new java.awt.Dimension(86, 31));
        cb_ass_status.addActionListener(this::cb_ass_statusActionPerformed);

        btn_delete_assessment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_delete_assessment.setText("Delete");
        btn_delete_assessment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_delete_assessment.addActionListener(this::btn_delete_assessmentActionPerformed);

        btn_cancel_modify_assessment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_cancel_modify_assessment.setText("Cancel");
        btn_cancel_modify_assessment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cancel_modify_assessment.addActionListener(this::btn_cancel_modify_assessmentActionPerformed);

        jLabel38.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(217, 113, 10));
        jLabel38.setText("* Select a row to view or modify assessment.");

        javax.swing.GroupLayout tab_assessmentLayout = new javax.swing.GroupLayout(tab_assessment);
        tab_assessment.setLayout(tab_assessmentLayout);
        tab_assessmentLayout.setHorizontalGroup(
            tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab_assessmentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel38)
                    .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(tab_assessmentLayout.createSequentialGroup()
                            .addComponent(btn_save_modify_assessment)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_delete_assessment)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btn_cancel_modify_assessment))
                        .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(tab_assessmentLayout.createSequentialGroup()
                                .addComponent(assessment_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cb_ass_status, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btn_create_assessment))
                            .addComponent(assessment_details_pane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(table_ass_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 733, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(47, Short.MAX_VALUE))
        );
        tab_assessmentLayout.setVerticalGroup(
            tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tab_assessmentLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_create_assessment, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(assessment_search, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cb_ass_status, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jLabel38)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(table_ass_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(assessment_details_pane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(tab_assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_delete_assessment)
                    .addComponent(btn_cancel_modify_assessment)
                    .addComponent(btn_save_modify_assessment))
                .addContainerGap(308, Short.MAX_VALUE))
        );

        assessment_container.addTab("Assessment", tab_assessment);

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 812, Short.MAX_VALUE)
            .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel19Layout.createSequentialGroup()
                    .addComponent(assessment_container, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 12, Short.MAX_VALUE)))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1078, Short.MAX_VALUE)
            .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(assessment_container, javax.swing.GroupLayout.DEFAULT_SIZE, 1078, Short.MAX_VALUE))
        );

        assessment_scrollpane.setViewportView(jPanel19);

        javax.swing.GroupLayout assessmentLayout = new javax.swing.GroupLayout(assessment);
        assessment.setLayout(assessmentLayout);
        assessmentLayout.setHorizontalGroup(
            assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessmentLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 358, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(426, Short.MAX_VALUE))
            .addGroup(assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(assessmentLayout.createSequentialGroup()
                    .addComponent(assessment_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 786, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 14, Short.MAX_VALUE)))
        );
        assessmentLayout.setVerticalGroup(
            assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(assessmentLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel39)
                .addContainerGap(576, Short.MAX_VALUE))
            .addGroup(assessmentLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, assessmentLayout.createSequentialGroup()
                    .addGap(0, 56, Short.MAX_VALUE)
                    .addComponent(assessment_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 564, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        card_layout_container.add(assessment, "assessment");

        leave_request_scrollpane.setBorder(null);
        leave_request_scrollpane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        leave_request_pane.setBackground(new java.awt.Color(202, 219, 231));

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(13, 59, 102));
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel29.setText("Request Status Distribution");

        pn_request_status_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_request_status_chart.setPreferredSize(new java.awt.Dimension(350, 234));

        javax.swing.GroupLayout pn_request_status_chartLayout = new javax.swing.GroupLayout(pn_request_status_chart);
        pn_request_status_chart.setLayout(pn_request_status_chartLayout);
        pn_request_status_chartLayout.setHorizontalGroup(
            pn_request_status_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 350, Short.MAX_VALUE)
        );
        pn_request_status_chartLayout.setVerticalGroup(
            pn_request_status_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 234, Short.MAX_VALUE)
        );

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(13, 59, 102));
        jLabel30.setText("Request List");

        table_leave_request_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, "", "", "", null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Request ID", "Applicant", "Leave Type", "Request Date", "Days", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class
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
        table_leave_request_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_leave_request_list.setRowHeight(25);
        table_leave_request_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_leave_request_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_leave_request_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_leave_request_list.getTableHeader().setReorderingAllowed(false);
        table_leave_scrollpane.setViewportView(table_leave_request_list);
        if (table_leave_request_list.getColumnModel().getColumnCount() > 0) {
            table_leave_request_list.getColumnModel().getColumn(0).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_leave_request_list.getColumnModel().getColumn(1).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(2).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_leave_request_list.getColumnModel().getColumn(3).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_leave_request_list.getColumnModel().getColumn(4).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_leave_request_list.getColumnModel().getColumn(5).setResizable(false);
            table_leave_request_list.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
        }
        table_leave_request_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_leave_request_list.getTableHeader().setForeground(new Color(187,214,233));
        table_leave_request_list.getTableHeader().setFont(
            table_leave_request_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(13, 59, 102));
        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel31.setText("Request Type Distribution");

        pn_request_type_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_request_type_chart.setPreferredSize(new java.awt.Dimension(350, 234));

        javax.swing.GroupLayout pn_request_type_chartLayout = new javax.swing.GroupLayout(pn_request_type_chart);
        pn_request_type_chart.setLayout(pn_request_type_chartLayout);
        pn_request_type_chartLayout.setHorizontalGroup(
            pn_request_type_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 355, Short.MAX_VALUE)
        );
        pn_request_type_chartLayout.setVerticalGroup(
            pn_request_type_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 234, Short.MAX_VALUE)
        );

        cb_leave_request_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_leave_request_status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Status" }));
        cb_leave_request_status.addActionListener(this::cb_leave_request_statusActionPerformed);

        cb_leave_type.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_leave_type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Leave Type" }));
        cb_leave_type.addActionListener(this::cb_leave_typeActionPerformed);

        lb_total_request.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lb_total_request.setForeground(new java.awt.Color(13, 59, 102));

        jLabel41.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel41.setForeground(new java.awt.Color(217, 113, 10));
        jLabel41.setText("* Select a row to view details.");

        jLabel42.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(31, 78, 121));
        jLabel42.setText("Leave Requests");

        javax.swing.GroupLayout leave_request_paneLayout = new javax.swing.GroupLayout(leave_request_pane);
        leave_request_pane.setLayout(leave_request_paneLayout);
        leave_request_paneLayout.setHorizontalGroup(
            leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_request_paneLayout.createSequentialGroup()
                .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(leave_request_paneLayout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 388, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(leave_request_paneLayout.createSequentialGroup()
                                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_total_request, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(293, 293, 293)
                                .addComponent(cb_leave_type, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cb_leave_request_status, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(leave_request_paneLayout.createSequentialGroup()
                                .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(pn_request_status_chart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(18, 18, 18)
                                .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(pn_request_type_chart, javax.swing.GroupLayout.DEFAULT_SIZE, 355, Short.MAX_VALUE)
                                    .addComponent(jLabel31, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(table_leave_scrollpane, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(leave_request_paneLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        leave_request_paneLayout.setVerticalGroup(
            leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_request_paneLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel42)
                .addGap(18, 18, 18)
                .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(leave_request_paneLayout.createSequentialGroup()
                        .addComponent(jLabel29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pn_request_status_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(leave_request_paneLayout.createSequentialGroup()
                        .addComponent(jLabel31)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pn_request_type_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(34, 34, 34)
                .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(leave_request_paneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel30)
                        .addComponent(cb_leave_request_status, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cb_leave_type, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lb_total_request, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel41)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(table_leave_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        leave_request_scrollpane.setViewportView(leave_request_pane);

        javax.swing.GroupLayout leave_requestLayout = new javax.swing.GroupLayout(leave_request);
        leave_request.setLayout(leave_requestLayout);
        leave_requestLayout.setHorizontalGroup(
            leave_requestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(leave_requestLayout.createSequentialGroup()
                .addComponent(leave_request_scrollpane)
                .addGap(14, 14, 14))
        );
        leave_requestLayout.setVerticalGroup(
            leave_requestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(leave_request_scrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
        );

        card_layout_container.add(leave_request, "leave_request");

        report.setBackground(new java.awt.Color(202, 219, 231));
        report.setPreferredSize(new java.awt.Dimension(800, 620));

        jLabel43.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(31, 78, 121));
        jLabel43.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel43.setText("Report Overview");

        report_scrollpane.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        report_container.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        report_container.setMinimumSize(new java.awt.Dimension(800, 620));
        report_container.setPreferredSize(new java.awt.Dimension(800, 620));

        transaction.setBackground(new java.awt.Color(202, 219, 231));
        transaction.setMinimumSize(new java.awt.Dimension(800, 620));
        transaction.setPreferredSize(new java.awt.Dimension(800, 1536));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(13, 59, 102));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Transaction Records");

        pn_summary_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_summary_chart.setMaximumSize(new java.awt.Dimension(711, 350));
        pn_summary_chart.setMinimumSize(new java.awt.Dimension(711, 350));

        javax.swing.GroupLayout pn_summary_chartLayout = new javax.swing.GroupLayout(pn_summary_chart);
        pn_summary_chart.setLayout(pn_summary_chartLayout);
        pn_summary_chartLayout.setHorizontalGroup(
            pn_summary_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 711, Short.MAX_VALUE)
        );
        pn_summary_chartLayout.setVerticalGroup(
            pn_summary_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel6.setBackground(new java.awt.Color(59, 122, 153));

        lb_expenses_to_date.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_expenses_to_date.setForeground(new java.awt.Color(255, 255, 255));
        lb_expenses_to_date.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_expenses_to_date.setText("RM 888888");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Total Expenses to Date");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel7)
                .addContainerGap(35, Short.MAX_VALUE))
            .addComponent(lb_expenses_to_date, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(lb_expenses_to_date)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(59, 122, 153));
        jPanel5.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Revenue Today");

        lb_revenue_today.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_revenue_today.setForeground(new java.awt.Color(255, 255, 255));
        lb_revenue_today.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_revenue_today.setText("RM 888888");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addComponent(jLabel4)
                .addContainerGap(60, Short.MAX_VALUE))
            .addComponent(lb_revenue_today, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addComponent(lb_revenue_today)
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(59, 122, 153));
        jPanel2.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Total Revenue to Date");

        lb_revenue_to_date.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_revenue_to_date.setForeground(new java.awt.Color(255, 255, 255));
        lb_revenue_to_date.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_revenue_to_date.setText("RM 8888888");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel2)
                .addContainerGap(37, Short.MAX_VALUE))
            .addComponent(lb_revenue_to_date, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(lb_revenue_to_date)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(13, 59, 102));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Monthly Revenue Trend");

        pn_monthly_revenue_trend_chart.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout pn_monthly_revenue_trend_chartLayout = new javax.swing.GroupLayout(pn_monthly_revenue_trend_chart);
        pn_monthly_revenue_trend_chart.setLayout(pn_monthly_revenue_trend_chartLayout);
        pn_monthly_revenue_trend_chartLayout.setHorizontalGroup(
            pn_monthly_revenue_trend_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 711, Short.MAX_VALUE)
        );
        pn_monthly_revenue_trend_chartLayout.setVerticalGroup(
            pn_monthly_revenue_trend_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 275, Short.MAX_VALUE)
        );

        jPanel36.setBackground(new java.awt.Color(202, 219, 231));
        jPanel36.setPreferredSize(new java.awt.Dimension(292, 35));

        btn_toggle_revenue.setBackground(new java.awt.Color(31, 78, 121));
        revenue_summary_toggle.add(btn_toggle_revenue);
        btn_toggle_revenue.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_toggle_revenue.setForeground(new java.awt.Color(255, 255, 255));
        btn_toggle_revenue.setSelected(true);
        btn_toggle_revenue.setText("Revenue");
        btn_toggle_revenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 14, 2, 14));
        btn_toggle_revenue.setBorderPainted(false);
        btn_toggle_revenue.setContentAreaFilled(false);
        btn_toggle_revenue.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_toggle_revenue.setMaximumSize(new java.awt.Dimension(74, 24));
        btn_toggle_revenue.setMinimumSize(new java.awt.Dimension(74, 24));
        btn_toggle_revenue.setOpaque(true);
        btn_toggle_revenue.setPreferredSize(new java.awt.Dimension(74, 32));
        btn_toggle_revenue.setRequestFocusEnabled(false);
        btn_toggle_revenue.addActionListener(this::btn_toggle_revenueActionPerformed);

        btn_toggle_expenses.setBackground(new java.awt.Color(31, 78, 121));
        revenue_summary_toggle.add(btn_toggle_expenses);
        btn_toggle_expenses.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btn_toggle_expenses.setForeground(new java.awt.Color(0, 0, 0));
        btn_toggle_expenses.setText("Expenses");
        btn_toggle_expenses.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 14, 2, 14));
        btn_toggle_expenses.setBorderPainted(false);
        btn_toggle_expenses.setContentAreaFilled(false);
        btn_toggle_expenses.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_toggle_expenses.setFocusPainted(false);
        btn_toggle_expenses.setPreferredSize(new java.awt.Dimension(74, 32));
        btn_toggle_expenses.setRequestFocusEnabled(false);
        btn_toggle_expenses.addActionListener(this::btn_toggle_expensesActionPerformed);

        javax.swing.GroupLayout jPanel36Layout = new javax.swing.GroupLayout(jPanel36);
        jPanel36.setLayout(jPanel36Layout);
        jPanel36Layout.setHorizontalGroup(
            jPanel36Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel36Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btn_toggle_revenue, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btn_toggle_expenses, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel36Layout.setVerticalGroup(
            jPanel36Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel36Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(btn_toggle_revenue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_toggle_expenses, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE))
        );

        btn_export_transaction.setBackground(new java.awt.Color(255, 255, 255));
        btn_export_transaction.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_export_transaction.setForeground(new java.awt.Color(0, 0, 0));
        btn_export_transaction.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/export_icon.png"))); // NOI18N
        btn_export_transaction.setText("Export");
        btn_export_transaction.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_export_transaction.addActionListener(this::btn_export_transactionActionPerformed);

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(13, 59, 102));
        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel26.setText("Summary");

        table_transaction_list.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Type", "Category", "Description", "Amount (RM)", "Date"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        table_transaction_list.setGridColor(new java.awt.Color(203, 203, 203));
        table_transaction_list.setSelectionBackground(new java.awt.Color(195, 229, 221));
        table_transaction_list.setSelectionForeground(new java.awt.Color(0, 0, 0));
        table_transaction_list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table_transaction_list.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(table_transaction_list);
        if (table_transaction_list.getColumnModel().getColumnCount() > 0) {
            table_transaction_list.getColumnModel().getColumn(0).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(0).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_transaction_list.getColumnModel().getColumn(1).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(2).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(2).setPreferredWidth(150);
            table_transaction_list.getColumnModel().getColumn(3).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(3).setPreferredWidth(180);
            table_transaction_list.getColumnModel().getColumn(4).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(4).setPreferredWidth(100);
            table_transaction_list.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
            table_transaction_list.getColumnModel().getColumn(5).setResizable(false);
            table_transaction_list.getColumnModel().getColumn(5).setPreferredWidth(100);
            table_transaction_list.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            }});
        }
        table_transaction_list.getTableHeader().setBackground(new Color(31, 78, 121));
        table_transaction_list.getTableHeader().setForeground(new Color(187,214,233));
        table_transaction_list.getTableHeader().setFont(
            table_transaction_list.getTableHeader().getFont().deriveFont(Font.BOLD)
        );

        cb_transaction_type.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cb_transaction_type.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All Type", "Income", "Expense" }));
        cb_transaction_type.addActionListener(this::cb_transaction_typeActionPerformed);

        javax.swing.GroupLayout transactionLayout = new javax.swing.GroupLayout(transaction);
        transaction.setLayout(transactionLayout);
        transactionLayout.setHorizontalGroup(
            transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(transactionLayout.createSequentialGroup()
                .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(transactionLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(pn_summary_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, transactionLayout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(pn_monthly_revenue_trend_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(transactionLayout.createSequentialGroup()
                                        .addComponent(jLabel26)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jPanel36, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 711, Short.MAX_VALUE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(transactionLayout.createSequentialGroup()
                                        .addComponent(jLabel8)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(cb_transaction_type, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btn_export_transaction))))
                            .addGroup(transactionLayout.createSequentialGroup()
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(58, Short.MAX_VALUE))
        );
        transactionLayout.setVerticalGroup(
            transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(transactionLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(transactionLayout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(transactionLayout.createSequentialGroup()
                        .addGap(31, 31, 31)
                        .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(transactionLayout.createSequentialGroup()
                                .addComponent(cb_transaction_type)
                                .addGap(3, 3, 3))
                            .addComponent(btn_export_transaction, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(6, 6, 6)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(transactionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(transactionLayout.createSequentialGroup()
                        .addComponent(jPanel36, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pn_summary_chart, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pn_monthly_revenue_trend_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(207, 207, 207))
        );

        report_container.addTab("Transaction", transaction);

        hospital_metrics.setBackground(new java.awt.Color(202, 219, 231));
        hospital_metrics.setMinimumSize(new java.awt.Dimension(800, 620));
        hospital_metrics.setPreferredSize(new java.awt.Dimension(800, 1536));

        jPanel11.setBackground(new java.awt.Color(59, 122, 153));
        jPanel11.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Today's Patients");

        lb_today_patients.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_today_patients.setForeground(new java.awt.Color(255, 255, 255));
        lb_today_patients.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_today_patients.setText("246");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lb_today_patients, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 345, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel11)
                .addGap(18, 18, 18)
                .addComponent(lb_today_patients)
                .addContainerGap(31, Short.MAX_VALUE))
        );

        jPanel12.setBackground(new java.awt.Color(59, 122, 153));
        jPanel12.setPreferredSize(new java.awt.Dimension(225, 148));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Today's Appointments");

        lb_today_appointment.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lb_today_appointment.setForeground(new java.awt.Color(255, 255, 255));
        lb_today_appointment.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lb_today_appointment.setText("500");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lb_today_appointment, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 345, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel13)
                .addGap(18, 18, 18)
                .addComponent(lb_today_appointment)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(13, 59, 102));
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Monthly Patient Visit");

        pn_monthly_patient_visit_chart.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout pn_monthly_patient_visit_chartLayout = new javax.swing.GroupLayout(pn_monthly_patient_visit_chart);
        pn_monthly_patient_visit_chart.setLayout(pn_monthly_patient_visit_chartLayout);
        pn_monthly_patient_visit_chartLayout.setHorizontalGroup(
            pn_monthly_patient_visit_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pn_monthly_patient_visit_chartLayout.setVerticalGroup(
            pn_monthly_patient_visit_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 234, Short.MAX_VALUE)
        );

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(13, 59, 102));
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText("Rating Overview");

        pn_rating_overview_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_rating_overview_chart.setMaximumSize(new java.awt.Dimension(354, 234));
        pn_rating_overview_chart.setMinimumSize(new java.awt.Dimension(354, 234));
        pn_rating_overview_chart.setPreferredSize(new java.awt.Dimension(354, 234));

        javax.swing.GroupLayout pn_rating_overview_chartLayout = new javax.swing.GroupLayout(pn_rating_overview_chart);
        pn_rating_overview_chart.setLayout(pn_rating_overview_chartLayout);
        pn_rating_overview_chartLayout.setHorizontalGroup(
            pn_rating_overview_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pn_rating_overview_chartLayout.setVerticalGroup(
            pn_rating_overview_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 234, Short.MAX_VALUE)
        );

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(13, 59, 102));
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel25.setText("Appointment Status");

        pn_appointment_status_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_appointment_status_chart.setMaximumSize(new java.awt.Dimension(354, 234));
        pn_appointment_status_chart.setMinimumSize(new java.awt.Dimension(354, 234));
        pn_appointment_status_chart.setPreferredSize(new java.awt.Dimension(354, 234));

        javax.swing.GroupLayout pn_appointment_status_chartLayout = new javax.swing.GroupLayout(pn_appointment_status_chart);
        pn_appointment_status_chart.setLayout(pn_appointment_status_chartLayout);
        pn_appointment_status_chartLayout.setHorizontalGroup(
            pn_appointment_status_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pn_appointment_status_chartLayout.setVerticalGroup(
            pn_appointment_status_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(13, 59, 102));
        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel27.setText("Patient Distribution");

        pn_doctor_performance_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_doctor_performance_chart.setPreferredSize(new java.awt.Dimension(734, 234));

        javax.swing.GroupLayout pn_doctor_performance_chartLayout = new javax.swing.GroupLayout(pn_doctor_performance_chart);
        pn_doctor_performance_chart.setLayout(pn_doctor_performance_chartLayout);
        pn_doctor_performance_chartLayout.setHorizontalGroup(
            pn_doctor_performance_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pn_doctor_performance_chartLayout.setVerticalGroup(
            pn_doctor_performance_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 260, Short.MAX_VALUE)
        );

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(13, 59, 102));
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("Doctor Performance");

        pn_patient_distribution_chart.setBackground(new java.awt.Color(255, 255, 255));
        pn_patient_distribution_chart.setPreferredSize(new java.awt.Dimension(354, 234));

        javax.swing.GroupLayout pn_patient_distribution_chartLayout = new javax.swing.GroupLayout(pn_patient_distribution_chart);
        pn_patient_distribution_chart.setLayout(pn_patient_distribution_chartLayout);
        pn_patient_distribution_chartLayout.setHorizontalGroup(
            pn_patient_distribution_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pn_patient_distribution_chartLayout.setVerticalGroup(
            pn_patient_distribution_chartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 270, Short.MAX_VALUE)
        );

        btn_export_hospital_metrics.setBackground(new java.awt.Color(255, 255, 255));
        btn_export_hospital_metrics.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_export_hospital_metrics.setForeground(new java.awt.Color(0, 0, 0));
        btn_export_hospital_metrics.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/export_icon.png"))); // NOI18N
        btn_export_hospital_metrics.setText("Export");
        btn_export_hospital_metrics.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_export_hospital_metrics.addActionListener(this::btn_export_hospital_metricsActionPerformed);

        javax.swing.GroupLayout hospital_metricsLayout = new javax.swing.GroupLayout(hospital_metrics);
        hospital_metrics.setLayout(hospital_metricsLayout);
        hospital_metricsLayout.setHorizontalGroup(
            hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(hospital_metricsLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel23)
                    .addComponent(jLabel28)
                    .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(btn_export_hospital_metrics)
                        .addGroup(hospital_metricsLayout.createSequentialGroup()
                            .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(hospital_metricsLayout.createSequentialGroup()
                        .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pn_rating_overview_chart, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel24))
                        .addGap(32, 32, 32)
                        .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel25)
                            .addComponent(pn_appointment_status_chart, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jLabel27)
                    .addComponent(pn_patient_distribution_chart, javax.swing.GroupLayout.DEFAULT_SIZE, 708, Short.MAX_VALUE)
                    .addComponent(pn_doctor_performance_chart, javax.swing.GroupLayout.DEFAULT_SIZE, 708, Short.MAX_VALUE)
                    .addComponent(pn_monthly_patient_visit_chart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 61, Short.MAX_VALUE))
        );
        hospital_metricsLayout.setVerticalGroup(
            hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(hospital_metricsLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addComponent(btn_export_hospital_metrics, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pn_monthly_patient_visit_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jLabel24))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(hospital_metricsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pn_appointment_status_chart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pn_rating_overview_chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addComponent(jLabel28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pn_doctor_performance_chart, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jLabel27)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pn_patient_distribution_chart, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(46, Short.MAX_VALUE))
        );

        report_container.addTab("Hospital Metrics", hospital_metrics);

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(report_container, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 798, Short.MAX_VALUE)
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(report_container, javax.swing.GroupLayout.DEFAULT_SIZE, 1536, Short.MAX_VALUE)
        );

        report_scrollpane.setViewportView(jPanel21);

        javax.swing.GroupLayout reportLayout = new javax.swing.GroupLayout(report);
        report.setLayout(reportLayout);
        reportLayout.setHorizontalGroup(
            reportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel43)
                .addContainerGap(561, Short.MAX_VALUE))
            .addGroup(reportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(reportLayout.createSequentialGroup()
                    .addComponent(report_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 785, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 15, Short.MAX_VALUE)))
        );
        reportLayout.setVerticalGroup(
            reportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel43)
                .addContainerGap(576, Short.MAX_VALUE))
            .addGroup(reportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, reportLayout.createSequentialGroup()
                    .addGap(0, 53, Short.MAX_VALUE)
                    .addComponent(report_scrollpane, javax.swing.GroupLayout.PREFERRED_SIZE, 567, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        card_layout_container.add(report, "report");

        profile.setBackground(new java.awt.Color(202, 219, 231));

        profile_scrollpane.setBorder(null);
        profile_scrollpane.setHorizontalScrollBar(null);

        jPanel26.setBackground(new java.awt.Color(202, 219, 231));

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

        lb_profile_role.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_role.setForeground(new java.awt.Color(0, 0, 0));

        lb_profile_last_login.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_last_login.setForeground(new java.awt.Color(0, 0, 0));

        lb_profile_last_pwd_change.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_last_pwd_change.setForeground(new java.awt.Color(0, 0, 0));

        lb_profile_acc_status.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_acc_status.setForeground(new java.awt.Color(0, 0, 0));

        lb_profile_acc_created.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_acc_created.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel70, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel69, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel71, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel72, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel73, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_acc_status, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_last_login, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_last_pwd_change, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_acc_created, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lb_profile_role, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel70, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_role, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel69, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_acc_status, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_last_login, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel71, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel73, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_last_pwd_change, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lb_profile_acc_created, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel72, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(21, 21, 21))
        );

        jPanel28.setBackground(new java.awt.Color(202, 219, 231));
        jPanel28.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 102, 153), 2, true), " Professional Information ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(13, 59, 102))); // NOI18N
        jPanel28.setForeground(new java.awt.Color(31, 78, 121));

        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel80.setForeground(new java.awt.Color(31, 78, 121));
        jLabel80.setText("Qualifications:");

        jLabel83.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel83.setForeground(new java.awt.Color(31, 78, 121));
        jLabel83.setText("No. of Doctor(s) Managed:");

        lb_qualifications.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_qualifications.setForeground(new java.awt.Color(0, 0, 0));

        lb_num_doctor_managed.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_num_doctor_managed.setForeground(new java.awt.Color(0, 0, 0));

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

        jLabel77.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel77.setForeground(new java.awt.Color(31, 78, 121));
        jLabel77.setText("Employee ID:");

        lb_profile_emp_id.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_emp_id.setForeground(new java.awt.Color(0, 0, 0));

        jLabel76.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel76.setForeground(new java.awt.Color(31, 78, 121));
        jLabel76.setText("Full Name:");

        tf_profile_name.setBackground(new java.awt.Color(228, 238, 245));
        tf_profile_name.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_profile_name.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel88.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel88.setForeground(new java.awt.Color(31, 78, 121));
        jLabel88.setText("Email:");

        tf_profile_email.setBackground(new java.awt.Color(228, 238, 245));
        tf_profile_email.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_profile_email.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        jLabel86.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel86.setForeground(new java.awt.Color(31, 78, 121));
        jLabel86.setText("Phone Number:");

        tf_profile_phone.setBackground(new java.awt.Color(228, 238, 245));
        tf_profile_phone.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tf_profile_phone.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7));

        javax.swing.GroupLayout jPanel28Layout = new javax.swing.GroupLayout(jPanel28);
        jPanel28.setLayout(jPanel28Layout);
        jPanel28Layout.setHorizontalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel28Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addComponent(jLabel83)
                        .addGap(19, 19, 19)
                        .addComponent(lb_num_doctor_managed, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addComponent(jLabel80, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lb_qualifications, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel28Layout.createSequentialGroup()
                        .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                                .addComponent(jLabel84, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel77, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(86, 86, 86)))
                        .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE)
                            .addComponent(tf_profile_name, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lb_profile_emp_id, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(tf_profile_email)
                            .addComponent(tf_profile_phone))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel28Layout.setVerticalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel28Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel77, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lb_profile_emp_id, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tf_profile_name, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel88, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tf_profile_email, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel86, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tf_profile_phone, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, Short.MAX_VALUE)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel84)
                    .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel80)
                    .addComponent(lb_qualifications, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel83)
                    .addComponent(lb_num_doctor_managed, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        btn_edit_profile.setBackground(new java.awt.Color(255, 255, 255));
        btn_edit_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_edit_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_edit_profile.setText("Edit Profile");
        btn_edit_profile.setBorderPainted(false);
        btn_edit_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_edit_profile.setFocusPainted(false);
        btn_edit_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_edit_profile.addActionListener(this::btn_edit_profileActionPerformed);

        btn_save_profile.setBackground(new java.awt.Color(255, 255, 255));
        btn_save_profile.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_save_profile.setForeground(new java.awt.Color(0, 102, 153));
        btn_save_profile.setText("Save Changes");
        btn_save_profile.setBorderPainted(false);
        btn_save_profile.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_save_profile.setFocusPainted(false);
        btn_save_profile.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_save_profile.addActionListener(this::btn_save_profileActionPerformed);

        btn_cancel_profile_change.setBackground(new java.awt.Color(255, 255, 255));
        btn_cancel_profile_change.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_cancel_profile_change.setForeground(new java.awt.Color(0, 102, 153));
        btn_cancel_profile_change.setText("Cancel Changes");
        btn_cancel_profile_change.setBorderPainted(false);
        btn_cancel_profile_change.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cancel_profile_change.setFocusPainted(false);
        btn_cancel_profile_change.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_cancel_profile_change.addActionListener(this::btn_cancel_profile_changeActionPerformed);

        btn_change_password.setBackground(new java.awt.Color(255, 255, 255));
        btn_change_password.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_change_password.setForeground(new java.awt.Color(0, 102, 153));
        btn_change_password.setText("Change Password");
        btn_change_password.setBorderPainted(false);
        btn_change_password.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_change_password.setFocusPainted(false);
        btn_change_password.setPreferredSize(new java.awt.Dimension(130, 31));
        btn_change_password.addActionListener(this::btn_change_passwordActionPerformed);

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(31, 78, 121));
        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel45.setText("Profile");

        lb_profile_pic.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/default_profile_pic.png"))); // NOI18N
        lb_profile_pic.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lb_profile_pic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lb_profile_picMouseClicked(evt);
            }
        });

        jLabel78.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel78.setForeground(new java.awt.Color(31, 78, 121));
        jLabel78.setText("Gender:");

        lb_profile_gender.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_gender.setForeground(new java.awt.Color(0, 0, 0));

        jLabel87.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel87.setForeground(new java.awt.Color(31, 78, 121));
        jLabel87.setText("Date of Birth:");

        lb_profile_dob.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lb_profile_dob.setForeground(new java.awt.Color(0, 0, 0));

        jSeparator1.setForeground(new java.awt.Color(170, 169, 169));

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jPanel28, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel20, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 729, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(51, 51, 51)
                        .addComponent(btn_save_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(50, 50, 50)
                        .addComponent(btn_cancel_profile_change, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(53, 53, 53)
                        .addComponent(btn_change_password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(30, Short.MAX_VALUE))
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel26Layout.createSequentialGroup()
                                .addComponent(jLabel87, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_profile_dob, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel26Layout.createSequentialGroup()
                                .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lb_profile_gender, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lb_profile_pic, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(lb_profile_pic, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel26Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel45)
                        .addGap(23, 23, 23)
                        .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lb_profile_gender, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel87, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lb_profile_dob, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(24, 24, 24)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, Short.MAX_VALUE)
                .addGroup(jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_edit_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_save_profile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_cancel_profile_change, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_change_password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addComponent(jPanel28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36))
        );

        profile_scrollpane.setViewportView(jPanel26);

        javax.swing.GroupLayout profileLayout = new javax.swing.GroupLayout(profile);
        profile.setLayout(profileLayout);
        profileLayout.setHorizontalGroup(
            profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(profileLayout.createSequentialGroup()
                .addComponent(profile_scrollpane, javax.swing.GroupLayout.DEFAULT_SIZE, 786, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
        profileLayout.setVerticalGroup(
            profileLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(profile_scrollpane)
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
                .addGap(800, 800, 800))
            .addGroup(main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, main_bgLayout.createSequentialGroup()
                    .addGap(0, 231, Short.MAX_VALUE)
                    .addComponent(card_layout_container, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        main_bgLayout.setVerticalGroup(
            main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(main_bgLayout.createSequentialGroup()
                .addComponent(logo_panel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(side_nav, javax.swing.GroupLayout.PREFERRED_SIZE, 555, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(main_bgLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(main_bgLayout.createSequentialGroup()
                    .addComponent(card_layout_container, javax.swing.GroupLayout.PREFERRED_SIZE, 620, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(main_bg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lb_departmentMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_departmentMouseClicked
        CardLayout departmentCard = (CardLayout) card_layout_container.getLayout();
        departmentCard.show(card_layout_container, "department");
        
        NavigationHandler.activeLabel(lb_department, navigationLabels);
        resetToDefaultSettings("department");
    }//GEN-LAST:event_lb_departmentMouseClicked

    private void lb_shift_rosterMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_shift_rosterMouseClicked
        CardLayout shiftRosterCard = (CardLayout) card_layout_container.getLayout();
        shiftRosterCard.show(card_layout_container, "shift_roster");
        
        NavigationHandler.activeLabel(lb_shift_roster, navigationLabels);
        resetToDefaultSettings("shift");
                
        //load shift roster into table initially based on current week
        shiftRosterObj.updateWeekDisplay(currentWeekStart);
        //design shift roster
        shiftRosterObj.designShiftTable(table_shift_roster);
    }//GEN-LAST:event_lb_shift_rosterMouseClicked

    private void btn_back_add_dpt_departmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_add_dpt_departmentActionPerformed
        add_department_dialog.dispose();
        resetToDefaultSettings("department");
    }//GEN-LAST:event_btn_back_add_dpt_departmentActionPerformed

    private void lb_leave_requestMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_leave_requestMouseClicked
        CardLayout leaveRequestCard = (CardLayout) card_layout_container.getLayout();
        leaveRequestCard.show(card_layout_container, "leave_request");
        
        NavigationHandler.activeLabel(lb_leave_request, navigationLabels);
        resetToDefaultSettings("leave");
        lb_total_request.setText("(" + table_leave_request_list.getRowCount() + ")");
    }//GEN-LAST:event_lb_leave_requestMouseClicked

    private void lb_reportMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_reportMouseClicked
        
        CardLayout reportCard = (CardLayout) card_layout_container.getLayout();
        reportCard.show(card_layout_container, "report");
        
        NavigationHandler.activeLabel(lb_report, navigationLabels);
        resetToDefaultSettings("report");
        report_container.setSelectedComponent(transaction);
        
        try {
            ReportHandler.updateRevenue(lb_revenue_to_date, lb_revenue_today, lb_expenses_to_date);
            ReportHandler.revenueSummaryBarChart(pn_summary_chart, true);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        //dateChooserMinimumDate();
        reportHandler.getTransactionTableSorter().setSortKeys(Arrays.asList(new RowSorter.SortKey(5, SortOrder.DESCENDING)));
        
        
        
    }//GEN-LAST:event_lb_reportMouseClicked

    private void lb_profileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_profileMouseClicked
        CardLayout profileCard = (CardLayout) card_layout_container.getLayout();
        profileCard.show(card_layout_container, "profile");
        
        NavigationHandler.activeLabel(lb_profile, navigationLabels);
        profile_scrollpane.getVerticalScrollBar().setValue(0);
        
        try {
            displayProfile();
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }//GEN-LAST:event_lb_profileMouseClicked

    private void lb_assessmentMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_assessmentMouseClicked
        CardLayout profileCard = (CardLayout) card_layout_container.getLayout();
        profileCard.show(card_layout_container, "assessment");
        
        NavigationHandler.activeLabel(lb_assessment, navigationLabels);
        assessment_scrollpane.getVerticalScrollBar().setValue(0); //main panel
        resetToDefaultSettings("checkup");
        resetToDefaultSettings("assessment");
        assessment_container.setSelectedComponent(tab_checkup);
    }//GEN-LAST:event_lb_assessmentMouseClicked

    private void btn_add_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_add_shiftActionPerformed
        add_shift_dialog.pack(); // autocalculate size based on its content
        add_shift_dialog.setLocationRelativeTo(shift_roster);
        
        if (cb_shift_type.getSelectedItem().equals("Leave")) {
            lb_working_hour.setText("-");
        } else if (cb_shift_type.getSelectedItem().equals("Morning")) {
            lb_working_hour.setText("06:00 – 14:00");
        } else if(cb_shift_type.getSelectedItem().equals("Afternoon")) {
            lb_working_hour.setText("14:00 – 22:00");
        } else {
            lb_working_hour.setText("22:00 – 06:00");
        }
        
        add_shift_dialog.setVisible(true);
    }//GEN-LAST:event_btn_add_shiftActionPerformed

    private void btn_back_add_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_add_shiftActionPerformed
        add_shift_dialog.dispose();
        resetToDefaultSettings("shift");
    }//GEN-LAST:event_btn_back_add_shiftActionPerformed

    private void btn_create_dptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_create_dptActionPerformed
        add_department_dialog.pack();
        add_department_dialog.setLocationRelativeTo(dpt_base_pane);
        add_department_dialog.setVisible(true);
    }//GEN-LAST:event_btn_create_dptActionPerformed

    private void btn_save_add_dptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_add_dptActionPerformed
        String departmentId = IdGenerator.generateId("department");
        String departmentName = TextFormatter.firstLetterUpper(tf_dpt_name.getText());
        String departmentDesc = ta_dpt_desc.getText();
        String headOfDepartment = "-";
        String location = cb_location_block.getSelectedItem().toString() + ", " + cb_location_level.getSelectedItem().toString();
        String hourStart = new SimpleDateFormat("HH:mm").format(spinner_start_hour.getValue());
        String hourEnd = new SimpleDateFormat("HH:mm").format(spinner_end_hour.getValue());
        String departmentStatus = radio_dpt_active.isSelected() ? radio_dpt_active.getText() : radio_dpt_inactive.getText();
        
        if (!Validator.validateName(departmentName, "Department name")) {
            return;
        }        
       
        if(!Validator.validateStartEndTime(hourStart, hourEnd)) {
            return;
        }
        
        if(departmentDesc == null || departmentDesc.trim().isEmpty()) {
            departmentDesc= "-";
        }
        if (headOfDepartment.equals("Select Doctor")) {
            headOfDepartment = "-";
        }
        String operatingHours = hourStart + " - " + hourEnd;
        
        try {
            if (departmentObj.checkDuplicateDptName(null, departmentName)) {
                JOptionPane.showMessageDialog(null, "Department name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Department department = new Department(departmentId, departmentName, departmentDesc, headOfDepartment, location, operatingHours, departmentStatus);
            
            FileManager.updateData(false, department.getDptId(), department.getDepartmentHeader(), department.getData(), FilePath.DEPARTMENT.get(), null, "Department created successfully!");
            add_department_dialog.dispose();
            
            //clear all input
            resetToDefaultSettings("department");
            
            //update total department panel
            lb_total_dpt.setText(String.valueOf(table_department_list.getRowCount()));
            lb_total_dpt.setText(String.valueOf(FileManager.readFile(FilePath.DEPARTMENT.get()).size()));
            
            //reload table
            TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
            departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }        
    }//GEN-LAST:event_btn_save_add_dptActionPerformed

    private void btn_back_modify_dpt_departmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_modify_dpt_departmentActionPerformed
        modify_department_dialog.dispose();
        radio_dpt_active.setSelected(true);
        btn_remove_department_doctor.setEnabled(false);
        table_dpt_list_scrollpane.getVerticalScrollBar().setValue(0);
        dpt_modify_pane.getVerticalScrollBar().setValue(0);
        
    }//GEN-LAST:event_btn_back_modify_dpt_departmentActionPerformed

    private void btn_save_modify_dptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_modify_dptActionPerformed
        String departmentName = tf_dpt_name1.getText();
        String departmentDesc = ta_dpt_desc1.getText();
        String headOfDepartment = cb_HOD1.getSelectedItem().toString();
        String location = cb_location_block1.getSelectedItem().toString() + ", " + cb_location_level1.getSelectedItem().toString();                
        String hourStart = new SimpleDateFormat("HH:mm").format(spinner_start_hour1.getValue());
        String hourEnd = new SimpleDateFormat("HH:mm").format(spinner_end_hour1.getValue());    
        String operatingHours = hourStart + " - " + hourEnd;
        String departmentStatus = radio_dpt_active1.isSelected() ? radio_dpt_active1.getText() : radio_dpt_inactive1.getText();

        try {
            if (!Validator.validateHOD(headOfDepartment, departmentObj.getData()[0])) {
                return;
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }   
        
        if (headOfDepartment.equals("Select Doctor")) {
            headOfDepartment = "-";
        }
        
        String[] originalData = departmentObj.getData();
        String[] departmentData = {selectedDepartmentId, departmentName, departmentDesc, headOfDepartment, 
            location, operatingHours, lb_total_doctor.getText().replaceAll("\\D+", ""), departmentStatus};        
        //if data is not modified, don't save
        if (Arrays.equals(originalData, departmentData)) {
            return;
        }
        if (!Validator.validateName(departmentName, "Department name")) {
            return;
        }
            
        if(!Validator.validateStartEndTime(hourStart, hourEnd)) {
            return;
        }
        
        if(departmentDesc == null || departmentDesc.trim().isEmpty()) {
            departmentDesc= "-";
        }
        
        try {
            if (departmentObj.checkDuplicateDptName(selectedDepartmentId, departmentName)) {
                JOptionPane.showMessageDialog(null, "Department name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            FileManager.updateData(true, selectedDepartmentId, departmentObj.getDepartmentHeader(), departmentData, FilePath.DEPARTMENT.get(), "Department updated successfully!", null);
            modify_department_dialog.dispose();
            btn_remove_department_doctor.setEnabled(false);
            
            //reload table
            TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
            departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_save_modify_dptActionPerformed

    private void btn_save_add_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_add_shiftActionPerformed
        String shiftId = IdGenerator.generateId("shiftRoster");
        String shiftType = cb_shift_type.getSelectedItem().toString();
        String workingHours = lb_working_hour.getText();        
        String shiftDepartment = lb_add_shift_department.getText();
        String doctorIdName = cb_add_shift_doctor_assigned.getSelectedItem().toString();
        if (doctorIdName.equals("Select Doctor")) {
            JOptionPane.showMessageDialog(null, "Please select a doctor to continue.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
        }
        String shiftDoctorId = doctorIdName.split("-")[0].trim();
        String shiftDoctorAssigned = cb_add_shift_doctor_assigned.getSelectedItem().toString().split("-")[1].trim();
        
        String shiftScheduleDate = new SimpleDateFormat("dd/MM/yyyy, EEEE").format(spinner_shift_schedule_date.getValue());
        if (!Validator.validateShiftTime(shiftScheduleDate)) {
            return;
        }
        
        String[] shiftData = {shiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHours, shiftScheduleDate}; 
        
        try {        
            if (shiftRosterObj.checkDuplicateShift(shiftData)) {
                JOptionPane.showMessageDialog(null, shiftDoctorAssigned + " is currently unavailable for this shift. Please select another time.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }           
            
            ShiftRoster shiftRoster = new ShiftRoster(shiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHours, shiftScheduleDate);            
            FileManager.updateData(false, shiftRoster.getShiftId(), shiftRoster.getShiftHeader(), shiftRoster.getData(), FilePath.SHIFT_ROSTER.get(), null, "Shift created successfully!");
            add_shift_dialog.dispose();
            
            //clear all input
            resetToDefaultSettings("shift");
                        
            //reload table
            LocalDate addedDate = LocalDate.parse(shiftScheduleDate, DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH));

            currentWeekStart = addedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            currentWeekEnd = currentWeekStart.plusDays(6);
            shiftRosterObj.loadCurrentWeek(currentWeekStart, currentWeekEnd, table_shift_roster, currentManagerId);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_save_add_shiftActionPerformed
        
    private void cb_shift_typeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_shift_typeActionPerformed
        if (cb_shift_type.getSelectedItem().equals("Leave")) {
            lb_working_hour.setText("-");
        } else if (cb_shift_type.getSelectedItem().equals("Morning")) {
            lb_working_hour.setText("06:00 – 14:00");
        } else if(cb_shift_type.getSelectedItem().equals("Afternoon")) {
            lb_working_hour.setText("14:00 – 22:00");
        } else {
            lb_working_hour.setText("22:00 – 06:00");
        }
        
        
    }//GEN-LAST:event_cb_shift_typeActionPerformed

    private void btn_create_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_create_checkupActionPerformed
        add_checkup_dialog.pack();
        Checkup checkup = new Checkup(ass_grid, lb_checkup_fee, lb_checkup_duration);
        try {
            checkupObj.filterCheckupComboBox(cb_checkup_category, cb_checkup_status, true);
            boolean hasAssessment = checkup.retrieveAssessment();
            if (!hasAssessment) {
                JOptionPane.showMessageDialog(null, "No available assessment. Please create an assessment first.");
                return;
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        checkup_add_pane.getVerticalScrollBar().setValue(0);
        radio_add_checkup_active.setSelected(true);
        add_checkup_dialog.setVisible(true);    
    }//GEN-LAST:event_btn_create_checkupActionPerformed

    private void btn_back_add_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_add_assessmentActionPerformed
        add_assessment_dialog.dispose();
        resetToDefaultSettings("assessment");
    }//GEN-LAST:event_btn_back_add_assessmentActionPerformed

    private void btn_save_add_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_add_assessmentActionPerformed
        String assessmentId = IdGenerator.generateId("assessment");
        String assessmentName = TextFormatter.firstLetterUpper(tf_ass_name.getText());        
        if (!Validator.validateName(assessmentName, "Assessment name")) {
            return;
        }
        
        String assessmentDesc = ta_ass_desc.getText();
        double assessmentFee = Double.parseDouble(spinner_ass_fee.getValue().toString());
        if (assessmentFee == 0) {
            JOptionPane.showMessageDialog(null, "Please fill in assessment fee", null, JOptionPane.ERROR_MESSAGE);
            return;
        }
        int assessmentDuration = Integer.parseInt(spinner_ass_duration.getValue().toString());
        if (assessmentDuration == 0) {
            JOptionPane.showMessageDialog(null, "Please fill in duration.", null, JOptionPane.ERROR_MESSAGE);
            return;
        }
        String assessmentStatus = null;
        if (radio_ass_status_active.isSelected()) {
            assessmentStatus = "Active";
        } else if (radio_ass_status_inactive.isSelected()) {
            assessmentStatus = "Inactive";
        }     
        
        try {
            if (assessmentObj.checkDuplicateAssName(null, assessmentName)) {
                JOptionPane.showMessageDialog(null, "Assessment name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Assessment assessment = new Assessment(assessmentId, assessmentName, assessmentDesc, assessmentFee, assessmentDuration, assessmentStatus);
            FileManager.updateData(false, assessmentId, assessment.getAssessmentHeader(), assessment.getData(), FilePath.ASSESSMENT.get(), null, "Assessment created successfully!");
            add_assessment_dialog.dispose();
            
            //clear all input
            resetToDefaultSettings("assessment");
                        
            //reload table
            TableLoader assessmentTableLoader = new TableLoader(FilePath.ASSESSMENT.get(), table_ass_list);
            assessmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_save_add_assessmentActionPerformed

    private void btn_create_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_create_assessmentActionPerformed
        add_assessment_dialog.pack();
        add_assessment_dialog.setVisible(true);
        radio_ass_status_active.setSelected(true);
    }//GEN-LAST:event_btn_create_assessmentActionPerformed

    private void btn_save_modify_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_modify_assessmentActionPerformed
        String assName = tf_ass_name1.getText();
        String assDesc = ta_ass_desc1.getText();        
        DecimalFormat df = new DecimalFormat("0.00");
        String assFee = df.format(spinner_ass_fee1.getValue());        
        String assDuration = String.valueOf(spinner_ass_duration1.getValue());
        String assStatus = null;
        if (radio_ass_status_active1.isSelected()) {
            assStatus = "Active";
        } else if (radio_ass_status_inactive1.isSelected()) {
            assStatus = "Inactive";
        }
        if (assFee.equals("0.00")) {
            JOptionPane.showMessageDialog(null, "Assessment fee cannot be 0.", null, JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (assDuration.equals("0")) {
            JOptionPane.showMessageDialog(null, "Duration cannot be 0.", null, JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String[] originalData = assessmentObj.getData();
        String[] assessmentData = {selectedAssessmentId, assName, assDesc, assFee, assDuration, assStatus};        
        //if data is not modified, don't save
        if (Arrays.equals(originalData, assessmentData)) {
            return;
        }
        if (!Validator.validateName(assName, "Assessment name")) {
            return;
        }
        
        try {            
            if (assessmentObj.checkDuplicateAssName(selectedAssessmentId, assName)) {
                JOptionPane.showMessageDialog(null, "Assessment name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            FileManager.updateData(true, selectedAssessmentId, assessmentObj.getAssessmentHeader(), assessmentData, FilePath.ASSESSMENT.get(), "Assessment updated successfully!", null);
            //assessmentObj.updateAssessment(selectedAssessmentId, assessmentData);
            assessment_details_pane.setVisible(false);
            btn_save_modify_assessment.setVisible(false);
            btn_delete_assessment.setVisible(false);
            btn_cancel_modify_assessment.setVisible(false);
            
            //reload table
            TableLoader assessmentTableLoader = new TableLoader(FilePath.ASSESSMENT.get(), table_ass_list);
            assessmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        assessment_scrollpane.getVerticalScrollBar().setValue(0);
    }//GEN-LAST:event_btn_save_modify_assessmentActionPerformed

    private void btn_save_add_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_add_checkupActionPerformed
        String checkupId = IdGenerator.generateId("checkup");
        String checkupName = TextFormatter.firstLetterUpper(tf_checkup_name.getText());
        String checkupDesc = ta_checkup_desc.getText();        
        String checkupCategory = String.valueOf(cb_checkup_category.getSelectedItem());        
        ArrayList<String> assessmentArray = new ArrayList<>();
        for (Component chkboxContainer : ass_grid.getComponents()) {
            if (chkboxContainer instanceof JPanel checkboxPanel) {
                for (Component chkbox : checkboxPanel.getComponents()) {
                    if (chkbox instanceof JCheckBox checkBox && checkBox.isSelected()) {
                        assessmentArray.add(checkBox.getText());                        
                    }
                }                
            }            
        }        
        
        //String checkupAssessment = String.join(", ", assessmentArray);
        double checkupFee = Double.parseDouble(lb_checkup_fee.getText());
        int checkupDuration = Integer.parseInt(lb_checkup_duration.getText());
        String checkupStatus = null;
        if (radio_add_checkup_active.isSelected()) {
            checkupStatus = "Active";
        } else if (radio_add_checkup_inactive.isSelected()) {
            checkupStatus = "Inactive";
        }        
        
        if (!Validator.validateName(checkupName, "Checkup name")) {
            return;
        }
        if (assessmentArray.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select at least one assessment.", "Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {            
            if (checkupObj.checkDuplicateCheckupName(null, checkupName)) {
                JOptionPane.showMessageDialog(null, "Checkup name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Checkup checkup = new Checkup(checkupId, checkupName, checkupDesc, checkupCategory, assessmentArray, checkupFee, checkupDuration, checkupStatus);
            FileManager.updateData(false, checkupId, checkup.getCheckupHeader(), checkup.getData(), FilePath.CHECKUP.get(), null, "Checkup created successfully!");
            add_checkup_dialog.dispose();
            
            //clear all input
            resetToDefaultSettings("checkup");
                        
            //reload table
            TableLoader checkupTableLoader = new TableLoader(FilePath.CHECKUP.get(), table_checkup_list);
            checkupTableLoader.loadDataToTable(null, 0, 1, 3, 5, 6, 7);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_save_add_checkupActionPerformed

    private void btn_back_add_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_add_checkupActionPerformed
        add_checkup_dialog.dispose();
        resetToDefaultSettings("checkup");
    }//GEN-LAST:event_btn_back_add_checkupActionPerformed

    private void btn_save_modify_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_modify_checkupActionPerformed
        String checkupName = tf_checkup_name1.getText();
        String checkupDesc = ta_checkup_desc1.getText();        
        String checkupCategory = String.valueOf(cb_checkup_category1.getSelectedItem());
        
        ArrayList<String> assessmentArray = new ArrayList<>();
        for (Component chkboxContainer : ass_grid1.getComponents()) {
            if (chkboxContainer instanceof JPanel checkboxPanel) {
                for (Component chkbox : checkboxPanel.getComponents()) {
                    if (chkbox instanceof JCheckBox checkBox && checkBox.isSelected()) {
                        assessmentArray.add(checkBox.getText());                        
                    }
                }                
            }
        }
        String checkupAssessment = String.join(", ", assessmentArray);
        String checkupFee = lb_checkup_fee1.getText();
        String checkupDuration = lb_checkup_duration1.getText();
        String checkupStatus = null;
        if (radio_modify_checkup_active.isSelected()) {
            checkupStatus = "Active";
        } else if (radio_modify_checkup_inactive.isSelected()) {
            checkupStatus = "Inactive";
        }
        
        String[] originalData = checkupObj.getData();
        String[] checkupData = {selectedCheckupId, checkupName, checkupDesc, 
            checkupCategory, checkupAssessment, checkupFee, checkupDuration, checkupStatus};
                
        //if data is not modified, don't save
        if (Arrays.equals(originalData, checkupData)) {
            return;
        }
        if (!Validator.validateName(checkupName, "Checkup name")) {
            return;
        }
        if (assessmentArray.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select at least one assessment.", "Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }        
        
        try {
            if (checkupObj.checkDuplicateCheckupName(selectedCheckupId, checkupName)) {
                JOptionPane.showMessageDialog(null, "Checkup name already exists.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            FileManager.updateData(true, selectedCheckupId, checkupObj.getCheckupHeader(), checkupData, FilePath.CHECKUP.get(), "Checkup updated successfully!", null);
            //checkupObj.updateCheckup(selectedCheckupId, checkupData);
            checkup_details_pane.setVisible(false);
            btn_save_modify_checkup.setVisible(false);
            btn_delete_checkup.setVisible(false);
            btn_cancel_modify_checkup.setVisible(false);
            
            //reload table
            TableLoader checkupTableLoader = new TableLoader(FilePath.CHECKUP.get(), table_checkup_list);
            checkupTableLoader.loadDataToTable(null, 0, 1, 3, 5, 6, 7);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        assessment_scrollpane.getVerticalScrollBar().setValue(0);
    }//GEN-LAST:event_btn_save_modify_checkupActionPerformed

    private void btn_back_leave_approval_departmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_back_leave_approval_departmentActionPerformed
        leave_approval_dialog.dispose();
    }//GEN-LAST:event_btn_back_leave_approval_departmentActionPerformed

    private void btn_save_leave_approvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_leave_approvalActionPerformed
        TitledBorder border = (TitledBorder) pn_request_details.getBorder();
        String applicantName = border.getTitle();
        String leaveType = lb_leave_type.getText();
        String requestDate = lb_request_date.getText();
        String leaveDesc = ta_leave_desc.getText();
        int days = Integer.parseInt(lb_days.getText());

        String requestStatus = null;
        if (radio_leave_approve.isSelected()) {
            requestStatus = "Approved";
        } else if (radio_add_checkup_inactive.isSelected()) {
            requestStatus = "Rejected";
        } else {
            return;
        }        
                
        try {
            ArrayList<String[]> requests = FileManager.readFile(FilePath.LEAVE_REQUEST.get());
            for (String[] request : requests) {
                if (request[0].equals(selectedRequestId)) {
                    request[6] = requestStatus;
                    
                    FileManager.updateData(true, selectedRequestId, leaveRequestObj.getRequestHeader(), request, FilePath.LEAVE_REQUEST.get(), "Request updated successfully!", null);                    
                    break;
                }
            }
            leave_approval_dialog.dispose();
            
            //reload table
            TableLoader leaveTableLoader = new TableLoader(FilePath.LEAVE_REQUEST.get(), table_leave_request_list);
            leaveTableLoader.loadDataToTable(null, 0, 1, 2, 3, 5, 6);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    
    }//GEN-LAST:event_btn_save_leave_approvalActionPerformed

    private void btn_toggle_revenueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_toggle_revenueActionPerformed
        ReportHandler.updateRevenueToggleColor(btn_toggle_revenue, btn_toggle_expenses);
        try {
            ReportHandler.revenueSummaryBarChart(pn_summary_chart, true);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_toggle_revenueActionPerformed

    private void btn_toggle_expensesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_toggle_expensesActionPerformed
        ReportHandler.updateRevenueToggleColor(btn_toggle_revenue, btn_toggle_expenses);
        try {
            ReportHandler.revenueSummaryBarChart(pn_summary_chart, false);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_toggle_expensesActionPerformed

    private void lb_left_arrowMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_left_arrowMouseClicked
        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
            ArrayList<String[]> dataList = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            
            ArrayList<String> doctorAssigned = new ArrayList<>();
            for (String[] doctor : doctors) {
                if (doctor[5].equals(currentManagerId)) {
                    doctorAssigned.add(doctor[1]);
                }
            }
            
            if (dataList.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No shift data found.", "No Data", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            LocalDate previousWeekStart = currentWeekStart.minusWeeks(1);
            
            while(true) {
                LocalDate previousWeekEnd = previousWeekStart.plusDays(6);
                boolean weekHasData = false;

                for (String[] row : dataList) {
                    String employee = row[4];
                    if (!doctorAssigned.contains(employee)) {
                        continue;
                    }
                    LocalDate scheduleDate = LocalDate.parse(row[6], dateFormatter);
                    if (!scheduleDate.isBefore(previousWeekStart) && !scheduleDate.isAfter(previousWeekEnd)) {
                        weekHasData = true;
                        break;
                    }
                }
                
                if (weekHasData) {
                    currentWeekStart = previousWeekStart;
                    currentWeekEnd = previousWeekEnd;
                    shiftRosterObj.loadCurrentWeek(currentWeekStart, currentWeekEnd, table_shift_roster, currentManagerId);
                    return;
                }
                previousWeekStart = previousWeekStart.minusWeeks(1);
                
                //if no more previosu week
                LocalDate earliestDate = LocalDate.parse(dataList.get(0)[6], dateFormatter);
                for (String[] row : dataList) {
                    LocalDate dateFound = LocalDate.parse(row[6], dateFormatter);
                    if (dateFound.isBefore(earliestDate)) {
                        earliestDate = dateFound;
                    }
                }
                if (previousWeekStart.isBefore(earliestDate.with(DayOfWeek.SUNDAY))) {
                    break;
                }
            }
            JOptionPane.showMessageDialog(null, "No shift data for the previous week.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_lb_left_arrowMouseClicked

    private void lb_right_arrowMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_right_arrowMouseClicked
        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, EEEE", Locale.ENGLISH);
            ArrayList<String[]> dataList = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            
            ArrayList<String> doctorAssigned = new ArrayList<>();
            for (String[] doctor : doctors) {
                if (doctor[5].equals(currentManagerId)) {
                    doctorAssigned.add(doctor[1]);
                }
            }
            
            if (dataList.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No shift data found.", null, JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            LocalDate nextWeekStart = currentWeekStart.plusWeeks(1);
            
            while(true) {
                LocalDate nextWeekEnd = nextWeekStart.plusDays(6);
                
                boolean weekHasData = false;

                for (String[] row : dataList) {
                    String employee = row[4];
                    if (!doctorAssigned.contains(employee)) {
                        continue;
                    }
                    LocalDate scheduleDate = LocalDate.parse(row[6], dateFormatter);
                    if (!scheduleDate.isBefore(nextWeekStart) && !scheduleDate.isAfter(nextWeekEnd)) {
                        weekHasData = true;
                        break;
                    }
                }
                
                if (weekHasData) {
                    currentWeekStart = nextWeekStart;
                    currentWeekEnd = nextWeekEnd;
                    shiftRosterObj.loadCurrentWeek(currentWeekStart, currentWeekEnd, table_shift_roster, currentManagerId);
                    return;
                }
                nextWeekStart = nextWeekStart.plusWeeks(1);
                LocalDate latestDate = LocalDate.parse(dataList.get(0)[6], dateFormatter);         
                for (String[] row : dataList) {
                    LocalDate scheduleDate = LocalDate.parse(row[6], dateFormatter);

                    if (scheduleDate.isAfter(latestDate)) {
                        latestDate = scheduleDate;
                    }
                }
                
                if (nextWeekStart.isAfter(latestDate.with(DayOfWeek.SUNDAY))) {
                    break;
                }
            }
            JOptionPane.showMessageDialog(null, "No shift data for next week.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_lb_right_arrowMouseClicked

    private void btn_save_modify_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_modify_shiftActionPerformed
        String shiftType = cb_shift_type1.getSelectedItem().toString();
        String workingHour = lb_working_hour1.getText();        
        String shiftDepartment = lb_modify_shift_department.getText();
        String shiftDoctorId = cb_modify_shift_doctor_assigned.getSelectedItem().toString().split("-")[0].trim();
        String shiftDoctorAssigned = cb_modify_shift_doctor_assigned.getSelectedItem().toString().split("-")[1].trim();
        String shiftScheduleDate = new SimpleDateFormat("dd/MM/yyyy, EEEE").format(spinner_shift_schedule_date1.getValue());
        
        String[] originalData = shiftRosterObj.getData();
        String[] shiftData = {selectedShiftId, shiftType, shiftDepartment, shiftDoctorId, shiftDoctorAssigned, workingHour, shiftScheduleDate};
        //if data is not modified, don't save
        if (Arrays.equals(originalData, shiftData)) {
            return;
        }
        if (shiftDoctorAssigned.equals("Select Doctor")) {
            JOptionPane.showMessageDialog(null, "Please select a doctor to continue.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
        }
        
        try {          
            if (shiftRosterObj.checkDuplicateShift(shiftData)) {
                JOptionPane.showMessageDialog(null, shiftDoctorAssigned + " is currently unavailable for this shift. Please select another time.", "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            FileManager.updateData(true, selectedShiftId, shiftRosterObj.getShiftHeader(), shiftData, FilePath.SHIFT_ROSTER.get(), "Shift updated successfully!", null);
            modify_shift_pane.setVisible(false);

            //reload table
            TableLoader shiftTableLoader = new TableLoader(FilePath.SHIFT_ROSTER.get(), table_shift_roster);
            shiftTableLoader.loadShiftToTable(currentWeekStart, currentWeekEnd, shiftRosterObj, false, currentManagerId);

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }  
    }//GEN-LAST:event_btn_save_modify_shiftActionPerformed
    
    private void cb_shift_type1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_shift_type1ActionPerformed
        if (cb_shift_type1.getSelectedItem().equals("Leave")) {
            lb_working_hour1.setText("-");
        } else if (cb_shift_type1.getSelectedItem().equals("Morning")) {
            lb_working_hour1.setText("06:00 – 14:00");
        } else if(cb_shift_type1.getSelectedItem().equals("Afternoon")) {
            lb_working_hour1.setText("14:00 – 22:00");
        } else {
            lb_working_hour1.setText("22:00 – 06:00");
        }
    }//GEN-LAST:event_cb_shift_type1ActionPerformed
    
    //combobox filter function
    private void cb_select_dpt_locationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_select_dpt_locationActionPerformed
        departmentFilter.setComboFilter(cb_select_dpt_location, departmentObj.getDptTableSorter(), "All Location", 3);
    }//GEN-LAST:event_cb_select_dpt_locationActionPerformed

    private void cb_checkup_dpt_categoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_checkup_dpt_categoryActionPerformed
        checkupFilter.setComboFilter(cb_checkup_dpt_category, checkupObj.getCheckupTableSorter(), "All Department", 2);
    }//GEN-LAST:event_cb_checkup_dpt_categoryActionPerformed

    private void cb_checkup_statusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_checkup_statusActionPerformed
        checkupFilter.setComboFilter(cb_checkup_status, checkupObj.getCheckupTableSorter(), "All Status", 5);
    }//GEN-LAST:event_cb_checkup_statusActionPerformed

    private void cb_ass_statusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_ass_statusActionPerformed
        assessmentFilter.setComboFilter(cb_ass_status, assessmentObj.getAssessmentTableSorter(), "All Status", 4);
    }//GEN-LAST:event_cb_ass_statusActionPerformed

    private void cb_leave_typeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_leave_typeActionPerformed
        leaveRequestFilter.setComboFilter(cb_leave_type, leaveRequestObj.getLeaveRequestTableSorter(), "All Leave Type", 2);
    }//GEN-LAST:event_cb_leave_typeActionPerformed

    private void cb_leave_request_statusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_leave_request_statusActionPerformed
        leaveRequestFilter.setComboFilter2(cb_leave_request_status, leaveRequestObj.getLeaveRequestTableSorter(), "All Status", 5);
    }//GEN-LAST:event_cb_leave_request_statusActionPerformed

    private void btn_edit_profileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_edit_profileActionPerformed
        setProfileEditMode(true);
    }//GEN-LAST:event_btn_edit_profileActionPerformed

    private void btn_save_profileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_profileActionPerformed
        String name = tf_profile_name.getText();
        String email = tf_profile_email.getText();
        String phoneNum = tf_profile_phone.getText();
        String biography = ta_biography.getText();
        
        try{
            MedicalManager.updateProfile(currentManagerId, name, email, phoneNum, biography);            
            displayProfile();
            
        }catch(IOException e){
            System.out.println("Error: " + e.getMessage());
        }       
        setProfileEditMode(false);
    }//GEN-LAST:event_btn_save_profileActionPerformed

    private void btn_cancel_profile_changeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_profile_changeActionPerformed
        setProfileEditMode(false);
    }//GEN-LAST:event_btn_cancel_profile_changeActionPerformed

    private void btn_change_passwordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_change_passwordActionPerformed
        change_password_dialog.pack();
        change_password_dialog.setLocationRelativeTo(profile);        
        change_password_dialog.setVisible(true);
    }//GEN-LAST:event_btn_change_passwordActionPerformed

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

    private void lb_old_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_old_pwd_iconMouseClicked
        pwdIconVisibility(tf_old_pwd, lb_old_pwd_icon);
    }//GEN-LAST:event_lb_old_pwd_iconMouseClicked

    private void lb_new_pwd_iconMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_new_pwd_iconMouseClicked
        pwdIconVisibility(tf_new_pwd, lb_new_pwd_icon);
    }//GEN-LAST:event_lb_new_pwd_iconMouseClicked

    private void btn_cancel_change_pwdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_change_pwdActionPerformed
        change_password_dialog.dispose();
        tf_old_pwd.setText("");
        tf_new_pwd.setText("");
    }//GEN-LAST:event_btn_cancel_change_pwdActionPerformed

    private void btn_save_change_pwdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_save_change_pwdActionPerformed
        String oldPassword = new String(tf_old_pwd.getPassword());
        String newPassword = new String(tf_new_pwd.getPassword());
        boolean changePassword = currentManager.changePassword(oldPassword, newPassword);
        if (!changePassword) {
            return;
        }
        try {
            ArrayList<String[]> managers = FileManager.readFile(FilePath.USER.get());
            for (String[] manager : managers) {
                if (manager[0].equals(currentManagerId)) {
                        manager[8] = currentManager.getPassword();
                        manager[11] = currentManager.getLastPwdChange();
                    FileManager.updateData(true, currentManagerId, MedicalManager.getUserHeader(), manager, FilePath.USER.get(), "Password changed successfully!", null);
                    break;
                }
            }
            change_password_dialog.dispose();
            displayProfile();
            
            tf_old_pwd.setText("");
            tf_new_pwd.setText("");
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        
    }//GEN-LAST:event_btn_save_change_pwdActionPerformed

    private void dpt_searchFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_dpt_searchFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_dpt_searchFocusGained

    private void btn_cancel_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_shiftActionPerformed
        modify_shift_pane.setVisible(false);
    }//GEN-LAST:event_btn_cancel_shiftActionPerformed

    private void btn_delete_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_delete_shiftActionPerformed
        try {
            ArrayList<String[]> shifts = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
            for (String[] shift : shifts) {
                if (shift[0].equals(selectedShiftId)) {
                    int deleteShift = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this shift?", "Delete Shift", JOptionPane.YES_NO_OPTION);
                    if (deleteShift == JOptionPane.YES_OPTION) {
                        modify_shift_pane.setVisible(false);
                        FileManager.deleteData(FilePath.SHIFT_ROSTER.get(), shiftRosterObj.getShiftHeader(), selectedShiftId, "Shift deleted successfully!");
                    } else {
                        return;
                    }
                    break;
                }
            }
            TableLoader shiftTableLoader = new TableLoader(FilePath.SHIFT_ROSTER.get(), table_shift_roster);
            shiftTableLoader.loadShiftToTable(currentWeekStart, currentWeekEnd, shiftRosterObj, true, currentManagerId);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_delete_shiftActionPerformed

    private void btn_delete_dptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_delete_dptActionPerformed
        try {
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            for (String[] department : departments) {
                if (department[0].equals(selectedDepartmentId)) {
                    int deleteDepartment = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete " + department[1] + "?", "Delete Department", JOptionPane.YES_NO_OPTION);
                    if (deleteDepartment == JOptionPane.YES_OPTION) {
                        modify_department_dialog.dispose();
                        FileManager.deleteData(FilePath.DEPARTMENT.get(), departmentObj.getDepartmentHeader(), selectedDepartmentId, "Department deleted successfully!");
                    } else {
                        return;
                    }
                    break;
                }
            }
            TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
            departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
    }//GEN-LAST:event_btn_delete_dptActionPerformed

    private void btn_delete_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_delete_checkupActionPerformed
        try {
            ArrayList<String[]> checkups = FileManager.readFile(FilePath.CHECKUP.get());
            for (String[] checkup : checkups) {
                if (checkup[0].equals(selectedCheckupId)) {
                    int deleteCheckup = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete " + checkup[1] + "?", "Delete Checkup", JOptionPane.YES_NO_OPTION);
                    if (deleteCheckup == JOptionPane.YES_OPTION) {
                        checkup_details_pane.setVisible(false);
                        FileManager.deleteData(FilePath.CHECKUP.get(), checkupObj.getCheckupHeader(), selectedCheckupId, "Checkup deleted successfully!");
                    } else {
                        return;
                    }
                    break;
                }
            }
            TableLoader checkupTableLoader = new TableLoader(FilePath.CHECKUP.get(), table_checkup_list);
            checkupTableLoader.loadDataToTable(null, 0, 1, 3, 5, 6, 7);
            
            assessment_scrollpane.getVerticalScrollBar().setValue(0);
            checkup_details_pane.setVisible(false);
            btn_save_modify_checkup.setVisible(false);
            btn_delete_checkup.setVisible(false);
            btn_cancel_modify_checkup.setVisible(false);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_delete_checkupActionPerformed

    private void btn_cancel_modify_checkupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_modify_checkupActionPerformed
        checkup_details_pane.setVisible(false);
        btn_save_modify_checkup.setVisible(false);
        btn_delete_checkup.setVisible(false);
        btn_cancel_modify_checkup.setVisible(false);
        assessment_scrollpane.getVerticalScrollBar().setValue(0);
    }//GEN-LAST:event_btn_cancel_modify_checkupActionPerformed

    private void btn_delete_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_delete_assessmentActionPerformed
        try {
            ArrayList<String[]> assessments = FileManager.readFile(FilePath.ASSESSMENT.get());
            for (String[] assessment : assessments) {
                if (assessment[0].equals(selectedCheckupId)) {
                    int deleteCheckup = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete " + assessment[1] + "?", "Delete Assessment", JOptionPane.YES_NO_OPTION);
                    if (deleteCheckup == JOptionPane.YES_OPTION) {
                        assessment_details_pane.setVisible(false);
                        FileManager.deleteData(FilePath.ASSESSMENT.get(), assessmentObj.getAssessmentHeader(), selectedAssessmentId, "Assessment deleted successfully!");
                    } else {
                        return;
                    }
                    break;
                }
            }
            TableLoader assessmentTableLoader = new TableLoader(FilePath.ASSESSMENT.get(), table_ass_list);
            assessmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5);
            
            assessment_scrollpane.getVerticalScrollBar().setValue(0);
            assessment_details_pane.setVisible(false);
            btn_save_modify_assessment.setVisible(false);
            btn_delete_assessment.setVisible(false);
            btn_cancel_modify_assessment.setVisible(false);
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_delete_assessmentActionPerformed

    private void btn_cancel_modify_assessmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_modify_assessmentActionPerformed
        assessment_details_pane.setVisible(false);
        btn_save_modify_assessment.setVisible(false);
        btn_delete_assessment.setVisible(false);
        btn_cancel_modify_assessment.setVisible(false);
        assessment_scrollpane.getVerticalScrollBar().setValue(0);
    }//GEN-LAST:event_btn_cancel_modify_assessmentActionPerformed

    private void btn_confirm_shift_exportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_confirm_shift_exportActionPerformed
        String department = String.valueOf(cb_export_shift_dpt.getSelectedItem());
        String doctor = String.valueOf(cb_export_shift_doctor.getSelectedItem());
        if (!doctor.equals("All Doctor")) {
            doctor = doctor.split(" - ")[1];
        }
        String shiftType = String.valueOf(cb_export_shift_type.getSelectedItem());
        LocalDate startDate = LocalDate.parse(new SimpleDateFormat("dd/MM/yyyy").format(spinner_export_shift_startdate.getValue()), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        LocalDate endDate = LocalDate.parse(new SimpleDateFormat("dd/MM/yyyy").format(spinner_export_shift_enddate.getValue()), DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        try {
            if (!Validator.validateStartEndDate(startDate, endDate)) {
                return;
            }
            
            ShiftExporter shiftExporter = new ShiftExporter("Shift Roster.pdf");
            if (!shiftExporter.hasData(currentManagerId, shiftType, doctor, department, startDate, endDate)) {
                JOptionPane.showMessageDialog(null, "No shift data found.", "Export Shift", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if(!shiftExporter.createPdf()) {
                return;
            };
            shiftExporter.exportShiftPdf(currentManagerId, shiftType, doctor, department, startDate, endDate);
            
            export_shift_dialog.dispose();
            resetToDefaultSettings("export_shift");
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_confirm_shift_exportActionPerformed

    private void btn_confirm_shift_cancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_confirm_shift_cancelActionPerformed
        export_shift_dialog.dispose();
        resetToDefaultSettings("export_shift");
    }//GEN-LAST:event_btn_confirm_shift_cancelActionPerformed

    private void cb_dpt_statusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_dpt_statusActionPerformed
        departmentFilter.setComboFilter2(cb_dpt_status, departmentObj.getDptTableSorter(), "All Status", 6);
    }//GEN-LAST:event_cb_dpt_statusActionPerformed

    private void lb_profile_picMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lb_profile_picMouseClicked
        lb_profile_pic.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!labelClickable) {                    
                    return;
                }
                
                JFileChooser fileChooser = new JFileChooser();
                FileNameExtensionFilter filter = new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png");
                fileChooser.setFileFilter(filter);

                int result = fileChooser.showOpenDialog(profile);

                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    try {
                        File profileFolder = new File("src/images/profilePic");
                        if (!profileFolder.exists()) {
                            profileFolder.mkdir();
                        }

                        String filename = selectedFile.getName();
                        String extension = filename.substring(filename.lastIndexOf("."));
                        File destination = new File(profileFolder, currentManagerId + extension);
                        Files.copy(selectedFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

                        ProfileHandler profileHandler = new ProfileHandler();
                        profileHandler.uploadProfilePic(destination.getAbsolutePath(), lb_profile_pic);
                        JOptionPane.showMessageDialog(null, "Profile picture uploaded successfully.");
                    } catch (Exception ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                }
            }
        });   
    }//GEN-LAST:event_lb_profile_picMouseClicked

    private void btn_export_shiftActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_export_shiftActionPerformed
        export_shift_dialog.pack();
        export_shift_dialog.setLocationRelativeTo(shift_roster);
        export_shift_dialog.setVisible(true);
    }//GEN-LAST:event_btn_export_shiftActionPerformed

    private void cb_transaction_typeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_transaction_typeActionPerformed
        transactionFilter.setComboFilter(cb_transaction_type, reportHandler.getTransactionTableSorter(), "All Type", 1);
    }//GEN-LAST:event_cb_transaction_typeActionPerformed

    private void btn_export_transactionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_export_transactionActionPerformed
        export_report_dialog.pack();
        export_report_dialog.setLocationRelativeTo(report);
        export_report_dialog.setVisible(true);
    }//GEN-LAST:event_btn_export_transactionActionPerformed

    private void btn_confirm_report_cancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_confirm_report_cancelActionPerformed
        export_report_dialog.dispose();
        resetToDefaultSettings("export_report");
    }//GEN-LAST:event_btn_confirm_report_cancelActionPerformed

    private void btn_confirm_report_exportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_confirm_report_exportActionPerformed
        ReportExporter reportExporter = new ReportExporter("Financial Report.pdf");
        try {
            if (!reportExporter.createPdf()) {
                return;
            };
            reportExporter.exportRevenueExpensesPdf(checkbox_transaction_records, checkbox_revenue_summary, 
                    checkbox_monthly_revenue_trend, pn_summary_chart, pn_monthly_revenue_trend_chart);
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        export_report_dialog.dispose();           
        resetToDefaultSettings("export_report");
    }//GEN-LAST:event_btn_confirm_report_exportActionPerformed

    private void btn_export_hospital_metricsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_export_hospital_metricsActionPerformed
        ReportExporter reportExporter = new ReportExporter("Hospital Metrics.pdf");
        try {
            if (!reportExporter.createPdf()) {
                return;
            };
            reportExporter.exportHospitalMetricsPdf(lb_today_patients, lb_today_appointment, pn_monthly_patient_visit_chart,
                    pn_rating_overview_chart, pn_appointment_status_chart, pn_doctor_performance_chart, pn_patient_distribution_chart);
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_export_hospital_metricsActionPerformed

    private void btn_add_department_doctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_add_department_doctorActionPerformed
        add_doctor_to_department_dialog.pack();
        add_doctor_to_department_dialog.setLocationRelativeTo(modify_department_dialog);   
        loadDoctorsToAddIntoDepartment();
        add_doctor_to_department_dialog.setVisible(true);
    }//GEN-LAST:event_btn_add_department_doctorActionPerformed

    private void btn_cancel_add_doctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cancel_add_doctorActionPerformed
        add_doctor_to_department_dialog.dispose();
    }//GEN-LAST:event_btn_cancel_add_doctorActionPerformed

    private void btn_confirm_add_doctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_confirm_add_doctorActionPerformed
        try {
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            String doctorId = "";
            for (Component component : pn_add_doctor_checkbox.getComponents()) {
                JCheckBox checkBox = (JCheckBox) component;
                if (checkBox.isSelected()) {
                    doctorId = (String) checkBox.getClientProperty("doctorId");
                    for (String[] doctor : doctors) {
                        if (doctor[0].equals(doctorId)) {
                            doctor[2] = selectedDepartmentId;
                            
                            FileManager.updateData(true, doctorId, Doctor.getDoctorHeader(), doctor, 
                                    FilePath.DOCTOR.get(), null, null);
                            break;
                        }
                    }
                }
            }
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            for (String[] department : departments) {
                if (department[0].equals(selectedDepartmentId)) {
                    int doctorCount = 0;
                    for (String[] doctor : doctors) {
                        if (doctor[2].equals(selectedDepartmentId) && doctor[5].equals(currentManagerId)) {
                            doctorCount++;
                        }
                    }
                    department[6] = String.valueOf(doctorCount);

                    lb_total_doctor.setText(String.valueOf(department[6]) + " Doctor(s)");
                    FileManager.updateData(true, selectedDepartmentId, departmentObj.getDepartmentHeader(), department, FilePath.DEPARTMENT.get(), "Doctor(s) successfully added to department.", null);
                    break;
                }
            }
            
            TableLoader dptDoctorTable = new TableLoader(FilePath.USER.get(), table_dpt_doctor_list);
            dptDoctorTable.loadDoctorToTable(selectedDepartmentId, currentManagerId, 0, 2, 6, 7);
            TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
            departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);
            departmentObj.filterDptDoctorComboBox(cb_HOD1, selectedDepartmentId, currentManagerId);
            add_doctor_to_department_dialog.dispose();
            loadDoctorsToAddIntoDepartment();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_confirm_add_doctorActionPerformed

    private void btn_remove_department_doctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_remove_department_doctorActionPerformed
        try {
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            int selectedDoctorRow = table_dpt_doctor_list.getSelectedRow();
            String selectedDoctorId = table_dpt_doctor_list.getValueAt(selectedDoctorRow, 0).toString();
            for (String[] doctor : doctors) {
                if (doctor[0].equals(selectedDoctorId)) {
                    doctor[2] = "-";                    
                    
                    FileManager.updateData(true, selectedDoctorId, Doctor.getDoctorHeader(), doctor, 
                            FilePath.DOCTOR.get(), doctor[1] + " successfully remove from " + departmentObj.getDptName(), null);
                    break;
                }
            }
            for (String[] department : departments) {
                if (department[0].equals(selectedDepartmentId)) {
                    department[6] = String.valueOf(Integer.parseInt(department[6]) - 1);
                    
                    lb_total_doctor.setText(String.valueOf(department[6]) + " Doctor(s)");
                    FileManager.updateData(true, selectedDepartmentId, departmentObj.getDepartmentHeader(), department, FilePath.DEPARTMENT.get(), null, null);
                    break;
                }
            }
            
            TableLoader dptDoctorTable = new TableLoader(FilePath.USER.get(), table_dpt_doctor_list);
            dptDoctorTable.loadDoctorToTable(selectedDepartmentId, currentManagerId, 0, 2, 6, 7);
            TableLoader departmentTableLoader = new TableLoader(FilePath.DEPARTMENT.get(), table_department_list);
            departmentTableLoader.loadDataToTable(null, 0, 1, 3, 4, 5, 6, 7);            
            btn_remove_department_doctor.setEnabled(false);
            departmentObj.filterDptDoctorComboBox(cb_HOD1, selectedDepartmentId, currentManagerId);
            loadDoctorsToAddIntoDepartment();
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn_remove_department_doctorActionPerformed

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
                new MedicalManagerFrame("MA001").setVisible(true);
            } catch (IOException ex) {
                System.getLogger(MedicalManagerFrame.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDialog add_assessment_dialog;
    private javax.swing.JDialog add_checkup_dialog;
    private javax.swing.JScrollPane add_checkup_scrollpane;
    private javax.swing.JDialog add_department_dialog;
    private javax.swing.JDialog add_doctor_to_department_dialog;
    private javax.swing.JPanel add_shift;
    private javax.swing.JDialog add_shift_dialog;
    private javax.swing.JPanel ass_grid;
    private javax.swing.JPanel ass_grid1;
    private javax.swing.JPanel assessment;
    private javax.swing.JScrollPane assessment_add_pane;
    private javax.swing.JTabbedPane assessment_container;
    private javax.swing.JPanel assessment_details;
    private javax.swing.JPanel assessment_details_pane;
    private javax.swing.JScrollPane assessment_scrollpane;
    private javax.swing.JTextField assessment_search;
    private javax.swing.ButtonGroup assessment_status;
    private javax.swing.JButton btn_add_department_doctor;
    private javax.swing.JButton btn_add_shift;
    private javax.swing.JButton btn_back_add_assessment;
    private javax.swing.JButton btn_back_add_checkup2;
    private javax.swing.JButton btn_back_add_dpt;
    private javax.swing.JButton btn_back_add_shift;
    private javax.swing.JButton btn_back_leave_approval;
    private javax.swing.JButton btn_back_modify_dpt;
    private javax.swing.JButton btn_cancel_add_doctor;
    private javax.swing.JButton btn_cancel_change_pwd;
    private javax.swing.JButton btn_cancel_modify_assessment;
    private javax.swing.JButton btn_cancel_modify_checkup;
    private javax.swing.JButton btn_cancel_profile_change;
    private javax.swing.JButton btn_cancel_shift;
    private javax.swing.JButton btn_change_password;
    private javax.swing.JButton btn_confirm_add_doctor;
    private javax.swing.JButton btn_confirm_report_cancel;
    private javax.swing.JButton btn_confirm_report_export;
    private javax.swing.JButton btn_confirm_shift_cancel;
    private javax.swing.JButton btn_confirm_shift_export;
    private javax.swing.JButton btn_create_assessment;
    private javax.swing.JButton btn_create_checkup;
    private javax.swing.JButton btn_create_dpt;
    private javax.swing.JButton btn_delete_assessment;
    private javax.swing.JButton btn_delete_checkup;
    private javax.swing.JButton btn_delete_dpt;
    private javax.swing.JButton btn_delete_shift;
    private javax.swing.JButton btn_edit_profile;
    private javax.swing.JButton btn_export_hospital_metrics;
    private javax.swing.JButton btn_export_shift;
    private javax.swing.JButton btn_export_transaction;
    private javax.swing.JButton btn_remove_department_doctor;
    private javax.swing.JButton btn_save_add_assessment;
    private javax.swing.JButton btn_save_add_checkup2;
    private javax.swing.JButton btn_save_add_dpt;
    private javax.swing.JButton btn_save_add_shift;
    private javax.swing.JButton btn_save_change_pwd;
    private javax.swing.JButton btn_save_leave_approval;
    private javax.swing.JButton btn_save_modify_assessment;
    private javax.swing.JButton btn_save_modify_checkup;
    private javax.swing.JButton btn_save_modify_dpt;
    private javax.swing.JButton btn_save_modify_shift;
    private javax.swing.JButton btn_save_profile;
    private javax.swing.JToggleButton btn_toggle_expenses;
    private javax.swing.JToggleButton btn_toggle_revenue;
    private javax.swing.JPanel card_layout_container;
    private javax.swing.JComboBox<String> cb_HOD1;
    private javax.swing.JComboBox<String> cb_add_shift_doctor_assigned;
    private javax.swing.JComboBox<String> cb_ass_status;
    private javax.swing.JComboBox<String> cb_checkup_category;
    private javax.swing.JComboBox<String> cb_checkup_category1;
    private javax.swing.JComboBox<String> cb_checkup_dpt_category;
    private javax.swing.JComboBox<String> cb_checkup_status;
    private javax.swing.JComboBox<String> cb_dpt_status;
    private javax.swing.JComboBox<String> cb_export_shift_doctor;
    private javax.swing.JComboBox<String> cb_export_shift_dpt;
    private javax.swing.JComboBox<String> cb_export_shift_type;
    private javax.swing.JComboBox<String> cb_leave_request_status;
    private javax.swing.JComboBox<String> cb_leave_type;
    private javax.swing.JComboBox<String> cb_location_block;
    private javax.swing.JComboBox<String> cb_location_block1;
    private javax.swing.JComboBox<String> cb_location_level;
    private javax.swing.JComboBox<String> cb_location_level1;
    private javax.swing.JComboBox<String> cb_modify_shift_doctor_assigned;
    private javax.swing.JComboBox<String> cb_select_dpt_location;
    private javax.swing.JComboBox<String> cb_shift_type;
    private javax.swing.JComboBox<String> cb_shift_type1;
    private javax.swing.JComboBox<String> cb_transaction_type;
    private javax.swing.JDialog change_password_dialog;
    private javax.swing.JCheckBox checkbox_monthly_revenue_trend;
    private javax.swing.JCheckBox checkbox_revenue_summary;
    private javax.swing.JCheckBox checkbox_transaction_records;
    private javax.swing.JScrollPane checkup_add_pane;
    private javax.swing.JScrollPane checkup_assessment_scrollpane;
    private javax.swing.JPanel checkup_details;
    private javax.swing.JPanel checkup_details_pane;
    private javax.swing.JTextField checkup_search;
    private javax.swing.ButtonGroup checkup_status;
    private javax.swing.JPanel department;
    private javax.swing.JPanel department_details;
    private javax.swing.JPanel department_details1;
    private javax.swing.JPanel department_overview;
    private javax.swing.ButtonGroup department_status;
    private javax.swing.JScrollPane dpt_base_pane;
    private javax.swing.JScrollPane dpt_modify_pane;
    private javax.swing.JLabel dpt_name_title;
    private javax.swing.JTextField dpt_search;
    private javax.swing.JDialog export_report_dialog;
    private javax.swing.JDialog export_shift_dialog;
    private javax.swing.JPanel hospital_metrics;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel106;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel110;
    private javax.swing.JLabel jLabel111;
    private javax.swing.JLabel jLabel112;
    private javax.swing.JLabel jLabel114;
    private javax.swing.JLabel jLabel115;
    private javax.swing.JLabel jLabel117;
    private javax.swing.JLabel jLabel119;
    private javax.swing.JLabel jLabel120;
    private javax.swing.JLabel jLabel121;
    private javax.swing.JLabel jLabel122;
    private javax.swing.JLabel jLabel124;
    private javax.swing.JLabel jLabel125;
    private javax.swing.JLabel jLabel126;
    private javax.swing.JLabel jLabel127;
    private javax.swing.JLabel jLabel129;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel132;
    private javax.swing.JLabel jLabel133;
    private javax.swing.JLabel jLabel134;
    private javax.swing.JLabel jLabel135;
    private javax.swing.JLabel jLabel136;
    private javax.swing.JLabel jLabel137;
    private javax.swing.JLabel jLabel138;
    private javax.swing.JLabel jLabel139;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel140;
    private javax.swing.JLabel jLabel141;
    private javax.swing.JLabel jLabel145;
    private javax.swing.JLabel jLabel146;
    private javax.swing.JLabel jLabel147;
    private javax.swing.JLabel jLabel149;
    private javax.swing.JLabel jLabel151;
    private javax.swing.JLabel jLabel157;
    private javax.swing.JLabel jLabel158;
    private javax.swing.JLabel jLabel159;
    private javax.swing.JLabel jLabel161;
    private javax.swing.JLabel jLabel162;
    private javax.swing.JLabel jLabel2;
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
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel50;
    private javax.swing.JPanel jPanel51;
    private javax.swing.JPanel jPanel52;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane17;
    private javax.swing.JScrollPane jScrollPane18;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JLabel lb_HMS;
    private javax.swing.JLabel lb_HOD1;
    private javax.swing.JLabel lb_add_doctor_department;
    private javax.swing.JLabel lb_add_shift_department;
    private javax.swing.JLabel lb_assessment;
    private javax.swing.JLabel lb_checkup_duration;
    private javax.swing.JLabel lb_checkup_duration1;
    private javax.swing.JLabel lb_checkup_fee;
    private javax.swing.JLabel lb_checkup_fee1;
    private javax.swing.JLabel lb_days;
    private javax.swing.JLabel lb_department;
    private javax.swing.JLabel lb_dpt_name;
    private javax.swing.JLabel lb_dpt_name1;
    private javax.swing.JLabel lb_dpt_name2;
    private javax.swing.JLabel lb_dpt_name3;
    private javax.swing.JLabel lb_dpt_name4;
    private javax.swing.JLabel lb_dpt_name5;
    private javax.swing.JLabel lb_dpt_total_doctor;
    private javax.swing.JLabel lb_expenses_to_date;
    private javax.swing.JLabel lb_leave_desc;
    private javax.swing.JLabel lb_leave_request;
    private javax.swing.JLabel lb_leave_type;
    private javax.swing.JLabel lb_left_arrow;
    private javax.swing.JLabel lb_location;
    private javax.swing.JLabel lb_location1;
    private javax.swing.JLabel lb_location2;
    private javax.swing.JLabel lb_location3;
    private javax.swing.JLabel lb_logout;
    private javax.swing.JLabel lb_modify_shift_department;
    private javax.swing.JLabel lb_name3;
    private javax.swing.JLabel lb_new_pwd_icon;
    private javax.swing.JLabel lb_num_doctor_managed;
    private javax.swing.JLabel lb_old_pwd_icon;
    private javax.swing.JLabel lb_operating_hours;
    private javax.swing.JLabel lb_operating_hours1;
    private javax.swing.JLabel lb_operating_hours2;
    private javax.swing.JLabel lb_profile;
    private javax.swing.JLabel lb_profile_acc_created;
    private javax.swing.JLabel lb_profile_acc_status;
    private javax.swing.JLabel lb_profile_dob;
    private javax.swing.JLabel lb_profile_emp_id;
    private javax.swing.JLabel lb_profile_gender;
    private javax.swing.JLabel lb_profile_last_login;
    private javax.swing.JLabel lb_profile_last_pwd_change;
    private javax.swing.JLabel lb_profile_pic;
    private javax.swing.JLabel lb_profile_role;
    private javax.swing.JLabel lb_qualifications;
    private javax.swing.JLabel lb_report;
    private javax.swing.JLabel lb_request_date;
    private javax.swing.JLabel lb_revenue_to_date;
    private javax.swing.JLabel lb_revenue_today;
    private javax.swing.JLabel lb_right_arrow;
    private javax.swing.JLabel lb_shift_roster;
    private javax.swing.JLabel lb_shift_week;
    private javax.swing.JLabel lb_status;
    private javax.swing.JLabel lb_to;
    private javax.swing.JLabel lb_to1;
    private javax.swing.JLabel lb_today_appointment;
    private javax.swing.JLabel lb_today_patients;
    private javax.swing.JLabel lb_total_doctor;
    private javax.swing.JLabel lb_total_dpt;
    private javax.swing.JLabel lb_total_patient;
    private javax.swing.JLabel lb_total_request;
    private javax.swing.JLabel lb_working_hour;
    private javax.swing.JLabel lb_working_hour1;
    private javax.swing.JDialog leave_approval_dialog;
    private javax.swing.ButtonGroup leave_approval_status;
    private javax.swing.JPanel leave_request;
    private javax.swing.JPanel leave_request_details;
    private javax.swing.JPanel leave_request_pane;
    private javax.swing.JScrollPane leave_request_scrollpane;
    private javax.swing.JLabel logo;
    private javax.swing.JPanel logo_panel;
    private javax.swing.JLabel logout_icon;
    private javax.swing.JPanel main_bg;
    private javax.swing.JDialog modify_department_dialog;
    private javax.swing.JPanel modify_shift_pane;
    private javax.swing.JPanel pn_add_doctor_checkbox;
    private javax.swing.JPanel pn_appointment_status_chart;
    private javax.swing.JPanel pn_doctor_performance_chart;
    private javax.swing.JPanel pn_dpt_details;
    private javax.swing.JPanel pn_dpt_details1;
    private javax.swing.JPanel pn_monthly_patient_visit_chart;
    private javax.swing.JPanel pn_monthly_revenue_trend_chart;
    private javax.swing.JPanel pn_patient_distribution_chart;
    private javax.swing.JPanel pn_rating_overview_chart;
    private javax.swing.JPanel pn_request_details;
    private javax.swing.JPanel pn_request_status_chart;
    private javax.swing.JPanel pn_request_type_chart;
    private javax.swing.JPanel pn_summary_chart;
    private javax.swing.JPanel profile;
    private javax.swing.JScrollPane profile_scrollpane;
    private javax.swing.JRadioButton radio_add_checkup_active;
    private javax.swing.JRadioButton radio_add_checkup_inactive;
    private javax.swing.JRadioButton radio_ass_status_active;
    private javax.swing.JRadioButton radio_ass_status_active1;
    private javax.swing.JRadioButton radio_ass_status_inactive;
    private javax.swing.JRadioButton radio_ass_status_inactive1;
    private javax.swing.JRadioButton radio_dpt_active;
    private javax.swing.JRadioButton radio_dpt_active1;
    private javax.swing.JRadioButton radio_dpt_inactive;
    private javax.swing.JRadioButton radio_dpt_inactive1;
    private javax.swing.JRadioButton radio_leave_approve;
    private javax.swing.JRadioButton radio_leave_reject;
    private javax.swing.JRadioButton radio_modify_checkup_active;
    private javax.swing.JRadioButton radio_modify_checkup_inactive;
    private javax.swing.JPanel report;
    private javax.swing.JTabbedPane report_container;
    private javax.swing.JScrollPane report_scrollpane;
    private javax.swing.ButtonGroup revenue_summary_toggle;
    private javax.swing.JPanel shift_roster;
    private javax.swing.JTextField shift_search;
    private javax.swing.JScrollPane shift_table_container1;
    private javax.swing.JPanel side_nav;
    private javax.swing.JSpinner spinner_ass_duration;
    private javax.swing.JSpinner spinner_ass_duration1;
    private javax.swing.JSpinner spinner_ass_fee;
    private javax.swing.JSpinner spinner_ass_fee1;
    private javax.swing.JSpinner spinner_end_hour;
    private javax.swing.JSpinner spinner_end_hour1;
    private javax.swing.JSpinner spinner_export_shift_enddate;
    private javax.swing.JSpinner spinner_export_shift_startdate;
    private javax.swing.JSpinner spinner_shift_schedule_date;
    private javax.swing.JSpinner spinner_shift_schedule_date1;
    private javax.swing.JSpinner spinner_start_hour;
    private javax.swing.JSpinner spinner_start_hour1;
    private javax.swing.JTextArea ta_ass_desc;
    private javax.swing.JTextArea ta_ass_desc1;
    private javax.swing.JTextArea ta_biography;
    private javax.swing.JTextArea ta_checkup_desc;
    private javax.swing.JTextArea ta_checkup_desc1;
    private javax.swing.JTextArea ta_dpt_desc;
    private javax.swing.JTextArea ta_dpt_desc1;
    private javax.swing.JTextArea ta_leave_desc;
    private javax.swing.JPanel tab_assessment;
    private javax.swing.JPanel tab_checkup;
    private javax.swing.JTable table_ass_list;
    private javax.swing.JScrollPane table_ass_scrollpane;
    private javax.swing.JTable table_checkup_list;
    private javax.swing.JScrollPane table_checkup_scrollpane;
    private javax.swing.JTable table_department_list;
    private javax.swing.JTable table_dpt_doctor_list;
    private javax.swing.JScrollPane table_dpt_list_scrollpane;
    private javax.swing.JTable table_leave_request_list;
    private javax.swing.JScrollPane table_leave_scrollpane;
    private javax.swing.JTable table_shift_roster;
    private javax.swing.JScrollPane table_shift_roster_scrollpane;
    private javax.swing.JTable table_transaction_list;
    private javax.swing.JTextField tf_ass_name;
    private javax.swing.JTextField tf_ass_name1;
    private javax.swing.JTextField tf_checkup_name;
    private javax.swing.JTextField tf_checkup_name1;
    private javax.swing.JTextField tf_dpt_name;
    private javax.swing.JTextField tf_dpt_name1;
    private javax.swing.JPasswordField tf_new_pwd;
    private javax.swing.JPasswordField tf_old_pwd;
    private javax.swing.JTextField tf_profile_email;
    private javax.swing.JTextField tf_profile_name;
    private javax.swing.JTextField tf_profile_phone;
    private javax.swing.JPanel total_departmnet;
    private javax.swing.JPanel total_doctor;
    private javax.swing.JPanel total_patient;
    private javax.swing.JPanel transaction;
    // End of variables declaration//GEN-END:variables
}
