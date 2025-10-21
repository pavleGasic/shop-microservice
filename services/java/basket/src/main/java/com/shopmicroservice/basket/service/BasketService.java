package com.shopmicroservice.basket.service;

import com.shopmicroservice.basket.controller.dto.BasketCheckoutDto;
import com.shopmicroservice.basket.controller.dto.BasketDTO;
import com.shopmicroservice.basket.controller.dto.SuccessOperationDTO;

public interface BasketService {
    BasketDTO getBasketByUserName(String userName);
    BasketDTO saveBasket(BasketDTO basketDTO);
    SuccessOperationDTO deleteBasket(String userName);
    SuccessOperationDTO checkoutBasket(BasketCheckoutDto basketCheckoutDto);
}
