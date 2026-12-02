package eShop;

/**
 * Function to test if ItemDao file, will search the database
 * using the search term print out the results
 * 
 * contributors: Joe O.
 */
import java.sql.SQLException;

public class ItemDaoTest {
    public static void main(String[] args) throws SQLException {
        // manual test search for any items with "a" in it
        for (Item item : new ItemDao().searchItem("a")) {

            // print out the sku num, item name, price, and catgegory
            System.out.println(item.getskuNum() + " | " + item.getItemName() + " | " + item.getPrice() + " | "
                    + item.getItemType());
        }
    }
}