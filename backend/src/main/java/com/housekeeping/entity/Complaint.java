package com.housekeeping.entity;

import com.housekeeping.enums.ComplaintStatus;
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
public class Complaint {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userName;
    private Long serviceWorkerId;
    private String serviceWorkerName;
    private String content;
    private String type;
    private ComplaintStatus status;
    private String handlerName;
    private String handleResult;
    private Boolean refundRequired;
    private BigDecimal refundAmount;
    private Boolean workerPenalty;
    private BigDecimal penaltyAmount;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
    private String remark;
}
