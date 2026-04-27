package com.housekeeping.enums;

public enum ServiceArea {
    HAIDIAN("海淀区"),
    CHAOYANG("朝阳区"),
    FENGTAI("丰台区"),
    DONGCHENG("东城区"),
    XICHENG("西城区"),
    TONGZHOU("通州区"),
    SHUNYI("顺义区"),
    CHANGPING("昌平区"),
    DAXING("大兴区"),
    FANGSHAN("房山区");

    private final String description;

    ServiceArea(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static ServiceArea fromDescription(String description) {
        for (ServiceArea area : values()) {
            if (area.getDescription().equals(description)) {
                return area;
            }
        }
        return null;
    }
}
