package com.housekeeping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintHandleRequest {
    
    @NotBlank(message = "处理结果不能为空")
    private String handleResult;
    
    private Boolean refundRequired;
    private BigDecimal refundAmount;
    private Boolean workerPenalty;
    private BigDecimal penaltyAmount;
    private String handlerName;
    private String remark;
}
