package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import org.yearup.models.ShoppingCartItem;
import java.security.Principal;

// convert this class to a REST controller
@RestController
@RequestMapping("/cart")
@CrossOrigin
// only logged in users should have access to these actions
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {

        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }
    //now
    @GetMapping
    public ShoppingCart getCart(Principal principal) {

            // GET the currently logged in username
            String userName = principal.getName();
            // find database user by username
            User user = userService.getByUserName(userName);
            // use the shoppingCartService to get all items in the cart and return the cart
            int userId = user.getId();

            return null;
        }

        // POST method to add a product to the cart
        @PostMapping("/products/{productId}")
        // https://localhost:8080/cart/products/15  (15 is the productId to be added)
        @ResponseStatus(HttpStatus.CREATED)
        // return the updated cart with status 201 Created
        public ShoppingCart addProduct (@PathVariable int productId, Principal principal){
        //get user
        String userName = principal.getName();
        //find username
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        return shoppingCartService.addProduct(userId, productId);
    }

            // add a PUT method to update an existing product in the cart - the url should be
        @PutMapping ("/products/{productId}")
        public ShoppingCart updateProduct(@PathVariable int productId,
            //info being sent through requestBody
            @RequestBody ShoppingCartItem item, Principal principal) {
            String userName = principal.getName();
            User user = userService.getByUserName(userName);
            int userId = user.getId();

            return shoppingCartService.updateProductQuantity(userId, productId, item.getQuantity());

        }


            // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
            // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)


            // add a DELETE method to clear all products from the current users cart
            // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)

        }
