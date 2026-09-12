/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctor;
import java.time.LocalTime;
/**
 *
 * @author jx102
 */
public class SlotAvailability {

    private String availabilityId, doctorId, day, shift, scheduleDate;
    private LocalTime availableFrom, availableTo;
    private int appointmentDuration;
    private static final String[] headers = {"Availability ID", "Doctor ID", "Shift ID", "Schedule Date", "Available From", "Available To", "Slot Duration"};

    public SlotAvailability(String availabilityId, String doctorId, String day, String shift, 
            String scheduleDate, LocalTime availableFrom, LocalTime availableTo, int appointmentDuration) {

        this.availabilityId = availabilityId;
        this.doctorId = doctorId;
        this.day = day;
        this.shift = shift;
        this.scheduleDate = scheduleDate;
        this.availableFrom = availableFrom;
        this.availableTo = availableTo;
        this.appointmentDuration = appointmentDuration;
    }

    //Getters
    public String getAvailabilityId() {
        return availabilityId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDay() {
        return day;
    }

    public String getShift() {
        return shift;
    }

    public LocalTime getAvailableFrom() {
        return availableFrom;
    }

    public LocalTime getAvailableTo() {
        return availableTo;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }
    
    public String[] toArray() {
        return new String[]{
            availabilityId,
            doctorId,
            scheduleDate,
            availableFrom.toString(),
            availableTo.toString(),
            String.valueOf(slotDurations)
        };
    }
    
    public static String[] getHeaders() {
        return headers;
    }    
}
