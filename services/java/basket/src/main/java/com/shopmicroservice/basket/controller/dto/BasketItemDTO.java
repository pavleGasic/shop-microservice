package com.shopmicroservice.basket.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BasketItemDTO implements Serializable {
    private UUID id;

    private Integer quantity;

    private String color;

    private Double price;

    private UUID productId;

    private String productName;
}
