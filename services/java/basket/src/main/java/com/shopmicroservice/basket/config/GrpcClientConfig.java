package com.shopmicroservice.basket.config;

import com.shop.grpc.DiscountProtoServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {
    @Value("${discount.grpc.host:discountmicroservice}")
    private String host;

    @Value("${discount.grpc.port:8080}")
    private int port;

    @Bean
    public ManagedChannel discountChannel() {
        return ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();
    }

    @Bean
    public DiscountProtoServiceGrpc.DiscountProtoServiceBlockingStub discountStub(ManagedChannel discountChannel) {
        return DiscountProtoServiceGrpc.newBlockingStub(discountChannel);
    }
}
