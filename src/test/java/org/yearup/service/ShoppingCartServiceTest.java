package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private ShoppingCartRepository shoppingCartRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    // Helper matching your videogamestore products table
    private Product createStoreProduct(int productId, String name, String price, int categoryId) {
        Product product = new Product();
        product.setProductId(productId);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setCategoryId(categoryId);
        return product;
    }

    // Helper matching your shopping_cart table
    private CartItem createCartRow(int userId, int productId, int quantity) {
        CartItem row = new CartItem();
        row.setUserId(userId);
        row.setProductId(productId);
        row.setQuantity(quantity);
        return row;
    }

    // =========================================================
    // 1. GET (getByUserId)
    // =========================================================

    @Test
    void getByUserId_whenItemsExist_returnsPopulatedCartAndTotal() {
        // Arrange (George = user_id 3, product 8 = The Last of Us Part II @ 39.99, product 10 = Gears 5 @ 29.99)
        int userId = 3;
        CartItem row1 = createCartRow(userId, 8, 1);
        CartItem row2 = createCartRow(userId, 10, 1);

        Product lastOfUs2 = createStoreProduct(8, "The Last of Us Part II", "39.99", 1);
        Product gears5 = createStoreProduct(10, "Gears 5", "29.99", 1);

        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(row1, row2));
        when(productService.getById(8)).thenReturn(lastOfUs2);
        when(productService.getById(10)).thenReturn(gears5);

        // Act
        ShoppingCart result = shoppingCartService.getByUserId(userId);

        // Assert (39.99 + 29.99 = 69.98)
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.contains(8));
        assertTrue(result.contains(10));
        assertEquals(0, new BigDecimal("69.98").compareTo(result.getTotal()));
        verify(shoppingCartRepository, times(1)).findByUserId(userId);
    }

    @Test
    void getByUserId_whenCartIsEmpty_returnsEmptyCartWithZeroTotal() {
        // Arrange (Joe = user_id 1 starts with an empty cart)
        int userId = 1;
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        ShoppingCart result = shoppingCartService.getByUserId(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getTotal()));
        verify(productService, never()).getById(anyInt());
    }

    // =========================================================
    // 2. POST (addProduct)
    // =========================================================

    @Test
    void addProduct_whenItemNotInCart_createsNewRowWithQuantityOne() {
        // Arrange (product 15 = Call of Duty: Modern Warfare III @ 69.99)
        int userId = 1;
        int productId = 15;
        CartItem savedRow = createCartRow(userId, productId, 1);
        Product codMw3 = createStoreProduct(productId, "Call of Duty: Modern Warfare III", "69.99", 1);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(null);
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(savedRow));
        when(productService.getById(productId)).thenReturn(codMw3);

        // Act
        ShoppingCart result = shoppingCartService.addProduct(userId, productId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.get(productId).getQuantity());
        assertEquals(0, new BigDecimal("69.99").compareTo(result.getTotal()));
        verify(shoppingCartRepository, times(1)).save(argThat(row ->
                row.getUserId() == userId &&
                        row.getProductId() == productId &&
                        row.getQuantity() == 1
        ));
    }

    @Test
    void addProduct_whenItemAlreadyInCart_incrementsQuantityByOne() {
        // Arrange (product 13 = Elden Ring @ 59.99, already quantity 1 -> becomes 2)
        int userId = 1;
        int productId = 13;
        CartItem existingRow = createCartRow(userId, productId, 1);
        Product eldenRing = createStoreProduct(productId, "Elden Ring", "59.99", 1);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(existingRow);
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(existingRow));
        when(productService.getById(productId)).thenReturn(eldenRing);

        // Act
        ShoppingCart result = shoppingCartService.addProduct(userId, productId);

        // Assert (59.99 * 2 = 119.98)
        assertEquals(2, existingRow.getQuantity());
        assertEquals(2, result.get(productId).getQuantity());
        assertEquals(0, new BigDecimal("119.98").compareTo(result.getTotal()));
        verify(shoppingCartRepository, times(1)).save(existingRow);
    }

    // =========================================================
    // 3. PUT (updateProductQuantity)
    // =========================================================

    @Test
    void updateProductQuantity_whenQuantityIsPositive_updatesAndSavesRow() {
        // Arrange (product 15 = Call of Duty: Modern Warfare III @ 69.99, updated to quantity 3)
        int userId = 1;
        int productId = 15;
        CartItem existingRow = createCartRow(userId, productId, 1);
        Product codMw3 = createStoreProduct(productId, "Call of Duty: Modern Warfare III", "69.99", 1);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(existingRow);
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(List.of(existingRow));
        when(productService.getById(productId)).thenReturn(codMw3);

        // Act
        ShoppingCart result = shoppingCartService.updateProductQuantity(userId, productId, 3);

        // Assert (69.99 * 3 = 209.97)
        assertEquals(3, existingRow.getQuantity());
        assertEquals(3, result.get(productId).getQuantity());
        assertEquals(0, new BigDecimal("209.97").compareTo(result.getTotal()));
        verify(shoppingCartRepository, times(1)).save(existingRow);
        verify(shoppingCartRepository, never()).delete(any());
    }

    @Test
    void updateProductQuantity_whenQuantityIsZeroOrLess_deletesRowFromCart() {
        // Arrange
        int userId = 3;
        int productId = 8;
        CartItem existingRow = createCartRow(userId, productId, 1);

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(existingRow);
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        ShoppingCart result = shoppingCartService.updateProductQuantity(userId, productId, 0);

        // Assert
        assertTrue(result.getItems().isEmpty());
        verify(shoppingCartRepository, times(1)).delete(existingRow);
        verify(shoppingCartRepository, never()).save(any());
    }

    @Test
    void updateProductQuantity_whenItemNotInCart_doesNotSaveOrDelete() {
        // Arrange
        int userId = 1;
        int productId = 999;

        when(shoppingCartRepository.findByUserIdAndProductId(userId, productId)).thenReturn(null);
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        ShoppingCart result = shoppingCartService.updateProductQuantity(userId, productId, 2);

        // Assert
        assertTrue(result.getItems().isEmpty());
        verify(shoppingCartRepository, never()).save(any());
        verify(shoppingCartRepository, never()).delete(any());
    }

    // =========================================================
    // 4. DELETE (deletePokemartProductFromCart)
    // =========================================================

    @Test
    void deletePokemartProductFromCart_deletesAllUserRowsAndReturnsEmptyCart() {
        // Arrange (George's initial cart: product 8 and product 10)
        int userId = 3;
        List<CartItem> georgesRows = List.of(
                createCartRow(userId, 8, 1),
                createCartRow(userId, 10, 1)
        );
        when(shoppingCartRepository.findByUserId(userId)).thenReturn(georgesRows);

        // Act
        ShoppingCart result = shoppingCartService.deletePokemartProductFromCart(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getTotal()));
        verify(shoppingCartRepository, times(1)).findByUserId(userId);
        verify(shoppingCartRepository, times(1)).deleteAll(georgesRows);
    }
}
