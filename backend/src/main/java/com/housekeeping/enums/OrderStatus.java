package com.housekeeping.enums;

public enum OrderStatus {
    PENDING_DISPATCH("待派单"),
    PENDING_ACCEPT("待接单"),
    PENDING_ARRIVAL("待上门"),
    IN_SERVICE("服务中"),
    PENDING_CONFIRM("待确认"),
    COMPLETED("已完成"),
    CANCELLED("已取消"),
    DISPUTE("有投诉");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
