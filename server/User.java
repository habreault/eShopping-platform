package eShop;
/*
 * This file contains the User class with the basic features of the User class
 * the User class is the parent of Shopper and Admin, where it holds the users
 * name, and other identifies/accounts 
 * contributors: Fatema Y. 
 * date: 11/18/2026
 */
public class User {
  //****the attributes of User
  private String firstName; 
  private String lastName; 
  private String emailAddress; 
  private String phoneNumber; 
  private Account userAccount; 
  
  //****methods of User
  
  //constructor takes in Account from main program when the guest user decides to 
  //create an account and become shopper
  public User(String fName, String lName, String email, String phoneNum, Account newAcc) {
	  this.firstName = fName; 
	  this.lastName = lName; 
	  this.emailAddress = email; 
	  this.phoneNumber = phoneNum; 
	  this.userAccount = newAcc; 
  }
  
  public boolean userLogIn(String userName, String password) {

      return userAccount.validateLogIn(userName, password);
  }
  
  //mutators and accessors 
  public String getFirstName() {
      return firstName;
  }

  // Get full name
  public String getFullName() {
      return firstName + " " + lastName;
  }
  
  
}
