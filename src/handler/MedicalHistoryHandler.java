/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.io.IOException;
import javax.swing.JTable;
import model.FilePath;
import util.FileManager;
import util.IdGenerator;



public class MedicalHistoryHandler {
    private static final String[] headers = {"History ID", "Doctor ID", "Patient ID", "DateTime","Blood Pressure", "Temperature", "Heart Rate",
        "Notes","Rx", "Sig", "Disp", "Rf"};
    

    public static void saveMedicalHistory(String doctorId, String patientId,
            JTable tableVitalSigns, String notes, String rx, String sig,
            String disp, String rf) throws IOException {

        for (int i = 0; i < tableVitalSigns.getRowCount(); i++) {

            String dateTime = tableVitalSigns.getValueAt(i, 0).toString();
            String systolic = tableVitalSigns.getValueAt(i, 1).toString();
            String diastolic = tableVitalSigns.getValueAt(i, 2).toString();
            String temperature = tableVitalSigns.getValueAt(i, 3).toString();
            String heartRate = tableVitalSigns.getValueAt(i, 4).toString();

            String bloodPressure = systolic + "/" + diastolic;
            String historyId = IdGenerator.generateId("medicalHistory");

            String[] medicalHistoryData = {
                historyId, doctorId, patientId, dateTime, bloodPressure,
                temperature, heartRate, notes, rx, sig, disp, rf
            };

            FileManager.updateData(
                    false, historyId, headers, medicalHistoryData,
                    FilePath.MEDICAL_HISTORY.get(), null, null
            );
        }
    }    
}