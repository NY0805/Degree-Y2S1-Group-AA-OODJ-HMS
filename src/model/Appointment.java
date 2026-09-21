/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalDateTime;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author jx102
 */
public class Appointment {
    
    private String slotId, doctorId, patientId, patientName, status;
    private LocalDateTime start_time;
    private LocalDateTime end_time;
    private static final String[] headers = {"Slot ID", "Date", "Patient ID","Patient Name", "Start Time", "End Time", "Status"};
    private static String appointmentFile = FilePath.APPOINTMENT.get();
    
    
    public Appointment(String slotId, String doctorId, String patientId, String patientName, String status){
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.status = status;
    }
    
    // Getters
    public String getSlotId(){return slotId;}
    public String getDoctorId(){return doctorId;}
    public String getPatientId(){return patientId;}
    public String getPatientName(){return patientName;}
    public String getStatus(){return status;}
    
    //Setters
    public void setStatus(String status){this.status = status;}
    public void setStartTime(LocalDateTime start_time){this.start_time = start_time;}
    public void setEndTime(LocalDateTime end_time){this.end_time = end_time;}
    
    
    // Save/update status to file
    public static void updateAppointmentStatus(
        String slotId,
        String[] appointmentData
    ) throws IOException {
        FileManager.updateData(
            true,
            slotId,
            headers,
            appointmentData,
            appointmentFile,
            "Appointment status updated!",
            null
        );
    }
    

}
