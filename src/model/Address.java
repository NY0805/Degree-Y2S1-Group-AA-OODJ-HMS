/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import util.Validator;

public class Address {
    private String street, postcode, city, state;
    
    public Address(String street, String postcode, String city, String state){
        
        String streetError = setStreet(street);
        if(streetError != null){
            System.out.println(streetError);
        }
        
        String postcodeError = setPostcode(postcode);
        if(postcodeError != null){
            System.out.println(postcodeError);
        }
        
        String cityError = setCity(city);
        if(cityError != null){
            System.out.println(cityError);
        }
        
        String stateError = setState(state);
        if(stateError != null){
            System.out.println(stateError);
        }
    }
    
    public String getStreet(){
        return street;
    }
    
    public String getPostcode(){
        return postcode;
    }
    
    public String getCity(){
        return city;
    }
    
    public String getState(){
        return state;
    }
    
    public String setStreet(String street){
        String error = Validator.validateStreet(street);
        if(error != null){
            return error;
        }else{
            this.street = street.trim();
            return null;
        }
    }
    
    public String setPostcode(String postcode){
        String error = Validator.validatePostcode(postcode);
        if(error != null){
            return error;
        }else{
            this.postcode = postcode.trim();
            return null;
        }
    }
    
    public String setCity(String city){
        String error = Validator.validateCity(city);
        if(error != null){
            return error;
        }else{
            this.city = city.trim();
            return null;
        }
    }
    
    public String setState(String state){
        String error = Validator.validateState(state);
        if(error!= null){
            return error;
        }else{
            this.state = state.trim().toUpperCase();
            return null;
        }
    }
    
    @Override
    public String toString(){
        return "\n" + street + ",\n" + postcode + " " + city + ",\n" + state;
    }
}
