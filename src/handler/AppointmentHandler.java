/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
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
        return false;
    }
    
    public static ArrayList<String[]> getPatientsAppointments(String patientId) throws IOException{
        return null;
    }
    
    public static boolean cancelAppointment(String slotId, String patientId) throws IOException{
        return false;
    }
    
    public static boolean rescheduleAppointment(String oldSlotId, String newSlotId, String patientId) throws IOException{
        return false;
    }
    
    private static String[] getAppointmentById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.APPOINTMENT.get(), slotId);
        return search.searchDataById();
    }
    
    private static String[] getDoctorById(String doctorId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.DOCTOR.get(), doctorId);
        return search.searchDataById();
    }
}
