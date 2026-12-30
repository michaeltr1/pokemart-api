package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController {
    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    public OrdersController(OrderService orderService, UserService userService) {
    this.orderService = orderService;
    this.userService = userService;
    }
    //POST
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(Principal principal) {
        try {
            //grabbing username
            String userName = principal.getName();
            //lookup in sql
            User user = userService.getByUserName(userName);
            //user lookup
            if (user == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found");
            }
            return orderService.checkout(user.getId());
        }
        catch (ResponseStatusException e) {
            //gives a 400 for an empty checkout and 404 for no user info
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Sorry Please Refresh to Main Menu");
        }

    }

}

