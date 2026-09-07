/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JPanel;
import model.FilePath;

import org.jfree.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

/**
 *
 * @author user
 */
public class CreateChart {
    public static void leaveRequestStatusPieChart(JPanel pn_request_status_chart) {
        try {
            ArrayList<String[]> data = FileManager.readFile(FilePath.LEAVE_REQUEST.get());

            int approve = 0;
            int reject = 0;
            int pending = 0;

            for (String[] row : data) {
                if (row[6].equals("Approved")) {
                    approve ++;
                } else if (row[6].equals("Rejected")) {
                    reject ++;
                } else if (row[6].equals("Pending")) {
                    pending ++;
                }
            }

            // Create dataset
            DefaultPieDataset dataset = new DefaultPieDataset();
            dataset.setValue("Approved", approve);
            dataset.setValue("Rejected", reject);
            dataset.setValue("Pending", pending);

            // Create chart
            JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, false, false); // title, dataset, legend, tooltips, url

            //Customize chart
            PiePlot pieplot = (PiePlot) chart.getPlot();
            pieplot.setBackgroundPaint(Color.WHITE); //set background color, default grey
            pieplot.setShadowPaint(null); //remove shadow
            pieplot.setOutlineVisible(false); //remove border
            
            //customize slices color
            pieplot.setSectionPaint("Approved", new Color(76, 175, 80));
            pieplot.setSectionPaint("Rejected", new Color(244, 67, 54));
            pieplot.setSectionPaint("Pending", new Color(244, 67, 54));

            pieplot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 14)); //set label font
            pieplot.setLabelBackgroundPaint(null); //make label background transparent
            pieplot.setLabelOutlinePaint(null); //remove label border
            pieplot.setLabelShadowPaint(null); //remove label shadow
            pieplot.setLabelGenerator(new StandardPieSectionLabelGenerator("{1} {0}")); //show number inside each slice
            
            // Display chart
            ChartPanel chartPanel = new ChartPanel(chart);

            pn_request_status_chart.removeAll();
            pn_request_status_chart.setLayout(new BorderLayout());
            pn_request_status_chart.add(chartPanel, BorderLayout.CENTER);
            pn_request_status_chart.revalidate();
            pn_request_status_chart.repaint();

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
