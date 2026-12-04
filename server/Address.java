package eShop;
/*
 * This file contains the address class which is used to store the shoppers address
 * it is related to the shopper only to ship item if needed.
 * contributors: Fatema Y. 
 * date: 11/18/2026
 */
public class Address {
  //the private attributes of the address class
  private String city; 
  private String state; 
  private String street; 
  private String zipCode;
  private String homeNum; 
    
  //the methods of the address class
  public Address(String numH, String street, String city, String state, String zipCode) {
    this.street = street;
    this.city = city;
    this.state = state;
    this.zipCode = zipCode;
    this.homeNum = numH; 
  }
  
  public String getAddress() {
    return (this.homeNum + " " + this.street + "\n" + 
            this.city + ", " + this.state + ", " + this.zipCode);
  }
  
}
