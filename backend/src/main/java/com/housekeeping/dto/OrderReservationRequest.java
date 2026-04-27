package com.housekeeping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReservationRequest {
    
    @NotNull(message = "服务项目ID不能为空")
    private Long serviceItemId;
    
    @NotNull(message = "服务时间不能为空")
    private LocalDateTime serviceTime;
    
    @NotBlank(message = "地址不能为空")
    private String address;
    
    @NotBlank(message = "区域不能为空")
    private String area;
    
    private String userName;
    private String userPhone;
    private String remark;
}
