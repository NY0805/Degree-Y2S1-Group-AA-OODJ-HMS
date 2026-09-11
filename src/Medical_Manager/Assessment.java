/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;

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
    //private String assessmentFile = FilePath.ASSESSMENT.get();
    private String[] originalData;
    
    //constructor
//    public Assessment() {
//        this.id = "AS000";
//        this.assessmentName = null;
//        this.assessmentDesc = null;
//        this.assessmentStatus = null;
//        this.assessmentFee = 0.00;
//        this.assessmentDuration = 0;
//    }
    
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
    
    public String[] getOriginalData() {
        if (originalData == null) {
            return null;
        }
        return originalData.clone();
    }
    
    //setter
    public void setOriginalData(String[] data) {
        if (data == null) {
            originalData = null;
        } else {
             originalData = data.clone();
        }
    }
    
    //methods
    public String[] assessmentArrayList() {
        return new String[] {
            id,
            assessmentName,
            assessmentDesc,
            String.valueOf(assessmentFee),
            String.valueOf(assessmentDuration),
            assessmentStatus
        };
    }
    
//    public void createAssessment(String id, String[] assessmentData) throws IOException {        
//        FileManager.updateData(false, id, headers, assessmentData, assessmentFile, null, "Assessment created successfully!");        
//    }
//    
//    public void updateAssessment(String id, String[] assessmentData) throws IOException {
//        FileManager.updateData(true, id, headers, assessmentData, assessmentFile, "Assessment updated successfully!", null);    
//    }
    
    public void filterAssComboBox(JComboBox cb_assessment) throws IOException {

        cb_assessment.removeAllItems();

        cb_assessment.addItem("All Status"); //default  selection
        cb_assessment.addItem("Active");
        cb_assessment.addItem("Inactive");
    }
    
    public boolean checkDuplicateAssName(String assId, String assName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.ASSESSMENT.get());

        for (String[] row : dataList) {
            if (assId != null && row[0].equals(assId)) {
                continue;
            }
            if (row[1].equalsIgnoreCase(assName)) {
                    return true;
            }
        }

        return false;
    }
}
