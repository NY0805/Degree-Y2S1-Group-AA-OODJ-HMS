/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import model.FilePath;
import model.MedicalHistory;
import util.FileManager;


public class MedicalHistoryHandler {
    
    //create MedicalHistory object using one line from medical_history.txt
    private static MedicalHistory createMedicalHistory(String[] data){
        String recordId = data[0];
        String patientId = data[1];
        String doctorId = data[2];
        LocalDate date = LocalDate.parse(data[3]);
        String diagnosis = data[4];
        String prescription = data[5];
        String doctorNotes = data[6];
        
        return new MedicalHistory(recordId,patientId,doctorId,date,diagnosis,prescription,doctorNotes);
    }
    
    // Get all histories of one patient
    public static ArrayList<MedicalHistory> getMedicalHistoryByPatientId(String patientId) throws IOException{
        ArrayList<MedicalHistory> fullHistory = new ArrayList<>();
        
        ArrayList<String[]> histories = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        for(String[] data : histories){
            if(data.length == 7){
                String storedPatientId = data[1];
                if(storedPatientId.equals(patientId)){
                    MedicalHistory history = createMedicalHistory(data);
                    fullHistory.add(history);
                }
            }
        }
            
        return fullHistory;
    }
    
    // Get one history by using record ID
    public static MedicalHistory getMedicalHistoryByRecordId(String recordId) throws IOException{
        ArrayList<String[]> histories = FileManager.readFile(FilePath.MEDICAL_HISTORY.get());
        
        for(String[] data : histories){
            if(data.length == 7){
                String storedRecordId = data[0];
                
                if(storedRecordId.equals(recordId)){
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
            
            if(fromDate != null && history.getDate().isBefore(fromDate)){
                matches = false;
            }
            
            if(toDate != null && history.getDate().isAfter(toDate)){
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
    
    public static ArrayList<MedicalHistory> searchMedicalHistory(String patientId, Date fromDateValue, Date toDateValue, String doctorId) throws IOException{
        LocalDate fromDate = fromDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate toDate = toDateValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        
        if(fromDate.isAfter(toDate)){
            throw new IllegalArgumentException("From Date cannot be after To Date.");
        }
        
        ArrayList<MedicalHistory> fullHistories = getMedicalHistoryByPatientId(patientId);
        ArrayList<MedicalHistory> filteredHistories = new ArrayList<>();
        for(MedicalHistory history : fullHistories){
            boolean matches = true;
            if(history.getDate().isBefore(fromDate)){
                matches = false;
            }
            
            if(history.getDate().isAfter(toDate)){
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
            if(history.getDate().isAfter(lastVisit.getDate())){
                lastVisit = history;
            }
        }
        
        return lastVisit;
    }
}