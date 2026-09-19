/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import model.Feedback;
import model.FilePath;
import util.FileManager;
import util.IdGenerator;
import util.Validator;
import java.time.format.DateTimeFormatter;


public class FeedbackHandler {

    private static final String[] feedbackHeader = {"Feedback ID", "Feedback Type", "Patient ID", "Appointment ID", "Doctor Name", "Rating", "Comment", "Submit Time"};
    
    public static boolean submitFeedback(String feedbackType, String patientId, String appointmentId, String targetId, int rating, String comment) throws IOException{
        
        if (!Validator.validateRating(rating)){
            return false;
        }
        
        String feedbackId = generateFeedbackId();
        LocalDateTime submitTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
        String formattedSubmitTime = submitTime.format(formatter);
        Feedback feedback = new Feedback(feedbackId,    feedbackType, patientId, appointmentId, targetId, rating, comment, submitTime);
        String[] feedbackData = {
            feedback.getFeedbackId(),
            feedback.getFeedbackType(),
            feedback.getPatientId(),
            feedback.getAppointmentId(),
            feedback.getTargetId(),
            String.valueOf(feedback.getRating()),
            feedback.getComment(),
            formattedSubmitTime
        };
        
        
        FileManager.updateData(
            false,
            feedbackId,
            feedbackHeader,
            feedbackData,
            FilePath.FEEDBACK.get(),
            null,
            "Feedback submitted successfully."
        );
        
        return true;
    }
    
    private static String generateFeedbackId() throws IOException{
        String feedbackId;
        do{
            feedbackId = IdGenerator.generateId("feedback");
        }while(feedbackIdExists(feedbackId));
        
        return feedbackId;
    }
    
    private static boolean feedbackIdExists(String feedbackId) throws IOException{
        ArrayList<String[]> feedbacks = FileManager.readFile(FilePath.FEEDBACK.get());
        
        for(String[] feedback : feedbacks){
            
            if(feedback.length > 0 && feedback[0].equals(feedbackId)){
                return true;
            }
        }
        
        return false;
    }
    
    public static ArrayList<String[]> getCompletedAppointments(String patientId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> completedAppointments = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if (appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                boolean alreadySubmitted = feedbackAlreadySubmitted("Doctor", patientId, appointmentId);
                
                if(storedPatientId.equals(patientId) && status.equals("Completed") &&!alreadySubmitted){
                    completedAppointments.add(appointment);
                }
            }
        }
        
        return completedAppointments;
    }
    
    public static String[] getAppointmentById(String appointmentId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        for(String[] appointment : appointments){
            if(appointment.length >= 7 && appointment[0].equals(appointmentId)){
                return appointment;
            }
        }
        
        return null;
    }
    
    public static String getDoctorNameById(String doctorId) throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        for(String[] doctor : doctors){
            if(doctor.length >= 5 && doctor[0].equals(doctorId)){
                return doctor[1];
            }
        }
        
        return null;
    }
    
    public static boolean submitDoctorFeedback(String patientId, String appointmentId, int rating, String comment) throws IOException{
        String[] appointment = getAppointmentById(appointmentId);
        if(appointment == null || appointment.length < 7){
            return false;
        }
        
        String storedPatientId = appointment[2];
        String status = appointment[6];
        String doctorName = getDoctorNameByAppointment(appointmentId);
        if(doctorName == null){
            return false;
        }
        
        if(!storedPatientId.equals(patientId)){
            return false;
        }
        
        if(!status.equals("Completed")){
            return false;
        }
        
        if(feedbackAlreadySubmitted("Doctor", patientId, appointmentId)){
            return false;
        }
        
        return submitFeedback("Doctor", patientId, appointmentId, doctorName, rating, comment);
    }
    
    private static boolean feedbackAlreadySubmitted(String feedbackType, String patientId, String appointmentId) throws IOException{
        ArrayList<String[]> feedbacks = FileManager.readFile(FilePath.FEEDBACK.get());
        
        for(String[] feedback : feedbacks){
                if(feedback.length >= 4){
                String storedType = feedback[1];
                String storedPatientId = feedback[2];
                String storedAppointmentId = feedback[3];
                
                if(storedType.equals(feedbackType) && storedPatientId.equals(patientId) && storedAppointmentId.equals(appointmentId)){
                    return true;
                } 
            }
        }
        
        return false;
    }
    
    public static ArrayList<String[]> getCompletedClinicVisits(String patientId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> completedVisits = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                boolean alreadySubmitted = feedbackAlreadySubmitted ("Clinic Visit", patientId, appointmentId);
                if(storedPatientId.equals(patientId) && status.equals("Completed") && !alreadySubmitted){
                    completedVisits.add(appointment);
                }
            }
        }
        
        return completedVisits;
    }
    
    public static boolean submitClinicVisitFeedback(String patientId, String appointmentId, int rating, String comment)throws IOException{
        String[] appointment = getAppointmentById(appointmentId);
        if(appointment == null || appointment.length < 7){
            return false;
        }
        
        String storedPatientId = appointment[2];
        String status = appointment[6];
        if(!storedPatientId.equals(patientId)){
            return false;
        }
        
        if(!status.equals("Completed")){
            return false;
        }
        
        if(feedbackAlreadySubmitted("Clinic Visit", patientId, appointmentId)){
            return false;
        }
        
        return submitFeedback("Clinic Visit", patientId, appointmentId, "-", rating, comment);
    }
    
    public static int getPendingFeedbackCount(String patientId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        int pendingCount = 0;
        for(String[] appointment : appointments){
            if(appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                if(storedPatientId.equals(patientId) && status.equals("Completed")){
                    boolean doctorFeedbackSubmitted = feedbackAlreadySubmitted("Doctor", patientId, appointmentId);
                    boolean clinicVisitFeedbackSubmitted = feedbackAlreadySubmitted("Clinic Visit", patientId, appointmentId);
                    
                    if(!doctorFeedbackSubmitted || !clinicVisitFeedbackSubmitted){
                        pendingCount ++;
                    }
                }
                
            }
        }
        
        return pendingCount;
    }
    
    public static String getDoctorNameByAppointment(String appointmentId) throws IOException{
        String[] appointment = getAppointmentById(appointmentId);
        if(appointment == null || appointment.length < 7){
            return null;
        }
        
        String slotId = appointment[0];
        
        ArrayList<String[]> slots = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        for(String[] slot : slots){
            if(slot.length >= 7 && slot[0].equals(slotId)){
                return slot[1];
            }
        }
        
        return null;
    }
}
