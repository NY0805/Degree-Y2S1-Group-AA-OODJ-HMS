/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import model.FilePath;
import util.FileManager;
import util.SearchFunction;

public class AppointmentHandler {
    private static final String[] appointmentHeader = {
        "Slot ID",
        "Date",
        "Patient ID",
        "Patient Name",
        "Start Time",
        "End Time",
        "Status",
        "Doctor ID"
    };
    
    public static ArrayList<String> getSpecialities() throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String> specialities = new ArrayList<>();
        
        for(String[] doctor : doctors){
            if(doctor.length >= 3){
                String speciality = doctor[2].trim();
                if(!speciality.isEmpty() && !speciality.equals("-") && !specialities.contains(speciality)){
                    specialities.add(speciality);
                }
            }
        }
        
        return specialities;
    }
    
    public static ArrayList<String[]> getDoctorsBySpeciality(String speciality) throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> matchingDoctors = new ArrayList<>();
        
        for(String[] doctor : doctors){
            if(doctor.length >= 3){
                String doctorSpeciality = doctor[2];
                
                if(doctorSpeciality.equalsIgnoreCase(speciality)){
                    matchingDoctors.add(doctor);
                }
            }
        }
        
        return matchingDoctors;
    }
    
    public static ArrayList<String[]> searchAvailableSlots(String speciality, String doctorName, String date) throws IOException{
        ArrayList<String[]> allAvailableSlots = getAvailableSlots();
        ArrayList<String[]> matchingSlots = new ArrayList<>();
        for(String[] slot : allAvailableSlots){
            String storedDoctorName = slot[1];
            String storedSpeciality = slot[2];
            String storedDate = slot[3];
            
            if(storedDoctorName.equalsIgnoreCase(doctorName) && storedSpeciality.equalsIgnoreCase(speciality) && storedDate.equals(date)){
                matchingSlots.add(slot);
            }
        }
        
        return matchingSlots;
    }
    
    public static ArrayList<String[]> getAvailableSlots() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> availableSlots = new ArrayList<>();
        for(String[] appointment : appointments){
            if(appointment.length >= 8 && appointment[6].equals("Available")){
                String doctorId = appointment[7];
                String[] doctor = getDoctorById(doctorId);
                if(doctor == null || doctor.length < 3){
                    continue;
                }
                
                String time = appointment[4] + " - " + appointment[5];
                
                String[] displayData = {
                    appointment[0],
                    doctor[1],
                    doctor[2],
                    appointment[1],
                    time
                };
                
                availableSlots.add(displayData);
            }
        }
        return availableSlots;
    }
            
    
    public static boolean bookAppointment(String slotId, String patientId) throws IOException{
        String[] appointment = getAppointmentById(slotId);
        if(appointment == null || appointment.length < 8){
            return false;
        }
        
        if(!appointment[6].equals("Available")){
            return false;
        }
        
        String patientName = getPatientName(patientId);
        
        if(patientName == null){
            return false;
        }
        
        String[] updatedAppointment = {
            appointment[0],
            appointment[1],
            patientId,
            patientName,
            appointment[4],
            appointment[5],
            "Pending",
            appointment[7]
        };
        
        FileManager.updateData(true, slotId, appointmentHeader, updatedAppointment, FilePath.APPOINTMENT.get(), null, null);
        
        return true;
    }
    
    private static String getPatientName(String patientId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.USER.get(), patientId);
        String[] user = search.searchDataById();
        if(user == null || user.length < 3){
            return null;
        }
        
        return user[2];
    }
    
    public static ArrayList<String[]> getPatientAppointments(String patientId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> patientAppointments = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length < 8){
                continue;
            }
            
            if(!appointment[2].equals(patientId)){
                continue;
            }
            
            String[] doctor = getDoctorById(appointment[7]);
            if(doctor == null || doctor.length < 3){
                continue;
            }
            
            String time = appointment[4] + " - " + appointment[5];
            String[] displayData = {
                appointment[0],
                doctor[1],
                doctor[2],
                appointment[1],
                time,
                appointment[6]
            };
            
            patientAppointments.add(displayData);
        }
        
        return patientAppointments;
    }
    
    public static boolean cancelAppointment(String slotId, String patientId) throws IOException{
        String[] appointment = getAppointmentById(slotId);
        if(appointment == null || appointment.length < 8){
            return false;
        }
        
        if(!appointment[2].equals(patientId)){
            return false;
        }
        
        if(!appointment[6].equals("Pending")){
            return false;
        }
        
        String[] availableSlots = {
            appointment[0],
            appointment[1],
            "-",
            "-",
            appointment[4],
            appointment[5],
            "Available",
            appointment[7]
        };
        
        FileManager.updateData(true, slotId,appointmentHeader, availableSlots, FilePath.APPOINTMENT.get(), null, null);
        return true;
    }
    
    public static boolean rescheduleAppointment(String oldSlotId, String newSlotId, String patientId) throws IOException{
        if(oldSlotId.equals(newSlotId)){
            return false;
        }
        
        String[] oldAppointment = getAppointmentById(oldSlotId);
        String[] newAppointment = getAppointmentById(newSlotId);
        if(oldAppointment == null || newAppointment == null || oldAppointment.length < 8 || newAppointment.length < 8){
            return false;
        }
        
        if(!oldAppointment[2].equals(patientId)){
            return false;
        }
        
        if(!oldAppointment[6].equals("Pending")){
            return false;
        }
        
        if(!newAppointment[6].equals("Available")){
            return false;
        }
        
        String patientName = getPatientName(patientId);
        if(patientName == null){
            return false;
        }
        
        String[] bookedNewSlot = {
            newAppointment[0],
            newAppointment[1],
            patientId,
            patientName,
            newAppointment[4],
            newAppointment[5],
            "Pending",
            newAppointment[7]
        };
        
         String[] releasedOldSlot = {
            oldAppointment[0],
            oldAppointment[1],
            "-",
            "-",
            oldAppointment[4],
            oldAppointment[5],
            "Available",
            oldAppointment[7]
        };
         
         // new
         FileManager.updateData(true, newSlotId, appointmentHeader, bookedNewSlot, FilePath.APPOINTMENT.get(), null, null);
         
         // old
         FileManager.updateData(true, oldSlotId, appointmentHeader, releasedOldSlot, FilePath.APPOINTMENT.get(), null, null);
         
         return true;
    }
    
    private static String[] getAppointmentById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.APPOINTMENT.get(), slotId);
        return search.searchDataById();
    }
    
    private static String[] getDoctorById(String doctorId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.DOCTOR.get(), doctorId);
        return search.searchDataById();
    }
    
    public static String[] getUpcomingAppointment(String patientId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        String[] nearestAppointment = null;
        LocalDateTime nearestDateTime = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd h:mm a", java.util.Locale.ENGLISH);
        LocalDateTime currentDateTime = LocalDateTime.now();
        
        for(String[] appointment : appointments){
            if(appointment.length < 8){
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
        
        String[] doctor = getDoctorById(nearestAppointment[7]);
        String doctorName = "Unavailable";
        if(doctor != null && doctor.length >= 2){
            doctorName = doctor[1];
        }
        
        return new String[]{
            nearestAppointment[1],
            nearestAppointment[4] + " - " + nearestAppointment[5],
            doctorName,
            nearestAppointment[6]
        };
    }
}
