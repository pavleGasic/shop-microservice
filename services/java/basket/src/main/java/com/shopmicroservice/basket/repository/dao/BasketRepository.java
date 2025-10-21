package com.shopmicroservice.basket.repository.dao;

import com.shopmicroservice.basket.repository.model.Basket;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface BasketRepository extends CrudRepository<Basket, UUID> {
    Optional<Basket> findByUserName(String userName);
    void deleteByUserName(String userName);
}
