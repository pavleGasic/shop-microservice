package com.shopmicroservice.basket.repository.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "basket_item")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class BasketItem {
    @Id
    @GeneratedValue
    private UUID id;

    private Integer quantity;

    private String color;

    private Double price;

    private UUID productId;

    private String productName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "basket_id", nullable = false)
    @JsonIgnore
    private Basket basket;
}
