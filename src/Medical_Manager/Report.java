/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import model.FilePath;
import static util.CreateChart.createBarChart;
import util.FileManager;

/**
 *
 * @author user
 */
public class Report {
    
    //update background color of revenue toggle button
    public static void updateRevenueToggleColor(JToggleButton monthly_button, JToggleButton yearly_button) {
        if (monthly_button.isSelected()) {
            
//            monthly_button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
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
//            yearly_button.setBackground(new Color(31,78,121));
        }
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
}
