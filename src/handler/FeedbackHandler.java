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

    private static final String[] feedbackHeader = {"Feedback ID", "Patient ID", "Doctor ID", "Appointment ID", "Rating", "Comment", "Submit Time"};
    
    public String submitFeedback(String patientId, String doctorId, String appointmentId, int rating, String comment) throws IOException{
        
        String error;
        error = Validator.validateRating(rating);
        if(error != null){
            return error;
        }
        
        String feedbackId = generateFeedbackId();
        LocalDateTime submitTime = LocalDateTime.now();
        Feedback feedback = new Feedback(feedbackId, patientId, doctorId, appointmentId, rating, comment, submitTime);
        String[] feedbackData = {
            feedback.getFeedbackId(),
            feedback.getPatientId(),
            feedback.getDoctorId(),
            feedback.getAppointmentId(),
            String.valueOf(feedback.getRating()),
            feedback.getComment(),
            feedback.getSubmitTime().toString()
        };
        
        FileManager fileManager = new FileManager();
        
        fileManager.updateData(
            false,
            feedbackId,
            feedbackHeader,
            feedbackData,
            FilePath.FEEDBACK.get(),
            null,
            "Feedback submitted successfully."
        );
        
        return null;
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
}
