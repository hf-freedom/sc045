package com.housekeeping.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long serviceWorkerId;
    private Integer rating;
    private String content;
    private Boolean isBadReview;
    private LocalDateTime createTime;
}
