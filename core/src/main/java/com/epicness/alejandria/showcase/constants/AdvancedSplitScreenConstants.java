package com.epicness.alejandria.showcase.constants;


import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;

public class AdvancedSplitScreenConstants {

    public static final float MIN_VIEWPORT_SIZE = VIEWPORT_SIZE.halfWidth;
    public static final float MAX_VIEWPORT_SIZE = VIEWPORT_SIZE.width;
    public static final float MAX_DISTANCE = MAX_VIEWPORT_SIZE * 0.5f;

    public static final float GRID_SIZE = VIEWPORT_SIZE.width * 2f;
    public static final int GRID_COLUMNS = 8, GRID_ROWS = 8;
    public static final float CELL_SIZE = GRID_SIZE / GRID_COLUMNS;

    public static final float DIVIDER_THICKNESS = 20f;

    public static final float PLAYER_RADIUS = 30f;
    public static final float PLAYER_SPEED = 600f;
}