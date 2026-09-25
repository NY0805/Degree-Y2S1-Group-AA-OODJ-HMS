/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import util.FileManager;
import util.SearchFunction;

public class Appointment {
    
    private String slotId, doctorId, patientId, patientName, status;
    private LocalDateTime start_time;
    private LocalDateTime end_time;
    private static final String[] headers = {"Slot ID", "Date", "Patient ID","Patient Name", "Start Time", "End Time", "Status", "Appointment Type", "Service ID", "Reserved Slot IDs"};
    private static String appointmentFile = FilePath.APPOINTMENT.get();
    
    
    public Appointment(String slotId, String doctorId, String patientId, String patientName, String status){
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.status = status;
    }
    
    public Appointment(String patientId){
        this.patientId = patientId;
    }
    
    // Getters
    public String getSlotId(){return slotId;}
    public String getDoctorId(){return doctorId;}
    public String getPatientId(){return patientId;}
    public String getPatientName(){return patientName;}
    public String getStatus(){return status;}
    public double getConsultationBaseFee() {
        try {
            ArrayList<String[]> settings = FileManager.readFile(FilePath.SETTINGS.get());
            for (String[] setting : settings) {
                if (setting[0].equals("BASE_FEE")) {
                    return Double.parseDouble(setting[1]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return 0;
    }
    
    //Setters
    public void setStatus(String status){this.status = status;}
    public void setStartTime(LocalDateTime start_time){this.start_time = start_time;}
    public void setEndTime(LocalDateTime end_time){this.end_time = end_time;}
    
    
    // Save/update status to file
    public static void updateAppointmentStatus(String slotId, String[] appointmentData) throws IOException{
        SearchFunction search = new SearchFunction(appointmentFile, slotId);
        String[] storedAppointment = search.searchDataById();
        
        if(storedAppointment != null && storedAppointment.length > appointmentData.length){
            String[] completeAppointment = storedAppointment.clone();
            for(int i = 0; i < appointmentData.length; i++){
                completeAppointment[i] = appointmentData[i];
            }
            
            appointmentData = completeAppointment;
        }
        FileManager.updateData(
            true,
            slotId,
            headers,
            appointmentData,
            appointmentFile,
            "Appointment status updated!",
            null
        );
    }
    
    public ArrayList<String> getSpecialities() throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String> specialities = new ArrayList<>();
        
        for(String[] doctor : doctors){
            if(doctor.length < 3){
                continue;
            }
            
            String departmentId = doctor[2];
            if(departmentId.equals("-")){
                continue;
            }
            
            for(String[] department : departments){
                if(department.length < 2){
                    continue;
                }
                
                if(department[0].equals(departmentId)){
                    String departmentName = department[1];
                    
                    if(!specialities.contains(departmentName)){
                        specialities.add(departmentName);
                    }
                    
                    break;
                }
            }
        }
        
        return specialities;
    }
    
    public ArrayList<String[]> getDoctorsBySpeciality(String speciality) throws IOException{
        ArrayList<String[]> doctors = FileManager.readFile(FilePath.DOCTOR.get());
        ArrayList<String[]> departments = FileManager.readFile(FilePath.DEPARTMENT.get());
        ArrayList<String[]> matchingDoctors = new ArrayList<>();
        
        String selectedDepartmentId = null;
        
        for(String[] department : departments){
            if(department.length >= 2 && department[1].equals(speciality)){
                selectedDepartmentId = department[0];
                break;
            }
        }
        
        if(selectedDepartmentId == null){
            return matchingDoctors;
        }
        
        for(String[] doctor : doctors){
            if(doctor.length >= 3 && doctor[2].equals(selectedDepartmentId)){
                 matchingDoctors.add(doctor);
            }
        }
        
        return matchingDoctors;
    }
    
    public ArrayList<String[]> getAvailableSlots() throws IOException{
        ArrayList<String[]> slots = FileManager.readFile(FilePath.SLOT_AVAILABILITY.get());
        ArrayList<String[]> availableSlots = new ArrayList<>();
        for(String[] slot : slots){
            if(slot.length <7){
                continue;
            }
            
            if(!slot[6].equals("Available")){
                continue;
            }
            
            String[] existingAppointment = getAppointmentById(slot[0]);
            
            
            if(existingAppointment != null){

                if(existingAppointment.length < 7){
                    continue;
                }

                String appointmentStatus = existingAppointment[6];

                if(appointmentStatus.equalsIgnoreCase("Pending")|| appointmentStatus.equalsIgnoreCase("Completed")){
                    continue;
                }
            }
                        
            String storedDate = slot[4].split(",")[0].trim();
            LocalDate slotDate;
            
            try{
                slotDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu"));
            }catch(Exception e){
                continue;
            }
            
            if(slotDate.isBefore(LocalDate.now())){
                continue;
            }
            
            String formattedDate = slotDate.toString();
            
            String[] displayData = {
                slot[0],
                slot[1],
                slot[2],
                formattedDate,
                slot[3]
            };
            
            availableSlots.add(displayData);
        }
        return availableSlots;
    }
    
    private String[] getAppointmentById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.APPOINTMENT.get(), slotId);
        return search.searchDataById();
    }
    
    public ArrayList<String[]> searchAvailableSlots(String speciality, String doctorName, String date) throws IOException{
        ArrayList<String[]> slots = getAvailableSlots();
        ArrayList<String[]> availableSlots = new ArrayList<>();
        for(String[] slot : slots){
            
            if(slot[1].equals(doctorName) && slot[2].equals(speciality) && slot[3].equals(date)){
                availableSlots.add(slot);
            } 

        }
        
        return availableSlots;
    }
    
        
    public ArrayList<String[]> searchAvailableCheckupSlots(String speciality, String doctorName, String date, int requiredDuration) throws IOException{
        ArrayList<String[]> availableSlots = searchAvailableSlots(speciality, doctorName, date);
        ArrayList<String[]> suitableStartingSlots = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
        
        availableSlots.sort((firstSlot, secondSlot) -> { 
            LocalTime firstTime = LocalTime.parse(firstSlot[4].split("\\s*-\\s*")[0], timeFormatter);
            LocalTime secondTime = LocalTime.parse(secondSlot[4].split("\\s*-\\s*")[0], timeFormatter);
            return firstTime.compareTo(secondTime);
        });
        
        for(int i = 0; i < availableSlots.size(); i++){
            String[] firstSlot = availableSlots.get(i);
            String[] firstTimeParts = firstSlot[4].split("\\s*-\\s*");
            LocalTime checkupStart = LocalTime.parse(firstTimeParts[0], timeFormatter);
            LocalTime expectedNextStart = checkupStart;
            int availableDuration = 0;
            
            for(int j = i; j < availableSlots.size(); j++){
                String[] currentSlot = availableSlots.get(j);
                String[] timeParts = currentSlot[4].split("\\s*-\\s*");
                
                LocalTime slotStart = LocalTime.parse(timeParts[0], timeFormatter);
                LocalTime slotEnd = LocalTime.parse(timeParts[1], timeFormatter);
                
                if(!slotStart.equals(expectedNextStart)){
                    break;
                }
                
                int slotDuration = (int) java.time.Duration.between(slotStart, slotEnd).toMinutes();
                availableDuration += slotDuration;
                expectedNextStart = slotEnd;
                
                if(availableDuration >= requiredDuration){
                    String[] displaySlot = firstSlot.clone();
                    LocalTime checkupEnd = checkupStart.plusMinutes(requiredDuration);
                    displaySlot[4]= checkupStart.format(DateTimeFormatter.ofPattern("HH:mm")) + " - " + checkupEnd.format(DateTimeFormatter.ofPattern("HH:mm"));
                    suitableStartingSlots.add(displaySlot);
                    break;
                }
            }
        }
        return suitableStartingSlots;
    }

    public ArrayList<String[]> getAvailableCheckupSlots(Checkup checkup) throws IOException{
        ArrayList<String[]> suitableSlots = new ArrayList<>();

        if(checkup == null){
            return suitableSlots;
        }

        ArrayList<String[]> availableSlots = getAvailableSlots();
        ArrayList<String> searchedGroups = new ArrayList<>();

        for(String[] slot : availableSlots){
            if(slot.length < 5){
                continue;
            }

            String doctorName = slot[1];
            String speciality = slot[2];
            String date = slot[3];

            if(!speciality.equalsIgnoreCase(checkup.getCheckupCategory())){
                continue;
            }

            String groupKey = doctorName + "|" + date;

            if(searchedGroups.contains(groupKey)){
                continue;
            }

            searchedGroups.add(groupKey);

            ArrayList<String[]> matchingSlots = searchAvailableCheckupSlots(
                    checkup.getCheckupCategory(),
                    doctorName,
                    date,
                    checkup.getCheckupDuration());

            suitableSlots.addAll(matchingSlots);
        }

        suitableSlots.sort((first, second) ->{int dateComparison = first[3].compareTo(second[3]);
            if (dateComparison != 0){
                return dateComparison;
            }
            return first[4].compareTo(second[4]);
        });

        return suitableSlots;
    }
           
    public boolean bookAppointment(String slotId) throws IOException{
        String[] slot = getSlotById(slotId);
        if(slot == null || slot.length < 7){
            return false;
        }
        
        if(!slot[6].equals("Available")){
            return false;
        }
        
        String[] existingAppointment = getAppointmentById(slotId);
        if(existingAppointment != null && (existingAppointment.length < 7 || !existingAppointment[6].equals("Cancelled"))){
            return false;
        }
        
        boolean appointmentExists = existingAppointment != null;
        String patientName = getPatientName(patientId);
        
        if(patientName == null){
            return false;
        }
        
        String[] timeParts = slot[3].split("\\s*-\\s*");
        if(timeParts.length != 2){
            return false;
        }
        
        String appointmentDate;
        String startTime;
        String endTime;
        
        try{
            String storedDate = slot[4].split(",")[0].trim();
            appointmentDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu")).toString();
            DateTimeFormatter inputTime = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputTime = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            startTime = LocalTime.parse(timeParts[0].trim(), inputTime).format(outputTime);
            endTime = LocalTime.parse(timeParts[1].trim(), inputTime).format(outputTime);
        }catch(Exception e){
            return false;
        }

        String[] appointmentData = {
            slot[0],
            appointmentDate,
            patientId,
            patientName,
            startTime,
            endTime,
            "Pending",
            "Consultation",
            "-",
            slot[0]
        };
        
        FileManager.updateData(appointmentExists, slotId, headers, appointmentData, FilePath.APPOINTMENT.get(), null, null);
        String[] updatedSlot = slot.clone();
        updatedSlot[6] = "Booked";
        FileManager.updateData(true, slotId, SlotAvailability.HEADERS, updatedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
        
        Invoice invoice = new Invoice(
                patientId, 
                slotId, 
                "-",
                "Consultation",
                getConsultationBaseFee(),
                appointmentDate
        );        
        invoice.saveInvoice();
        
        return true;
    }
    
    private String getPatientName(String patientId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.USER.get(), patientId);
        String[] user = search.searchDataById();
        if(user == null || user.length < 3){
            return null;
        }
        
        return user[2];
    }
    
    public ArrayList<String[]> getPatientAppointments() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> patientAppointments = new ArrayList<>();
        
        for(String[] appointment : appointments){
            if(appointment.length < 7){
                continue;
            }
            
            if(!appointment[2].equals(patientId)){
                continue;
            }
                        
            String doctorName = "Unavailable";
            String speciality = "Unavailable";
            
            String[] slot = getSlotById(appointment[0]);
            if(slot != null && slot.length >= 3){
                doctorName = slot[1];
                speciality = slot[2];
            }
            
            String appointmentType = "Consultation";
            if(appointment.length >= 8 && appointment[7] != null && !appointment[7].isBlank()){
                appointmentType = appointment[7];
            }
            
            String time = appointment[4] + " - " + appointment[5];
            String[] displayData = {
                appointment[0],
                doctorName,
                speciality,
                appointment[1],
                time,
                appointment[6],
                appointmentType
            };
            
            patientAppointments.add(displayData);
        }
        
        patientAppointments.sort((first, second) -> first[0].compareToIgnoreCase(second[0]));
        return patientAppointments;
    }
    
    public boolean cancelAppointment(String slotId) throws IOException{
        String[] appointment = getAppointmentById(slotId);
        if(appointment == null || appointment.length < 7){
            return false;
        }
        
        if(!appointment[2].equals(patientId) ||!appointment[6].equals("Pending")){
            return false;
        }
        
        String[] cancelledAppointment = appointment.clone();
        cancelledAppointment[6] = "Cancelled";
        
        FileManager.updateData(true, slotId, headers, cancelledAppointment, FilePath.APPOINTMENT.get(), null, null);
        
        String reservedIds = slotId;
        
        if(appointment.length >= 10 && appointment[9]!= null && !appointment[9].isBlank() && !appointment[9].equals("-")){
            reservedIds = appointment[9];
        }
        
        for(String reservedId : reservedIds.split(",")){
            reservedId = reservedId.trim();
            String[] reservedSlot = getSlotById(reservedId);
            if(reservedSlot == null || reservedSlot.length <7){
                continue;
            }
            
            String[] releasedSlot = reservedSlot.clone();
            releasedSlot[6] = "Available";
            FileManager.updateData(true, reservedId, SlotAvailability.HEADERS, releasedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
        }
        
        if(appointment.length >= 8 && appointment[7].equals("Checkup")){
            Invoice invoice = new Invoice(slotId);
            invoice.cancelInvoice();
        }
        
        return true;
    }
    
    public boolean rescheduleAppointment(String oldSlotId, String newSlotId) throws IOException{
        if(oldSlotId.equals(newSlotId)){
            return false;
        }
        
        String[] oldAppointment = getAppointmentById(oldSlotId);
        String[] oldSlot = getSlotById(oldSlotId);
        String[] newSlot = getSlotById(newSlotId);
        if(oldAppointment == null || oldSlot == null || newSlot == null || oldAppointment.length < 7 || oldSlot.length < 7 || newSlot.length < 7){
            return false;
        }
        
        if(!oldAppointment[2].equals(patientId)){
            return false;
        }
        
        if(!oldAppointment[6].equals("Pending")){
            return false;
        }
        
        if(!newSlot[6].equals("Available")){
            return false;
        }
        
        String[] existingNewAppointment = getAppointmentById(newSlotId);
        if(existingNewAppointment != null && (existingNewAppointment.length < 7 || !existingNewAppointment[6].equals("Cancelled"))){
            return false;
        }
        
        boolean newAppointmentExists = existingNewAppointment != null;
        
        String patientName = getPatientName(patientId);
        if(patientName == null){
            return false;
        }
        
        String[] timeParts = newSlot[3].split("\\s*-\\s*");
        if(timeParts.length != 2){
            return false;
        }
        
        String newDate;
        String newStartTime;
        String newEndTime;
        
        try{
            String storedDate = newSlot[4].split(",")[0].trim();
            newDate = LocalDate.parse(storedDate, DateTimeFormatter.ofPattern("dd/MM/uuuu")).toString();
            DateTimeFormatter inputTime = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputTime = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            newStartTime = LocalTime.parse(timeParts[0].trim(), inputTime).format(outputTime);
            newEndTime = LocalTime.parse(timeParts[1].trim(), inputTime).format(outputTime);
        }catch(Exception e){
            return false;
        }
        
        String[] oldAppointmentData = oldAppointment.clone();
        oldAppointmentData[6] = "Cancelled";
        String[] newAppointmentData = {newSlotId, newDate, patientId, patientName, newStartTime, newEndTime, "Pending", "Consultation", "-", newSlotId};
        String[] releasedOldSlot = oldSlot.clone();
        releasedOldSlot[6] = "Available";
        String[] bookedNewSlot = newSlot.clone();
        bookedNewSlot[6] = "Booked";

         // old (appointment)
         FileManager.updateData(true, oldSlotId, headers, oldAppointmentData, FilePath.APPOINTMENT.get(), null, null);
         
         // new (appointment)
         FileManager.updateData(newAppointmentExists, newSlotId, headers, newAppointmentData, FilePath.APPOINTMENT.get(), null, null);
         
         // old (slot)
        FileManager.updateData(true, oldSlotId, SlotAvailability.HEADERS, releasedOldSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
         
         // new (slot)
        FileManager.updateData(true, newSlotId, SlotAvailability.HEADERS, bookedNewSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
         
         return true;
    }
    
    public boolean rescheduleCheckup(String oldSlotId, String newSlotId, Checkup checkup) throws IOException{

        if(oldSlotId.equals(newSlotId) || checkup == null){
            return false;
        }

        String[] oldAppointment = getAppointmentById(oldSlotId);

        if(oldAppointment == null || oldAppointment.length < 10){
            return false;
        }

        if(!oldAppointment[2].equals(patientId) || !oldAppointment[6].equalsIgnoreCase("Pending")|| !oldAppointment[7].equalsIgnoreCase("Checkup")){
            return false;
        }

        ArrayList<String[]> requiredSlots = getRequiredCheckupSlots(newSlotId, checkup.getCheckupDuration());

        if(requiredSlots.isEmpty()){
            return false;
        }

        String[] firstSlot = requiredSlots.get(0);
        String newDate = firstSlot[3];

        String[] existingNewAppointment = getAppointmentById(newSlotId);

        if(existingNewAppointment != null && (existingNewAppointment.length < 7 || !existingNewAppointment[6].equalsIgnoreCase("Cancelled"))) {
            return false;
        }

        ArrayList<String[]> newRawSlots = new ArrayList<>();
        ArrayList<String> newReservedIds = new ArrayList<>();

        for(String[] displaySlot : requiredSlots){
            String requiredSlotId = displaySlot[0];
            String[] rawSlot = getSlotById(requiredSlotId);

            if(rawSlot == null || rawSlot.length < 7 || !rawSlot[6].equalsIgnoreCase("Available")){
                return false;
            }
            newRawSlots.add(rawSlot);
            newReservedIds.add(requiredSlotId);
        }

        String newStartTime;
        String newEndTime;
        
        try{
            String[] timeParts = firstSlot[4].split("\\s*-\\s*");
            if(timeParts.length != 2){
                return false;
            }

            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            LocalTime start = LocalTime.parse(timeParts[0].trim(), inputFormatter);
            LocalTime end = start.plusMinutes(checkup.getCheckupDuration());

            newStartTime = start.format(outputFormatter);
            newEndTime = end.format(outputFormatter);
        }catch(Exception e){
            return false;
        }

        String patientName = getPatientName(patientId);
        if(patientName == null){
            return false;
        }

        String newReservedSlotIds = String.join(", ", newReservedIds);
        
        String[] newAppointmentData ={
            newSlotId,
            newDate,
            patientId,
            patientName,
            newStartTime,
            newEndTime,
            "Pending",
            "Checkup",
            checkup.getCheckupId(),
            newReservedSlotIds
        };

        String[] oldAppointmentData = oldAppointment.clone();
        oldAppointmentData[6] = "Cancelled";
        FileManager.updateData(true, oldSlotId, headers, oldAppointmentData, FilePath.APPOINTMENT.get(), null, null);

        boolean newAppointmentExists = existingNewAppointment != null;
        FileManager.updateData(newAppointmentExists, newSlotId, headers, newAppointmentData, FilePath.APPOINTMENT.get(), null, null);
        

        String oldReservedIds = oldSlotId;
        if(oldAppointment[9] != null && !oldAppointment[9].isBlank() && !oldAppointment[9].equals("-")){
            oldReservedIds = oldAppointment[9];
        }
        
        for(String reservedId : oldReservedIds.split(",")){
            reservedId = reservedId.trim();
            String[] oldRawSlot = getSlotById(reservedId);
            if (oldRawSlot == null || oldRawSlot.length < 7){
                continue;
            }
            String[] releasedSlot = oldRawSlot.clone();
            releasedSlot[6] = "Available";
            FileManager.updateData(true, reservedId, SlotAvailability.HEADERS, releasedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null);
        }

        for(String[] rawSlot : newRawSlots){
            String reservedId = rawSlot[0];
            String[] bookedSlot = rawSlot.clone();
            bookedSlot[6] = "Booked";
            FileManager.updateData(true, reservedId, SlotAvailability.HEADERS, bookedSlot, FilePath.SLOT_AVAILABILITY.get(), null, null );
        }

        Invoice invoice = new Invoice(oldSlotId);
        invoice.rescheduleInvoice(newSlotId, newDate);
        return true;
    }
    
    public String[] getUpcomingAppointment() throws IOException{
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        String[] nearestAppointment = null;
        LocalDateTime nearestDateTime = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd h:mm a", java.util.Locale.ENGLISH);
        LocalDateTime currentDateTime = LocalDateTime.now();    
        
        for(String[] appointment : appointments){
            if(appointment.length < 7){
                continue;
            }
            
            if(!appointment[2].equals(patientId) || !appointment[6].equals("Pending")){
                continue;
            }
            
            try{
                LocalDateTime appointmentDateTime = LocalDateTime.parse(appointment[1] + " " + appointment[4], formatter);
                if(appointmentDateTime.isBefore(currentDateTime)){
                    continue;
                }
                
                if(nearestDateTime == null || appointmentDateTime.isBefore(nearestDateTime)){
                    nearestDateTime = appointmentDateTime;
                    nearestAppointment = appointment;
                }
            }catch(Exception e){
                System.out.println("Cannot read appointment date.");
            }
        }
        
        if(nearestAppointment == null){
            return null;
        }
        
        String doctorName = "Unavailable";
        String[] slot = getSlotById(nearestAppointment[0]);
        if(slot != null && slot.length >= 2){
            doctorName = slot[1];
        }
        
        return new String[]{
            nearestAppointment[1],
            nearestAppointment[4] + " - " + nearestAppointment[5],
            doctorName,
            nearestAppointment[6]
        };
    }
    
    private String[] getSlotById(String slotId) throws IOException{
        SearchFunction search = new SearchFunction(FilePath.SLOT_AVAILABILITY.get(), slotId);
        return search.searchDataById();
    }
    
    private ArrayList<String[]> getRequiredCheckupSlots(String startingSlotId, int requiredDuration) throws IOException{
        ArrayList<String[]> requiredSlots = new ArrayList<>();
        if(requiredDuration <= 0){
            return requiredSlots;
        }
        
        String[] startingSlot = null;
        ArrayList<String[]> allAvailableSlots = getAvailableSlots();
        for(String[] slot: allAvailableSlots){
            if(slot[0].equals(startingSlotId)){
                startingSlot = slot;
                break;
            }
        }
        
        if(startingSlot == null){
            return requiredSlots;
        }
        
        String doctor = startingSlot[1];
        String speciality = startingSlot[2];
        String date = startingSlot[3];
        
        ArrayList<String[]> matchingSlots = searchAvailableSlots(speciality, doctor, date);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("H:mm");
        
        matchingSlots.sort((firstSlot, secondSlot) -> {
            String firstStart = firstSlot[4].split("\\s*-\\s*")[0];
            String secondStart = secondSlot[4].split("\\s*-\\s*")[0];
            LocalTime firstTime = LocalTime.parse(firstStart, timeFormatter);
            LocalTime secondTime = LocalTime.parse(secondStart, timeFormatter);
            return firstTime.compareTo(secondTime);
        });
        
        int startingIndex = -1;
        for(int i = 0; i < matchingSlots.size(); i++){
            if(matchingSlots.get(i)[0].equals(startingSlotId)){
                startingIndex = i;
                break;
            }
        }
        
        if(startingIndex == -1){
            return requiredSlots;
        }
        
        String[] startingTimeParts = matchingSlots.get(startingIndex)[4].split("\\s*-\\s*");
        LocalTime expectedStart = LocalTime.parse(startingTimeParts[0], timeFormatter);
        
        int totalDuration = 0;
        for(int i = startingIndex; i < matchingSlots.size(); i++){
            String[] slot = matchingSlots.get(i);
            String[] timeParts = slot[4].split("\\s*-\\s*");
            LocalTime slotStart = LocalTime.parse(timeParts[0], timeFormatter);
            LocalTime slotEnd = LocalTime.parse(timeParts[1], timeFormatter);
            if(!slotStart.equals(expectedStart)){
                break;
            }
            
            requiredSlots.add(slot);
            
            int slotDuration = (int) java.time.Duration.between(slotStart, slotEnd).toMinutes();
            totalDuration += slotDuration;
            expectedStart = slotEnd;
            
            if(totalDuration >= requiredDuration){
                return requiredSlots;
            }
        }
        
        requiredSlots.clear(); // Not enough consecutive tiime slots
        return requiredSlots;   
    }
    
    public boolean bookCheckup(String startingSlotId, Checkup checkup) throws IOException{
        if (checkup == null){
            return false;
        }
        
        ArrayList<String[]> requiredSlots = getRequiredCheckupSlots(startingSlotId, checkup.getCheckupDuration());
        if(requiredSlots.isEmpty()){
            return false;
        }
        
        String[] firstSlot = requiredSlots.get(0);
        String appointmentDate = firstSlot[3];
        
        String patientName = getPatientName(patientId);
        
        if(patientName == null){
            return false;
        }
        
        String[] existingAppointment = getAppointmentById(startingSlotId);
        if(existingAppointment != null && (existingAppointment.length < 7 || !existingAppointment[6].equals("Cancelled"))){
            return false;
        }
        
        ArrayList<String[]> rawSlots = new ArrayList<>();
        ArrayList<String> reservedSlotIds = new ArrayList<>();
        
        for(String[] displaySlot :requiredSlots){
            String slotId = displaySlot[0];
            String[] rawSlot = getSlotById(slotId);
            if(rawSlot == null || rawSlot.length < 7 || !rawSlot[6].equals("Available")){
                return false;
            }
            
            rawSlots.add(rawSlot);
            reservedSlotIds.add(slotId);
        }
        String[] firstTimeParts = firstSlot[4].split("\\s*-\\s*");
        if(firstTimeParts.length != 2){
            return false;
        }
        
        String startTime;
        String endTime;
        
        try{
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("H:mm");
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            LocalTime start = LocalTime.parse(firstTimeParts[0].trim(), inputFormatter);
            LocalTime end = start.plusMinutes(checkup.getCheckupDuration());
            startTime = start.format(outputFormatter);
            endTime = end.format(outputFormatter);
        }catch(Exception e){
            return false;
        }
        
        String reservedIds = String.join(", ", reservedSlotIds);
        String[] appointmentData = {
            startingSlotId,
            appointmentDate,
            patientId,
            patientName,
            startTime,
            endTime,
            "Pending",
            "Checkup",
            checkup.getCheckupId(),
            reservedIds
        };
        
        boolean appointmentExists = existingAppointment != null;
        FileManager.updateData(appointmentExists, startingSlotId, headers, appointmentData, FilePath.APPOINTMENT.get(), null, null);
        
        // Mark slots as booked
        for(String[] rawSlot : rawSlots){
            String slotId = rawSlot[0];
            String[] bookedSlot = rawSlot.clone();
            bookedSlot[6] = "Booked";
            FileManager.updateData(true, slotId, SlotAvailability.HEADERS, bookedSlot, FilePath.SLOT_AVAILABILITY.get(),null, null);
        }
        
        Invoice invoice = new Invoice(
                patientId, 
                startingSlotId, 
                checkup.getCheckupId(),
                checkup.getCheckupName(),
                checkup.getCheckupFee(),
                appointmentDate
        );
        
        invoice.saveInvoice();
        return true;
    }
    
    public Checkup getCheckupForAppointment(String appointmentId) throws IOException{
        String[] appointment = getAppointmentById(appointmentId);

        if(appointment == null || appointment.length < 9){
            return null;
        }

        if(!appointment[7].equalsIgnoreCase("Checkup")){
            return null;
        }

        String checkupId = appointment[8];

        if(checkupId == null || checkupId.isBlank() || checkupId.equals("-")){
            return null;
        }

        Checkup checkup = new Checkup();
        return checkup.getCheckupById(checkupId);
    }

    public ArrayList<String[]> getDoctorAppointments(String doctorName) throws IOException {
        ArrayList<String[]> appointments = FileManager.readFile(FilePath.APPOINTMENT.get());
        ArrayList<String[]> doctorAppointments = new ArrayList<>();

        for (String[] appointment : appointments) {
            if (appointment.length < 7) {
                continue;
            }

            String[] slot = getSlotById(appointment[0]);
            if (slot == null || slot.length < 3) {
                continue;
            }

            String slotDoctorName = slot[1]; 

            if (!slotDoctorName.equalsIgnoreCase(doctorName)) {
                continue;
            }

            String speciality = slot[2];

            String appointmentType = "Consultation";
            if (appointment.length >= 8 && appointment[7] != null && !appointment[7].isBlank()) {
                appointmentType = appointment[7];
            }

            String time = appointment[4] + " - " + appointment[5];

            String[] displayData = {
                appointment[0],   // Slot ID
                appointment[2],   // Patient ID
                appointment[3],   // Patient Name
                speciality,
                appointment[1],   // Date
                time,
                appointment[6],   // Status
                appointmentType   
            };

            doctorAppointments.add(displayData);
        }

        doctorAppointments.sort((first, second) -> first[4].compareToIgnoreCase(second[4]));
        return doctorAppointments;
    }    
}
