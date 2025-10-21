package com.shopmicroservice.discount.repository.dao;

import com.shopmicroservice.discount.repository.model.Coupon;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface DiscountRepository extends CrudRepository<Coupon, Integer> {
    Optional<Coupon> findByProductName(String productName);
    void deleteByProductName(String productName);
}
