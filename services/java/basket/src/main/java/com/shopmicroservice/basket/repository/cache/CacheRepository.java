package com.shopmicroservice.basket.repository.cache;

import com.shopmicroservice.basket.controller.dto.BasketDTO;
import com.shopmicroservice.basket.repository.model.Basket;

public interface CacheRepository {
    BasketDTO getBasket(String userName);
    void storeBasket(BasketDTO basket);
    void deleteBasket(String userName);
}
