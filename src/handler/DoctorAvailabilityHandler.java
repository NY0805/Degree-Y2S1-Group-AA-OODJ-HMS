/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import model.FilePath;
import util.FileManager;
import Doctor.SlotAvailability;
/**
 *
 * @author jx102
 */
public class DoctorAvailabilityHandler {

    // Get all shifts assigned to doctor
    public static ArrayList<String[]> getDoctorShifts(String doctorName) throws IOException {

        ArrayList<String[]> allShifts = FileManager.readFile(FilePath.SHIFT_ROSTER.get());
        ArrayList<String[]> doctorShifts = new ArrayList<>();

        for (String[] shift : allShifts) {

            // 0 Shift ID
            // 1 Shift Type
            // 2 Department
            // 3 Doctor Assigned
            // 4 Working Hours
            // 5 Schedule Date

            if (shift.length >= 6 && shift[3].equalsIgnoreCase(doctorName)) {
                doctorShifts.add(shift);
            }
        }

        return doctorShifts;
    }


    // Convert time
    public static LocalTime[] getWorkingHours(String workingHours) {

        String[] parts = workingHours.split("\\s*-\\s*");
        LocalTime start = LocalTime.parse(parts[0]);
        LocalTime end = LocalTime.parse(parts[1]);
        return new LocalTime[]{start, end};
    }


    // Check doctor's availability is inside shift
    public static boolean isWithinShift(LocalTime availableFrom, LocalTime availableTo, LocalTime shiftStart,LocalTime shiftEnd) {

        return !availableFrom.isBefore(shiftStart)
                && !availableTo.isAfter(shiftEnd)
                && availableFrom.isBefore(availableTo);
    }


    // Check two availability periods overlap
    public static boolean isOverlapping(LocalTime newStart, LocalTime newEnd, LocalTime existingStart, LocalTime existingEnd) {

        return newStart.isBefore(existingEnd)
                && newEnd.isAfter(existingStart);
    }
    
    public static void saveAvailability(SlotAvailability availability) throws IOException {

        FileManager.updateData(
                false,
                null,
                SlotAvailability.getHeaders(),
                availability.toArray(),
                FilePath.SLOT_AVAILABILITY.get(),
                null,
                "Availability saved successfully!"
        );
    }
}
