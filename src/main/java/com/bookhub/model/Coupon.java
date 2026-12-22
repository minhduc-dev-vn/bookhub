package com.bookhub.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "coupon")
public class Coupon implements Serializable {

    public static final String TYPE_PERCENT = "PERCENT";
    public static final String TYPE_FIXED = "FIXED";

    //ATTRIBUTES

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_id")
    private int couponId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "discount_type", nullable = false, length = 20)
    private String discountType;

    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "min_order_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    @Column(name = "max_discount_amount", precision = 12, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Column(name = "usage_limit", nullable = false)
    private int usageLimit;

    @Column(name = "used_count", nullable = false)
    private int usedCount = 0;

    @Column(name = "per_user_limit", nullable = false)
    private int perUserLimit;

    @Column(name = "expire_date", nullable = false)
    private LocalDate expireDate;

    //CONSTRUCTORS

    public Coupon() {
    }

    public Coupon(String description,
                  String discountType,
                  BigDecimal discountValue,
                  BigDecimal minOrderAmount,
                  BigDecimal maxDiscountAmount,
                  int usageLimit,
                  int usedCount,
                  int perUserLimit,
                  LocalDate expireDate) {
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minOrderAmount = minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO;
        this.maxDiscountAmount = maxDiscountAmount;
        this.usageLimit = usageLimit;
        this.usedCount = usedCount;
        this.perUserLimit = perUserLimit;
        this.expireDate = expireDate;
    }

    //GETTERS & SETTERS

    public int getCouponId() {
        return couponId;
    }

    public void setCouponId(int couponId) {
        this.couponId = couponId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(BigDecimal discountValue) {
        this.discountValue = discountValue;
    }

    public BigDecimal getMinOrderAmount() {
        return minOrderAmount;
    }

    public void setMinOrderAmount(BigDecimal minOrderAmount) {
        this.minOrderAmount = minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO;
    }

    public BigDecimal getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(BigDecimal maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(int usageLimit) {
        this.usageLimit = usageLimit;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public int getPerUserLimit() {
        return perUserLimit;
    }

    public void setPerUserLimit(int perUserLimit) {
        this.perUserLimit = perUserLimit;
    }

    public LocalDate getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(LocalDate expireDate) {
        this.expireDate = expireDate;
    }

    //BUSINESS METHODS

    public boolean isExpired() {
        return expireDate == null || expireDate.isBefore(LocalDate.now());
    }

    public boolean isUsageLimitReached() {
        return usageLimit > 0 && usedCount >= usageLimit;
    }

    public BigDecimal calculateDiscount(BigDecimal orderTotal) {
        if (orderTotal == null || orderTotal.signum() <= 0 || discountValue == null || discountValue.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        if (minOrderAmount != null && orderTotal.compareTo(minOrderAmount) < 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount;
        if (TYPE_PERCENT.equalsIgnoreCase(discountType)) {
            discount = orderTotal.multiply(discountValue)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        } else {
            discount = discountValue.setScale(2, RoundingMode.HALF_UP);
        }

        if (maxDiscountAmount != null && maxDiscountAmount.signum() > 0
                && discount.compareTo(maxDiscountAmount) > 0) {
            discount = maxDiscountAmount.setScale(2, RoundingMode.HALF_UP);
        }

        if (discount.compareTo(orderTotal) > 0) {
            discount = orderTotal.setScale(2, RoundingMode.HALF_UP);
        }

        return discount;
    }
}
