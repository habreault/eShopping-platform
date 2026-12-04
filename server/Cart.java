package eShop;
/*
 * This file contains the Cart class where the shoppers/users 
 * shopping process is tracked. Allows items to be added/removed from
 * their cart, calculates total and more. 
 * contributors: Fatema Y.  
 * date: 11/18/2026
 */
import java.util.ArrayList;
 
public class Cart {
  //****private attributes of the cart class
  private ArrayList<Item> shoppingList; 
  private double totalCost; 
  
  //****methods of the cart class
  public Cart() {
    this.shoppingList = new ArrayList<>(); 
    totalCost = 0; 
  }
  
  
  //adding or removing from cart
  public void addToCart(Item addedItem) {
    if(addedItem == null || !addedItem.isItemAvailable())
    {
      return;   //THROW EXCEPTION
    }
    
    //checking if item is already in cart
    for (Item alreadyInCart : this.shoppingList) {
        if (alreadyInCart.getskuNum() == addedItem.getskuNum()) {
        	if(alreadyInCart.getQuantity() + 1 <= addedItem.getQuantity()) {
        		alreadyInCart.addToQuantity(1);
        		//updating running total
        		totalCost += alreadyInCart.getPrice();
        	}
        	else {
        		//THROW EXCEPTION 
        	}
        	
            return;  
        }  
    }
    
    //creating item if not already in cart 
    Item cartToCopy = new Item(addedItem, 1);
    //updating running total
    totalCost += cartToCopy.getPrice();
    this.shoppingList.add(cartToCopy);
    
  }
  
  public void removeFromCart(Item toBeRemoved) {
    if(toBeRemoved == null)
    	return; //THROW EXCEPTION 
    
    //look for item to remove
    for(Item findingItem : this.shoppingList) {
    	if(findingItem.getskuNum() == toBeRemoved.getskuNum()) {
    		if(findingItem.getQuantity() > 1)  {
    			findingItem.decreaseQuantity(1);
    			//updating running total
    			totalCost -= findingItem.getPrice();
    		}
    		else {
    			totalCost -= findingItem.getPrice();
    			this.shoppingList.remove(findingItem);
    			
    		}
    		return;	
    	}
    }
    //THROW EXCEPTION   
  }
  
  public double viewTotal() {
	  return this.totalCost; 
  }
  
  public ArrayList<Item> getShoppingList(){
	  return this.shoppingList; 
  }
  
  //creating the order here at checkout
  //passing a copy of Cart to the order placed and emptying cart
  public Cart checkOut() {
	  //THROW EXCEPTION if cart is empty 
	  
	  Cart readyForOrder = new Cart();
	  for (Item item : this.shoppingList) {
		  readyForOrder.shoppingList.add(new Item(item, item.getQuantity()));
	    }
	  readyForOrder.totalCost = this.totalCost; 
	  
	  this.shoppingList.clear();
	  this.totalCost = 0.0; 
	  return readyForOrder; 
	  
  }
  
  public boolean isCartEmpty() {
	  if(this.shoppingList.isEmpty())
		  return true; 
	  return false; 
  }
  
}
