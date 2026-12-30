package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrdersControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private UserService userService;

    @Mock
    private Principal principal;

    @InjectMocks
    private OrdersController ordersController;

    // TEST 1: Logged-in user checks out successfully
    @Test
    void checkout_validPrincipal_returnsCreatedOrder() {
        // Arrange
        User fakeUser = new User();
        fakeUser.setId(1);
        fakeUser.setUsername("ash");

        Order fakeOrder = new Order();
        fakeOrder.setOrderId(100);
        fakeOrder.setUserId(1);

        when(principal.getName()).thenReturn("ash");
        when(userService.getByUserName("ash")).thenReturn(fakeUser);
        when(orderService.checkout(1)).thenReturn(fakeOrder);

        // Act
        Order result = ordersController.checkout(principal);

        // Assert
        assertNotNull(result);
        assertEquals(100, result.getOrderId());
        assertEquals(1, result.getUserId());
        verify(orderService, times(1)).checkout(1);
    }

    // TEST 2: Principal username does not exist in DB -> throws 404 NOT_FOUND
    @Test
    void checkout_unknownUser_throwsNotFound() {
        // Arrange
        when(principal.getName()).thenReturn("ghost");
        when(userService.getByUserName("ghost")).thenReturn(null);

        // Act & Assert
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> ordersController.checkout(principal)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(orderService, never()).checkout(anyInt());
    }
}
