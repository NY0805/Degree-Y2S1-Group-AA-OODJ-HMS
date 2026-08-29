/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import util.Validator;

public class Feedback {
   
    private final String feedbackId, feedbackType, patientId, appointmentId, targetId;
    private int rating;
    private String comment;
    private final LocalDateTime submitTime;
    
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
    
    public String setRating(int rating){
        String error = Validator.validateRating(rating);
        if(error != null){
            return error;
        }else{
            this.rating = rating;
            return null;
        }
    }
    
    public String setComment(String comment){
        if(comment != null){
            this.comment = comment.trim();
        }else{
            this.comment = "";
        }
        return null;
    }
}
