package eShop;
/* 
 * This file contains the Shopper class that inherits from the User class
 * It keeps track of the shopper's shopping cart, their favorite products, 
 * orders, and more. it allows shopper to place order, add favorite products, 
 * and more. 
 * contributors: Fatema Y. 
 * date: 11/18/2026
 */

import java.util.ArrayList;

public class Shopper extends User{
  //****attributes of Shopper 
  private Address address; 
  private Card paymentCard; 
  private Cart userShoppingCart; 
  private ArrayList<Order> purchaseHistory; 
  private ArrayList<Item> favoriteProducts; 
  
  //****methods of the Shopper class
  public Shopper(String firstName, String lastName, 
		  String email, String phoneNumber, Account userAccount, Card card, Address addr) {

    super(firstName, lastName, email, phoneNumber, userAccount);

    this.userShoppingCart = new Cart();
    this.purchaseHistory = new ArrayList<>();
    this.favoriteProducts = new ArrayList<>();
    this.paymentCard = card; 
    this.address = addr; 
  }
  
  //mutators and accessors
  public void setAddress(Address newAddress) {
	  this.address = newAddress; 
  }
  
  public void setCard(Card newCard) {
	  this.paymentCard = newCard; 
  }
  
  //or change payment method
  public Card getCard() {
	  return this.paymentCard; 
  }
  
  public Address getAddress() {
	  return this.address; 
  }
  
  public Cart getUserShoppingCart() {
	  return this.userShoppingCart; 
  }

  //adding/removing from list of favorite items
  public void addToFavorite(Item newFav) {
	  if (newFav != null && !favoriteProducts.contains(newFav)) {
	        favoriteProducts.add(newFav);
	  }
  }
  
  public void removeFromFavorite(Item removeItem) {
	  if (removeItem != null && favoriteProducts.contains(removeItem)) {
	        favoriteProducts.remove(removeItem);
	  }
  }
  
  //returns all orders placed by shopper 
  public ArrayList<Order> viewPurchaseHistory() {
	    return this.purchaseHistory;
  }
  
  //start the checkout process, call Cart's checkout method, 
  //then process transaction from Order that handles payment and shipping
  public void placeOrder() {
	  if(this.userShoppingCart.isCartEmpty()) {
		  return; 
		  //THROW EXCEPTION
	  }
	  Cart finalCart =  this.userShoppingCart.checkOut();
	  Order newOrder = new Order(finalCart, this.paymentCard);
	  
	  if (!newOrder.processTransaction()) {
		  this.userShoppingCart = finalCart;
		  //THROW EXCEPTION 
		  return; 
	    }
	  this.purchaseHistory.add(newOrder); 		  
  }
  
  
  
}
