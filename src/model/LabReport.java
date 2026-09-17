package model;

import java.io.IOException;
import util.FileManager;
import util.IdGenerator;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author jx102
 */
public class LabReport {
    private static final String[] requestHeader = {"Lab Request ID", "Patient ID", "Requested By", "Report Type", "Priority", "Remarks"};
    private static final String labRequestFile = FilePath.LAB_REQUEST.get();    
    
    public static void saveLabRequest(String patientId, String doctorId, String reportType, String priority, String remarks) throws IOException{
        String labRequestId = IdGenerator.generateId("lab_request");
        
        String [] requestData = {
            labRequestId,
            patientId,
            doctorId,
            reportType,
            priority,
            remarks
        };
        
        FileManager.updateData(false, labRequestId, requestHeader, requestData, labRequestFile, null, null);
    }
}
