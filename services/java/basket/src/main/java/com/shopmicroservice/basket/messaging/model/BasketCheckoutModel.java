package com.shopmicroservice.basket.messaging.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasketCheckoutModel {
    private String userName;
    private UUID customerId;
    private double totalPrice;
    private String firstName;
    private String lastName;
    private String emailAddress;
    private String addressLine;
    private String country;
    private String state;
    private String zipCode;
    private String cardName;
    private String cardNumber;
    private String expiration;
    private String cvc;
    private int paymentMethod;
    private List<BasketCheckoutItem> orderItems;
}
