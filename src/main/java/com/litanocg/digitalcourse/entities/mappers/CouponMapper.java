package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.Coupon;
import com.litanocg.digitalcourse.entities.dtos.CouponDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CouponMapper {

    CouponMapper INSTANCE = Mappers.getMapper(CouponMapper.class);

    CouponDTO toDTO(Coupon coupon);

    @Mapping(target = "couponID", ignore = true)
    @Mapping(target = "usesRemaining", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    Coupon toEntity(CouponDTO couponDTO);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "couponID", ignore = true)
    @Mapping(target = "usesRemaining", ignore = true)
    @Mapping(target = "statusUpdatedAt", ignore = true)
    @Mapping(target = "statusRegistry", ignore = true)
    void updateCouponFromDTO(CouponDTO couponDTO, @MappingTarget Coupon coupon);
}
