/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import Medical_Manager.ShiftRoster;
import Doctor.SlotAvailability;
import model.FilePath;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import util.FileManager;
/**
 *
 * @author jx102
 */
public class DoctorAvailabilityHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    // ---- Load all shifts from file ----
    public List<ShiftRoster> loadAllShifts() throws IOException {
        ArrayList<String[]> rawData = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        List<ShiftRoster> shifts = new ArrayList<>();

        for (String[] row : rawData) {
            ShiftRoster shift = new ShiftRoster(
                row[0],  // id
                row[1],  // shiftType
                row[2],  // shiftDepartment
                row[3],  // shiftDoctorAssigned
                row[4],  // shiftHours
                row[5]   // shiftScheduleDate
            );
            shifts.add(shift);
        }
        return shifts;
    }

    // ---- Parse "14:00 – 22:00" into start/end LocalTime ----
    public LocalTime[] parseWorkingHours(String workingHours) {
        String[] parts = workingHours.split("[-–]");
        LocalTime start = LocalTime.parse(parts[0].trim(), TIME_FORMATTER);
        LocalTime end = LocalTime.parse(parts[1].trim(), TIME_FORMATTER);
        return new LocalTime[]{start, end};
    }

    // ---- Generate slot time strings like "14:00 - 14:15" ----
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

    // ---- Build SlotAvailability objects from a Shift ----
    public List<SlotAvailability> createSlotAvailability(ShiftRoster shift, int intervalMinutes) throws IOException {
        List<SlotAvailability> slotList = new ArrayList<>();

        LocalTime[] times = parseWorkingHours(shift.getshiftHours());
        List<String> slotTimes = generateSlotTimes(times[0], times[1], intervalMinutes);

        int nextId = getNextSlotIdNumber();

        for (String slotTime : slotTimes) {
            String slotId = "SL" + String.format("%03d", nextId);
            SlotAvailability slot = new SlotAvailability(
                slotId,
                shift.getShiftDoctorAssigned(),
                shift.getShiftDepartment(),
                slotTime,
                shift.shiftScheduleDate(),
                String.valueOf(intervalMinutes),
                "Available"
            );
            slotList.add(slot);
            nextId++;
        }
        return slotList;
    }

    // ---- Save multiple slots using existing FileManager.updateData() ----
    public void saveSlots(List<SlotAvailability> slots) throws IOException {
        for (SlotAvailability slot : slots) {
            FileManager.updateData(
                false,                       // isEdit = false --> add new
                null,                        // currentId not needed when adding
                SlotAvailability.HEADERS,
                slot.toArray(),
                FilePath.SLOT_AVAILABILITY.get(),   
                null,                        // no update message needed
                null                         // suppress popup per-slot (we'll show one summary message instead)
            );
        }
    }

    // ---- Auto-increment Slot ID by reading existing file ----
    private int getNextSlotIdNumber() throws IOException {
        ArrayList<String[]> existing = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        int maxId = 0;

        for (String[] row : existing) {
            String slotId = row[0]; // e.g. "SL003"
            String numPart = slotId.replaceAll("\\D+", ""); // strip non-digits
            if (!numPart.isEmpty()) {
                int num = Integer.parseInt(numPart);
                if (num > maxId) maxId = num;
            }
        }
        return maxId + 1;
    }

    // ---- Load all slots (for displaying in ComboBox later) ----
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
        // row[1]=doctorId, row[4]=scheduleDate  (based on SlotAvailability.HEADERS order)
        if (row[1].equals(shift.getShiftDoctorAssigned()) && 
            row[4].equals(shift.shiftScheduleDate())) {
            return true;
        }
    }
    return false;
    }

}