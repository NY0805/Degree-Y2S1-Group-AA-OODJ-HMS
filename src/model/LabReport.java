package model;

import java.io.IOException;
import util.FileManager;
import util.IdGenerator;

public class LabReport {
    private static final String[] requestHeader = {"Lab Request ID", "Patient ID", "Requested By", "Report Type", "Priority", "Status", "Remarks"};
    private static final String labRequestFile = FilePath.LAB_REQUEST.get();

    public static void saveLabRequest(String patientId, String doctorId, String reportType, String priority, String remarks) throws IOException {
        String labRequestId = IdGenerator.generateId("lab_request");

        String[] requestData = {
            labRequestId,
            patientId,
            doctorId,
            reportType,
            priority,
            "Pending",   // new requests start Pending; admin updates status via Lab Reports page
            remarks
        };

        FileManager.updateData(false, labRequestId, requestHeader, requestData, labRequestFile, null, null);
    }
}