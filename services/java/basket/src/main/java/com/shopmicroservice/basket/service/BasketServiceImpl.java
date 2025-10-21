package com.shopmicroservice.basket.service;

import com.shop.grpc.DiscountProtoServiceGrpc;
import com.shop.grpc.GetDiscountRequest;
import com.shopmicroservice.basket.controller.dto.BasketCheckoutDto;
import com.shopmicroservice.basket.controller.dto.BasketItemDTO;
import com.shopmicroservice.basket.controller.dto.BasketDTO;
import com.shopmicroservice.basket.controller.dto.SuccessOperationDTO;
import com.shopmicroservice.basket.exception.BasketNotFoundException;
import com.shopmicroservice.basket.messaging.model.BasketCheckoutItem;
import com.shopmicroservice.basket.messaging.model.BasketCheckoutModel;
import com.shopmicroservice.basket.messaging.service.MessagePublisher;
import com.shopmicroservice.basket.repository.cache.CacheRepository;
import com.shopmicroservice.basket.repository.dao.BasketRepository;
import com.shopmicroservice.basket.repository.model.Basket;
import com.shopmicroservice.basket.repository.model.BasketItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BasketServiceImpl implements BasketService {

    private final BasketRepository basketRepository;
    private final CacheRepository cacheRepository;
    @Autowired
    private DiscountProtoServiceGrpc.DiscountProtoServiceBlockingStub discountStub;
    @Autowired
    private final MessagePublisher messagePublisher;

    @Override
    public BasketDTO getBasketByUserName(String userName) {
        var cachedBasket = cacheRepository.getBasket(userName);
        if(cachedBasket != null)
            return cachedBasket;
        var basket = basketRepository.findByUserName(userName)
                .orElseThrow(() -> new BasketNotFoundException(String.format("Cannot find basket for userName: %s", userName)));
        var basketDto = mapToBasketDTO(basket);
        cacheRepository.storeBasket(basketDto);
        return basketDto;
    }

    @Override
    @Transactional
    public BasketDTO saveBasket(BasketDTO basketDTO) {
        for(var item : basketDTO.getItems()) {
            var coupon = discountStub
                    .getDiscount(GetDiscountRequest.newBuilder().setProductName(item.getProductName()).build());
            var discountedPrice = item.getPrice() - coupon.getAmount();
            item.setPrice(Math.max(discountedPrice, 0));
        }

        basketRepository.deleteByUserName(basketDTO.getUserName());
        var savedBasket = basketRepository.save(mapToBasket(basketDTO));
        var savedBasketDto = mapToBasketDTO(savedBasket);
        cacheRepository.storeBasket(savedBasketDto);
        return savedBasketDto;
    }

    @Override
    @Transactional
    public SuccessOperationDTO deleteBasket(String userName) {
        basketRepository.findByUserName(userName)
                .orElseThrow(() -> new BasketNotFoundException(String.format("Cannot find basket for userName: %s", userName)));
        basketRepository.deleteByUserName(userName);
        cacheRepository.deleteBasket(userName);
        return SuccessOperationDTO.builder().isSuccess(true).build();
    }

    @Override
    @Transactional
    public SuccessOperationDTO checkoutBasket(BasketCheckoutDto basketCheckoutDto) {
        var basket = basketRepository.findByUserName(basketCheckoutDto.getUserName());
        if(basket.isEmpty()) {
            return new SuccessOperationDTO(false);
        }

        var eventMessage = mapToBasketCheckoutModel(basketCheckoutDto, basket.get());

        messagePublisher.publishBasketCheckout(eventMessage);

        basketRepository.deleteByUserName(basketCheckoutDto.getUserName());
        cacheRepository.deleteBasket(basketCheckoutDto.getUserName());

        return new SuccessOperationDTO(true);
    }

    private Basket mapToBasket(BasketDTO basketDTO) {
        var basket = Basket.builder()
                .userName(basketDTO.getUserName())
                .build();

        var items = basketDTO.getItems()
                .stream()
                .map(dto -> mapToBasketItem(dto, basket))
                .toList();

        basket.setItems(items);
        basket.setTotalPrice(basket.calculateTotalPrice());
        return basket;
    }

    private BasketItem mapToBasketItem(BasketItemDTO basketItemDTO, Basket basket) {
        return BasketItem.builder()
                .price(basketItemDTO.getPrice())
                .quantity(basketItemDTO.getQuantity())
                .color(basketItemDTO.getColor())
                .productId(basketItemDTO.getProductId())
                .productName(basketItemDTO.getProductName())
                .basket(basket)
                .build();
    }

    private BasketDTO mapToBasketDTO(Basket basket) {
        var itemDTOs = basket.getItems()
                .stream()
                .map(this::mapToBasketItemDTO)
                .toList();

        return BasketDTO.builder()
                .id(basket.getId())
                .userName(basket.getUserName())
                .totalPrice(basket.getTotalPrice())
                .items(itemDTOs)
                .build();
    }

    private BasketItemDTO mapToBasketItemDTO(BasketItem basketItem) {
        return BasketItemDTO.builder()
                .id(basketItem.getId())
                .productName(basketItem.getProductName())
                .color(basketItem.getColor())
                .price(basketItem.getPrice())
                .quantity(basketItem.getQuantity())
                .productId(basketItem.getProductId())
                .build();
    }

    private BasketCheckoutModel mapToBasketCheckoutModel(BasketCheckoutDto basketCheckoutDto, Basket basket) {
        return BasketCheckoutModel.builder()
                .userName(basketCheckoutDto.getUserName())
                .customerId(basketCheckoutDto.getCustomerId())
                .totalPrice(basket.calculateTotalPrice())
                .firstName(basketCheckoutDto.getFirstName())
                .lastName(basketCheckoutDto.getLastName())
                .emailAddress(basketCheckoutDto.getEmailAddress())
                .addressLine(basketCheckoutDto.getAddressLine())
                .country(basketCheckoutDto.getCountry())
                .state(basketCheckoutDto.getState())
                .zipCode(basketCheckoutDto.getZipCode())
                .cardName(basketCheckoutDto.getCardName())
                .cardNumber(basketCheckoutDto.getCardNumber())
                .expiration(basketCheckoutDto.getExpiration())
                .cvc(basketCheckoutDto.getCvc())
                .paymentMethod(basketCheckoutDto.getPaymentMethod())
                .orderItems(basket.getItems().stream().map((e) -> BasketCheckoutItem.builder()
                        .productId(e.getProductId())
                        .price(e.getPrice())
                        .quantity(e.getQuantity())
                        .productName(e.getProductName())
                        .build()).toList())
                .build();
    }
}
