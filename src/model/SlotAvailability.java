/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import util.FileManager;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author jx102
 */
public class SlotAvailability {
    private String slotId;
    private String doctorName;
    private String department;
    private String slotTime;
    private String scheduleDate;
    private String duration;
    private String status;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static final String[] HEADERS = {"Slot ID", "Doctor Name", "Department", "Slot Time", "Schedule Date", "Duration", "Status"};

    public SlotAvailability() {}

    public SlotAvailability(String slotId, String doctorName, String department,
                             String slotTime, String scheduleDate, String duration, String status) {
        this.slotId = slotId;
        this.doctorName = doctorName;
        this.department = department;
        this.slotTime = slotTime;
        this.scheduleDate = scheduleDate;
        this.duration = duration;
        this.status = status;
    }

    // Getters and Setters
    public String getSlotId() { return slotId; }
    public void setSlotId(String slotId) { this.slotId = slotId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorId) { this.doctorName = doctorId; }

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
        return new String[]{ slotId, doctorName, department, slotTime, scheduleDate, duration, status };
    }

    @Override
    public String toString() {
        return slotId + " | " + slotTime + " | " + status;
    }
    
    public List<ShiftRoster> loadAllShifts() throws IOException {
        ArrayList<String[]> rawData = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        List<ShiftRoster> shifts = new ArrayList<>();

        for (String[] row : rawData) {
            ShiftRoster shift = new ShiftRoster(
                row[0],  // id
                row[1],  // shiftType
                row[2],  // shiftDepartment
                row[3],  // shiftDoctorId
                row[4],  // shiftDoctorAssigned
                row[5],  // shiftHours
                row[6]   // shiftScheduleDate
            );
            shifts.add(shift);
        }
        return shifts;
    }

    // Parse Time
    public LocalTime[] parseWorkingHours(String workingHours) {
        String[] parts = workingHours.split("[-–]");
        LocalTime start = LocalTime.parse(parts[0].trim(), TIME_FORMATTER);
        LocalTime end = LocalTime.parse(parts[1].trim(), TIME_FORMATTER);
        return new LocalTime[]{start, end};
    }

    // Generate slot time strings
    public List<String> generateSlotTimes(LocalTime start, LocalTime end, int intervalMinutes) {
        List<String> slots = new ArrayList<>();
        LocalTime current = start;
        while (current.isBefore(end)) {
            LocalTime next = current.plusMinutes(intervalMinutes);
            if (next.isAfter(end)) break;
            slots.add(current + " - " + next);
            current = next;
        }
        return slots;
    }

    // Build SlotAvailability objects 
    public List<SlotAvailability> createSlotAvailability(ShiftRoster shift, int intervalMinutes) throws IOException {
        List<SlotAvailability> slotList = new ArrayList<>();

        LocalTime[] times = parseWorkingHours(shift.getShiftHours());
        List<String> slotTimes = generateSlotTimes(times[0], times[1], intervalMinutes);

        int nextId = getNextSlotIdNumber();

        for (String slotTime : slotTimes) {
            String slotId = "SL" + String.format("%03d", nextId);
            SlotAvailability slot = new SlotAvailability(
                slotId,
                shift.getShiftDoctorAssigned(),
                shift.getShiftDepartment(),
                slotTime,
                shift.getShiftScheduleDate(),
                String.valueOf(intervalMinutes),
                "Available"
            );
            slotList.add(slot);
            nextId++;
        }
        return slotList;
    }

    // Save multiple slots
    public void saveSlots(List<SlotAvailability> slots) throws IOException {
        for (SlotAvailability slot : slots) {
            FileManager.updateData(
                false,
                null,
                SlotAvailability.HEADERS,
                slot.toArray(),
                FilePath.SLOT_AVAILABILITY.get(),   
                null,
                null
            );
        }
    }

    // Auto-increment Slot ID 
    private int getNextSlotIdNumber() throws IOException {
        ArrayList<String[]> existing = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        int maxId = 0;

        for (String[] row : existing) {
            String slotId = row[0];
            String numPart = slotId.replaceAll("\\D+", "");
            if (!numPart.isEmpty()) {
                int num = Integer.parseInt(numPart);
                if (num > maxId) maxId = num;
            }
        }
        return maxId + 1;
    }

    // Load all slots 
    public List<SlotAvailability> loadAllSlots() throws IOException {
        ArrayList<String[]> rawData = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        List<SlotAvailability> slots = new ArrayList<>();
        for (String[] row : rawData) {
            slots.add(SlotAvailability.fromArray(row));
        }
        return slots;
    }
    
    public List<ShiftRoster> loadShiftsByDoctor(String doctorId) throws IOException {
    List<ShiftRoster> allShifts = loadAllShifts();
    List<ShiftRoster> doctorShifts = new ArrayList<>();

    for (ShiftRoster shift : allShifts) {
        if (shift.getShiftDoctorAssigned().equals(doctorId)) {
            doctorShifts.add(shift);
        }
    }
    return doctorShifts;
    }
    
    public boolean slotsAlreadyExistForShift(ShiftRoster shift) throws IOException {
    ArrayList<String[]> existing = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());

    for (String[] row : existing) {
        if (row[1].equals(shift.getShiftDoctorAssigned()) && 
            row[4].equals(shift.getShiftScheduleDate())) {
            return true;
        }
    }
    return false;
    }    
}