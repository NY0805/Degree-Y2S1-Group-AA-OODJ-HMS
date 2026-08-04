/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalTime;
import java.time.LocalDate;

public class ConsultationSlot {
 
    private String slotId, doctorId, patientId;
    private LocalTime start_time;
    private LocalTime end_time;
    private LocalDate slot_date;
    private boolean isBooked;
    
    public ConsultationSlot(String slotId, String doctorId, String patientId, LocalTime start_time, LocalTime end_time, LocalDate slot_date, boolean isBooked){
        
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.start_time = start_time;
        this.end_time = end_time;
        this.slot_date = slot_date;
        this.isBooked = isBooked;
    }
    
    

}
