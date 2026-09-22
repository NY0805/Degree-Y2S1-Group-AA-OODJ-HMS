/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JTable;
import model.FilePath;
import model.MedicalHistory;
import util.FileManager;
import util.IdGenerator;



public class MedicalHistoryHandler {
    private static final String[] headers = {"History ID", "Doctor ID", "Patient ID", "DateTime","Blood Pressure", "Temperature", "Heart Rate",
        "Notes","Rx", "Sig", "Disp", "Rf"};
    
    //create MedicalHistory object using one line from medical_history.txt
    private static MedicalHistory createMedicalHistory(String[] data){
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
    public static ArrayList<MedicalHistory> getMedicalHistoryByPatientId(String patientId) throws IOException{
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
    
    // Get one history by using record ID
    public static MedicalHistory getMedicalHistoryByRecordId(String historyId) throws IOException{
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
    public static ArrayList<MedicalHistory> searchMedicalHistory(String patientId, LocalDate fromDate, LocalDate toDate, String doctorId) throws IOException{
        ArrayList<MedicalHistory> fullHistories = getMedicalHistoryByPatientId(patientId);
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
    
    public static ArrayList<MedicalHistory> searchMedicalHistory(String patientId, Date fromDateValue, Date toDateValue, String doctorId) throws IOException{
        LocalDate fromDate = fromDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate toDate = toDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate today = LocalDate.now();
        if(fromDate.isAfter(today) || toDate.isAfter(today)){
            throw new IllegalArgumentException("Future dates cannot be selected.");
        }
        if(fromDate.isAfter(toDate)){
            throw new IllegalArgumentException("From Date cannot be after To Date.");
        }
        
        return searchMedicalHistory(patientId, fromDate, toDate, doctorId);
    }
    
    public static String getDoctorName(String doctorId) throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        for (String[] doctor : doctors){
            if (doctor.length >= 2 && doctor[0].equals(doctorId)){
                return doctor[1];
            }
        }
        return "Unknown";
    }
    
    public static ArrayList<String[]> getHistoryDoctors(String patientId) throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId(patientId);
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
                doctors.add(new String[]{history.getDoctorId(),getDoctorName(history.getDoctorId())});
            }
        }
        return doctors;
    }
    
    //For Total Visits
    public static int getTotalVisits(String patientId) throws IOException{
        return getMedicalHistoryByPatientId(patientId).size();
    }
    
    public static MedicalHistory getLastVisit(String patientId) throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId(patientId);
        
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
    
    public static MedicalHistory getLatestPrescription(String patientId) throws IOException{
        ArrayList<MedicalHistory> histories = getMedicalHistoryByPatientId(patientId);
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
    
    public static void saveMedicalHistory(String doctorId, String patientId,
            JTable tableVitalSigns, String notes, String rx, String sig,
            String disp, String rf) throws IOException {

        for (int i = 0; i < tableVitalSigns.getRowCount(); i++) {

            String dateTime = tableVitalSigns.getValueAt(i, 0).toString();
            String systolic = tableVitalSigns.getValueAt(i, 1).toString();
            String diastolic = tableVitalSigns.getValueAt(i, 2).toString();
            String temperature = tableVitalSigns.getValueAt(i, 3).toString();
            String heartRate = tableVitalSigns.getValueAt(i, 4).toString();

            String bloodPressure = systolic + "/" + diastolic;
            String historyId = IdGenerator.generateId("medicalHistory");

            String[] medicalHistoryData = {
                historyId, doctorId, patientId, dateTime, bloodPressure,
                temperature, heartRate, notes, rx, sig, disp, rf
            };

            FileManager.updateData(
                    false, historyId, headers, medicalHistoryData,
                    FilePath.MEDICAL_HISTORY.get(), null, null
            );
        }
    }    
}