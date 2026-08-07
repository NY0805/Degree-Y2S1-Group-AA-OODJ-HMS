/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package test;

import handler.RegisterHandler;

public class RegisterTest {

    public static void main(String[] args) {
        String info = RegisterHandler.registerPatient("JYP","711213101234","jyp@gmail.com","0123456789","0198765432","123, Jalan 456, Taman 789, 41200 Klang, Selangor", "P@ssw0rd123");
        if(info == null){
            System.out.println("Registration successful.");
        }else{
            System.out.println("Registration failed: " + info);
        }
    }
    
}
