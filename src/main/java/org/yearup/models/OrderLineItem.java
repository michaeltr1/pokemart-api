package org.yearup.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_line_items")
public class OrderLineItem {
    // for MYSQL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int orderLineItemId;
    @Column(name = "order_id")
    private int orderId;
    // joins productid to products table for json outputs
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    //price of checkout
    @Column(name = "quantity")
    private int quantity;
    //discount amount applied
    @Column(name = "discount")
    private BigDecimal discount = BigDecimal.ZERO;







}

