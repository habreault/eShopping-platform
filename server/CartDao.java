// Java Code that allows user to view, add and remove products in cart
// Will be added to the DB Cart Class
package eShop;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class CartDao {
    private static String url = "jdbc:sqlite:shop.db";

    // function to add item to the cart
    public void addItem(int cartID, int itemID, int quantity) throws SQLException {

        // if there isn't any of the quantity to add
        if (quantity <= 0) {
            throw new IllegalArgumentException("No Quantity Available.");
        }

        try (Connection conn = DriverManager.getConnection(url)) {
            // check the inventory
            String stockCheck = "SELECT quantity FROM item where item_id =?";
            // to execute the SQL query that gets the stock quantity for an item
            try (PreparedStatement pstmt = conn.prepareStatement(stockCheck)) {
                // set the parameter in the query to the item's ID
                pstmt.setInt(1, itemID);

                // now execute the query then store the data that's returned
                try (ResultSet rs = pstmt.executeQuery()) {
                    // to check if the item does exist in the db
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Item doesn't exist");
                    }
                    // get the available quantity of the item
                    int stockAvailable = rs.getInt("quantity");
                    // check how much of the item the user has in their cart, so they don't add more than available
                    String cartStock = "SELECT quantity from cart_item WHERE cart_id = ? and item_id = ?";
                    int currQuantity = 0;

                    // receive the cart's quantity
                    try (PreparedStatement cartStmt = conn.prepareStatement(cartStock)) {
                        // set the parameters to cart ID and item ID
                        cartStmt.setInt(1, cartID);
                        cartStmt.setInt(2, itemID);

                        // check if item is in the cart already
                        try (ResultSet cartRS = cartStmt.executeQuery()) {
                            // retrieve quantity if in cart
                            if (cartRS.next()) {
                                currQuantity = cartRS.getInt("quantity");
                            }
                        }
                    }
                    // validate the quantity
                    if (currQuantity + quantity > stockAvailable) {
                        throw new IllegalArgumentException("Quantity exceeds limit");
                    }
                }
            }
            // SQL query that adds a new item to the cart table or updates quantity
            String query = "INSERT into cart_item (cart_id, item_id, quantity)" +
                    "Values (?,?,?)" + "ON CONFLICT(cart_id, item_id)" +
                    "DO UPDATE SET quantity = quantity + excluded.quantity";

            // preparedStatement so to be able to execute the SQL query
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                // set the parameters
                pstmt.setInt(1, cartID);
                pstmt.setInt(2, itemID);
                pstmt.setInt(3, quantity);
                // execute the statement to add item/update quantity
                pstmt.executeUpdate();
            }
        }
    }


    // function to remove an item from the cart
    public void removeItem(int cartID, int itemID) throws SQLException {
        String query = "DELETE FROM cart_item WHERE cart_id = ? AND item_id = ?";

        try (Connection conn = DriverManager.getConnection(url);
             // to execute the SQL query
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            // set the parameters
            pstmt.setInt(1, cartID);
            pstmt.setInt(2, itemID);
            pstmt.executeUpdate();
        }
    }

    // function to update the quantity of an item in cart
    public void updateCart(int cartID, int itemID, int quantity) throws SQLException {
        //if the quantity is negative
        if (quantity < 0) {
            throw new IllegalArgumentException("No Quantity Found");
        }
        // remove item if quantity is 0
        if (quantity == 0) {
            removeItem(cartID, itemID);
            return;
        }
        // update the item and set it's quantity
        String query = "UPDATE cart_item SET quantity = ? " +
                "WHERE cart_id = ? AND item_id = ?";

        try (Connection conn = DriverManager.getConnection(url)) {
            // first check if item is available
            String stockCheck = "SELECT quantity FROM item where item_id = ?";
            try (PreparedStatement stockStmt = conn.prepareStatement(stockCheck)) {
                stockStmt.setInt(1, itemID);
                // check if the item is in stock
                try (ResultSet rs = stockStmt.executeQuery()) {
                    // if the item isn't available in stock
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Item not available");
                    }
                    // to get the stock for an item
                    int stockAvailable = rs.getInt("quantity");
                    // if the requested amount exceeds what's in stock
                    if (quantity > stockAvailable) {
                        throw new IllegalArgumentException("Requested Quantity exceeds available stock");
                    }
                }
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    // set the parameters
                    pstmt.setInt(1, quantity);
                    pstmt.setInt(2, cartID);
                    pstmt.setInt(3, itemID);

                    int updateRow = pstmt.executeUpdate();
                    // to check if the item now exists within the cart
                    if (updateRow == 0) {
                        throw new IllegalArgumentException("Couldn't find item in cart");
                    }
                }
            }
        }
    }


    // to view items in the cart
    public List<Item> viewCart(int cartID) throws SQLException {
        // query to get all the items in one cart
        String query = "SELECT i.sku_num, i.item_name, ci.quantity, " +
                "i.cost, c.category_name " +
                "FROM cart_item AS ci " +
                "JOIN item AS i ON ci.item_id = i.item_id " +
                "JOIN category AS c ON i.category_id = c.category_id " +
                "WHERE ci.cart_id = ?";

        // list that allows us to store what was retrieved from db
        List<Item> results = new ArrayList<>();
        // prepare the SQL statement
        // Prepare the SQL statement
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            // set parameters
            pstmt.setInt(1, cartID);
            // execute query then store what's returned
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new Item(
                            rs.getInt("sku_num"),
                            rs.getString("item_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("cost"),
                            ItemDao.toCategory(rs.getString("category_name")), null
                    ));
                }
            }
        }
        // return the results
        return results;
    }
}