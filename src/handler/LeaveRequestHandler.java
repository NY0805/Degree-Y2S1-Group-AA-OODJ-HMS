/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import Medical_Manager.LeaveRequest;
import java.io.IOException;
import java.time.LocalDate;
import model.FilePath;
import util.FileManager;
import util.IdGenerator;
/**
 *
 * @author jx102
 */
public class LeaveRequestHandler {

    public static void submitRequest(String doctorName, String leaveType, String description, int days) throws IOException {

    String requestId = IdGenerator.generateId("leaveType");
    String requestDate = LocalDate.now().toString();

    LeaveRequest request = new LeaveRequest(
            requestId,
            doctorName,
            leaveType,
            requestDate,
            description,
            days,
            "Pending"
    );

    FileManager.updateData(
            false,
            null,
            request.getRequestHeader(),
            request.leaveRequestArrayList(),
            FilePath.LEAVE_REQUEST.get(),
            null,
            "Leave request submitted successfully!"
    );
    }
}