package com.shopmicroservice.basket.repository.cache;

import com.shopmicroservice.basket.controller.dto.BasketDTO;
import com.shopmicroservice.basket.repository.model.Basket;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CacheRepositoryImpl implements CacheRepository {

    private final RedisTemplate<String, Object> redisTemplate;

    public CacheRepositoryImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public BasketDTO getBasket(String userName) {
        return (BasketDTO) redisTemplate.opsForValue().get(userName);
    }

    @Override
    public void storeBasket(BasketDTO basket) {
        redisTemplate.opsForValue().set(basket.getUserName(), basket, 1, TimeUnit.HOURS);
    }

    @Override
    public void deleteBasket(String userName) {
        redisTemplate.delete(userName);
    }
}
