/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class Assessment {
    private String id, assessmentName, assessmentDesc, assessementStatus;
    private double assessmentFee;
    private int assessmentDuration;
    private String[] headers = {"Assessment ID", "Assessment Name", "Description", "Assessment Fee (RM)", 
        "Assessment Duration (minutes)", "Status"};
    private String assessmentFile = FilePath.ASSESSMENT.get();
    
    public void createAssessment(String id, String[] assessmentData) throws IOException {        
        FileManager writeAssessmentFile = new FileManager();
        writeAssessmentFile.updateData(false, id, headers, assessmentData, assessmentFile, null, "Assessment created successfully!");        
    }
    
    public void updateAssessment(String id, String[] assessmentData) throws IOException {
        FileManager updateAssessmentFile = new FileManager();
        updateAssessmentFile.updateData(true, id, headers, assessmentData, assessmentFile, "Assessment updated successfully!", null);    
    }
}
