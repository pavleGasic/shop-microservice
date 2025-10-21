package com.shopmicroservice.basket.exception;

public class BasketException extends RuntimeException{
    public BasketException() {
        super();
    }

    public BasketException(String message) {
        super(message);
    }

    public BasketException(Throwable cause) {
        super(cause);
    }

    public String getResponseMessage() {
        return "{\"Error\":\"" + super.getMessage() + "\"}";
    }
}
