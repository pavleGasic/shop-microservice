package com.shopmicroservice.basket.repository.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Table(name = "basket")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Basket {
    @Id
    @GeneratedValue
    private UUID id;

    private String userName;

    private Double totalPrice;

    @OneToMany(mappedBy = "basket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BasketItem> items;

    public Double calculateTotalPrice() {
        return items.stream()
                .filter(item -> item.getQuantity() != null && item.getPrice() != null)
                .mapToDouble(item -> item.getQuantity() * item.getPrice())
                .sum();
    }
}
