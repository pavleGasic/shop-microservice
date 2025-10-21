package com.shopmicroservice.basket.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasketDTO implements Serializable {
    private UUID id;

    private String userName;

    private Double totalPrice;

    private List<BasketItemDTO> items;
}
