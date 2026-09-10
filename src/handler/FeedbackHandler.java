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


public class FeedbackHandler {

    private static final String[] feedbackHeader = {"Feedback ID", "Feedback Type", "Patient ID", "Appointment ID", "ID", "Rating", "Comment", "Submit Time"};
    
    public static boolean submitFeedback(String feedbackType, String patientId, String appointmentId, String targetId, int rating, String comment) throws IOException{
        
        if (!Validator.validateRating(rating)){
            return false;
        }
        
        String feedbackId = generateFeedbackId();
        LocalDateTime submitTime = LocalDateTime.now();
        Feedback feedback = new Feedback(feedbackId, feedbackType, patientId, appointmentId, targetId, rating, comment, submitTime);
        String[] feedbackData = {
            feedback.getFeedbackId(),
            feedback.getFeedbackType(),
            feedback.getPatientId(),
            feedback.getAppointmentId(),
            feedback.getTargetId(),
            String.valueOf(feedback.getRating()),
            feedback.getComment(),
            feedback.getSubmitTime().toString()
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
                String storedPatientId = appointment[1];
                String status = appointment[5];
                
                if(storedPatientId.equals(patientId) && status.equals("Completed")){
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
        
        String storedPatientId = appointment[1];
        String status = appointment[5];
        String doctorId = appointment[6];
        if(!storedPatientId.equals(patientId)){
            return false;
        }
        
        if(!status.equals("Completed")){
            return false;
        }
        
        return submitFeedback("Doctor", patientId, appointmentId, doctorId, rating, comment);
    }
}
