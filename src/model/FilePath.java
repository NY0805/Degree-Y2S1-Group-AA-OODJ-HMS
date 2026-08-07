/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package model;

public enum FilePath {
    
    USER("src/data/users.txt"),
    PATIENT("src/data/patients.txt");
    
    private final String path;
    
    FilePath(String path){
        this.path = path;
    }
    
    public String getPath(){
        return path;
    }
}
