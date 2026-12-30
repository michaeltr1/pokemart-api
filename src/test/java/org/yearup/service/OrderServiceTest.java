package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Connects JUnit 5 with Mockito so @Mock and @InjectMocks initialize automatically
@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    // Fake stand-ins for the 4 dependencies inside OrderService
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderLineItemRepository orderLineItemRepository;

    @Mock
    private ShoppingCartService shoppingCartService;

    @Mock
    private ProfileService profileService;

    // Builds a real OrderService and injects the 4 mocks above into its constructor
    @InjectMocks
    private OrderService orderService;

    // TEST 1: Happy path — valid cart + valid profile saves Order, saves OrderLineItem, and clears cart
    @Test
    void checkout_validCartAndProfile_createsOrderSavesLineItemsAndClearsCart() {
        // --- ARRANGE ---
        int userId = 1;

        // Fake product costing $19.99
        Product product = new Product();
        product.setProductId(10);
        product.setName("Super Potion");
        product.setPrice(new BigDecimal("19.99"));

        // Fake cart item holding 2 Super Potions
        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItem.setDiscountPercent(BigDecimal.ZERO);

        // Put the item into a fake ShoppingCart
        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem);

        // Fake user profile with shipping address
        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setAddress("123 Pallet Town Rd");
        profile.setCity("Kanto");
        profile.setState("CA");
        profile.setZip("94580");

        // Tell mocks what to return when OrderService calls them
        when(shoppingCartService.getByUserId(userId)).thenReturn(cart);
        when(profileService.getByUserId(userId)).thenReturn(profile);

        // Simulate MySQL generating orderId = 100 when orderRepository.save(order) runs
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setOrderId(100);
            return saved;
        });

        // Simulate saving each OrderLineItem and returning it back
        when(orderLineItemRepository.save(any(OrderLineItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // --- ACT ---
        Order result = orderService.checkout(userId);

        // --- ASSERT ---
        assertNotNull(result);
        assertEquals(100, result.getOrderId());
        assertEquals(userId, result.getUserId());
        assertEquals("123 Pallet Town Rd", result.getAddress());
        assertEquals("Kanto", result.getCity());
        assertEquals("CA", result.getState());
        assertEquals("94580", result.getZip());

        // Check that the receipt line item copied over properly
        assertEquals(1, result.getLineItems().size());
        OrderLineItem savedItem = result.getLineItems().get(0);
        assertEquals(100, savedItem.getOrderId());
        assertEquals(2, savedItem.getQuantity());
        assertEquals(new BigDecimal("19.99"), savedItem.getSalesPrice());

        // Confirm repositories saved once and cart was emptied once
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderLineItemRepository, times(1)).save(any(OrderLineItem.class));
        verify(shoppingCartService, times(1)).deletePokemartProductFromCart(userId);
    }

    // TEST 2: Empty cart throws 400 BAD_REQUEST and does NOT touch the database
    @Test
    void checkout_emptyCart_throwsBadRequestAndDoesNotSave() {
        // --- ARRANGE ---
        int userId = 1;
        ShoppingCart emptyCart = new ShoppingCart();

        when(shoppingCartService.getByUserId(userId)).thenReturn(emptyCart);

        // --- ACT & ASSERT ---
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout(userId)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());

        // Confirm nothing was saved or cleared
        verify(orderRepository, never()).save(any(Order.class));
        verify(orderLineItemRepository, never()).save(any(OrderLineItem.class));
        verify(shoppingCartService, never()).deletePokemartProductFromCart(anyInt());
    }

    // TEST 3: Missing profile throws 404 NOT_FOUND and does NOT save an order
    @Test
    void checkout_missingProfile_throwsNotFoundAndDoesNotSave() {
        // --- ARRANGE ---
        int userId = 99;

        Product product = new Product();
        product.setProductId(10);
        product.setPrice(new BigDecimal("9.99"));

        ShoppingCartItem cartItem = new ShoppingCartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(1);

        ShoppingCart cart = new ShoppingCart();
        cart.add(cartItem);

        when(shoppingCartService.getByUserId(userId)).thenReturn(cart);
        when(profileService.getByUserId(userId)).thenReturn(null);

        // --- ACT & ASSERT ---
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> orderService.checkout(userId)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(orderRepository, never()).save(any(Order.class));
        verify(orderLineItemRepository, never()).save(any(OrderLineItem.class));
    }
}
