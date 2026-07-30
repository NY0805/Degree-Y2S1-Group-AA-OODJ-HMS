/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package model;
import java.util.Scanner;
import util.IdGenerator;
import java.util.ArrayList;
import java.util.List;

public class TestMain {

    public static void main(String[] args) {
        
        List<User> existingPatients = new ArrayList<>();
        
        Scanner sc = new Scanner(System.in);
        
        int numberForTesting = 1; // can be changed depends on how many patients wanted
        
        for(int i = 1; i <= numberForTesting; i++){
        
            System.out.println("=== PATIENT " + i + " ===");
            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter IC Number: ");
            String icNum = sc.nextLine();

            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Phone Number: ");
            String phoneNum = sc.nextLine();

            System.out.print("Enter Emergency Number: ");
            String emergencyNum = sc.nextLine();

            System.out.print("Enter Street Address: ");
            String street = sc.nextLine();

            System.out.print("Enter Postcode: ");
            String postcode = sc.nextLine();

            System.out.print("Enter City: ");
            String city = sc.nextLine();

            System.out.print("Enter State: ");
            String state = sc.nextLine();
            System.out.println("");

            Address address = new Address(street,postcode,city,state);
            String userId = IdGenerator.generateUserId(existingPatients, PatientTest.ROLE_PREFIX);
            PatientTest patient = new PatientTest(userId, name, icNum, password, email, phoneNum, emergencyNum, address);
            existingPatients.add(patient);
        }
        
        System.out.println("\n====== RESULT =====");
        for(int i =0; i < existingPatients.size(); i ++){
            PatientTest patient = (PatientTest) existingPatients.get(i);
            
            System.out.println("User ID: " + patient.getUserId());
            System.out.println("Name: " + patient.getName());
            System.out.println("Role: " + patient.getRole());
            System.out.println("IC Number: " + patient.getIcNum());
            System.out.println("Gender: " + patient.getGender());
            System.out.println("DOB: " + patient.getDob());
            System.out.println("Email: " + patient.getEmail());
            System.out.println("Phone: " + patient.getPhoneNum());
            System.out.println("Emergency Contact: " + patient.getEmergencyNum());
            System.out.println("Address: " + patient.getAddress());
            System.out.println();
        }
        sc.close();
    }
    
}
