package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.math.BigDecimal;
import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartControllerTest
{
    @Mock
    private ShoppingCartService shoppingCartService;

    @Mock
    private UserService userService;

    @Mock
    private Principal principal;

    @InjectMocks
    private ShoppingCartController shoppingCartController;

    private User george;
    private Product lastOfUs2;
    private Product gears5;

    @BeforeEach
    void setUp()
    {
        // Arrange user "george" (userId = 3)
        george = new User();
        george.setId(3);
        george.setUsername("george");

        // Arrange store products from videogamestore
        lastOfUs2 = createStoreProduct(8, "The Last of Us Part II", "39.99", 1);
        gears5 = createStoreProduct(10, "Gears 5", "29.99", 1);

        // Every endpoint resolves principal.getName() -> userService.getByUserName("george")
        when(principal.getName()).thenReturn("george");
        when(userService.getByUserName("george")).thenReturn(george);
    }

    @Test
    void getCart_shouldReturnLoggedInUsersCart()
    {
        // Arrange
        ShoppingCart expectedCart = buildCartWithItem(lastOfUs2, 1);
        when(shoppingCartService.getByUserId(3)).thenReturn(expectedCart);

        // Act
        ShoppingCart actualCart = shoppingCartController.getCart(principal);

        // Assert
        assertNotNull(actualCart);
        assertEquals(1, actualCart.getItems().size());
        assertTrue(actualCart.contains(8));
        assertEquals(new BigDecimal("39.99"), actualCart.getTotal());
        verify(shoppingCartService, times(1)).getByUserId(3);
    }

    @Test
    void addProduct_shouldAddProductForLoggedInUserAndReturnUpdatedCart()
    {
        // Arrange: adding Gears 5 (productId = 10) for George (userId = 3)
        ShoppingCart updatedCart = buildCartWithItem(gears5, 1);
        when(shoppingCartService.addProduct(3, 10)).thenReturn(updatedCart);

        // Act
        ShoppingCart actualCart = shoppingCartController.addProduct(10, principal);

        // Assert
        assertNotNull(actualCart);
        assertTrue(actualCart.contains(10));
        assertEquals(1, actualCart.get(10).getQuantity());
        assertEquals(new BigDecimal("29.99"), actualCart.getTotal());
        verify(shoppingCartService, times(1)).addProduct(3, 10);
    }

    @Test
    void updateProduct_shouldPassBodyQuantityToServiceAndReturnUpdatedCart()
    {
        // Arrange: PUT body updating The Last of Us Part II (productId = 8) to quantity 3
        ShoppingCartItem requestBodyItem = new ShoppingCartItem();
        requestBodyItem.setQuantity(3);

        ShoppingCart updatedCart = buildCartWithItem(lastOfUs2, 3);
        when(shoppingCartService.updateProductQuantity(3, 8, 3)).thenReturn(updatedCart);

        // Act
        ShoppingCart actualCart = shoppingCartController.updateProduct(8, requestBodyItem, principal);

        // Assert
        assertNotNull(actualCart);
        assertEquals(3, actualCart.get(8).getQuantity());
        assertEquals(new BigDecimal("119.97"), actualCart.getTotal());
        verify(shoppingCartService, times(1)).updateProductQuantity(3, 8, 3);
    }

    @Test
    void clearCart_shouldEmptyLoggedInUsersCartAndReturnEmptyCart()
    {
        // Arrange
        ShoppingCart emptyCart = new ShoppingCart();
        when(shoppingCartService.deletePokemartProductFromCart(3)).thenReturn(emptyCart);

        // Act
        ShoppingCart actualCart = shoppingCartController.deleteProduct(principal);

        // Assert
        assertNotNull(actualCart);
        assertTrue(actualCart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, actualCart.getTotal());
        verify(shoppingCartService, times(1)).deletePokemartProductFromCart(3);
    }

    // Helper methods matching your ShoppingCartServiceTest setup
    private Product createStoreProduct(int productId, String name, String price, int categoryId)
    {
        Product product = new Product();
        product.setProductId(productId);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setCategoryId(categoryId);
        return product;
    }

    private ShoppingCart buildCartWithItem(Product product, int quantity)
    {
        ShoppingCart cart = new ShoppingCart();
        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(quantity);
        cart.add(cartItem);
        return cart;
    }
}
