package com.housekeeping.entity;

import com.housekeeping.enums.ServiceArea;
import com.housekeeping.enums.SkillType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceWorker {
    private Long id;
    private String name;
    private String phone;
    private List<SkillType> skills;
    private List<ServiceArea> serviceAreas;
    private Map<DayOfWeek, List<TimeSlot>> availableTimes;
    private Integer currentTaskCount;
    private BigDecimal rating;
    private Integer totalOrders;
    private Integer complaintCount;
    private Boolean active;
    private String avatar;
}
