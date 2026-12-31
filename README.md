# 🔴 PokéMart E-Commerce REST API (`pokemart-api`)

[![Frontend Repo](https://img.shields.io/badge/Frontend_Repo-pokemart--client-E3350D?style=for-the-badge&logo=github&logoColor=white)](https://github.com/michaeltr1/pokemart-client)

A full-stack e-commerce RESTful API built with **Java**, **Spring Boot**, and **MySQL** that powers the [**PokéMart Flagship Storefront (`pokemart-client`)**](https://github.com/michaeltr1/pokemart-client). It handles JWT authentication, role-based access control, product catalog filtering, persistent user shopping carts, user profiles, and order checkout transactions.

---

## 🔗 Companion Frontend Storefront

* **Frontend GitHub Repository:** [https://github.com/michaeltr1/pokemart-client](https://github.com/michaeltr1/pokemart-client)
* **Frontend Highlights:** Vanilla JS + Mustache SPA communicating with this API on `http://localhost:8080`, featuring guest-to-account cart persistence, profile-autofilled checkout, 24 selectable Pokémon profile avatars, a roaming 3-Pokémon capture squad (Pikachu, Sandile, Lickilicky), synthesized Web Audio SFX/BGM, and a Gen 5-style boss battle arena against Store Boss Remsey.

---

## 🛠️ Tech Stack & Tools

* **Language & Framework:** Java, Spring Boot (Spring Web, Spring Security, JDBC / Data Access)
* **Database:** MySQL
* **Authentication:** Stateless JWT (JSON Web Tokens) with BCrypt password hashing (`ROLE_USER`, `ROLE_ADMIN`)
* **IDE, Build & API Testing:** IntelliJ IDEA, Apache Maven, JUnit 5, Insomnia

---

## ✨ Key Backend Features

* **Authentication & Registration:** Supports `/login` and `/register` (including guest-to-user registration during storefront "Add to Bag" flows) returning signed Bearer tokens.
* **62-Item Catalog & Dynamic Filtering:** Multi-parameter query filtering on `/products` by category (`cat`), minimum/maximum price (`minPrice`, `maxPrice`), and color/subcategory.
* **Persistent MySQL Shopping Cart:** User-bound cart persistence across sessions (`GET`, `POST`, `PUT`, `DELETE` on `/cart`) so items stay saved across reloads.
* **Profile & Checkout Pipeline:** Stores shipping/contact details on `/profile` for checkout autofill and converts active shopping carts into finalized order records via `POST /orders` inside a database transaction.

---

## 📡 API Endpoints Overview

> **Base URL:** `http://localhost:8080`  
> Protected endpoints tested in **Insomnia** use header: `Authorization: Bearer <your_jwt_token>`

### Authentication
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/register` | Public | Register a new customer/admin account (`username`, `password`, `confirmPassword`, `role`) |
| `POST` | `/login` | Public | Authenticate credentials and receive a JWT + user object |

### Categories & Products
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/categories` | Public | List all store categories |
| `GET` | `/categories/{id}` | Public | Get a single category by ID |
| `GET` | `/categories/{id}/products` | Public | List all products inside a category |
| `POST` | `/categories` | `ADMIN` | Create a new category |
| `PUT` | `/categories/{id}` | `ADMIN` | Update an existing category |
| `DELETE` | `/categories/{id}` | `ADMIN` | Delete a category |
| `GET` | `/products` | Public | Search/filter products (`?cat=`, `&minPrice=`, `&maxPrice=`, `&subCategory=`) |
| `GET` | `/products/{id}` | Public | Get product details by ID |
| `POST` | `/products` | `ADMIN` | Add a new product to the catalog |
| `PUT` | `/products/{id}` | `ADMIN` | Update a product |
| `DELETE` | `/products/{id}` | `ADMIN` | Remove a product |

### Shopping Cart, Profile & Orders
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/cart` | `USER` | Fetch the logged-in user's persistent shopping cart & item totals |
| `POST` | `/cart/products/{productId}` | `USER` | Add a product to the cart (or increment quantity if already present) |
| `PUT` | `/cart/products/{productId}` | `USER` | Update quantity for a specific cart item (`{ "quantity": 2 }`) |
| `DELETE` | `/cart` | `USER` | Clear all items from the user's active shopping cart |
| `GET` | `/profile` | `USER` | Retrieve saved customer profile & shipping address |
| `PUT` | `/profile` | `USER` | Update customer profile & default shipping info |
| `POST` | `/orders` | `USER` | Convert the active cart into a placed order + order line items and clear the cart |

---

## 🚀 Local Setup & Full-Stack Launch

### 1. Prerequisites
* **IntelliJ IDEA**
* **Java JDK** (17+ typically required; verify `<java.version>` in `pom.xml`)
* **MySQL Server / MySQL Workbench** (running locally on port `3306`)
* **Insomnia** (optional, for testing REST endpoints directly)

### 2. Initialize the MySQL Database
Open **MySQL Workbench** (or the `mysql` CLI) and execute the database creation script located in your `database/` folder (verify exact filename in your repo, typically `create_database.sql`):

```sql
SOURCE database/create_database.sql;
```

This creates and seeds the schema (`users`, `profiles`, `categories`, `products`, `shopping_cart`, `orders`, `order_line_items`) along with default test accounts (`user` / `password` and `admin` / `password`).

### 3. Configure `application.properties`
Open `src/main/resources/application.properties` in **IntelliJ IDEA** and confirm your local MySQL credentials and schema name match:

```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/easyshop
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
*(Update `easyshop` to `pokemart` in the JDBC URL above if your SQL script creates the `pokemart` schema name instead.)*

### 4. Start the Spring Boot API
In **IntelliJ IDEA**, open your main `@SpringBootApplication` class and click **Run** (or run `./mvnw spring-boot:run` in the IntelliJ Terminal). You can verify endpoints directly in **Insomnia** against `http://localhost:8080`.

### 5. Launch the Companion Frontend (`pokemart-client`)
With the backend running on `http://localhost:8080`, clone the frontend repository:

```bash
git clone [https://github.com/michaeltr1/pokemart-client.git](https://github.com/michaeltr1/pokemart-client.git)
```
Open the `pokemart-client` folder in **IntelliJ IDEA**, right-click `index.html`, and select **Open in → Browser** to launch the storefront.

---

## 🧪 Running Unit Tests

Run all JUnit tests directly in **IntelliJ IDEA** (right-click `src/test/java` → **Run 'All Tests'**) or via Maven:

```bash
./mvnw test
```

---

## 👤 Author

**Michael Trevino**
* **GitHub:** [@michaeltr1](https://github.com/michaeltr1)
* **Frontend Storefront:** [github.com/michaeltr1/pokemart-client](https://github.com/michaeltr1/pokemart-client)
