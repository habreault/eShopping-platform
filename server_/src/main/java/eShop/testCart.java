// Code to test CartDAO
// Contributors: Kylie Nimitz
package eShop;
import java.sql.SQLException;

// the main class
public class testCart{
    public static void main(String[] args) throws SQLException{
        CartDao cart = new CartDao();
        // set the IDs for what we want to test
        int cartID = 1;
        int itemID = 1;

        // first test adding an item to cart
        cart.addItem(cartID, itemID, 2);
        // if the item gets added
        System.out.println("Item was added to cart");
        // second test is to view what's in the cart
        System.out.println("\nDisplaying the Cart: ");
        // loop through the items returned
        for(Item item : cart.viewCart(cartID)){
            System.out.println(item);
        }
        // test update cart by changing the quantity of an item to 7
        cart.updateCart(cartID, itemID, 7);
        System.out.println("\nUpdated the quantity");
        // see that the quantity changed
        for (Item item : cart.viewCart(cartID))
        {
            System.out.println(item);
        }
        // test removal of an item from cart
        cart.removeItem(cartID, itemID);
        System.out.println("\nRemoved Item from cart");
        // display the cart after removing the item
        System.out.println("\nUpdated Cart after Removing item: ");
        // loop through the cart's items
        for (Item item : cart.viewCart(cartID)){
            System.out.println(item);
        }
    }
}