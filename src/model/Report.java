/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import util.ChartCreator;
import java.awt.Color;
import java.awt.Dimension;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet; 
import java.util.TreeSet;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class Report {
    
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;
    private TableRowSorter<DefaultTableModel> transactionTableSorter;
    
    public Report(JTable transactionTable) {
        this.transactionTable = transactionTable;
        
        this.transactionTableModel = (DefaultTableModel) transactionTable.getModel();
        this.transactionTableSorter = new TableRowSorter<>(transactionTableModel);
        transactionTable.setRowSorter(transactionTableSorter);
    }
    
    public TableRowSorter<DefaultTableModel> getTransactionTableSorter() {       
        return transactionTableSorter;
    }
    
    //TRANSACTION TAB
    //update background color of revenue toggle button
    public static void updateRevenueToggleColor(JToggleButton income_button, JToggleButton expenses_button) {
        if (income_button.isSelected()) {
            income_button.setBackground(new Color(31,78,121));
            income_button.setOpaque(true);
            income_button.setForeground(Color.white);
            
            expenses_button.setOpaque(false);
            expenses_button.setForeground(Color.black);
            
        } else if (expenses_button.isSelected()) {
            income_button.setOpaque(false);
            income_button.setForeground(Color.black);
            
            expenses_button.setOpaque(true);
            expenses_button.setForeground(Color.white);
            expenses_button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        }
    }
    
    //update revenue card
    public static void updateRevenue(JLabel revenueToDate, JLabel revenueToday, JLabel expensesToDate) throws IOException {
        ArrayList<String[]> transactions = FileManager.readFile(FilePath.FINANCE.get());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
        
        double valueRevenueToDate = 0;
        double valueRevenueToday = 0;
        double valueExpensesToDate = 0;
        for (String[] transaction : transactions) {
            if (transaction[1].equals("Expense")) {
                valueExpensesToDate += Double.parseDouble(transaction[4]);
                
            } else if (transaction[1].equals("Income")) {
                if (LocalDate.parse(transaction[5], formatter).isEqual(LocalDate.now())) {
                    valueRevenueToday += Double.parseDouble(transaction[4]);
                }
                valueRevenueToDate += Double.parseDouble(transaction[4]);
            }
        }
        revenueToDate.setText("RM " + String.valueOf(String.format("%.2f", valueRevenueToDate)));
        revenueToday.setText("RM " + String.valueOf(String.format("%.2f", valueRevenueToday)));
        expensesToDate.setText("RM " + String.valueOf(String.format("%.2f", valueExpensesToDate)));
    }
    
    //revenue summary chart
    public static void revenueSummaryBarChart(JPanel pn_summary_chart, boolean isRevenue) throws IOException {
        ArrayList<String[]> data = FileManager.readFile(FilePath.FINANCE.get());
        
        double consultationFee = 0;
        double medicationFee = 0;
        double insuranceClaim = 0;
        double donation = 0;
        double otherIncome = 0;
        
        double staffSalary = 0;
        double medicationSupply = 0;
        double assetPurchase = 0;
        double equipmentMaintenance = 0;
        double utilities = 0;
        double otherExpenses = 0;
        
        for (String[] row : data) {
            String category = row[2].toLowerCase();
            if (row[1].equals("Income")) {
                switch(category) {
                    case "consultation fee" -> consultationFee += Double.parseDouble(row[4]);
                    case "medication fee" -> medicationFee += Double.parseDouble(row[4]);
                    case "insurance claims" -> insuranceClaim += Double.parseDouble(row[4]);
                    case "donation" -> donation += Double.parseDouble(row[4]);
                    case "other income" -> otherIncome += Double.parseDouble(row[4]);
                }
            }
            if (row[1].equals("Expense")) {
                switch(category) {
                    case "staff salary" -> staffSalary += Double.parseDouble(row[4]);
                    case "medication supply" -> medicationSupply += Double.parseDouble(row[4]);
                    case "asset purchase" -> assetPurchase += Double.parseDouble(row[4]);
                    case "equipment maintenance" -> equipmentMaintenance += Double.parseDouble(row[4]);
                    case "utilities" -> utilities += Double.parseDouble(row[4]);
                    case "other expense" -> otherExpenses += Double.parseDouble(row[4]);
                }
            }
        }
        
        String title = "";
        String[] categories = null;
        double[] values = null;
        Color[] colors = null;

        if (isRevenue) {
            title = "Income Category";
            categories = new String[]{"Consultation Fee", "Medication Fee", "Insurance Claims", "Donation", "Other Income"};

            values = new double[]{consultationFee, medicationFee, insuranceClaim, donation, otherIncome};
            colors = new Color[] {new Color(0x46b39c), new Color(0xffc154), new Color(0xec6b56), new Color(0x5b9bd5), new Color(0x9966cc)};
        } else {
            title = "Expenses Category";
            categories = new String[]{"Staff Salary", "Medication Supply", "Asset Purchase", "Equipment Maintenance", "Utilities", "Other Expenses"};

            values = new double[]{staffSalary, medicationSupply, assetPurchase, equipmentMaintenance, utilities, otherExpenses};
            colors = new Color[] {new Color(0x2a9d8f), new Color(0xe76f51), new Color(0xe9c46a), new Color(0x264653), new Color(0xf4a261), new Color(0x8ab17d)};
        }
        
        ChartCreator.createChart(pn_summary_chart, null, title, "Amount (RM)", categories, null, values, colors, new Dimension(711, 350));
    }
    
    //monthly revenue trend chart
    public static void monthlyRevenueTrendLineChart(JPanel pn_monthly_revenue_trend_chart) throws IOException {
        ArrayList<String[]> data = FileManager.readFile(FilePath.FINANCE.get());
        TreeSet<Integer> years = new TreeSet<>();
        
        for (String[] row : data) {
            if (row[1].equals("Income")) {
                String date = row[5];
                double amount = Double.parseDouble(row[4]);
                LocalDate formattedDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                years.add(formattedDate.getYear());
            }
        }
        
        //just select the latest 3 years to display
        while (years.size() > 3) {
            years.pollFirst();  //pollFirst() remove the smallest year until it left only 3 years
        }
        
        String[] seriesName = new String[years.size()];
        int index = 0;
        for (Integer year : years) {
            seriesName[index] = String.valueOf(year);
            index++;
        }
        
        double[][] monthlyRevenue = new double[years.size()][12];
        for(String[] row : data) {
            if (row[1].equals("Income")) {
                String date = row[5];
                double amount = Double.parseDouble(row[4]);
                LocalDate formattedDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                int year = formattedDate.getYear();
                int month = formattedDate.getMonthValue();
                
                for (int i = 0; i < seriesName.length; i++) {
                    if (year == Integer.parseInt(seriesName[i])) {
                        monthlyRevenue[i][month - 1] += amount;
                    }
                }
            }
        }
        
        ChartCreator.createChart(
            pn_monthly_revenue_trend_chart, 
            null, 
            "Months", 
            "Amount (RM)", 
            new String[] {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Noc", "Dec"}, 
            null,
            monthlyRevenue,
            seriesName,
            new Dimension(711, 275)
        );
    }
    
    
    //HOSPITAL METRICS TAB
    //appointment status chart
    public static void appointmentStatusBarChart(JPanel pn_appointment_status_chart) throws IOException {
        ArrayList<String[]> data = FileManager.readFile(FilePath.APPOINTMENT.get());
            
        int completed = 0;
        int pending = 0;
        int cancelled = 0;

        for(String[] row : data) {
            if (row[6].equals("Completed")) {
                completed ++;

            } else if (row[6].equals("Pending")) {
                pending ++;

            } else if (row[6].equals("Cancelled")) {
                cancelled ++;

            }
        }

        ChartCreator.createChart(
            pn_appointment_status_chart,
            null,
            "Appointment Status",
            "Number of Patients",
            new String[]{"Completed", "Pending", "Cancelled"},
            new int[]{completed, pending, cancelled},
            null,
            new Color[]{new Color(0x6bcb9f), new Color(0xe88b9c), new Color(0xa99be8)},
            null
        );
    }
    
    //rating overview
    public static void ratingOverviewPieChart(JPanel pn_rating_overview_chart) throws IOException {
        ArrayList<String[]> data = FileManager.readFile(FilePath.FEEDBACK.get());

        int rating1 = 0;
        int rating2 = 0;
        int rating3 = 0;
        int rating4 = 0;
        int rating5 = 0;

        for(String[] row : data) {
            if (row[5].equals("1")) {
                rating1 ++;
            } else if (row[5].equals("2")) {
                rating2 ++;
            } else if (row[5].equals("3")) {
                rating3 ++;
            } else if (row[5].equals("4")) {
                rating4 ++;
            } else if (row[5].equals("5")) {
                rating5 ++;
            }
        }

        ChartCreator.createChart(
                pn_rating_overview_chart, 
                new String[]{"1 star", "2 star", "3 star", "4 star", "5 star"},
                new int[]{rating1, rating2, rating3, rating4, rating5},
                new Color[]{new Color(0xb8a4d9), new Color(0x9b8afb), new Color(0x7c83fd), new Color(0x5b8def), new Color(0x3f72e5)},
                "{1}"
        );
    }
    
    //doctor performance
    public static void doctorPerformanceBarChart(JPanel pn_doctor_performance_chart, String currentManagerId) throws IOException {
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> history = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        ArrayList<String[]> feedbacks = FileManager.readFile(FilePath.FEEDBACK.get());
        ArrayList<String[]> attendances = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        ArrayList<String[]> doctorManaged = new ArrayList<>();
        ArrayList<String[]> patients = new ArrayList<>();
        
        for (String[] user : users) {
            if (user[1].equals("Patient")) {
                patients.add(user);
            }
        }
        for (String[] doctor : doctors) {
            if (doctor[5].equals(currentManagerId) && !doctor[2].equals("-")) {
                doctorManaged.add(doctor);
            }
        }
        
        double[] patientsSeenPercentage = new double[doctorManaged.size()];
        double[] avgRatingPercentage = new double[doctorManaged.size()];
        double[] avgAttendancePercentage = new double[doctorManaged.size()];
        String[] doctorNames = new String[doctorManaged.size()];

        for (int i = 0; i < doctorManaged.size(); i++) {
            String[] doctor = doctorManaged.get(i);
            String doctorId = doctor[0];
            String doctorName = doctor[1];
            doctorNames[i] = doctorId + " - " + doctorName;
            
            //PATIENT SEEN
            ArrayList<String> patientSeen = new ArrayList<>();
            for (String[] his : history) {
                String patientId = his[2];
                String historyDoctorId = his[1];
                if (historyDoctorId.equals(doctorId)) {
                    if (!patientSeen.contains(patientId)) {
                        patientSeen.add(patientId);
                    }
                }
            }            
            double patientSeenPercentage = 0;
            if (!patients.isEmpty()) {
                patientSeenPercentage = ((double)patientSeen.size() / patients.size()) * 100;
            }
            patientsSeenPercentage[i] = patientSeenPercentage;
            
            //AVERAGE RATING
            int ratingCount = 0;
            double totalRating = 0;
            for (String[] feedback : feedbacks) {
                if (feedback[4].equals(doctorId)) {
                    totalRating += Double.parseDouble(feedback[5]);
                    ratingCount++;
                }
            }
            double ratingPercentage = 0;
            if (ratingCount > 0) {
                double avgRating = totalRating / ratingCount;
                ratingPercentage = (avgRating / 5.0) * 100;
            }
            avgRatingPercentage[i] = ratingPercentage;
            
            
            //AVERAGE ATTENDANCE
            double totalShift = 0;
            int totalAttendance = 0;
            for (String[] attendance : attendances) {
                if (attendance[3].equals(doctorId)) {
                    totalShift++;
                    if (!attendance[1].equals("Leave")) {
                        totalAttendance++;
                    }
                }
            }
            double attendancePercentage = 0;
            if (totalShift > 0) {
                attendancePercentage = (totalAttendance / totalShift) * 100;
            }            
            avgAttendancePercentage[i] = attendancePercentage;
        }
        
        double[][] performance = {patientsSeenPercentage, avgRatingPercentage, avgAttendancePercentage};
        String[] seriesNames = {"Patients Seen", "Average Rating", "Average Attendance"};
        Color[] colors = {new Color(0x76A5AF), new Color(0x8E7DBE), new Color(0xE6A57E)};
        
        ChartCreator.createChart(
            pn_doctor_performance_chart, 
            null, 
            "Doctor", 
            "Percentage (%)", 
            doctorNames, 
            performance, 
            seriesNames, 
            colors, 
            new Dimension(708, 260));
    }
    
    //monthly patient visit
    public static void monthlyPatientVisitLineChart(JPanel pn_monthly_patient_visit_chart) throws IOException {
        ArrayList<String[]> data = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        
        int[] monthlyVisit = new int[12];
        for(String[] row : data) {
            LocalDate date = LocalDate.parse(row[3].split(" ")[0], DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            if (date.getYear() == LocalDate.now().getYear()) {
                int month = date.getMonthValue();
                monthlyVisit[month - 1]++;
            }
        }
        
        ChartCreator.createChart(
            pn_monthly_patient_visit_chart, 
            null, 
            "Months", 
            "Patient Count", 
            new String[] {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"}, 
            monthlyVisit,
            (double[][]) null,  //casting to avoid ambiguous
            (String[])null,
            new Dimension(708, 234)
        );
    }
    
    //patient distribution
    public static void patientDistributionBarChart(JPanel pn_patient_distribution_chart) throws IOException {
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String[]> medicalHistory = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        
        String[] departmentNames = new String[departments.size()];
        int[] patientCount = new int[departments.size()];
        
        //get all department names
        for (int i = 0; i < departments.size(); i++) {
            departmentNames[i] = departments.get(i)[1];
        }
        
        for (int i = 0; i < departments.size(); i++) {
            HashSet<String> patients = new HashSet<>();
            for(String[] history : medicalHistory) {
                for (String[] doctor : doctors) {
                    if (doctor[0].equals(history[1]) && doctor[2].equals(departments.get(i)[0])) {
                        patients.add(history[2]);
                        break;
                    }
                }
            }
            patientCount[i] = patients.size();
        }

        ChartCreator.createChart(
            pn_patient_distribution_chart,
            null,
            "Departments",
            "Number of Patients",
            departmentNames,
            patientCount,
            null,
            new Color[]{new Color(0x3F7D5A), new Color(0x76558F), new Color(0xB55454), new Color(0x2F6690), new Color(0xC77B30)},
            new Dimension(708, 270)
        );
    }
    
    public void updateInfo(JLabel lbTodayPatient, JLabel lbTodayAppointment) {
        try {
            //update today's patient - Hospital Metrics
            ArrayList<String[]> medicalHistory = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
            int patient = 0;
            for (String[] history : medicalHistory) {
                if (history[3].equals(LocalDate.now().toString())) {                
                    patient += 1;
                }
            }
            lbTodayPatient.setText(String.valueOf(patient));

            //update today's appointments - Hospital Metrics
            ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
            int todayAppointments = 0;
            for (String[] appointment : appointments) {            
                if (appointment[1].equals(String.valueOf(LocalDate.now()))) {
                    todayAppointments += 1;
                }
            }
            lbTodayAppointment.setText(String.valueOf(todayAppointments));
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
