package com.japaguimarassi.arsenalanomaly.injury;

public enum BodyRegion {
    GENERIC(false),
    HEAD(true),
    FACE(true),
    NECK(true),
    NAPE(true),
    CHEST(false),
    HEART_ZONE(true),
    ABDOMEN(false),
    BACK(false),
    PELVIS(false),
    LEFT_ARM(false),
    RIGHT_ARM(false),
    LEFT_HAND(false),
    RIGHT_HAND(false),
    LEFT_THIGH(false),
    RIGHT_THIGH(false),
    LEFT_LEG(false),
    RIGHT_LEG(false),
    LEFT_FOOT(false),
    RIGHT_FOOT(false);

    private final boolean critical;

    BodyRegion(boolean critical) {
        this.critical = critical;
    }

    public boolean isCritical() {
        return critical;
    }
}
