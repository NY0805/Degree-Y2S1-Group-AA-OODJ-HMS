/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package model;
import java.util.Scanner;

public class TestMain {

    public static void main(String[] args) {
        
        Scanner sc = new Scanner(System.in);
        
        System.out.print("Enter UserID: ");
        String userId = sc.nextLine();
        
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
        
        Address address = new Address(street,postcode,city,state);
        PatientTest patient = new PatientTest(userId, name, icNum, password, email, phoneNum, emergencyNum, address);
        
        System.out.println("\n====== RESULT =====");
        System.out.println("Name: " + patient.getName());
        System.out.println("Role: " + patient.getRole());
        System.out.println("IC Number: " + patient.getIcNum());
        System.out.println("Gender: " + patient.getGender());
        System.out.println("DOB: " + patient.getDob());
        System.out.println("Email: " + patient.getEmail());
        System.out.println("Phone: " + patient.getPhoneNum());
        System.out.println("Emergency Contact: " + patient.getEmergencyNum());
        System.out.println("Address: " + patient.getAddress());
        
        sc.close();
    }
    
}
