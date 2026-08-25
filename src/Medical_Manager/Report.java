/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.awt.Color;
import javax.swing.JToggleButton;

/**
 *
 * @author user
 */
public class Report {
    
    //update background color of revenue toggle button
    public static void updateRevenueToggleColor(JToggleButton monthly_button, JToggleButton yearly_button) {
        if (monthly_button.isSelected()) {
            monthly_button.setOpaque(true);
            monthly_button.setForeground(Color.white);
            
            yearly_button.setOpaque(false);
            yearly_button.setForeground(Color.black);
            
        } else if (yearly_button.isSelected()) {
            monthly_button.setOpaque(false);
            monthly_button.setForeground(Color.black);
            
            yearly_button.setOpaque(true);
            yearly_button.setForeground(Color.white);
        }
    }
}
