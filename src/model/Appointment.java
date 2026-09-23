/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import util.FileManager;
import util.SearchFunction;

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
    
    public Appointment(String patientId){
        this.patientId = patientId;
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
    
    public ArrayList<String> getSpecialities() throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String> specialities = new ArrayList<>();
        
        for(String[] doctor : doctors){
            if(doctor.length < 3){
                continue;
            }
            
            String departmentId = doctor[2];
            if(departmentId.equals("-")){
                continue;
            }
            
            for(String[] department : departments){
                if(department.length < 2){
                    continue;
                }
                
                if(department[0].equals(departmentId)){
                    String departmentName = department[1];
                    
                    if(!specialities.contains(departmentName)){
                        specialities.add(departmentName);
                    }
                    
                    break;
                }
            }
        }
        
        return specialities;
    }
    
    public ArrayList<String[]> getDoctorsBySpeciality(String speciality) throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String[]> matchingDoctors = new ArrayList<>();
        
        String selectedDepartmentId = null;
        
        for(String[] department : departments){
            if(department.length >= 2 && department[1].equals(speciality)){
                selectedDepartmentId = department[0];
                break;
            }
        }
        
        if(selectedDepartmentId == null){
            return matchingDoctors;
        }
        
        for(String[] doctor : doctors){
            if(doctor.length >= 3 && doctor[2].equals(selectedDepartmentId)){
                 matchingDoctors.add(doctor);
            }
        }
        
        return matchingDoctors;
    }
    
    public ArrayList<String[]> getAvailableSlots() throws IOException{
        ArrayList<String[]> slots = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        ArrayList<String[]> availableSlots = new ArrayList<>();
        for(String[] slot : slots){
            if(slot.length <7){
                continue;
            }
            
            if(!slot[6].equals("Available")){
                continue;
            }
            
            String[] existingAppointment = getAppointmentById(slot[0]);
            
            
            if(existingAppointment != null){

                if(existingAppointment.length < 7){
                    continue;
                }

                String appointmentStatus = existingAppointment[6];

                if(appointmentStatus.equalsIgnoreCase("Pending")|| appointmentStatus.equalsIgnoreCase("Completed")){
                    continue;
                }
            }
                        
            String storedDate = slot[4].split(",")[0].trim();
            LocalDate slotDate;
            
            try{
                slotDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu"));
            }catch(Exception e){
                continue;
            }
            
            if(slotDate.isBefore(LocalDate.now())){
                continue;
            }
            
            String formattedDate = slotDate.toString();
            
            String[] displayData = {
                slot[0],
                slot[1],
                slot[2],
                formattedDate,
                slot[3]
            };
            
            availableSlots.add(displayData);
        }
        return availableSlots;
    }
    
    private String[] getAppointmentById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.APPOINTMENT.get(), slotId);
        return search.searchDataById();
    }
    
    public ArrayList<String[]> searchAvailableSlots(String speciality, String doctorName, String date) throws IOException{
        ArrayList<String[]> slots = getAvailableSlots();
        ArrayList<String[]> availableSlots = new ArrayList<>();
        for(String[] slot : slots){
            
            if(slot[1].equals(doctorName) && slot[2].equals(speciality) && slot[3].equals(date)){
                availableSlots.add(slot);
            } 

        }
        
        return availableSlots;
    }

           
    public boolean bookAppointment(String slotId) throws IOException{
        String[] slot = getSlotById(slotId);
        if(slot == null || slot.length < 7){
            return false;
        }
        
        if(!slot[6].equals("Available")){
            return false;
        }
        
        String[] existingAppointment = getAppointmentById(slotId);
        if(existingAppointment != null && (existingAppointment.length < 7 || !existingAppointment[6].equals("Cancelled"))){
            return false;
        }
        
        boolean appointmentExists = existingAppointment != null;
        String patientName = getPatientName(patientId);
        
        if(patientName == null){
            return false;
        }
        
        String[] timeParts = slot[3].split("\\s*-\\s*");
        if(timeParts.length != 2){
            return false;
        }
        
        String appointmentDate;
        String startTime;
        String endTime;
        
        try{
            String storedDate = slot[4].split(",")[0].trim();
            appointmentDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu")).toString();
            DateTimeFormatter inputTime = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputTime = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            startTime = LocalTime.parse(timeParts[0].trim(), inputTime).format(outputTime);
            endTime = LocalTime.parse(timeParts[1].trim(), inputTime).format(outputTime);
        }catch(Exception e){
            return false;
        }
        
        String[] appointmentData = {
            slot[0],
            appointmentDate,
            patientId,
            patientName,
            startTime,
            endTime,
            "Pending"
        };
        
        FileManager.updateData(appointmentExists, slotId, headers, appointmentData, FilePath.APPOINTMENT.get(), null, null);
        String[] updatedSlot = slot.clone();
        updatedSlot[6] = "Booked";
        FileManager.updateData(true, slotId, SlotAvailability.HEADERS, updatedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
        
        return true;
    }
    
    private String getPatientName(String patientId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.USER.get(), patientId);
        String[] user = search.searchDataById();
        if(user == null || user.length < 3){
            return null;
        }
        
        return user[2];
    }
    
    public ArrayList<String[]> getPatientAppointments() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> patientAppointments = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length < 7){
                continue;
            }
            
            if(!appointment[2].equals(patientId)){
                continue;
            }
                        
            String doctorName = "Unavailable";
            String speciality = "Unavailable";
            
            String[] slot = getSlotById(appointment[0]);
            if(slot != null && slot.length >= 3){
                doctorName = slot[1];
                speciality = slot[2];
            }
            
            String time = appointment[4] + " - " + appointment[5];
            String[] displayData = {
                appointment[0],
                doctorName,
                speciality,
                appointment[1],
                time,
                appointment[6]
            };
            
            patientAppointments.add(displayData);
        }
        
        patientAppointments.sort((first, second) -> first[0].compareToIgnoreCase(second[0]));
        return patientAppointments;
    }
    
    public boolean cancelAppointment(String slotId) throws IOException{
        String[] appointment = getAppointmentById(slotId);
        if(appointment == null || appointment.length < 7){
            return false;
        }
        
        if(!appointment[2].equals(patientId)){
            return false;
        }
        
        if(!appointment[6].equals("Pending")){
            return false;
        }
        
        String[] slot = getSlotById(slotId);
        if(slot == null || slot.length < 7){
            return false;
        }
        
        String[] cancelledAppointment = appointment.clone();
        cancelledAppointment[6] = "Cancelled";
        
        String[] releasedSlot = slot.clone();
        releasedSlot[6] = "Available";
        
        FileManager.updateData(true, slotId, headers, cancelledAppointment, FilePath.APPOINTMENT.get(), null, null);
        FileManager.updateData(true, slotId, SlotAvailability.HEADERS, releasedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
        return true;
    }
    
    public boolean rescheduleAppointment(String oldSlotId, String newSlotId) throws IOException{
        if(oldSlotId.equals(newSlotId)){
            return false;
        }
        
        String[] oldAppointment = getAppointmentById(oldSlotId);
        String[] oldSlot = getSlotById(oldSlotId);
        String[] newSlot = getSlotById(newSlotId);
        if(oldAppointment == null || oldSlot == null || newSlot == null || oldAppointment.length < 7 || oldSlot.length < 7 || newSlot.length < 7){
            return false;
        }
        
        if(!oldAppointment[2].equals(patientId)){
            return false;
        }
        
        if(!oldAppointment[6].equals("Pending")){
            return false;
        }
        
        if(!newSlot[6].equals("Available")){
            return false;
        }
        
        String[] existingNewAppointment = getAppointmentById(newSlotId);
        if(existingNewAppointment != null && (existingNewAppointment.length < 7 || !existingNewAppointment[6].equals("Cancelled"))){
            return false;
        }
        
        boolean newAppointmentExists = existingNewAppointment != null;
        
        String patientName = getPatientName(patientId);
        if(patientName == null){
            return false;
        }
        
        String[] timeParts = newSlot[3].split("\\s*-\\s*");
        if(timeParts.length != 2){
            return false;
        }
        
        String newDate;
        String newStartTime;
        String newEndTime;
        
        try{
            String storedDate = newSlot[4].split(",")[0].trim();
            newDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu")).toString();
            DateTimeFormatter inputTime = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputTime = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            newStartTime = LocalTime.parse(timeParts[0].trim(), inputTime).format(outputTime);
            newEndTime = LocalTime.parse(timeParts[1].trim(), inputTime).format(outputTime);
        }catch(Exception e){
            return false;
        }
        
        String[] oldAppointmentData = oldAppointment.clone();
        oldAppointmentData[6] = "Cancelled";
        String[] newAppointmentData = {newSlotId, newDate, patientId, patientName, newStartTime, newEndTime, "Pending"};
        String[] releasedOldSlot = oldSlot.clone();
        releasedOldSlot[6] = "Available";
        String[] bookedNewSlot = newSlot.clone();
        bookedNewSlot[6] = "Booked";

         // old (appointment)
         FileManager.updateData(true, oldSlotId, headers, oldAppointmentData, FilePath.APPOINTMENT.get(), null, null);
         
         // new (appointment)
         FileManager.updateData(newAppointmentExists, newSlotId, headers, newAppointmentData, FilePath.APPOINTMENT.get(), null, null);
         
         // old (slot)
        FileManager.updateData(true, oldSlotId, SlotAvailability.HEADERS, releasedOldSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
         
         // new (slot)
        FileManager.updateData(true, newSlotId, SlotAvailability.HEADERS, bookedNewSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
         
         return true;
    }
    

    
    public String[] getUpcomingAppointment() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        String[] nearestAppointment = null;
        LocalDateTime nearestDateTime = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd h:mm a", java.util.Locale.ENGLISH);
        LocalDateTime currentDateTime = LocalDateTime.now();    
        
        for(String[] appointment : appointments){
            if(appointment.length < 7){
                continue;
            }
            
            if(!appointment[2].equals(patientId) || !appointment[6].equals("Pending")){
                continue;
            }
            
            try{
                LocalDateTime appointmentDateTime = LocalDateTime.parse(appointment[1] + " " + appointment[4], formatter);
                if(appointmentDateTime.isBefore(currentDateTime)){
                    continue;
                }
                
                if(nearestDateTime == null || appointmentDateTime.isBefore(nearestDateTime)){
                    nearestDateTime = appointmentDateTime;
                    nearestAppointment = appointment;
                }
            }catch(Exception e){
                System.out.println("Cannot read appointment date.");
            }
        }
        
        if(nearestAppointment == null){
            return null;
        }
        
        String doctorName = "Unavailable";
        String[] slot = getSlotById(nearestAppointment[0]);
        if(slot != null && slot.length >= 2){
            doctorName = slot[1];
        }
        
        return new String[]{
            nearestAppointment[1],
            nearestAppointment[4] + " - " + nearestAppointment[5],
            doctorName,
            nearestAppointment[6]
        };
    }
    
    private String[] getSlotById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.SLOT_AVAILABILITY.get(), slotId);
        return search.searchDataById();
    }
}
