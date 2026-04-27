package com.housekeeping.entity;

import com.housekeeping.enums.SkillType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceItem {
    private Long id;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private Integer durationMinutes;
    private List<SkillType> requiredSkills;
    private Boolean enabled;
}
