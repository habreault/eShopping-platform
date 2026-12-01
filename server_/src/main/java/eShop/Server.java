/**
 * this file runs a Java HTTP server on localhost:8080 that is
 * between the UI and DB. THe page sends a request to the URL,
 * the server asks the data an access code, and the server sends
 * the results back as JSON
 */

//contributers: Hailey B


package eShop;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;



public class Server {
    public static void main(String[] args) throws Exception{
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        //runs when a request comes from the URL
        //JSON
        HttpHandler itemsHandler = exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String term = "";
            if (query != null && query.startsWith("q=")) {
                term = URLDecoder.decode(query.substring(2), StandardCharsets.UTF_8);
            }

            int status = 200;
            StringBuilder reply = new StringBuilder("[");
            try {
                boolean first = true;
                for (Item item : new ItemDao().searchItem(term)) {
                    if (!first) reply.append(",");
                    first = false;
                    reply.append("{")
                            .append("\"id\":").append(item.getskuNum()).append(",")
                            .append("\"name\":\"").append(item.getItemName()).append("\",")
                            .append("\"price\":").append(item.getPrice()).append(",")
                            .append("\"image\":\"images/").append(item.getItemName().toLowerCase()).append(".jpg\"")
                            .append("}");
                }
                reply.append("]");
            } catch (SQLException e) {
                status = 500;
                reply = new StringBuilder("{\"error\":\"Database error\"}");
            }

            byte[] bytes = reply.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        };

        server.createContext("/api/search", itemsHandler);
        server.createContext("/api/products", itemsHandler);

        HttpHandler cartHandler = exchange -> {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            try {
                if (method.equals("GET") && path.equals("/api/cart")) {
                    StringBuilder json = new StringBuilder("{\"items\":[");
                    boolean first = true;
                    double total = 0;
                    for (Item item : new CartDao().viewCart(1)) {
                        if (!first) json.append(",");
                        first = false;
                        total += item.getPrice() * item.getQuantity();
                        json.append("{")
                                .append("\"id\":").append(item.getskuNum()).append(",")
                                .append("\"name\":\"").append(item.getItemName()).append("\",")
                                .append("\"price\":").append(item.getPrice()).append(",")
                                .append("\"quantity\":").append(item.getQuantity())
                                .append("}");
                    }
                    json.append("],\"total\":").append(Math.round(total * 100) / 100.0).append("}");
                    sendJson(exchange, 200, json.toString());
                } else if (method.equals("POST") && path.equals("/api/cart/add")) {
                    int sku = getSku(exchange.getRequestURI().getQuery());
                    new CartDao().addItem(1, sku, 1);
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else if (method.equals("POST") && path.startsWith("/api/cart/")
                        && path.substring("/api/cart/".length()).matches("\\d+")) {
                    int quantity = Integer.parseInt(path.substring("/api/cart/".length()));
                    int sku = getSku(exchange.getRequestURI().getQuery());
                    new CartDao().updateCart(1, sku, quantity);
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else if (method.equals("POST") && path.equals("/api/cart/remove")) {
                    int sku = getSku(exchange.getRequestURI().getQuery());
                    CartDao cartDao = new CartDao();
                    for (Item item : cartDao.viewCart(1)) {
                        if (item.getskuNum() == sku) {
                            cartDao.updateCart(1, sku, item.getQuantity() - 1);
                            break;
                        }
                    }
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else if (method.equals("POST") && path.equals("/api/cart/checkout")) {
                    CartDao cartDao = new CartDao();
                    for (Item item : cartDao.viewCart(1)) {
                        cartDao.removeItem(1, item.getskuNum());
                    }
                    sendJson(exchange, 200, "{\"ok\":true}");
                } else {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                }
            } catch (SQLException e) {
                sendJson(exchange, 500, "{\"error\":\"Database error\"}");
            } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
            }

        };
        server.createContext("/api/cart", cartHandler);

        server.start();
        //localhost:8080 = how the browser will find the program
        System.out.println("Server running at http://localhost:8080/api/search");
        }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static int getSku(String query) {
        // the query looks like "sku=3"
        if (query == null || !query.startsWith("sku=")) return -1;
        try {
            return Integer.parseInt(query.substring(4));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
