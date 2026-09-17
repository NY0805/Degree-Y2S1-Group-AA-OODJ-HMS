/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import model.FilePath;
import util.FileManager;
import util.IdGenerator;
/**
 *
 * @author jx102
 */
public class LeaveRequestHandler {

    private static final String[] headers = {"Request ID", "Applicant", "Leave Type", "Request Date", "Description", "Days", "Status"};
    private static final String leaveRequestFile = FilePath.LEAVE_REQUEST.get();   
    
    public static void submitRequest(String doctorName, String leaveType, String description, int days, String status) throws IOException {
    String requestId = IdGenerator.generateId("leave_request");
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    String requestDate = LocalDate.now().format(formatter);

    String[] requestData = {
            requestId,
            doctorName,
            leaveType,
            requestDate,
            description,
            String.valueOf(days),
            "Pending"
    };

    FileManager.updateData(
            false,
            null,
            headers,
            requestData,
            leaveRequestFile,
            null,
            "Leave request submitted successfully!"
    );
    }
}
