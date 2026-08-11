/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.time.LocalDate;
import java.util.ArrayList;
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
    public static ArrayList<MedicalHistory> getMedicalHistoryByPatientId(String patientId){
        ArrayList<MedicalHistory> fullHistory = new ArrayList<>();
        
        ArrayList<String> lines = FileManager.readLines(FilePath.MEDICAL_HISTORY.get());
        for(String line : lines){
            String[] data = line.split("\\|", -1);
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
    public static MedicalHistory getMedicalHistoryByRecordId(String recordId){
        ArrayList<String> lines = FileManager.readLines(FilePath.MEDICAL_HISTORY.get());
        
        for(String line : lines){
            String[] data = line.split("\\|", -1);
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
    public static ArrayList<MedicalHistory> searchMedicalHistory(String patientId, LocalDate fromDate, LocalDate toDate, String doctorId){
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
}

