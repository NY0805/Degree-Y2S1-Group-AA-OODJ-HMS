/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JTable;
import util.FileManager;
import util.IdGenerator;

public class MedicalHistory {
    
    private String historyId, doctorId, patientId, notes, rx, sig,disp,rf;
    private LocalDateTime DateTime;
    private int systolic, diastolic, heartRate;
    private double temperature;
    private static final String medicalHistoryFile = FilePath.MEDICAL_HISTORY.get();
    private static final String[] headers = {"History ID","Doctor ID","Patient ID","DateTime","Blood Pressure","Temperature","Heart Rate","Notes",
        "Rx","Sig","Disp","Rf"};
    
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
    
    public MedicalHistory(String patientId){
        this.patientId = patientId;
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
    
    //create MedicalHistory object using one line from medical_history.txt
    private MedicalHistory createMedicalHistory(String[] data){
        String historyId = data[0];
        String doctorId = data[1];
        String patientId = data[2];
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime dateTime = LocalDateTime.parse(data[3], formatter);
        String[] bloodPressure = data[4].split("/");
        int systolic = Integer.parseInt(bloodPressure[0].trim());
        int diastolic = Integer.parseInt(bloodPressure[1].trim());
        double temperature = Double.parseDouble(data[5]);
        int heartRate = Integer.parseInt(data[6]);
        String notes = data[7];
        String rx = data[8];
        String sig = data[9];
        String disp = data[10];
        String rf = data[11];
        
        return new MedicalHistory(historyId, doctorId, patientId, dateTime, systolic,
        diastolic, temperature, heartRate, notes, rx, sig, disp, rf);
    }

    // Get all histories of one patient
    public ArrayList<MedicalHistory> getMedicalHistoryByPatientId() throws IOException{
        ArrayList<MedicalHistory> fullHistory = new ArrayList<>();
        ArrayList<String[]> histories = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        for(String[] data : histories){
            if(data.length >= 12){
                String storedPatientId = data[2];
                if(storedPatientId.equals(patientId)){
                    MedicalHistory history = createMedicalHistory(data);
                    fullHistory.add(history);
                }
            }
        }
            
        return fullHistory;
    }
    
    public String getDoctorName() throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        for (String[] doctor : doctors){
            if (doctor.length >= 2 && doctor[0].equals(doctorId)){
                return doctor[1];
            }
        }
        return "Unknown";
    }
    
    public ArrayList<String[]> getHistoryDoctors() throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId();
        ArrayList<String[]> doctors = new ArrayList<>();

        for (MedicalHistory history : histories){
            boolean alreadyAdded = false;
            for (String[] doctor : doctors){
                if (doctor[0].equals(history.getDoctorId())){
                    alreadyAdded = true;
                    break;
                }
            }

            if (!alreadyAdded){
                doctors.add(new String[]{history.getDoctorId(),history.getDoctorName()});
            }
        }
        return doctors;
    }
    
    //For Total Visits
    public int getTotalVisits() throws IOException{
        return getMedicalHistoryByPatientId().size();
    }
    
    public MedicalHistory getLastVisit() throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId();
        
        if(histories.isEmpty()){
            return null;
        }
        
        MedicalHistory lastVisit = histories.get(0);
        
        for(MedicalHistory history : histories){
            if(history.getDateTime().isAfter(lastVisit.getDateTime())){
                lastVisit = history;
            }
        }
        
        return lastVisit;
    }
    
    public MedicalHistory getLatestPrescription() throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId();
        MedicalHistory latestPrescription = null;
        
        for(MedicalHistory history : histories){
            String rx = history.getRx();
            
            if(rx == null || rx.trim().isEmpty() || rx.trim().equals("-")){
                continue;
            }
            
            if(latestPrescription == null || history.getDateTime().isAfter(latestPrescription.getDateTime())){
                latestPrescription = history;
            }
        }
        
        return latestPrescription;
    }

    // Get one history by using record ID
    public MedicalHistory getMedicalHistoryByRecordId(String historyId) throws IOException{
        ArrayList<String[]> histories = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        
        for(String[] data : histories){
            if(data.length >= 12){
                String storedHistoryId = data[0];
                
                if(storedHistoryId.equals(historyId)){
                    return createMedicalHistory(data);
                }
            }   
        }
        
        return null;
    }
    
    // search medical history
    public ArrayList<MedicalHistory> searchMedicalHistory(LocalDate fromDate, LocalDate toDate, String doctorId) throws IOException{
        ArrayList<MedicalHistory> fullHistories = getMedicalHistoryByPatientId();
        ArrayList<MedicalHistory> filteredHistories =  new ArrayList<>();
        for(MedicalHistory history : fullHistories){
            
            boolean matches = true;
            LocalDate historyDate = history.getDateTime().toLocalDate();
            
            if(fromDate != null && historyDate.isBefore(fromDate)){
                matches = false;
            }
            
            if(toDate != null && historyDate.isAfter(toDate)){
                matches = false;
            }
            
            if(doctorId != null && !history.getDoctorId().equals(doctorId)){
                matches = false;
            }
            
            if(matches){
                filteredHistories.add(history);
            }
        }
        
        return filteredHistories;
    }
    
    public ArrayList<MedicalHistory> searchMedicalHistory(Date fromDateValue, Date toDateValue, String doctorId) throws IOException{
        LocalDate fromDate = fromDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate toDate = toDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate today = LocalDate.now();
        if(fromDate.isAfter(today) || toDate.isAfter(today)){
            throw new IllegalArgumentException("Future dates cannot be selected.");
        }
        if(fromDate.isAfter(toDate)){
            throw new IllegalArgumentException("From Date cannot be after To Date.");
        }
        
        return searchMedicalHistory(fromDate, toDate, doctorId);
    }
      
    public static void saveMedicalHistory(String doctorId, String patientId, JTable tableVitalSigns, 
            String notes, String rx, String sig,String disp, String rf) throws IOException {

        int rowCount = tableVitalSigns.getRowCount();
        if (rowCount == 0) {
            return;
        }

        int lastRow = rowCount - 1;

        String dateTime = tableVitalSigns.getValueAt(lastRow, 0).toString();
        String bloodPressure = tableVitalSigns.getValueAt(lastRow, 1).toString();
        String temperature = tableVitalSigns.getValueAt(lastRow, 2).toString();
        String heartRate = tableVitalSigns.getValueAt(lastRow, 3).toString();

        String historyId = IdGenerator.generateId("medicalHistory");

        String[] medicalHistoryData = {
            historyId, doctorId, patientId, dateTime, bloodPressure,
            temperature, heartRate, notes, rx, sig, disp, rf
        };

        FileManager.updateData(
                false, 
                historyId, 
                headers, 
                medicalHistoryData,
                FilePath.MEDICAL_HISTORY.get(), 
                null, 
                null
        );
    }
}
