/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import util.FileManager;
import util.IdGenerator;
import util.Validator;

public class Feedback {
   
    private final String feedbackId, feedbackType, patientId, appointmentId, targetId;
    private int rating;
    private String comment;
    private final LocalDateTime submitTime;
    private static final String[] feedbackHeader = {"Feedback ID", "Feedback Type", "Patient ID", "Appointment ID", "Doctor Name", "Rating", "Comment", "Submit Time"};
    
    public Feedback(String feedbackId, String feedbackType, String patientId, String appointmentId, String targetId, int rating, String comment, LocalDateTime submitTime){
        
        this.feedbackId = feedbackId;
        this.feedbackType = feedbackType;
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.targetId = targetId;
        this.submitTime = submitTime;
        setRating(rating);
        setComment(comment);
    }
    
    public Feedback(String patientId) {
        this.feedbackId = null;
        this.feedbackType = null;
        this.patientId = patientId;
        this.appointmentId = null;
        this.targetId = null;
        this.rating = 0;
        this.comment = "";
        this.submitTime = null;
    }
    
    public String getFeedbackId(){
        return feedbackId;
    }
    
    public String getFeedbackType(){
        return feedbackType;
    }
    
    public String getPatientId(){
        return patientId;
    }
    
    public String getAppointmentId(){
        return appointmentId;
    }
    
    public String getTargetId(){
        return targetId;
    }
    
    public int getRating(){
        return rating;
    }
    
    public String getComment(){
        return comment;
    }
    
    public LocalDateTime getSubmitTime(){
        return submitTime;
    }
    
    public void setRating(int rating){
        if (!Validator.validateRating(rating)) {
            return;
        }else{
            this.rating = rating;
        }
    }
    
    public void setComment(String comment){
        if(comment != null){
            this.comment = comment.trim();
        }else{
            this.comment = "";
        }
    }
    
    private boolean feedbackAlreadySubmitted(String feedbackType, String appointmentId) throws IOException{
        ArrayList<String[]> feedbacks = FileManager.readFile(FilePath.FEEDBACK.get());
        
        for(String[] feedback : feedbacks){
            if(feedback.length >= 4 && feedback[1].equals(feedbackType) && feedback[2].equals(patientId) && feedback[3].equals(appointmentId)){
                String storedType = feedback[1];
                String storedPatientId = feedback[2];
                String storedAppointmentId = feedback[3];
                
                return true;
            }
        }
        
        return false;
    }
    
    public ArrayList<String[]> getCompletedAppointments() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> completedAppointments = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if (appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                boolean alreadySubmitted = feedbackAlreadySubmitted("Doctor", appointmentId);
                
                if(storedPatientId.equals(patientId) && status.equals("Completed") &&!alreadySubmitted){
                    completedAppointments.add(appointment);
                }
            }
        }
        
        return completedAppointments;
    }
    
    public ArrayList<String[]> getCompletedClinicVisits() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> completedVisits = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                boolean alreadySubmitted = feedbackAlreadySubmitted ("Clinic Visit", appointmentId);
                if(storedPatientId.equals(patientId) && status.equals("Completed") && !alreadySubmitted){
                    completedVisits.add(appointment);
                }
            }
        }
        
        return completedVisits;
    }
    
    
    public int getPendingFeedbackCount() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        int pendingCount = 0;
        for(String[] appointment : appointments){
            if(appointment.length >= 7){
                String appointmentId = appointment[0];
                String storedPatientId = appointment[2];
                String status = appointment[6];
                
                if(storedPatientId.equals(patientId) && status.equals("Completed")){
                    boolean doctorFeedbackSubmitted = feedbackAlreadySubmitted("Doctor", appointmentId);
                    boolean clinicVisitFeedbackSubmitted = feedbackAlreadySubmitted("Clinic Visit", appointmentId);
                    
                    if(!doctorFeedbackSubmitted || !clinicVisitFeedbackSubmitted){
                        pendingCount ++;
                    }
                }
                
            }
        }
        
        return pendingCount;
    }
    
    private String[] getAppointmentById(String appointmentId) throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        for(String[] appointment : appointments){
            if(appointment.length >= 7 && appointment[0].equals(appointmentId)){
                return appointment;
            }
        }
        
        return null;
    }

    public String getDoctorNameByAppointment(String appointmentId) throws IOException{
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
    
    private boolean submitFeedback(String feedbackType, String appointmentId, String targetId, int rating, String comment) throws IOException{
        
        if (!Validator.validateRating(rating)){
            return false;
        }
        
        String newFeedbackId = generateFeedbackId();
        LocalDateTime newSubmitTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
        String formattedSubmitTime = newSubmitTime.format(formatter);
        Feedback newFeedback = new Feedback(newFeedbackId, feedbackType, patientId, appointmentId, targetId, rating, comment, newSubmitTime);
        String[] feedbackData = {
            newFeedback.getFeedbackId(),
            newFeedback.getFeedbackType(),
            newFeedback.getPatientId(),
            newFeedback.getAppointmentId(),
            newFeedback.getTargetId(),
            String.valueOf(newFeedback.getRating()),
            newFeedback.getComment(),
            formattedSubmitTime
        };
        
        FileManager.updateData(
            false,
            newFeedbackId,
            feedbackHeader,
            feedbackData,
            FilePath.FEEDBACK.get(),
            null,
            "Feedback submitted successfully."
        );
        
        return true;
    }
    
    private String generateFeedbackId() throws IOException{
        String feedbackId;
        
        do{
            feedbackId = IdGenerator.generateId("feedback");
        }while(feedbackIdExists(feedbackId));
        
        return feedbackId;
    }
    
    private boolean feedbackIdExists(String feedbackId) throws IOException{
        ArrayList<String[]> feedbacks = FileManager.readFile(FilePath.FEEDBACK.get());
        
        for(String[] feedback : feedbacks){
            if(feedback.length > 0 && feedback[0].equals(feedbackId)){
                return true;
            }
        }
        
        return false;
    }
    
    public boolean submitDoctorFeedback(String appointmentId, int rating, String comment) throws IOException{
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
        
        if(feedbackAlreadySubmitted("Doctor", appointmentId)){
            return false;
        }
        
        return submitFeedback("Doctor", appointmentId, doctorName, rating, comment);
    }
    
    public boolean submitClinicVisitFeedback(String appointmentId, int rating, String comment)throws IOException{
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
        
        if(feedbackAlreadySubmitted("Clinic Visit", appointmentId)){
            return false;
        }
        
        return submitFeedback("Clinic Visit", appointmentId, "-", rating, comment);
    }
}
