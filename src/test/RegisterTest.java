/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package test;

import handler.RegisterHandler;
import java.io.IOException;

public class RegisterTest {

    public static void main(String[] args) {
        try{
            String registerResult = RegisterHandler.registerPatient("JYP","711213101234","jyp@gmail.com","0123456789","0198765432","123 Jalan JYPE", "P@ssw0rd");
            
            if (registerResult == null){
                System.out.println("Registration successful.");
            }else{
                System.out.println("Registration failed: " + registerResult);
            }
        }catch(IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
    
}
