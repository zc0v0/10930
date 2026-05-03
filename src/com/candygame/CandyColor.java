package com.candygame;

import java.awt.Color;

public enum CandyColor {
    RED(Color.RED, "红"),
    BLUE(Color.BLUE, "蓝"),
    GREEN(Color.GREEN, "绿"),
    YELLOW(Color.YELLOW, "黄"),
    ORANGE(Color.ORANGE, "橙"),
    PURPLE(new Color(128, 0, 128), "紫");

    private final Color color;
    private final String name;

    CandyColor(Color color, String name) {
        this.color = color;
        this.name = name;
    }

    public Color getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public static CandyColor getRandom() {
        return values()[(int) (Math.random() * values().length)];
    }
}
