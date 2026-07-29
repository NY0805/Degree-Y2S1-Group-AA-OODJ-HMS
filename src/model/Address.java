/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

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
        if (street == null || street.trim().isEmpty()){
            return "Street address cannot be empty.";
        }
        this.street = street.trim();
        return null;
    }
    
    public String setPostcode(String postcode){
        if (postcode == null || postcode.trim().isEmpty()|| !postcode.trim().matches("\\d{5}")){
            return "Postcode cannot be empty.";
        }
        this.postcode = postcode.trim();
        return null;
    }
    
    public String setCity(String city){
        if (city == null || city.trim().isEmpty()){
            return "City cannot be empty.";
        }
        this.city = city.trim();
        return null;
    }
    
    public String setState(String state){
        
        if (state == null || state.trim().isEmpty()){
            return "State cannot be empty.";
        }
        
        this.state = state.trim().toUpperCase();
        return null;
    }
    
    @Override
    public String toString(){
        return "\n" + street + ",\n" + postcode + " " + city + ",\n" + state;
    }
}
