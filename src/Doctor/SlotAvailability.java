/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctor;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatter;
import model.FilePath;
import util.FileManager;
/**
 *
 * @author jx102
 */
public class SlotAvailability {
    private String slotId;
    private String doctorId;
    private String department;
    private String slotTime;
    private String scheduleDate;
    private String duration;
    private String status;

    public static final String[] HEADERS = {
        "Slot ID", "Doctor ID", "Department", 
        "Slot Time", "Schedule Date", "Duration", "Status"
    };

    public SlotAvailability() {}

    public SlotAvailability(String slotId, String doctorId, String department,
                             String slotTime, String scheduleDate, String duration, String status) {
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.department = department;
        this.slotTime = slotTime;
        this.scheduleDate = scheduleDate;
        this.duration = duration;
        this.status = status;
    }

    // Getters and Setters
    public String getSlotId() { return slotId; }
    public void setSlotId(String slotId) { this.slotId = slotId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSlotTime() { return slotTime; }
    public void setSlotTime(String slotTime) { this.slotTime = slotTime; }

    public String getScheduleDate() { return scheduleDate; }
    public void setScheduleDate(String scheduleDate) { this.scheduleDate = scheduleDate; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static SlotAvailability fromArray(String[] data) {
        return new SlotAvailability(
            data[0], data[1], data[2], data[3], data[4], data[5], data[6]
        );
    }

    public String[] toArray() {
        return new String[]{ slotId, doctorId, department, slotTime, scheduleDate, duration, status };
    }

    @Override
    public String toString() {
        return slotId + " | " + slotTime + " | " + status;
    }
}