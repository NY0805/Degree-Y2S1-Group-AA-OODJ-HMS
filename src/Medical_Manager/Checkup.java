/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.awt.Component;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class Checkup {
    private String id, checkupName, checkupDesc, checkupCategory, checkupStatus;
    private double checkupFee;
    private int checkupDuration;
    private ArrayList<String> checkupAssessment;
    private JPanel panel;
    private JLabel labelFee, labelDuration;
    private JTable checkupTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> checkupTableSorter;    
    private static final String[] headers = {"Checkup ID", "Checkup Name", "Description", "Checkup Category", 
        "Assessment(s)", "Checkup Fee (RM)", "Checkup Duration (minutes)", "Status"};
    //private String checkupFile = FilePath.CHECKUP.get();
    private String[] originalData;
    
    //constructor
//    public Checkup() {
//        this.id = "CH000";
//        this.checkupName = null;
//        this.checkupDesc = null;
//        this.checkupCategory = null;
//        this.checkupStatus = null;
//        this.checkupAssessment = new ArrayList<>();
//    }
    
    public Checkup(String id, String checkupName, String checkupDesc, String checkupCategory, ArrayList<String> checkupAssessment, 
            double checkupFee, int checkupDuration, String checkupStatus) {
        this.id = id;
        this.checkupName = checkupName;
        this.checkupDesc = checkupDesc;
        this.checkupCategory = checkupCategory;
        this.checkupStatus = checkupStatus;
        this.checkupAssessment = checkupAssessment;
        this.checkupFee = checkupFee;
        this.checkupDuration = checkupDuration;
    }
    
    public Checkup(JPanel panel, JLabel label, JLabel duration) {
        this.panel = panel;
        this.labelFee = label;
        this.labelDuration = duration;
    }
    
    public Checkup(JTable checkupTable) {
        this.checkupTable = checkupTable;
        
        this.model = (DefaultTableModel) checkupTable.getModel();
        this.checkupTableSorter = new TableRowSorter<>(model);
        checkupTable.setRowSorter(checkupTableSorter);
    }
    
    //getter
    public String[] getCheckupHeader() {
        return headers;
    }
    
    public JTable getcheckupTable() {
        return checkupTable;
    }
    
    public TableRowSorter<DefaultTableModel> getCheckupTableSorter() {
        return checkupTableSorter;
    }
    
    public String getCheckupId() {
        return id;
    }
    
    public String getCheckupName() {
        return checkupName;
    }
    
    public String getCheckupDesc() {
        return checkupDesc;
    }
    
    public String getCheckupCategory() {
        return checkupCategory;
    }
    
    public String getcheckupStatus() {
        return checkupStatus;
    }
    
    public double getCheckupFee() {
        return checkupFee;
    }
    
    public int getCheckupDuration() {
        return checkupDuration;
    }
    
    public ArrayList<String> getCheckupAssessment() {
        return checkupAssessment;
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
    public String[] checkupArrayList() {
        return new String[] {
            id,
            checkupName,
            checkupDesc,
            checkupCategory,
            String.join(", ", checkupAssessment),
            String.valueOf(checkupFee),
            String.valueOf(checkupDuration),
            checkupStatus
        };
    }
    
//    public void createCheckup(String id, String[] checkupData) throws IOException {   
//        FileManager.updateData(false, id, headers, checkupData, FilePath.CHECKUP.get(), null, "Checkup created successfully!");        
//    }
//    
//    public void updateCheckup(String id, String[] checkupData) throws IOException {
//        FileManager.updateData(true, id, headers, checkupData, checkupFile, "Checkup updated successfully!", null);    
//    }
    
    public void retrieveAssessment() throws IOException {
        panel.removeAll();
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.ASSESSMENT.get());

        for (String[] assessment : dataList) {
            if ("Active".equals(assessment[5])) {
                double fee = Double.parseDouble(assessment[3]);
                int duration = Integer.parseInt(assessment[4]);
                
                JCheckBox assCheckbox = new JCheckBox(assessment[1]);
                assCheckbox.setFont(assCheckbox.getFont().deriveFont(14f));
                assCheckbox.putClientProperty("fee", fee);
                assCheckbox.putClientProperty("duration", duration);
                //can use addActionListener also. Item listener add action when state changed, action listener add action when clicked
                assCheckbox.addItemListener(e -> calculateTotalFeeTotalDuration()); 
                
                JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                checkboxPanel.setOpaque(false);
                checkboxPanel.add(assCheckbox);
                
                panel.add(checkboxPanel);
            }
        }
        panel.repaint();
        panel.revalidate();
    }
    
    public void calculateTotalFeeTotalDuration() {
        double totalFee = 0.0;
        int totalDuration = 0;
        
        for (Component chkboxContainer : panel.getComponents()) {
            if (chkboxContainer instanceof JPanel checkboxPanel) {
                for (Component chkbox : checkboxPanel.getComponents()) {
                    if (chkbox instanceof JCheckBox checkBox && checkBox.isSelected()) {
                        double fee = (Double) checkBox.getClientProperty("fee");
                        int duration = (Integer) checkBox.getClientProperty("duration");
                        
                        totalFee += fee;
                        totalDuration += duration;
                    }
                }                
            }
        }            
        labelFee.setText(String.format("%.2f", totalFee));
        labelDuration.setText(String.valueOf(totalDuration));
    }
       
    public void filterCheckupComboBox(JComboBox cb_department, JComboBox cb_status, boolean isEdit) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.DEPARTMENT.get());

        cb_department.removeAllItems();
        cb_status.removeAllItems();
        
        if(!isEdit) {
            cb_department.addItem("All Department"); //default  selection           
        }        
        for (String[] row : dataList) {
            cb_department.addItem(row[1]);
        }
        cb_status.addItem("All Status"); //default  selection 
        cb_status.addItem("Active");
        cb_status.addItem("Inactive");
    }
    
    public boolean checkDuplicateCheckupName(String checkupId, String checkupName) throws IOException {
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.CHECKUP.get());

        for (String[] row : dataList) {
            if (checkupId != null && row[0].equals(checkupId)) {
                continue;
            }
            if (row[1].equalsIgnoreCase(checkupName)) {
                return true;
            }
        }

        return false;
    }
}
