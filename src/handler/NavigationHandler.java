/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;

/**
 *
 * @author user
 */
public class NavigationHandler {
    public static void activeLabel(JLabel selectedLabel, JLabel ...labelList) {
        for (JLabel label : labelList) {
            label.setOpaque(false);
            label.setFont(label.getFont().deriveFont(Font.PLAIN));
        }

        selectedLabel.setOpaque(true);
        selectedLabel.setBackground(new Color(60,109,156));
        selectedLabel.setFont(selectedLabel.getFont().deriveFont(Font.BOLD));       
    }
}
