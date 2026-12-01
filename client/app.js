//this .js file adds action to features of the html web page
//contributors: Hailey B. and Fatema Y.
// date: 10/24/26
const API = "http://localhost:8080/api";
const productList = document.getElementById("product-grid");
const searchInput = document.getElementById("site-search");
const urlParams = new URLSearchParams(window.location.search);
const searchQuery = urlParams.get("q");
let products = []; 
const images = {
  1: "images/broccoli.jpg", 
  2: "images/apples.jpg",
  3: "images/banana.jpg",
  4: "images/oranges.jpg",
  5: "images/kiwi.jpg",
  6: "images/tomato.jpg"
};

function showProduct(product) {
  const card = document.createElement("div");
  card.className = "product-card";

  // the products that are marked are featured with a badge
  const badge = product.featured ? '<span class="badge">Featured</span>' : "";

  // Here is for the product card, with the image, name, rating, price and buttons
  card.innerHTML =
    '<div class="card-image">' +
      '<img src="' + images[product.id] + '" alt="' + product.name + '">' +
      '<button class="like-button" type="button" aria-label="Like">♡</button>' +
      badge +
    "</div>" +
    '<p class="product-name">' + product.name + "</p>" +
    '<div class="card-bottom">' +
      '<span class="product-price">$' + product.price.toFixed(2) + "</span>" +
      '<button class="add-button" type="button">Add to Cart</button>' +
    "</div>";

  // Here is for the heart button, to like/unlike product
  const likeButton = card.querySelector(".like-button");
  likeButton.addEventListener("click", function () {
    likeButton.classList.toggle("liked");
    likeButton.textContent = likeButton.classList.contains("liked") ? "♥" : "♡";
  });

  //add button feature
  const addButton = card.querySelector(".add-button");
  addButton.addEventListener("click", async function () {
    try {
      await fetch(`http://localhost:8080/api/cart/add?sku=${product.id}`, {
        method: "POST",
      });
      addButton.textContent = "Added!";
      setTimeout(() => (addButton.textContent = "Add to Cart"), 1000);
    } catch (error) {
      alert("Could not connect to Java server. .java not running in Eclipse");
    }
  });

  productList.appendChild(card);
}

//handling search or displaying homepage products receiving json from java backend
//and handling the search 
async function loadProducts () {
  const resp = await fetch(`${API}/products`);
  products = await resp.json();

  if (searchQuery) {
    if (searchInput) searchInput.value = searchQuery;

    const filteredProducts = products.filter((product) =>
      product.name.toLowerCase().includes(searchQuery.toLowerCase())
    );

    if (filteredProducts.length > 0) {
      filteredProducts.forEach(showProduct);
    } else {
      productList.innerHTML = `<p>No produce found matching "${searchQuery}".</p>`;
    }
  } else {
    products.forEach(showProduct);
  }
}

if(productList) {
  loadProducts(); 
}

// setting up the search bar. processes input when 
// enter key is pressed and redirects to that page
const searchForm = document.querySelector('.search-form');
if(searchForm) {
  searchForm.addEventListener('submit', function(event) {
      event.preventDefault();
      const query = searchInput.value.trim();
      if(query) {
        window.location.href = `searchPage.html?q=${encodeURIComponent(query)}`;
      }
  });
}

//sign in and create account actions
const signIn = document.getElementById('sign-in');
const createAccount = document.getElementById('create-account');

if(signIn) {
  signIn.addEventListener('click', () => {
    //will process account info thru the backend
  }); 
}

if(createAccount) {
  createAccount.addEventListener('click', () => {
    //will process the account info thru messages sent
    //and received from backend
  });
}

//functions relating to the sign-in, create account pages 
//showing that the program is in the process of account retrieval
function showLoading() {
  const loadingButton = document.getElementById("submit"); 
  loadingButton.textContent = "loading...";
  loadingButton.disabled = true; 

}

//loads the shopping cart page with the products
async function loadCart() {
  const resp = await fetch(API + "/cart");
  const cart = await resp.json(); 

  const cList = document.getElementById("cart-items");
  cList.innerHTML = "";

  if(cart.items.length === 0) {
    cList.innerHTML = "<p> Cart is currently empty. </p>"; 
  }

  cart.items.forEach(function (item) {
    const picture = '<img src="' + images[item.id] + '" alt="' + item.name + '">';
      
    cList.innerHTML += 
    '<div class="cart-card">' +
      '<div class="card-image">' + picture + "</div>" +
        '<p class="product-name">' + item.name + "</p>" +
        '<p class="product-price">$' + (item.price * item.quantity).toFixed(2) + "</p>" +
        '<div class="quantity-controls">' +
          '<button class="quantity-button" type="button" onclick="changeQuantity(' + item.id + ', -1)">-</button>' +
          '<span class="quantity">' + item.quantity + "</span>" +
          '<button class="quantity-button" type="button" onclick="changeQuantity(' + item.id + ', 1)">+</button>' +
        "</div>" +
      "</div>";
  });

  document.getElementById("cart-total").textContent = "$" + cart.total.toFixed(2);
}

//adding and removing an item or changing quantity
async function changeQuantity(sku, updQuantity) {
  const newQuantity = updQuantity > 0 ? "add" : "remove";
  await fetch(API + "/cart/" + newQuantity + "?sku=" + sku, {method: "POST"});
  loadCart(); 
}


const sleep = (time) => new Promise((resolve) => setTimeout(resolve, time));
//checkout processing functionality, for now empties cart
async function checkout() {
  await fetch(API + "/cart/checkout", {method: "POST"});
  const cList = document.getElementById("cart-items");
  cList.innerHTML = "Checkout Success! Cart is now empty!";
  await sleep(2500); //a delay to display checkout before loading cart 
  loadCart();
}

const checkoutButton = document.getElementById("checkout-button");
if (document.getElementById("cart-items")) {
  checkoutButton.addEventListener("click", checkout);
  loadCart();
}