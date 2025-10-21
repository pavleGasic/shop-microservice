package com.shopmicroservice.basket.messaging.model;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasketCheckoutItem {
    private UUID productId;
    private String productName;
    private double price;
    private int quantity;
}
