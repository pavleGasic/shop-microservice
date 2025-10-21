package com.shopmicroservice.basket.controller;

import com.shopmicroservice.basket.controller.dto.BasketCheckoutDto;
import com.shopmicroservice.basket.controller.dto.BasketDTO;
import com.shopmicroservice.basket.controller.dto.BasketItemDTO;
import com.shopmicroservice.basket.controller.dto.SuccessOperationDTO;
import com.shopmicroservice.basket.service.BasketService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/basket")
public class BasketController {

    @Resource
    private BasketService basketService;

    @GetMapping("/{userName}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<BasketDTO> getBasket(
            @NotNull @PathVariable String userName
    ) {
        return ResponseEntity.ok(basketService.getBasketByUserName(userName));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<BasketDTO> saveBasket(
            @NotNull @RequestBody BasketDTO basketDTO
            ) {
        return ResponseEntity.ok(basketService.saveBasket(basketDTO));
    }

    @DeleteMapping("/{userName}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<SuccessOperationDTO> deleteBasket(
            @NotNull @PathVariable String userName
    ) {
        return ResponseEntity.ok(basketService.deleteBasket(userName));
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<SuccessOperationDTO> checkoutBasket(
            @NotNull @RequestBody BasketCheckoutDto basketCheckoutDto
            ) {
        return ResponseEntity.ok(basketService.checkoutBasket(basketCheckoutDto));
    }
}
