package com.shopmicroservice.discount.service;

import com.shop.grpc.*;
import com.shopmicroservice.discount.repository.dao.DiscountRepository;
import com.shopmicroservice.discount.repository.model.Coupon;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.transaction.annotation.Transactional;

@GrpcService
@Slf4j
public class DiscountServiceImpl extends DiscountProtoServiceGrpc.DiscountProtoServiceImplBase {

    private final DiscountRepository discountRepository;

    public DiscountServiceImpl(DiscountRepository discountRepository){
        this.discountRepository = discountRepository;
    }

    @Override
    public void getDiscount(GetDiscountRequest request, StreamObserver<CouponModel> responseObserver) {
        var coupon = discountRepository.findByProductName(request.getProductName())
                .orElse(Coupon.builder()
                        .id(0)
                        .productName("No Discount")
                        .amount(0)
                        .description("No Discount Desc")
                        .build());

        log.info("Retrieved discount for product: {}, amount: {}", coupon.getProductName(), coupon.getAmount());

        var couponModel = CouponModel.newBuilder()
                .setId(coupon.getId())
                .setProductName(coupon.getProductName())
                .setAmount(coupon.getAmount())
                .setDescription(coupon.getDescription())
                .build();
        responseObserver.onNext(couponModel);
        responseObserver.onCompleted();
    }

    @Override
    public void createDiscount(CreateDiscountRequest request, StreamObserver<CouponModel> responseObserver) {
        var reqCoupon = request.getCoupon();
        if (reqCoupon.getProductName().isBlank() || reqCoupon.getDescription().isBlank() || reqCoupon.getAmount() <= 0) {
            throw new IllegalArgumentException("Invalid request parameters");
        }

        var coupon = Coupon.builder()
                .productName(reqCoupon.getProductName())
                .description(reqCoupon.getDescription())
                .amount(reqCoupon.getAmount())
                .build();

        discountRepository.save(coupon);

        log.info("Created discount for product: {}, amount: {}", coupon.getProductName(), coupon.getAmount());

        var couponModel = CouponModel.newBuilder()
                .setId(coupon.getId())
                .setProductName(coupon.getProductName())
                .setAmount(coupon.getAmount())
                .setDescription(coupon.getDescription())
                .build();

        responseObserver.onNext(couponModel);
        responseObserver.onCompleted();
    }

    @Transactional
    @Override
    public void deleteDiscount(DeleteDiscountRequest request, StreamObserver<DeleteDiscountResponse> responseObserver) {
        var coupon = discountRepository.findByProductName(request.getProductName())
                .orElseThrow(() -> new RuntimeException(String.format("Discount with productName: %s is not found", request.getProductName())));

        discountRepository.deleteByProductName(coupon.getProductName());

        log.info("Deleted discount for product: {}, amount: {}", coupon.getProductName(), coupon.getAmount());

        responseObserver.onNext(DeleteDiscountResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }

    @Override
    public void updateDiscount(UpdateDiscountRequest request, StreamObserver<CouponModel> responseObserver) {
        var existingCoupon = discountRepository.findById(request.getCoupon().getId())
                .orElseThrow(() -> new RuntimeException("Coupon not found for update"));

        existingCoupon.setProductName(request.getCoupon().getProductName());
        existingCoupon.setDescription(request.getCoupon().getDescription());
        existingCoupon.setAmount(request.getCoupon().getAmount());

        discountRepository.save(existingCoupon);

        log.info("Updated discount for product: {}, amount: {}", existingCoupon.getProductName(), existingCoupon.getAmount());

        var couponModel = CouponModel.newBuilder()
                .setId(existingCoupon.getId())
                .setProductName(existingCoupon.getProductName())
                .setAmount(existingCoupon.getAmount())
                .setDescription(existingCoupon.getDescription())
                .build();

        responseObserver.onNext(couponModel);
        responseObserver.onCompleted();
    }
}
