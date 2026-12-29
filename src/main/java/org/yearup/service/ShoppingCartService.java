package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.transaction.annotation.Transactional;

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
    //GET building cart with product details
    public ShoppingCart getByUserId(int userID) {
        //New Cart
        ShoppingCart pokemartCart = new ShoppingCart();
        //Matching db with product info
        List<CartItem> pokemartStoreRows = shoppingCartRepository.findByUserId(userID);

        for (CartItem pokemartStoreRow : pokemartStoreRows) {
            //Grabbing product info for a product lookup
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

    @Transactional
    //POST adding products/adding additional quantity of products
    public ShoppingCart addingProduct(int userID, int productID, int quantity) {
        CartItem pokemartStoreRow = shoppingCartRepository.
                findByUserIdAndProductId(userID, productID);
        //if has 1 add 1+ quantity
        if (pokemartStoreRow != null) {
            pokemartStoreRow.setQuantity(pokemartStoreRow.getQuantity() + 1);
            shoppingCartRepository.save(pokemartStoreRow);
        } else {
            CartItem newPokemartStoreRow = new CartItem();
            newPokemartStoreRow.setUserId(userID);
            newPokemartStoreRow.setProductId(productID);
            newPokemartStoreRow.setQuantity(1);
            shoppingCartRepository.save(newPokemartStoreRow);
        }
        // Returning full updated shopping cart
        ShoppingCart pokemartCart = getByUserId(userID);
        return pokemartCart;

    }

    @Transactional
    //PUT
    public ShoppingCart updateProductQuantity(int userID, int productID, int quantity) {
        CartItem pokemartStoreRow = shoppingCartRepository.
                findByUserIdAndProductId(userID, productID);
        //update it only if items already in cart
        if (pokemartStoreRow != null) {
            if (quantity <= 0) {
                shoppingCartRepository.delete(pokemartStoreRow);
            } else {
                pokemartStoreRow.setQuantity(quantity);
                shoppingCartRepository.save(pokemartStoreRow);
            }
        }
        ShoppingCart pokemartCart = getByUserId(userID);
        return pokemartCart;
    }

    @Transactional
    //DELETE
    public ShoppingCart deletePokemartProductFromCart(int userID, int productID, int quantity) {
        List<CartItem> pokemartStoreRows = shoppingCartRepository.findByUserId(userID);
        shoppingCartRepository.deleteAll(pokemartStoreRows);

        return new ShoppingCart();
    }
}

