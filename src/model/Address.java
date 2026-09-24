/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Address {
    private String street, postcode, city, state;
    
    public Address(String street, String postcode, String city, String state){
        
        setStreet(street);
        setPostcode(postcode);
        setCity(city);
        setState(state);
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
    
    public void setStreet(String street){
        if (street != null){
            this.street = street.trim();
        }else{
            this.street = "";
        }
    }
    
    public void setPostcode(String postcode){
        if (postcode != null){
            this.postcode = postcode.trim();
        }else{
            this.postcode = "";
        }
    }
    
    public void setCity(String city){
        if (city != null){
            this.city = city.trim();
        }else{
            this.city = "";
        }
    }
    
    public void setState(String state){
        if(state != null){
            this.state = state.trim();
        }else{
            this.state = "";
        }
    }
    
    @Override
    public String toString(){
        return "\n" + street + ",\n" + postcode + " " + city + ",\n" + state;
    }
    
    // Try to split the full address
    public static String[] prefillAddress(String fullAddress){
        
        String street = fullAddress.trim();
        String postcode = "";
        String city = "";
        String state = "";
        
        String[] addressParts = fullAddress.split(",");
        
        int postcodeIndex = -1;
        
        for(int i = 0; i < addressParts.length; i++){
            
            String currentPart = addressParts[i].trim();
            
            if(currentPart.matches("^\\d{5}.*")){
                
                postcodeIndex = i;
                
                String[] postcodeCity = currentPart.split("\\s+",2);
                
                postcode = postcodeCity[0];
                
                if(postcodeCity.length > 1){
                    city = postcodeCity[1];
                }
                
                break;
            }
        }
        
        if (postcodeIndex != -1){
            street = "";
            
            for(int i = 0; i < postcodeIndex; i++){
                
                street += addressParts[i].trim();
                
                if (i < postcodeIndex - 1){
                    street += ", ";
                }
            }
            
            if(postcodeIndex + 1 < addressParts.length){
                state = addressParts[postcodeIndex + 1].trim();
            }
        }
        
        return new String[]{
            street,
            postcode,
            city,
            state
        };
    }
}
