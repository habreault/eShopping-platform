package eShop;
/*
 * This file contains the Account class. it holds information regarding the user
 * and allows them to change their password
 * contributors: Fatema Y.
 * date: 11/18/2026
 */
public class Account {
  //attributes
  private String username; 
  private String password; 
  
  //methods
  public Account(String userN, String passW){  
    this.username = userN; 
    this.password = passW; 
  }
  public void changePassword(String newPassword) {
    if (newPassword != null && !newPassword.isBlank()) {
        this.password = newPassword;
    }
    else {
    	//THROW EXCEPTION 
    }
  }
  
  public boolean validateLogIn(String userN, String passW) {
    if(this.username == userN && this.password == passW)
      return true; 
    
    return false; 
  }
   
}

