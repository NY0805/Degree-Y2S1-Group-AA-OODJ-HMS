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
        "Patient ID",
        "Patient Name",
        "Date",
        "Time",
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
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> availableSlots = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length >= 7){
                String status = appointment[5];
                String doctorId = appointment[6];
                
                if(!status.equals("Available")){
                    continue;
                }
                
                String[] doctor = getDoctorById(doctorId);
                
                if(doctor == null || doctor.length < 3){
                    continue;
                }
                
                String storedDoctorName = doctor[1];
                String storedSpeciality = doctor[2];
                String storedDate = appointment[3];
                
                if(storedDoctorName.equalsIgnoreCase(doctorName) && storedSpeciality.equalsIgnoreCase(speciality) && storedDate.equals(date.trim())){
                    String[] displayData = {
                        appointment[0],
                        storedDoctorName,
                        storedSpeciality,
                        appointment[3],
                        appointment[4],
                        appointment[5]
                    };
                    
                    availableSlots.add(displayData);
                }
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
