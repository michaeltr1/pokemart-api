package org.yearup.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    @Entity
    @Table(name = "orders")
    public class Orders {
        //for sql key
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "order_id")
        private int orderId;

        //logging users who placed orders
        @Column(name = "user_id")
        private int userId;
        //format for checkout date
        @JsonFormat(pattern = "yyyy-MM-dd")
        @Column(name = "date")
        private LocalDateTime date;

        //Shipping info from user acc
        @Column(name = "address")
        private String address = "";
        @Column(name = "city")
        private String city = "";
        @Column(name = "state")
        private String state = "";
        @Column(name = "zip")
        private String zip = "";

        //shipping costs
        @Column(name = "shipping_amount")
        private BigDecimal shippingAmount = BigDecimal.ZERO;
        //holds reciept for JSON but does not change order tables
        @Transient
        private List<OrderLineItem> lineItems = new ArrayList<>();

        //when someone checks out it uses this to create the new order
        public Orders() {
        }

        public void addLineItem(OrderLineItem lineItem) {
            this.lineItems.add(lineItem);
        }

        //getters and setters
        public int getOrderId() {
            return orderId;
        }

        public void setOrderId(int orderId) {
            this.orderId = orderId;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public LocalDateTime getDate() {
            return date;
        }

        public void setDate(LocalDateTime date) {
            this.date = date;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getZip() {
            return zip;
        }

        public void setZip(String zip) {
            this.zip = zip;
        }

        public BigDecimal getShippingAmount() {
            return shippingAmount;
        }

        public void setShippingAmount(BigDecimal shippingAmount) {
            this.shippingAmount = shippingAmount;
        }

        public List<OrderLineItem> getLineItems() {
            return lineItems;
        }

        public void setLineItems(List<OrderLineItem> lineItems) {
            this.lineItems = lineItems;
        }
    }
}
