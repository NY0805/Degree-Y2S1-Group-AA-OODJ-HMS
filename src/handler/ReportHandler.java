/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import static util.CreateChart.createBarChart;
import util.FileManager;

/**
 *
 * @author user
 */
public class ReportHandler {
    
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;
    private TableRowSorter<DefaultTableModel> transactionTableSorter;
    
    public ReportHandler(JTable transactionTable) {
        this.transactionTable = transactionTable;
    }
    
    public TableRowSorter<DefaultTableModel> getTransactionTableSorter() {
        this.transactionTableModel = (DefaultTableModel) transactionTable.getModel();
        this.transactionTableSorter = new TableRowSorter<>(transactionTableModel);
        transactionTable.setRowSorter(transactionTableSorter);
        
        return transactionTableSorter;
    }
    
    //update background color of revenue toggle button
    public static void updateRevenueToggleColor(JToggleButton monthly_button, JToggleButton yearly_button) {
        if (monthly_button.isSelected()) {
            monthly_button.setBackground(new Color(31,78,121));
            monthly_button.setOpaque(true);
            monthly_button.setForeground(Color.white);
            
            yearly_button.setOpaque(false);
            yearly_button.setForeground(Color.black);
            
        } else if (yearly_button.isSelected()) {
            monthly_button.setOpaque(false);
            monthly_button.setForeground(Color.black);
            
            yearly_button.setOpaque(true);
            yearly_button.setForeground(Color.white);
            yearly_button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        }
    }
    
        //update revenue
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

    
    //appointment status chart
    public static void appointmentStatusBarChart(JPanel pn_appointment_status_chart) {
        try {
            ArrayList<String[]> data = FileManager.readFile(FilePath.APPOINTMENT.get());
            
            int completed = 0;
            int pending = 0;
            int cancelled = 0;
            
            for(String[] row : data) {
                if (row[5].equals("Completed")) {
                    completed ++;

                } else if (row[5].equals("Pending")) {
                    pending ++;

                } else if (row[5].equals("Cancelled")) {
                    cancelled ++;

                }
            }
            
            createBarChart(
                    pn_appointment_status_chart,
                    null,
                    "Appointment Status",
                    "Number of Patients",
                    new String[]{"Completed", "Pending", "Cancelled"},
                    new int[]{completed, pending, cancelled},
                    new Color[]{new Color(0x6bcb9f), new Color(0xe88b9c), new Color(0xa99be8)}
            );
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    //rating overview
    public static void ratingOverviewBarChart(JPanel pn_rating_overview_chart) {
        try {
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
            
            createBarChart(
                    pn_rating_overview_chart,
                    null,
                    "Rating",
                    "Number of Patients",
                    new String[]{"1 star", "2 star", "3 star", "4 star", "5 star"},
                    new int[]{rating1, rating2, rating3, rating4, rating5},
                    new Color[]{new Color(0xb8a4d9), new Color(0x9b8afb), new Color(0x7c83fd), new Color(0x5b8def), new Color(0x3f72e5)}
            );
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
