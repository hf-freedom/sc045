package com.housekeeping.enums;

public enum SkillType {
    HOUSE_CLEANING("家庭保洁"),
    DEEP_CLEANING("深度保洁"),
    WINDOW_CLEANING("擦玻璃"),
    KITCHEN_CLEANING("厨房清洁"),
    BATHROOM_CLEANING("卫生间清洁"),
    LAUNDRY("洗衣服务"),
    COOKING("做饭服务"),
    CHILD_CARE("育儿服务"),
    ELDER_CARE("老人陪护"),
    PET_CARE("宠物照料"),
    MOVE_HELPER("搬家协助"),
    REPAIR("家电维修"),
    PLUMBING("管道疏通"),
    ELECTRICAL("电路维修");

    private final String description;

    SkillType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
