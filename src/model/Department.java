/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import java.io.IOException;
import java.util.ArrayList;
import java.util.TreeSet;
import javax.swing.JButton;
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
import model.FilePath;
import util.FileManager;
import util.SearchFunction;

public class Department {
    private String id, departmentName, departmentDesc, headOfDepartment, location, departmentStatus;
    private int totalDoctors;
    private static final String[] headers = {"Department ID", "Department Name", "Description", "H.O.D", "Location", "No. of Doctors", "Status"};
    private JTable departmentTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> dptTableSorter;
    
    //constructor
    public Department(String id, String dptName, String dptDesc, String HOD, String location, String dptStatus) {
        this.id = id;
        this.departmentName = dptName;
        this.departmentDesc = dptDesc;
        this.headOfDepartment = HOD;
        this.location = location;
        this.totalDoctors = 0;
        this.departmentStatus = dptStatus;
    }
    
    public Department(JTable departmentTable) {
        this.departmentTable = departmentTable;
        
        this.model = (DefaultTableModel) departmentTable.getModel();
        this.dptTableSorter = new TableRowSorter<>(model);
        departmentTable.setRowSorter(dptTableSorter);
    }
    
    //getter
    public String[] getDepartmentHeader() {
        return headers;
    }  
    
    public String getDptId() {
        return id;
    }
    
    public String getDptName() {
        return departmentName;
    }
    
    public String getDptDesc() {
        return departmentDesc;
    }
    
    public String getHOD() {
        return headOfDepartment;
    }
    
    public String getLocation() {
        return location;
    }
    
    public String getdptStatus() {
        return departmentStatus;
    }
    
    public int getTotalDoctor() {
        return totalDoctors;
    }
    
    public ArrayList<String[]> getDoctorsWithoutDepartement(String currentManagerId) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> users = FileManager.readFile(FilePath.USER.get());
        ArrayList<String[]> assignments = FileManager.readFile(FilePath.ASSIGNMENT.get());
        ArrayList<String[]> doctors = new ArrayList<>();
        
        for(String[] assign : assignments) {
            for (String[] doctor : doctorList) {
                if (assign[1].equals(doctor[0]) && assign[2].equals(currentManagerId) && doctor[5].equals(currentManagerId)) {
                    for (String[] user : users ) {
                        if (doctor[0].equals(user[0]) && !user[9].equals("Inactive") && doctor[2].equals("-")) {
                            doctors.add(doctor);
                            break;
                        }
                    }
                }
                
            }
        }
            
        return doctors;
    }
    
    public String[] getData() {
        return new String[] {this.getDptId(), this.getDptName(), this.getDptDesc(), this.getHOD(), 
            this.getLocation(), String.valueOf(this.getTotalDoctor()), this.getdptStatus()};
    }
    
    public JTable getDepartmentTable() {
        return departmentTable;
    }
    
    public TableRowSorter<DefaultTableModel> getDptTableSorter() {
        return dptTableSorter;
    }
    
    public static String getDepartmentNamebyId(String deptID){
        try{
            ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
            
            for(String[] row : departments){
                if (row[0].equals(deptID)){
                    return row[1];
                }
            }
        }catch(IOException e){
            e.printStackTrace();
        }
        return "Department not found.";
    }
    
    //setter
    public void setTotalDoctor(int totalDoctor) {
        this.totalDoctors = totalDoctor;
    }
    
    public void setOriginalData(String[] data) {
        if (data != null) {
             this.id = data[0];
             this.departmentName = data[1];
             this.departmentDesc =  data[2];
             this.headOfDepartment = data[3];
             this.location = data[4];
             this.totalDoctors = Integer.parseInt(data[5]);
             this.departmentStatus = data[6];
        }
    }

    //methods
    public void dptOverviewComboBox(JComboBox combobox, String filterTarget, String currentManagerId) throws IOException {
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        
        ArrayList<String> doctorDepartment = new ArrayList<>();
        TreeSet<String> itemList = new TreeSet<>(); //treeset is a java collection that store unique values in sorted order
        
        for (String[] doctor : doctors) {
            if (doctor[5].equals(currentManagerId)) {
                doctorDepartment.add(doctor[2]);
            }
        }

        combobox.removeAllItems();
        if (filterTarget == null || filterTarget.trim().isEmpty()) {
            return;
        }
        
        if (filterTarget.equals("location")) {
            combobox.addItem("All Location");
            for (String[] row : departments) {
                itemList.add(row[4]);            
            }
            for (String item : itemList) {
                combobox.addItem(item);
            }
            
        } else if (filterTarget.equals("department")) {
            combobox.addItem("All Department");            
            for (String[] row : departments) {
                if (doctorDepartment.contains(row[0])) {
                    itemList.add(row[1]);
                }
            }
            for (String item : itemList) {
                combobox.addItem(item);
            }
        }
    }
    
    public void departmentHODComboBox(JComboBox cb_HOD, String departmentId, String currentManagerId) throws IOException {
        ArrayList<String[]> doctorList = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> userList = FileManager.readFile(FilePath.USER.get());
        TreeSet<String> doctors = new TreeSet<>();
        
        String selectedDoctor = cb_HOD.getSelectedItem().toString();

        cb_HOD.removeAllItems();
        cb_HOD.addItem("Select Doctor");
        
        for (String[] user : userList) {
            if (user[1].equals("Doctor") && user[9].equals("Active")) {
                for (String[] doctorRow : doctorList) {
                    if (user[0].equals(doctorRow[0]) && doctorRow[2].equals(departmentId) && 
                            doctorRow[5].equals(currentManagerId) && !doctorRow[2].trim().equals("-")) {
                        doctors.add(doctorRow[1]);
                    }
                }
            }
        }
        for (String doctor : doctors) {
            cb_HOD.addItem(doctor);
        }
        cb_HOD.setSelectedItem(selectedDoctor);
    }
    
    public String selectTableRowToDisplay(String currentManagerId, JComboBox cbHOD, JLabel lbTotalDoctor, 
            JLabel dptNameTitle, JTextField tfDptName, JTextArea taDptDesc, JComboBox cbLocationBlock, 
            JComboBox cbLocationLevel, JRadioButton radioDptActive, JRadioButton radioDptInactive, JLabel lbAddDoctorDpt) {
        
        try {
            SearchFunction selectedDepartment = new SearchFunction(FilePath.DEPARTMENT.get(), departmentTable);
            String[] departmentDisplay = selectedDepartment.searchTableDataById();                        

            if (departmentDisplay != null) {                                
                setOriginalData(departmentDisplay);

                departmentHODComboBox(cbHOD, getDptId(), currentManagerId);
                lbTotalDoctor.setText(getTotalDoctor() + " Doctor(s)");
                dptNameTitle.setText(getDptName());
                tfDptName.setText(getDptName());
                taDptDesc.setText(getDptDesc());
                cbHOD.setSelectedItem(getHOD());
                String[] location = getLocation().split(", ");
                cbLocationBlock.setSelectedItem(location[0]);
                cbLocationLevel.setSelectedItem(location[1]);
                if (getdptStatus().equals("Active")) {
                    radioDptActive.setSelected(true);
                } else if (getdptStatus().equals("Inactive")) {
                    radioDptInactive.setSelected(true);
                }                                
                lbAddDoctorDpt.setText("Add doctor(s) for " + getDptName());
            }
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        
        return getDptId();
    }
    
    public void updatePanelInfo(JTextField tfDptName, JLabel titleLabel, JLabel lbTotalPatient, JLabel lbTotalDpt, JLabel lbTotalDoctor) {
        try {
            // update department name title - Modidy Department Dialog
            tfDptName.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                
                private void updateTitleLabel() {
                    titleLabel.setText(tfDptName.getText());
                }
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    updateTitleLabel();
                }
                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    updateTitleLabel();
                }
                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    updateTitleLabel();
                }
            });
            
            //update total patients - Department tab
            ArrayList<String[]> patientvisit = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
            ArrayList<String[]> patientId = new ArrayList<>();
            for (String[] history : patientvisit) {
                if (!patientId.contains(history[1])) {
                    patientId.add(history);
                }
            }
            lbTotalPatient.setText(String.valueOf(patientId.size()));
            
            //update total department - Department tab
            lbTotalDpt.setText(String.valueOf(departmentTable.getRowCount()));
            
            //update total doctor card - Department tab
            ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
            int totalDoctors = 0;
            for (int i = 0; i < doctors.size(); i++) {
                totalDoctors += 1;
            }
            lbTotalDoctor.setText(String.valueOf(totalDoctors));
        } catch (IOException ex) {
            System.getLogger(Department.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    public void loadDoctorsToAddIntoDepartment(JPanel pnAddDoctorCheckbox, JButton btnAddDptDoctor, String currentManagerId) {
        pnAddDoctorCheckbox.removeAll();

        try {
            for (String[] doctor : getDoctorsWithoutDepartement(currentManagerId)) {
                JCheckBox checkBox = new JCheckBox(doctor[1]);
                checkBox.putClientProperty("doctorId", doctor[0]);
                pnAddDoctorCheckbox.add(checkBox);
            }

            pnAddDoctorCheckbox.revalidate();
            pnAddDoctorCheckbox.repaint();  
            
            btnAddDptDoctor.setEnabled(pnAddDoctorCheckbox.getComponentCount() > 0);

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }    
}
