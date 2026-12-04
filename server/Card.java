package eShop;
/*
 * This is the card class where we will store the payment info
 * storing name and last 4 card number because payments will be
 * handled through a third-party
 * contributors: Fatema Y. 
 * date: 11/18/2026
 */
public class Card {
  //the attributes of the card class
  private String cardHolderName; 
  private String cardNum; 
  
  //the methods of the card class
  public Card(String name, String num) {
    this.cardHolderName = name;
    this.cardNum = num; 
  }
  
  public String getCardHolderName() {
    return this.cardHolderName; 
  }
  
  public String getCardNumber() {
    return this.cardNum;
  }
}
