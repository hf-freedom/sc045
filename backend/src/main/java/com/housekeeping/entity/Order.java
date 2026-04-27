package com.housekeeping.entity;

import com.housekeeping.enums.OrderStatus;
import com.housekeeping.enums.ServiceArea;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private String userPhone;
    private Long serviceItemId;
    private String serviceItemName;
    private Long serviceWorkerId;
    private String serviceWorkerName;
    private String serviceWorkerPhone;
    private LocalDateTime serviceTime;
    private String address;
    private ServiceArea area;
    private OrderStatus status;
    private BigDecimal basePrice;
    private Integer baseDurationMinutes;
    private BigDecimal overtimePricePerHour;
    private Integer actualDurationMinutes;
    private LocalDateTime arrivalTime;
    private LocalDateTime serviceStartTime;
    private LocalDateTime serviceEndTime;
    private BigDecimal totalAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal refundAmount;
    private Integer rating;
    private String comment;
    private LocalDateTime dispatchTime;
    private LocalDateTime acceptTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String remark;
    private Integer dispatchAttempts;
}
