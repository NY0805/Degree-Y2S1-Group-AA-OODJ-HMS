/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;

public class VitalSign {
    private String vitalSignId, patientId, recordedBy;
    private LocalDateTime recordedAt;
    private double height, weight;
    private int heartRate, systolicBP, diastolicBP;
    private String[] headers = {"Vital Sign ID", "Patient ID", "Recorded By", "Recorded At", "Height", "Weight", "Heart Rate", "SystolicBP","DiastolicBP"};
    File x = new File("patient_sign.txt");
    
    
    public VitalSign(String vitalSignId, String patientId, String recordedBy, double height, double weight,
            int heartRate, int systolicBP, int diastolicBP){
        this.vitalSignId = vitalSignId;
        this.patientId = patientId;
        this.recordedBy = recordedBy;
        this.recordedAt = LocalDateTime.now();
        this.height = height;
        this.weight = weight;
        this.heartRate = heartRate;
        this.systolicBP = systolicBP;
        this.diastolicBP = diastolicBP;

            
        }
    
    
}
