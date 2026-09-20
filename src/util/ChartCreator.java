/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Paint;
import java.text.DecimalFormat;
import javax.swing.JPanel;

import org.jfree.chart.*;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 *
 * @author user
 */
public class ChartCreator {
    
    //pie chart
    public static void createChart(JPanel panel, String[] labels, int[] valuesForEachSlice, Color[] colorForSlices, String displayStyle) {
        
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
        pieplot.setLabelGenerator(new StandardPieSectionLabelGenerator(displayStyle)); //show number inside each slice - "{1} {0}" / "{1}"

        //display chart
        ChartPanel chartPanel = new ChartPanel(chart);
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
    
    //bar chart
    public static void createChart(JPanel panel, String title, String xAxisLabel, String yAxisLabel,
            String[] categories, int[] intForEachCategory, double[] doubleForEachCategory, Color[] colors, Dimension chartSize) {
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < categories.length; i++) {
            if (intForEachCategory != null) {
                dataset.addValue(intForEachCategory[i], "", categories[i]); //"" is the legend
            }
            if (doubleForEachCategory != null) {
                dataset.addValue(doubleForEachCategory[i], "", categories[i]);
            }
        }

        JFreeChart chart = ChartFactory.createBarChart(title, xAxisLabel, yAxisLabel, dataset, PlotOrientation.VERTICAL, false, false, false);

        //chart settings
        CategoryPlot barplot = chart.getCategoryPlot();
        barplot.setBackgroundPaint(Color.WHITE);
        barplot.setOutlineVisible(false);
        barplot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        barplot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        barplot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        
        //set y-axis into integer only
        if (xAxisLabel.equals("Appointment Status") || xAxisLabel.equals("Request Type") || xAxisLabel.equals("Departments")) {
            NumberAxis yAxis = (NumberAxis) barplot.getRangeAxis();
            yAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        }
        
        if (xAxisLabel.equals("Income Category") || xAxisLabel.equals("Expenses Category")) {    
            //set y axis max. value based on txt, and set the stepsize to 100
            NumberAxis yAxis = (NumberAxis) barplot.getRangeAxis();            
            double max = 0;
            for (double value : doubleForEachCategory) {
                if (value > max) {
                    max = value;
                }
            }
            double upper = Math.ceil(max / 100) * 100;
            yAxis.setRange(0, upper);
            yAxis.setTickUnit(new NumberTickUnit(100));
            
            //tilt  the category labels to fully seen
            CategoryAxis xAxis = (CategoryAxis) barplot.getDomainAxis();
            xAxis.setCategoryLabelPositions(
                CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 4) //6 = 30°, 4 = 45°, 3 = 60°
            );
        }
        
        if (xAxisLabel.equals("Departments")) {
            CategoryAxis xAxis = (CategoryAxis) barplot.getDomainAxis();
            xAxis.setCategoryLabelPositions(
                CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 4) //6 = 30°, 4 = 45°, 3 = 60°
            );
        }
        
        //customize bars
        BarRenderer renderer = new BarRenderer() {
            @Override
            public Paint getItemPaint(int row, int column) {
                //return colors[column];
                return colors[column % colors.length];
            }
        };
        
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setMaximumBarWidth(0.15); //width of bar
        renderer.setShadowVisible(false); //remove shadow
        barplot.setRenderer(renderer);

        //display chart
        ChartPanel chartPanel = new ChartPanel(chart);   
        if (chartSize != null) {
            chartPanel.setPreferredSize(chartSize);
        }
        
        panel.removeAll();
        panel.setLayout(new BorderLayout());        
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.doLayout();
        panel.revalidate();
        panel.repaint();
    }
    
    //grouped bar chart
    public static void createChart(JPanel panel, String title, String xAxisLabel, String yAxisLabel, 
            String[] categories, double[][] values, String[] seriesName, Color[] colors, Dimension chartSize) {
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < seriesName.length; i++) {
            for (int j = 0; j < categories.length; j++) {
                dataset.addValue(values[i][j], seriesName[i], categories[j]);
            }
        }
        
        JFreeChart chart = ChartFactory.createBarChart(title, xAxisLabel, yAxisLabel, dataset, PlotOrientation.HORIZONTAL, true, false, false);
        
        CategoryPlot barplot = chart.getCategoryPlot();
        barplot.setBackgroundPaint(Color.WHITE);
        barplot.setOutlineVisible(false);
        barplot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        barplot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        barplot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        
        //set x-axis as percentage
        NumberAxis xAxis = (NumberAxis) barplot.getRangeAxis();
        xAxis.setRange(0, 100);
        xAxis.setTickUnit(new NumberTickUnit(10));
        xAxis.setNumberFormatOverride(new DecimalFormat("0'%'"));
        
        BarRenderer renderer = new BarRenderer();
        for (int i = 0; i < colors.length; i++) {
            renderer.setSeriesPaint(i, colors[i]);
        }        
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setMaximumBarWidth(0.15); //width of bar
        renderer.setShadowVisible(false); //remove shadow
        barplot.setRenderer(renderer);

        //display chart
        ChartPanel chartPanel = new ChartPanel(chart);   
        if (chartSize != null) {
            chartPanel.setPreferredSize(chartSize);
        }
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.doLayout();
        panel.revalidate();
        panel.repaint();
    }
    
    //line chart
    public static void createChart(JPanel panel, String title, String xAxisLabel, 
            String yAxisLabel, String[] xValues, int[] yValueWithoutLegend, double[][] yValuesWithLegend, String[] seriesName, Dimension chartSize) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        if (yValueWithoutLegend != null) {
            for (int i = 0; i < xValues.length; i++) {
                dataset.addValue(yValueWithoutLegend[i], "", xValues[i]);
            }
        }
        if (yValuesWithLegend != null && seriesName != null) {
            for (int i = 0; i < seriesName.length; i++) {
                for (int j  =0; j < xValues.length; j++) {
                    dataset.addValue(yValuesWithLegend[i][j], seriesName[i], xValues[j]);
                }
            }
        }
        
        boolean hasSeries = yValuesWithLegend != null && seriesName != null;
        JFreeChart chart = ChartFactory.createLineChart(title, xAxisLabel, yAxisLabel, dataset, PlotOrientation.VERTICAL, hasSeries, false, false);
        CategoryPlot plot = chart.getCategoryPlot();

        if (xAxisLabel.equals("Months")) {
            NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
            yAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        }
        
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        plot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        
        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        
        Color[] colors = {
            new Color(0x1565C0),  // Deep Blue
            new Color(0xEF6C00),  // Deep Orange
            new Color(0x2E7D32),  // Deep Green
            new Color(0x6A1B9A),  // Deep Purple
            new Color(0x00838F)   // Dark Cyan
        };
        
        if (yValueWithoutLegend != null) {
            renderer.setSeriesPaint(0, colors[0]);
            renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        }
        if  (yValuesWithLegend != null && seriesName != null) {
            for (int i = 0; i < seriesName.length; i++) {
                renderer.setSeriesPaint(i, colors[i % colors.length]);  //set line color, 0 means first series
                renderer.setSeriesStroke(i, new BasicStroke(2.5f));     //set line thickness
            }
        }
        
        renderer.setDefaultShapesVisible(false);   //don't show points
        plot.setRenderer(renderer);

        ChartPanel chartPanel = new ChartPanel(chart);
        if (chartSize != null) {
            chartPanel.setPreferredSize(chartSize);
        }
        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
}
