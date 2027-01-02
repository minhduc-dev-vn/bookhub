package com.bookhub.service;

import com.bookhub.dao.CouponDAO;
import com.bookhub.model.Cart;
import com.bookhub.model.Coupon;
import com.bookhub.model.User;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CouponService {
	
	public static Coupon getCouponByCouponId(int couponId) {
		if (couponId == 0) {
			throw new IllegalArgumentException("Coupon id must be greater than 0");
		}
		return CouponDAO.selectById(couponId);
	}
	
	public static List<Coupon> getApplicableCoupon(Cart cart) {
		List<Coupon> coupons = CouponDAO.selectAvailableCoupons();
		BigDecimal cartTotalPrice = cart.getTotalPrice();
		return coupons.stream()
				.filter(coupon -> cartTotalPrice.compareTo(coupon.getMinOrderAmount()) == 1)
				.toList();
	}

    public static class CouponApplicationResult implements Serializable {
        private final Coupon coupon;
        private final BigDecimal orderTotal;
        private final BigDecimal discountAmount;
        private final BigDecimal finalAmount;

        public CouponApplicationResult(Coupon coupon,
                                       BigDecimal orderTotal,
                                       BigDecimal discountAmount,
                                       BigDecimal finalAmount) {
            this.coupon = coupon;
            this.orderTotal = orderTotal;
            this.discountAmount = discountAmount;
            this.finalAmount = finalAmount;
        }

        public Coupon getCoupon() {
            return coupon;
        }

        public BigDecimal getOrderTotal() {
            return orderTotal;
        }

        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }

        public BigDecimal getFinalAmount() {
            return finalAmount;
        }
    }

    public List<Coupon> getCoupons(String keyword) {
        return CouponDAO.searchCoupons(keyword);
    }

    public List<Coupon> getAvailableCoupons() {
        return CouponDAO.selectAvailableCoupons();
    }

    public Coupon getCouponById(int couponId) {
        return CouponDAO.selectById(couponId);
    }

    public Coupon createCoupon(String description,
                               String discountType,
                               BigDecimal discountValue,
                               BigDecimal minOrderAmount,
                               BigDecimal maxDiscountAmount,
                               int usageLimit,
                               int perUserLimit,
                               LocalDate expireDate) {
        Coupon coupon = new Coupon();
        applyAndValidateFields(
                coupon,
                description,
                discountType,
                discountValue,
                minOrderAmount,
                maxDiscountAmount,
                usageLimit,
                perUserLimit,
                expireDate
        );
        coupon.setUsedCount(0);
        CouponDAO.insert(coupon);
        return coupon;
    }

    public Coupon updateCoupon(int couponId,
                               String description,
                               String discountType,
                               BigDecimal discountValue,
                               BigDecimal minOrderAmount,
                               BigDecimal maxDiscountAmount,
                               int usageLimit,
                               int perUserLimit,
                               LocalDate expireDate) {
        Coupon existing = CouponDAO.selectById(couponId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy mã giảm giá #" + couponId + ".");
        }
        applyAndValidateFields(
                existing,
                description,
                discountType,
                discountValue,
                minOrderAmount,
                maxDiscountAmount,
                usageLimit,
                perUserLimit,
                expireDate
        );
        if (usageLimit > 0 && usageLimit < existing.getUsedCount()) {
            throw new IllegalArgumentException(
                    "Giới hạn sử dụng không thể nhỏ hơn số lượt đã dùng (" + existing.getUsedCount() + ")."
            );
        }
        CouponDAO.update(existing);
        return existing;
    }

    public void deleteCoupon(int couponId) {
        Coupon existing = CouponDAO.selectById(couponId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy mã giảm giá #" + couponId + ".");
        }
        long orderRefs = CouponDAO.countAllOrdersUsingCoupon(couponId);
        if (orderRefs > 0 || existing.getUsedCount() > 0) {
            throw new IllegalArgumentException("Không thể xóa mã giảm giá đã từng được sử dụng trong đơn hàng.");
        }
        CouponDAO.delete(existing);
    }

    public CouponApplicationResult validateAndApplyCoupon(int couponId, User customer, BigDecimal orderTotal) {
        if (customer == null) {
            throw new IllegalArgumentException("Vui lòng đăng nhập để áp dụng mã giảm giá.");
        }
        if (orderTotal == null || orderTotal.signum() <= 0) {
            throw new IllegalArgumentException("Tổng tiền đơn hàng phải lớn hơn 0.");
        }

        Coupon coupon = CouponDAO.selectById(couponId);
        if (coupon == null) {
            throw new IllegalArgumentException("Mã giảm giá không tồn tại.");
        }
        if (coupon.isExpired()) {
            throw new IllegalArgumentException("Mã giảm giá này đã hết hạn sử dụng.");
        }
        if (coupon.isUsageLimitReached()) {
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng.");
        }
        if (coupon.getMinOrderAmount() != null && orderTotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Đơn hàng chưa đạt giá trị tối thiểu (" + coupon.getMinOrderAmount() + " ₫) để áp dụng mã này."
            );
        }
        if (coupon.getPerUserLimit() > 0) {
            long userUsed = CouponDAO.countUserUsageInOrders(customer.getUserId(), coupon.getCouponId());
            if (userUsed >= coupon.getPerUserLimit()) {
                throw new IllegalArgumentException("Bạn đã sử dụng hết số lượt cho phép của mã giảm giá này.");
            }
        }

        BigDecimal discount = coupon.calculateDiscount(orderTotal);
        BigDecimal finalAmount = orderTotal.subtract(discount);
        if (finalAmount.signum() < 0) {
            finalAmount = BigDecimal.ZERO;
        }
        return new CouponApplicationResult(coupon, orderTotal, discount, finalAmount);
    }

    private void applyAndValidateFields(Coupon coupon,
                                        String description,
                                        String discountType,
                                        BigDecimal discountValue,
                                        BigDecimal minOrderAmount,
                                        BigDecimal maxDiscountAmount,
                                        int usageLimit,
                                        int perUserLimit,
                                        LocalDate expireDate) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Mô tả mã giảm giá không được để trống.");
        }
        if (discountType == null) {
            throw new IllegalArgumentException("Vui lòng chọn loại giảm giá.");
        }
        String normalizedType = discountType.trim().toUpperCase();
        if (!Coupon.TYPE_PERCENT.equals(normalizedType) && !Coupon.TYPE_FIXED.equals(normalizedType)) {
            throw new IllegalArgumentException("Loại giảm giá chỉ nhận PERCENT (Phần trăm) hoặc FIXED (Số tiền cố định).");
        }

        if (discountValue == null || discountValue.signum() <= 0) {
            throw new IllegalArgumentException("Giá trị giảm giá phải lớn hơn 0.");
        }
        if (Coupon.TYPE_PERCENT.equals(normalizedType)
                && discountValue.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Mức giảm theo phần trăm không được vượt quá 100%.");
        }

        BigDecimal cleanMinOrder = (minOrderAmount != null) ? minOrderAmount : BigDecimal.ZERO;
        if (cleanMinOrder.signum() < 0) {
            throw new IllegalArgumentException("Giá trị đơn hàng tối thiểu không được âm.");
        }

        if (maxDiscountAmount != null && maxDiscountAmount.signum() < 0) {
            throw new IllegalArgumentException("Mức giảm tối đa không được âm.");
        }
        BigDecimal cleanMaxDiscount = (maxDiscountAmount != null && maxDiscountAmount.signum() > 0)
                ? maxDiscountAmount
                : null;

        if (usageLimit < 0) {
            throw new IllegalArgumentException("Giới hạn sử dụng tổng không được âm.");
        }
        if (perUserLimit < 0) {
            throw new IllegalArgumentException("Giới hạn mỗi khách hàng không được âm.");
        }
        if (expireDate == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày hết hạn của mã giảm giá.");
        }

        coupon.setDescription(description.trim());
        coupon.setDiscountType(normalizedType);
        coupon.setDiscountValue(discountValue);
        coupon.setMinOrderAmount(cleanMinOrder);
        coupon.setMaxDiscountAmount(cleanMaxDiscount);
        coupon.setUsageLimit(usageLimit);
        coupon.setPerUserLimit(perUserLimit);
        coupon.setExpireDate(expireDate);
    }
}
