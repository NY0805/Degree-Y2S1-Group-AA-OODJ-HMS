/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import util.Validator;
import java.time.LocalDate;

public class MedicalHistory {
    
    private final String recordId, patientId, doctorId;
    private final LocalDate date;
    private String diagnosis, prescription, doctorNotes;
    
    public MedicalHistory(String recordId, String patientId, String doctorId, LocalDate date, String diagnosis, String prescription, String doctorNotes){
        
        this.recordId = recordId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        
        setDiagnosis(diagnosis);        
        setPrescription(prescription);        
        setDoctorNotes(doctorNotes);
        
    }
    
    public String getRecordId(){
        return recordId;
    }
    
    public String getPatientId(){
        return patientId;
    }
    
    public String getDoctorId(){
        return doctorId;
    }
    
    public LocalDate getDate(){
        return date;
    }
    
    public String getDiagnosis(){
        return diagnosis;
    }
    
    public String getPrescription(){
        return prescription;
    }
    
    public String getDoctorNotes(){
        return doctorNotes;
    }
    
    public boolean setDiagnosis(String diagnosis){
        if(!Validator.validateDiagnosis(diagnosis)){
            return false;
        }else{
            this.diagnosis = diagnosis;
            return true;
        }
    }
    
    public boolean setPrescription(String prescription){
        if(prescription != null){
            this.prescription = prescription.trim();
        }else{
            this.prescription = "";
        }
        return true;
    }
    
    public boolean setDoctorNotes(String doctorNotes){
        if(doctorNotes != null){
            this.doctorNotes = doctorNotes.trim();
        }else{
            this.doctorNotes = "";
        }
        return true;
    }
}
