package com.housekeeping.entity;

import com.housekeeping.enums.SettlementStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Settlement {
    private Long id;
    private String settlementNo;
    private Long serviceWorkerId;
    private String serviceWorkerName;
    private List<Long> orderIds;
    private Integer orderCount;
    private BigDecimal baseAmount;
    private BigDecimal overtimeAmount;
    private BigDecimal deductionAmount;
    private BigDecimal totalAmount;
    private SettlementStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createTime;
    private LocalDateTime settleTime;
    private String remark;
}
