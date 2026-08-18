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
public class ShiftRoster {
    private String id, shiftType, shiftDepartment, shiftDoctorAssigned, shiftHours, shiftScheduleDate;
    private String[] headers = {"Shift ID", "Shift Type", "Department", "Doctor Assigned", "Working Hours", "Schedule Date"};
    private String shiftRosterFile = FilePath.SHIFT_ROSTER.get();

    
    public void addShift(String id, String[] shiftData) throws IOException {
        FileManager writeDepartmentFile = new FileManager();
        writeDepartmentFile.updateData(false, id, headers, shiftData, shiftRosterFile, null, "Shift added successfully!"); 
    }
    
}
