package com.housekeeping.enums;

public enum ComplaintStatus {
    PENDING("待处理"),
    UNDER_REVIEW("审核中"),
    RESOLVED("已解决"),
    REJECTED("已驳回");

    private final String description;

    ComplaintStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
