/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import javax.swing.JPanel;

import org.jfree.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 *
 * @author user
 */
public class CreateChart {
    
    public static void createPieChart(JPanel panel, String[] labels, int[] valuesForEachSlice, Color[] colorForSlices) {
        
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (int i = 0; i < labels.length; i++) {
            dataset.setValue(labels[i], valuesForEachSlice[i]);
        }

        JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, false, false); // title, dataset, legend, tooltips, url
        PiePlot pieplot = (PiePlot) chart.getPlot();

        //chart settings
        pieplot.setBackgroundPaint(Color.WHITE); //set background color, default grey
        pieplot.setShadowPaint(null); //remove shadow
        pieplot.setOutlineVisible(false); //remove border

        //customize slices
        for (int i = 0; i < labels.length; i++) {
            pieplot.setSectionPaint(labels[i], colorForSlices[i]);
        }

        //customize label
        pieplot.setLabelFont(new Font("Segoe UI", Font.BOLD, 12)); //set label font
        pieplot.setLabelBackgroundPaint(null); //make label background transparent
        pieplot.setLabelOutlinePaint(null); //remove label border
        pieplot.setLabelShadowPaint(null); //remove label shadow
        pieplot.setLabelGenerator(new StandardPieSectionLabelGenerator("{1} {0}")); //show number inside each slice

        //display chart
        ChartPanel chartPanel = new ChartPanel(chart);
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
    
    public static void createBarChart(JPanel panel, String title, String xAxisLabel, String yAxisLabel,
            String[] categories, int[] valuesForEachCategory, Color[] colors) {
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < categories.length; i++) {
            dataset.addValue(valuesForEachCategory[i], "", categories[i]); //"" is the legend
        }

        JFreeChart chart = ChartFactory.createBarChart(
                title, xAxisLabel, yAxisLabel, dataset, PlotOrientation.VERTICAL, false, false, false);

        //chart settings
        CategoryPlot barplot = chart.getCategoryPlot();
        barplot.setBackgroundPaint(Color.WHITE);
        barplot.setOutlineVisible(false);
        barplot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        barplot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        barplot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        
        //set y-axis into integer only
        if (xAxisLabel.equals("Appointment Status") || xAxisLabel.equals("Request Type") || xAxisLabel.equals("Rating")) {
            NumberAxis yAxis = (NumberAxis) barplot.getRangeAxis();
            yAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        }

        //customize bars
        BarRenderer renderer = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int column) {
                return colors[column];
            }
        };
        
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setMaximumBarWidth(0.15); //width of bar
        renderer.setShadowVisible(false); //remove shadow
        barplot.setRenderer(renderer);

        //display chart
        ChartPanel chartPanel = new ChartPanel(chart);
//        chartPanel.setMinimumDrawWidth(0);
//        chartPanel.setMinimumDrawHeight(0);
//        chartPanel.setMaximumDrawWidth(Integer.MAX_VALUE);
//        chartPanel.setMaximumDrawHeight(Integer.MAX_VALUE);
//        chartPanel.setPreferredSize(new Dimension(0, 0));
//        chartPanel.setMinimumSize(new Dimension(0, 0));
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
    
}
