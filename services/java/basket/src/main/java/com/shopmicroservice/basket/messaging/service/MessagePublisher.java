package com.shopmicroservice.basket.messaging.service;

import com.shopmicroservice.basket.config.RabbitMQConfig;
import com.shopmicroservice.basket.messaging.model.BasketCheckoutModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public MessagePublisher(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishBasketCheckout(BasketCheckoutModel event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                "", event);

        log.info("Sent BasketCheckoutEvent for user: " + event.getUserName());
    }
}
