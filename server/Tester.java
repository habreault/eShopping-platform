package eShop;
/*
 * this file contains main(), where calls are made to the other complimentary classes, 
 * to add functionalities to the project, house the store inventory, and create the add/remove
 * cart use case. 
 * this file contains also houses helper methods that handle HTTP APIs
 * it receives and sends JSON calls using the java built in HttpServer 
 * contributors: Fatema Y.
 * date: 11/18/2026
 */

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import com.sun.net.httpserver.HttpServer;

public class Tester {

	static ArrayList<Item> inventory = new ArrayList<>();
    static Shopper shopper;
    
    public static void main(String[] args) throws IOException {
    	//setting up an expiration for the inventory items 
    	LocalDate exp = LocalDate.of(2026, 12, 3);
    	//adding items to the store inventory
        inventory.add(new Item(1, "Broccoli", 10, 1.99, Category.VEGETABLE, exp));
        inventory.add(new Item(2, "Apples",   15, 2.99, Category.FRUIT,     exp));
        inventory.add(new Item(3, "Banana",  20, 0.99, Category.FRUIT,     exp));
        inventory.add(new Item(4, "Oranges",  12, 3.49, Category.FRUIT,     exp));
        inventory.add(new Item(5, "Kiwi",      8, 3.99, Category.FRUIT,     exp));
        inventory.add(new Item(6, "Tomato", 14, 2.49, Category.VEGETABLE, exp));

        //creating a temp account and shopper to test the add/remove cart features 
        //and the overall functionality of the program for the add/remove cart use case
        Account account = new Account("bobbyLee@gmail.com", "password123");
        shopper = new Shopper("Bobby", "Lee", "bobbyLee@gmail.com", "916-555-0199", account, null, null);
        shopper.setAddress(new Address("0123", "Whatever St", "Rancho Cordova", "CA", "06767"));
        shopper.setCard(new Card("Bobblin Lee", "4444"));

        
        // Start HttpServer
        startWebServer(); 
        
    }
    
    //creates an http server on port 8080, uses route to set up rest points
    //to receive and send JSON
    private static void startWebServer() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        ArrayList<Item> ordered = shopper.getUserShoppingCart().getShoppingList(); 
        
        //return product/cart JSON to app.js
        route(server, "/api/products",      sku -> itemsToJson(inventory));
        route(server, "/api/cart",          sku -> cartToJson());
        
        route(server, "/api/cart/add", sku -> {
            Item item = findBySku(sku);                      
            if (item != null)  //adds an item to the cart and sends JSON
            	shopper.getUserShoppingCart().addToCart(item);  
            return cartToJson();                              
        });

        route(server, "/api/cart/remove", sku -> {
            Item item = findBySku(sku);
            if (item != null) //removes an item to the cart and sends JSON
            	shopper.getUserShoppingCart().removeFromCart(item);
            return cartToJson();
        });

        route(server, "/api/cart/checkout", sku -> {
        	updateInventory(ordered); //updating inventory after checkout
            shopper.placeOrder(); 
            return cartToJson(); //sending JSON to app.js
        });
        
        server.start();
        System.out.println("Server running http://localhost:8080");
    }

    //mapping url to http server, route takes in an IntFunction argument that handles cors checks
    //and also handles http method 
    private static void route(HttpServer server, String path, IntFunction<String> action) {
        server.createContext(path, exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Content-Type", "application/json");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            int sku = getSku(exchange.getRequestURI().getQuery());
            byte[] reply = action.apply(sku).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, reply.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(reply);
            }
        });
    }
    
    //once the shopper places an order, the inventory is updated to reflect
    //the changes in the store inventory
    public static void updateInventory(ArrayList<Item> checkedOutCart) {
    	for (int i = 0; i < inventory.size(); i++) {
    		for(int count = 0; count < checkedOutCart.size(); count++) {
    			if(inventory.get(i).getskuNum() == checkedOutCart.get(count).getskuNum()) 
    				inventory.get(i).decreaseQuantity(checkedOutCart.get(count).getQuantity());
    		}
    	}
    }
    
    //traversing to find item
    private static Item findBySku(int sku) {
        for (Item item : inventory) {
            if (item.getskuNum() == sku) return item;
        }
        return null;
    }
    
    //scanning JSON return for the skuNum of item
    private static int getSku(String query) {
    	try {
    		return Integer.parseInt(query.substring(4));
    	} 
    	catch (Exception e) {
    		return -1; 
    	}
    }
    
    //item information translated to JSON 
    private static String itemsToJson(List<Item> list) {
    	StringBuilder stringB = new StringBuilder("[");
    	for (int i = 0; i < list.size(); i++) {
            Item item = list.get(i);
            
            if (i > 0) 
            	stringB.append(",");
            
            stringB.append(String.format(
                "{\"id\":%d,\"name\":\"%s\",\"price\":%.2f,\"quantity\":%d}",
                item.getskuNum(), item.getItemName(), item.getPrice(), item.getQuantity()));
        }
        return stringB.append("]").toString();
    }
    
    //sending items in cart and total in JSON
    private static String cartToJson() {
    	Cart cart = shopper.getUserShoppingCart(); 
    	return "{\"items\":" + itemsToJson(cart.getShoppingList()) 
    	       + ",\"total\":" + cart.viewTotal() + "}";
    }
    
}
