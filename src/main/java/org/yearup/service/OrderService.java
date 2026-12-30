package org.yearup.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;


//holds checkout business logic for controllers
    @Service
    public class OrderService{
        //saving rows in SQL
        private final OrderRepository orderRepository;
        //Saving receipts through order_line_items
        private final OrderLineItemRepository orderLineItemRepository;
        //Using to grab cart to
        private final ShoppingCartService shoppingCartService;
        //Get Addresses and shipping
        private final ProfileService profileService;

        @Autowired
        public OrderService(OrderRepository orderRepository,
                            OrderLineItemRepository orderLineItemRepository,
                            ShoppingCartService shoppingCartService,
                            ProfileService profileService) {
            //constructors
            this.orderRepository = orderRepository;
            this.orderLineItemRepository = orderLineItemRepository;
            this.shoppingCartService = shoppingCartService;
            this.profileService = profileService;
        }

        @Transactional
        public Order checkout(int userId) {
            //Get shopping cart
            ShoppingCart cart = shoppingCartService.getByUserId(userId);
            //gives 400 if nothing in cart
            if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Add Items to Shopping Cart To Checkout.");
            }
            Profile profile = profileService.getByUserId(userId);
            //404 if no profile found
            if (profile == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile Not Found.");
            }
            Order order = new Order();
            //who placed order
            order.setUserId(userId);
            //time
            order.setDate(LocalDateTime.now());
            order.setAddress(profile.getAddress() !=null ? profile.getAddress(): "");
            order.setCity(profile.getCity() != null ? profile.getCity() : "");
            order.setState(profile.getState() != null ? profile.getState() : "");
            order.setZip(profile.getZip() != null ? profile.getZip() : "");
            order.setShippingAmount(BigDecimal.ZERO);

            //save order
            Order savedOrder = orderRepository.save(order);
            for (ShoppingCartItem cartItem:cart.getItems().values()){
                OrderLineItem lineItem = new OrderLineItem();

                lineItem.setOrderId(savedOrder.getOrderId());
                lineItem.setProduct(cartItem.getProduct());
                lineItem.setSalesPrice(cartItem.getProduct().getPrice());
                lineItem.setQuantity(cartItem.getQuantity());
                lineItem.setDiscount(cartItem.getDiscountPercent()
                        != null ? cartItem.getDiscountPercent() : BigDecimal.ZERO);
                //saving to sql -> order_line_items table
                OrderLineItem savedLineItem = orderLineItemRepository.save(lineItem);
                savedOrder.addLineItem(savedLineItem);
            }
            //emptying shopping cart with checkout
            shoppingCartService.deletePokemartProductFromCart(userId);
            return savedOrder;

            }
        }