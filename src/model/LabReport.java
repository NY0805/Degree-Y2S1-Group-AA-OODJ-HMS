package model;

import java.io.IOException;
import java.time.LocalDate;
import util.FileManager;
import util.IdGenerator;

public class LabReport {
    private static final String[] REQUEST_HEADERS = {"Lab Request ID", "Slot ID", "Patient ID", "Requested By", "Report Type", "Amount (RM)",
        "Request Date", "Status", "Report File", "Uploaded By"};
    private static final String labRequestFile = FilePath.LAB_REQUEST.get();

    public static String saveLabRequest(
            String slotId,
            String patientId,
            String requestedBy,
            String reportType,
            Double amount
    ) throws IOException {

        String labRequestId = IdGenerator.generateId("lab_request");

        String[] requestData = {
            labRequestId,
            slotId,
            patientId,
            requestedBy,
            reportType,
            amount.toString(),
            LocalDate.now().toString(),
            "Pending",
            "-",
            "-" 
        };

        FileManager.updateData(
                false,
                null,
                REQUEST_HEADERS,
                requestData,
                labRequestFile,
                null,
                null
        );
        
        return labRequestId;
    }
}