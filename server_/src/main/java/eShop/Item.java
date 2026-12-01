package eShop;
/* 
 * This file contains the Item class that has the sku number, name, 
 * the methods, etc regarding the items sold at the eShop website. 
 * contributors: Fatema Y. 
 * 
 * 
 */
import java.time.LocalDate;

public class Item {
  //attributes of the Item class
  private int skuNum; 
  private String itemName; 
  private int quantity; 
  private double cost; 
  private Category itemType; 
  private LocalDate expiration; 
  
  //methods the belong to Item
  //constructor
  public Item(int sku, String name, int q, double c, Category type, LocalDate exp) {
    this.skuNum = sku; 
    this.itemName = name; 
    this.quantity = q; 
    this.cost = c;
    this.itemType = type; 
    this.expiration = exp; 
  }
  
  //constructor to make copy of item to cart
  //separates inventory from quantity in the cart
  public Item(Item cartItem, int cartQuantity) {
    this.skuNum = cartItem.skuNum;
    this.itemName = cartItem.itemName;
    this.quantity = cartQuantity; 
    this.cost = cartItem.cost;
    this.itemType = cartItem.itemType;
    this.expiration = cartItem.expiration;
  }
  //mutators and accessors of Item
  public int getQuantity() {
    return quantity;
  }
  
  public double getPrice() {
    return cost; 
  }
  
  public String getItemName() {
    return this.itemName;
  }
  
  public Category getItemType() {
    return this.itemType;
  }
  
  public int getskuNum() {
    return this.skuNum;
  }
  
  //NECESSARY??
  public void setPrice(double price) {
    cost = price; 
  }
  
  //changes the quantity of the item in the inventory 
  //if the item is less than 0, it will not change the quantity
  public void setQuantity(int quan) {
    if(quan >= 0)
      quantity = quan; 
  }
  
  
  //decrements/updates the quantity after item sold
  public void decreaseQuantity(int sold) {
    if(sold <= this.quantity) {
      this.quantity -= sold;
    }
    //CHANGE AND THROW EXCEPTION !!
  }
  
  //adding to inventory
  public void addToQuantity(int newDelivery) {
    this.quantity += newDelivery; 
  }
  
  //checking if the item is expired. 
  public boolean isExpired() {
    if(expiration == null)
      return false; 
    return LocalDate.now().isAfter(expiration);
  }
  
  //checking if item is in stock
  public boolean isItemAvailable() {
    if(this.quantity == 0)
      return false; 
    
    return true; 
  }
  
  
  
  
}
