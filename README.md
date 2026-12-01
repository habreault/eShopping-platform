# Whole Eats Shopping

This is an eShopping platform for a grocery store; our prototype demonstrates a search and shopping cart function with a real database (created with SQLite)

## How our website works

| UI | Made with HTML, CSS, and JavaScript | This is the page the shopper sees. These pages load the products, search function, and shows the shopping cart |
| Processing | Java (built in HTTP server), JDBC, Maven | These recieve the requests from the UI and run the data access code, then send back JSON |
| Database | SQLite | This stores the products, carts, and our 12 data tables |

## What our demo does

Home page where you can view all products. A search page where you can search for a specific produce and a result either will or won't come up (our shown products are limited to 6 produce items). We also included an add items to cart feature as well as a shopping cart page where you can view the number of each product in your cart as well as the total price of your shopping cart.

## API

| Request | What it does |
|---|---|
| `GET /api/products` | List all products |
| `GET /api/search?q=text` | Products whose name contains the text |
| `GET /api/cart` | Items in the cart, with a total |
| `POST /api/cart/add?sku=` | Add one of an item |
| `POST /api/cart/remove?sku=` | Remove one of an item |
| `POST /api/cart/checkout` | Empty the cart |

## How to run demo

open the server folder as a Maven project(we were using Intellij IDEA, so I recomend opening it there), it will need Java 21 or newer, and run "Server.java" -- it runs on http://localhost:8080. Open the 'client folder in the VS Code and open "homePage.html" with the Live Server extension. [Keep the Java server running while using the pages]

## Contributers

Hailey Breault, Fatema Yousufi, Joe Olivas, Kylie Nimitz