package eShop;
/*
 * This file contains the Order class 
 * the cart class creates the order and passes the card info and the 
 * Cart into the order
 * Contributors: Fatema Y.
 * date: 11/18/2026
 */
public class Order {
  //****attributes of the Order class
  private static int orderID = 1400; 
  private Card cardUsed; 
  private Cart cartList; 
  private String orderStatus; 
  
  //****methods of the Order class
  public Order(Cart readyCart, Card card) {
	  this.cartList = readyCart; 
	  orderID++; 
	  this.orderStatus = "pending";
	  this.cardUsed = card; 
  }
  //mutators and accessors 
  public int getOrderID() {
	  return orderID; 
  }
  
  public String getOrderStatus() {
	  return this.orderStatus; 
  }
  
  public void setOrderStatus(String stat) {
	  this.orderStatus = stat; 
  }
  
  public double getTotal() {
	  return (this.cartList.viewTotal());
  }
  
  
  public boolean processTransaction() {
	  //CALL OUTSIDE FUNCTION TO PROCESS
	  //for now
	  if (this.cardUsed == null || getTotal() <= 0) {
	        this.orderStatus = "failed";
	        return false;
	    }

	    this.orderStatus = "paid";
	    return true;
  }
  
}
