package model;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import util.FileManager;
import util.IdGenerator;

public class LabReport {
    private String labRequestId, slotId, patientId, doctorId, doctorName, reportType;
    private double amount;
    private static final String[] REQUEST_HEADERS = {"Lab Request ID", "Slot ID", "Patient ID", "Requested By", "Report Type", "Amount (RM)",
        "Request Date", "Status", "Report File", "Uploaded By"};
    private static final String labRequestFile = FilePath.LAB_REQUEST.get();
    
    public LabReport(String labRequestId, String slotId, String patientId, String doctorId, String doctorName, String reportType, double amount){
        this.labRequestId =  labRequestId;
        this.slotId = slotId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.reportType = reportType;
        this.amount = amount;
    }
    
    public String getLabRequestId(){
        return labRequestId; 
    }

    public String getSlotId(){
        return slotId;
    }

    public String getPatientId(){
        return patientId;
    }
    
    public String getDoctorId(){
        return doctorId;
    }

    public String getDoctorName(){
        return doctorName;
    }

    public String getReportType(){
        return reportType;
    }

    public double getAmount(){
        return amount;
    }
    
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
    
    public ArrayList<String[]> getLabRequestsByDoctorId(String doctorId) throws IOException {
        ArrayList<String[]> filteredList = new ArrayList<>();
        ArrayList<String[]> allData = FileManager.readFile(FilePath.LAB_REQUEST.get());

        for (String[] row : allData) {
            if (row.length < 4) {
                continue;
            }

            String requestedBy = row[3];
            String docId = "";

            if (requestedBy.contains(" - ")) {
                docId = requestedBy.split(" - ", 2)[0].trim();
            } else {
                docId = requestedBy.trim();
            }

            if (docId.equals(doctorId)) {
                filteredList.add(row);
            }
        }
        return filteredList;
    }
    
    public static String[] getLabRequestById(String labRequestId) throws IOException {
        ArrayList<String[]> allData = FileManager.readFile(FilePath.LAB_REQUEST.get());

        for (String[] row : allData) {
            if (row.length > 0 && row[0].equals(labRequestId)) {
                return row;
            }
        }
        return null;
    }
}