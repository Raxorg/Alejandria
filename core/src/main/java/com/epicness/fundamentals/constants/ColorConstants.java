package com.epicness.fundamentals.constants;

import com.badlogic.gdx.graphics.Color;

public class ColorConstants {

    // Whites
    public static final Color WHITE_0 = new Color(1, 1, 1, 0);
    public static final Color WHITE_25 = new Color(1, 1, 1, 0.25f);
    public static final Color WHITE_50 = new Color(1, 1, 1, 0.50f);
    public static final Color WHITE_75 = new Color(1, 1, 1, 0.75f);

    // Blacks
    public static final Color BLACK_25 = new Color(0, 0, 0, 0.25f);
    public static final Color BLACK_50 = new Color(0, 0, 0, 0.50f);
    public static final Color BLACK_75 = new Color(0, 0, 0, 0.75f);

    public static final Color LIBGDX_MATTE = new Color(0x252633ff);
    public static final Color NAVY_GRAY_50 = new Color(0.25f, 0.25f, 0.5f, 1f);
    public static final Color BETTER_PURPLE = new Color(0.5f, 0f, 1f, 1f);
    public static final Color BETTER_ORANGE = new Color(1f, 0.5f, 0f, 1f);

    public static final Color DIRT = new Color(0xeea160ff);
    public static final Color LIGHT_DIRT = new Color(0xf4cca1ff);
    public static final Color DARK_DIRT = new Color(0x8e4100ff);

    public static final Color GRASS = new Color(0x71aa34ff);
    public static final Color LIGHT_GRASS = new Color(0xb6d53cff);
    public static final Color DARK_GRASS = new Color(0x003000ff);

    // Pastels
    public static final Color PASTEL_RED = new Color(0xFFA599FF);
    public static final Color PASTEL_GREEN = new Color(0xBDFFBFFF);
    public static final Color PASTEL_BLUE = new Color(0x94DBFFFF);
    public static final Color PASTEL_YELLOW = new Color(0xFFFF99FF);
    public static final Color PASTEL_ORANGE = new Color(0xFFD0A1FF);
    public static final Color PASTEL_PURPLE = new Color(0xB1A3FFFF);
    public static final Color[] PASTEL_COLORS = {
        PASTEL_RED,
        PASTEL_GREEN,
        PASTEL_BLUE,
        PASTEL_YELLOW,
        PASTEL_ORANGE,
        PASTEL_PURPLE
    };

    // Terminal / Console
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";
    public static final String ANSI_B_BLACK = "\u001B[90m";
    public static final String ANSI_B_RED = "\u001B[91m";
    public static final String ANSI_B_GREEN = "\u001B[92m";
    public static final String ANSI_B_YELLOW = "\u001B[93m";
    public static final String ANSI_B_BLUE = "\u001B[94m";
    public static final String ANSI_B_PURPLE = "\u001B[95m";
    public static final String ANSI_B_CYAN = "\u001B[96m";
    public static final String ANSI_B_WHITE = "\u001B[97m";
}