package com.housekeeping.service;

import com.housekeeping.entity.Order;
import com.housekeeping.entity.ServiceItem;
import com.housekeeping.enums.OrderStatus;
import com.housekeeping.exception.BusinessException;
import com.housekeeping.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeeCalculationService {

    private final ServiceItemRepository serviceItemRepository;

    @Value("${dispatch.overtime.price.per.hour:80}")
    private BigDecimal overtimePricePerHour;

    @Value("${dispatch.penalty.within.24h:0.5}")
    private BigDecimal penaltyWithin24h;

    @Value("${dispatch.penalty.within.6h:0.8}")
    private BigDecimal penaltyWithin6h;

    @Value("${dispatch.penalty.within.1h:1.0}")
    private BigDecimal penaltyWithin1h;

    public BigDecimal calculateTotalAmount(Order order) {
        BigDecimal basePrice = order.getBasePrice();
        if (basePrice == null) {
            Optional<ServiceItem> serviceItemOpt = serviceItemRepository.findById(order.getServiceItemId());
            if (serviceItemOpt.isPresent()) {
                basePrice = serviceItemOpt.get().getBasePrice();
            } else {
                basePrice = BigDecimal.ZERO;
            }
        }

        BigDecimal overtimeAmount = calculateOvertimeAmount(order);
        return basePrice.add(overtimeAmount);
    }

    public BigDecimal calculateOvertimeAmount(Order order) {
        Integer baseDuration = order.getBaseDurationMinutes();
        Integer actualDuration = order.getActualDurationMinutes();

        if (baseDuration == null || actualDuration == null || actualDuration <= baseDuration) {
            return BigDecimal.ZERO;
        }

        int overtimeMinutes = actualDuration - baseDuration;
        BigDecimal overtimeHours = BigDecimal.valueOf(overtimeMinutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        BigDecimal overtimePricePerHourToUse = order.getOvertimePricePerHour();
        if (overtimePricePerHourToUse == null) {
            overtimePricePerHourToUse = this.overtimePricePerHour;
        }

        return overtimeHours.multiply(overtimePricePerHourToUse)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculatePenalty(Order order) {
        if (!OrderStatus.PENDING_DISPATCH.equals(order.getStatus())
                && !OrderStatus.PENDING_ACCEPT.equals(order.getStatus())
                && !OrderStatus.PENDING_ARRIVAL.equals(order.getStatus())) {
            return BigDecimal.ZERO;
        }

        LocalDateTime serviceTime = order.getServiceTime();
        LocalDateTime now = LocalDateTime.now();

        if (now.isAfter(serviceTime)) {
            return order.getBasePrice();
        }

        Duration duration = Duration.between(now, serviceTime);
        long hoursToService = duration.toHours();

        BigDecimal basePrice = Optional.ofNullable(order.getBasePrice()).orElse(BigDecimal.ZERO);
        BigDecimal penaltyRate;

        if (hoursToService >= 24) {
            penaltyRate = BigDecimal.ZERO;
        } else if (hoursToService >= 6) {
            penaltyRate = penaltyWithin24h;
        } else if (hoursToService >= 1) {
            penaltyRate = penaltyWithin6h;
        } else {
            penaltyRate = penaltyWithin1h;
        }

        return basePrice.multiply(penaltyRate).setScale(2, RoundingMode.HALF_UP);
    }

    public void updateOrderAmounts(Order order) {
        BigDecimal totalAmount = calculateTotalAmount(order);
        order.setTotalAmount(totalAmount);
        order.setOvertimePricePerHour(overtimePricePerHour);
    }

    public BigDecimal getOvertimePricePerHour() {
        return overtimePricePerHour;
    }
}
