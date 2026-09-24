/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.awt.Component;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import util.FileManager;
import util.SearchFunction;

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
    
    //constructor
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
    
    public Checkup(JPanel panel, JLabel fee, JLabel duration) {
        this.panel = panel;
        this.labelFee = fee;
        this.labelDuration = duration;
    }
    
    public Checkup(JTable checkupTable) {
        this.checkupTable = checkupTable;
        
        this.model = (DefaultTableModel) checkupTable.getModel();
        this.checkupTableSorter = new TableRowSorter<>(model);
        checkupTable.setRowSorter(checkupTableSorter);
    }
    
    public Checkup(){
        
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
    
    public static ArrayList<String> getAssessmentFromCheckBox(JPanel gridPanel) {
        ArrayList<String> assessmentArray = new ArrayList<>();
        for (Component chkboxContainer : gridPanel.getComponents()) {
            if (chkboxContainer instanceof JPanel checkboxPanel) {
                for (Component chkbox : checkboxPanel.getComponents()) {
                    if (chkbox instanceof JCheckBox checkBox && checkBox.isSelected()) {
                        assessmentArray.add(checkBox.getText());                        
                    }
                }                
            }
        }
        return assessmentArray;
    }
    
    public String[] getData() {
        return new String[] {this.getCheckupId(), this.getCheckupName(), this.getCheckupDesc(), 
            this.getCheckupCategory(), String.join(", ", this.checkupAssessment), String.format("%.2f", this.checkupFee), 
            String.valueOf(this.checkupDuration), this.getcheckupStatus()};
    }
    
    //setter
    public void setOriginalData(String[] data) {
        if (data != null) {
             this.id = data[0];
             this.checkupName = data[1];
             this.checkupDesc =  data[2];
             this.checkupCategory = data[3];
             this.checkupAssessment = new ArrayList<>(Arrays.asList(data[4].split(", ")));
             this.checkupFee = Double.parseDouble(data[5]);
             this.checkupDuration = Integer.parseInt(data[6]);
             this.checkupStatus = data[7];
        }
    }
    
    private void setPanel(JPanel panel) {
        this.panel = panel;
    }
    
    private void setLabelFee(JLabel fee) {
        this.labelFee = fee;
    }
    
    private void setLabelDuration(JLabel duration) {
        this.labelDuration = duration;
    }
    
    //methods
    public boolean retrieveAssessment() throws IOException {
        panel.removeAll();
        ArrayList<String[]> dataList = FileManager.readFile(FilePath.ASSESSMENT.get());

        if (dataList.size() == 0) {
            return false;
        }
        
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
        return true;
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

    public ArrayList<Checkup> getActiveCheckups() throws IOException{
        ArrayList<String[]> records = FileManager.readFile(FilePath.CHECKUP.get());
        ArrayList<Checkup> activeCheckups = new ArrayList<>();
        
        for(String[] record : records){
            if(record.length < 8 || !record[7].equals("Active")){
                continue;
            }
            
            try{
                ArrayList<String> assessments = new ArrayList<>(Arrays.asList(record[4].split(",\\s*")));
                Checkup checkup = new Checkup(
                        record[0],
                        record[1],
                        record[2],
                        record[3],
                        assessments,
                        Double.parseDouble(record[5]),
                        Integer.parseInt(record[6]),
                        record[7]
                );
                
                activeCheckups.add(checkup);
            }catch(NumberFormatException e){
                
            }
        }
        
        return activeCheckups;
    }
    
    public Checkup getCheckupById(String checkupId) throws IOException{
        ArrayList<String[]> records = FileManager.readFile(FilePath.CHECKUP.get());

        for(String[] record : records){
            if(record.length < 8){
                continue;
            }

            if(!record[0].equals(checkupId)){
                continue;
            }

            try{
                ArrayList<String> assessments = new ArrayList<>(Arrays.asList(record[4].split(",\\s*")));

                return new Checkup(
                        record[0],
                        record[1],
                        record[2],
                        record[3],
                        assessments,
                        Double.parseDouble(record[5]),
                        Integer.parseInt(record[6]),
                        record[7]
                );
                
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    public String selectTableRowToDisplay(JPanel assGrid, JLabel lbFee, JLabel lbDuration, JTextField tfCheckupName, JTextArea taCheckupDesc, 
            JComboBox cbCheckupCategory, JRadioButton radioCheckupActive, JRadioButton radioCheckupInactive) {
        
        try {
            SearchFunction selectedCheckup = new SearchFunction(FilePath.CHECKUP.get(), checkupTable);
            String[] checkup = selectedCheckup.searchTableDataById();

            if (checkup != null) {
                setOriginalData(checkup);

                tfCheckupName.setText(getCheckupName());
                taCheckupDesc.setText(getCheckupDesc());
                cbCheckupCategory.setSelectedItem(getCheckupCategory());
                
                setPanel(assGrid);
                setLabelFee(lbFee);
                setLabelDuration(lbDuration);
                retrieveAssessment();

                ArrayList<String> selectedAssessments = getCheckupAssessment();
                for (Component chkboxContainer : assGrid.getComponents()) {
                    if (chkboxContainer instanceof JPanel checkboxPanel) {
                        for (Component chkbox : checkboxPanel.getComponents()) {
                            if (chkbox instanceof JCheckBox checkBox) {
                                for (String selected : selectedAssessments) {
                                    if (checkBox.getText().equals(selected)) {
                                        checkBox.setSelected(true);
                                        break; //once the matching name is found, stop searching for that checkbox
                                    }
                                }
                            }
                        }
                    }
                }
                if (getcheckupStatus().equals("Active")) {
                    radioCheckupActive.setSelected(true);
                } else {
                    radioCheckupInactive.setSelected(true);
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return getCheckupId();
    }
}
