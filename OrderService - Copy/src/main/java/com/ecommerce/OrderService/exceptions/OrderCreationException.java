package com.ecommerce.OrderService.exceptions;


public class OrderCreationException extends RuntimeException {
    public OrderCreationException(String message) {
        super(message);
    }
}

