package eShop;

/**
 * This file uses jdbc to allow java to talk to the databas.
 * The ItemDao class follows the data access object design pattern 
 * that keeps the database code such as SQL and queries and the connections to the database together.
 * The class searches for the items in the database table by its name and
 * it returns a list of the items matching the specified parameters and query. 
 * Throws exceptions if the query fails or the connection to database fails
 * 
 * 
 * contributors: Joe O.**/

//for jdbc connecting to database
import java.sql.Connection;
import java.sql.DriverManager;

//for jdbc executing queries and reading results
import java.sql.PreparedStatement; // for paramterized queries and preventing SQL injection
import java.sql.ResultSet;
import java.sql.SQLException;

//for storing the results 
import java.util.ArrayList;
import java.util.List;

public class ItemDao {
    private static String url = "jdbc:sqlite:shop.db";

    public List<Item> searchItem(String searchTerm) throws SQLException {
        String query = "SELECT i.sku_num, i.item_name, i.quantity, i.cost, c.category_name "
                + "FROM item AS i JOIN category AS c ON i.category_id = c.category_id "
                + "WHERE i.item_name LIKE ?";

        List<Item> results = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url);
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, "%" + searchTerm + "%"); // fills in the "?" in query to have LIKE %searchTerm%
            try (ResultSet rs = pstmt.executeQuery()) {
                // each row in the result will become one Item object
                while (rs.next()) {
                    // expiration is absent from this query so it is null
                    results.add(new Item(rs.getInt("sku_num"), rs.getString("item_name"), rs.getInt("quantity"),
                            rs.getDouble("cost"), toCategory(rs.getString("category_name")), null));
                }
            }
        }
        return results;
    }

    // This function uses switch statements and converts the category name from the
    // database to its matching category enum name
    // e.g Fruits in the database but FRUIT in the enum
    public static Category toCategory(String dbCategoryName) {
        return switch (dbCategoryName) {
            case "Fruits" -> Category.FRUIT;
            case "Vegetables" -> Category.VEGETABLE;
            default -> throw new IllegalArgumentException("Unknown category: " + dbCategoryName);
        };
    }
}