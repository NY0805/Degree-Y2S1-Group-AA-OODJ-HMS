/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;
import util.Validator;

public class Feedback {
   
    private final String feedbackId, patientId, doctorId, appointmentId;
    private int rating;
    private String comment;
    private final LocalDateTime submitTime;
    
    public Feedback(String feedbackId, String patientId, String doctorId, String appointmentId, int rating, String comment, LocalDateTime submitTime){
        
        this.feedbackId = feedbackId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.submitTime = submitTime;
        
        
        String ratingError = setRating(rating);
        if(ratingError != null){
            System.out.println(ratingError);
        }
        
        String commentError = setComment(comment);
        if (commentError != null){
            System.out.println(commentError);
        } 
    }
    
    public String getFeedbackId(){
        return feedbackId;
    }
    
    public String getPatientId(){
        return patientId;
    }
    
    public String getDoctorId(){
        return doctorId;
    }
    
    public String getAppointmentId(){
        return appointmentId;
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
    
    public String toFileString(){
        return feedbackId + "|" + patientId + "|" + doctorId + "|" + appointmentId + "|" + rating + "|" + comment + "|" + submitTime;
    }
}
