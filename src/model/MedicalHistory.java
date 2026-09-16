/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import util.Validator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import util.FileManager;
import util.IdGenerator;

public class MedicalHistory {
    
    private String historyId, doctorId, patientId, notes, rx, sig,disp,rf;
    private LocalDateTime DateTime;
    private int systolic, diastolic, heartRate;
    private double temperature;
    private JTable tableVitalSigns;
    private static final String medicalHistoryFile = FilePath.MEDICAL_HISTORY.get();
    private static final String[] headers = {"History ID","Doctor ID","Patient ID","DateTime","Blood Pressure","Temperature","Heart Rate","Notes",
        "Rx","Sig","Disp","Rf"};
    
    
//    public MedicalHistory(String doctorId, String patientId, String notes, String rx, String sig, String disp, String rf,
//            LocalDateTime DateTime, double temperature, int systolic, int diastolic, int heartRate){
//        this.doctorId = doctorId;
//        this.patientId = patientId;
//        this.notes = notes;
//        this.rx = rx;
//        this.sig = sig;
//        this.disp = disp;
//        this.rf = rf;
//        this.DateTime = DateTime;
//        this.temperature = temperature;
//        this.systolic = systolic;
//        this.diastolic = diastolic;
//        this.heartRate = heartRate;
//    
//    }
    
    public MedicalHistory(String historyId, String doctorId, String patientId, LocalDateTime dateTime, int systolic, int diastolic, 
            double temperature, int heartRate, String notes, String rx, String sig, String disp, String rf){
        this.historyId = historyId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.DateTime = dateTime;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.temperature = temperature;
        this.heartRate = heartRate;
        this.notes = notes;
        this.rx = rx;
        this.sig = sig;
        this.disp = disp;
        this.rf = rf;
    }
    
    //getter
    public String getHistoryId(){
        return historyId;
    }
    
    public String getDoctorId(){
        return doctorId;
    }
    
    public String getPatientId(){
        return patientId;
    }
    
    public LocalDateTime getDateTime(){
        return DateTime;
    }
    
    public int getSystolic(){
        return systolic;
    }
    
    public String getBloodPressure(){
        return systolic + "/" + diastolic;
    }
    
    public double getTemperature(){
        return temperature;
    }
    
    public int getHeartRate(){
        return heartRate;
    }
    
    public String getNotes(){
        return notes;
    }
    
    public String getRx(){
        return rx;
    }
    
    public String getSig(){
        return sig;
    }
    
    public String getDisp(){
        return disp;
    }
    
    public String getRf(){
        return rf;
    }
    
    public static void saveMedicalHistory(String doctorId, String patientId, JTable tableVitalSigns, String notes, String rx, String sig, 
            String disp, String rf) throws IOException{
        for(int i = 0; i < tableVitalSigns.getRowCount();i++){
            String DateTime = tableVitalSigns.getValueAt(i, 0).toString();
            String systolic = tableVitalSigns.getValueAt(i, 1).toString();
            String diastolic = tableVitalSigns.getValueAt(i, 2).toString();
            String temperature = tableVitalSigns.getValueAt(i, 3).toString();
            String heartRate = tableVitalSigns.getValueAt(i, 4).toString();
            
            String bloodPressure = systolic + "/" + diastolic;
            String historyId = IdGenerator.generateId("medicalHistory");
            
            String[] medicalHistoryData={
                historyId, doctorId, patientId, DateTime, bloodPressure, temperature, heartRate, notes, rx, sig, disp, rf
            };
            
            FileManager.updateData(false, historyId, headers, medicalHistoryData, medicalHistoryFile, null, null);
        }
        
    }

}
