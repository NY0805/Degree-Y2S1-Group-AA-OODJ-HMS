/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import util.SearchFunction;

/**
 *
 * @author user
 */
public class Assessment {
    private String id, assessmentName, assessmentDesc, assessmentStatus;
    private double assessmentFee;
    private int assessmentDuration;
    private JTable assessmentTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> assessmentTableSorter;    
    private static final String[] headers = {"Assessment ID", "Assessment Name", "Description", "Assessment Fee (RM)", 
        "Assessment Duration (minutes)", "Status"};
    
    //constructor    
    public Assessment(String id, String assName, String assDesc, double assFee, int assDuration, String assStatus) {
        this.id = id;
        this.assessmentName = assName;
        this.assessmentDesc = assDesc;
        this.assessmentStatus = assStatus;
        this.assessmentFee = assFee;
        this.assessmentDuration = assDuration;
    }
    
    public Assessment(JTable assessmentTable) {
        this.assessmentTable = assessmentTable;
        
        this.model = (DefaultTableModel) assessmentTable.getModel();
        this.assessmentTableSorter = new TableRowSorter<>(model);
        assessmentTable.setRowSorter(assessmentTableSorter);
    }
    
    //getter
    public String[] getAssessmentHeader() {
        return headers;
    }
    
    public JTable getAssessmentTable() {
        return assessmentTable;
    }
    
    public TableRowSorter<DefaultTableModel> getAssessmentTableSorter() {
        return assessmentTableSorter;
    }
    
    public String getAssId() {
        return id;
    }
    
    public String getAssName() {
        return assessmentName;
    }
    
    public String getAssDesc() {
        return assessmentDesc;
    }
    
    public String getAssStatus() {
        return assessmentStatus;
    }
    
    public double getAssFee() {
        return assessmentFee;
    }
    
    public int getAssDuration() {
        return assessmentDuration;
    }
    
    public String[] getData() {
        return new String[] {this.getAssId(), this.getAssName(), this.getAssDesc(), 
            String.format("%.2f", this.getAssFee()), String.valueOf(this.getAssDuration()), this.getAssStatus()};
    }
    
    //setter
    public void setOriginalData(String[] data) {
        if (data != null) {
             this.id = data[0];
             this.assessmentName = data[1];
             this.assessmentDesc =  data[2];
             this.assessmentFee = Double.parseDouble(data[3]);
             this.assessmentDuration = Integer.parseInt(data[4]);
             this.assessmentStatus = data[5];
        }
    }
    
    //methods
    public String selectTableRowToDisplay(JTextField tfAssName, JTextArea taAssDesc, JSpinner spinnerAssFee, JSpinner spinnerAssDuration, 
            JRadioButton radioAssStatusActive,JRadioButton radioAssStatusInactive) {
        
        try {
            SearchFunction selectedAssessment = new SearchFunction(FilePath.ASSESSMENT.get(), assessmentTable);
            String[] assessment = selectedAssessment.searchTableDataById();

            if (assessment != null) {
                setOriginalData(assessment);

                tfAssName.setText(getAssName());
                taAssDesc.setText(getAssDesc());
                spinnerAssFee.setValue(getAssFee());
                spinnerAssDuration.setValue(getAssDuration());
                if (getAssStatus().equals("Active")) {
                    radioAssStatusActive.setSelected(true);
                } else {
                    radioAssStatusInactive.setSelected(true);
                }
            }            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        return getAssId();
    }
}
