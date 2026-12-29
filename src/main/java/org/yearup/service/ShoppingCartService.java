package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService {
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    //Building additional shopping carts / getByUserID in ShoppingCartRepo
    public ShoppingCart getByUserId(int userID) {
        ShoppingCart pokemartCart = new ShoppingCart();
        //matching db with product info
        List<CartItem> pokemartStoreRows = shoppingCartRepository.findByUserId(userID);

        for (CartItem pokemartStoreRow : pokemartStoreRows)
        {
            Product pokemartProduct = productService.getById(pokemartStoreRow.getProductId());
            if (pokemartProduct != null) {
                ShoppingCartItem pokemartItem = new ShoppingCartItem();
                pokemartItem.setProduct(pokemartProduct);
                pokemartItem.setQuantity(pokemartStoreRow.getQuantity());
                pokemartCart.add(pokemartItem);
            }
        }
        return pokemartCart;

    }
}

