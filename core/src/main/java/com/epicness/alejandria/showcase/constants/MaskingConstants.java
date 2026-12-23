package com.epicness.alejandria.showcase.constants;

import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;

public class MaskingConstants {

    // Alpha Masking
    public static final float PLUS_X = VIEWPORT_SIZE.halfWidth;
    public static final float PLUS_Y = VIEWPORT_SIZE.height * 0.75f;
    public static final float EQUALS_X = VIEWPORT_SIZE.halfWidth;
    public static final float EQUALS_Y = VIEWPORT_SIZE.halfHeight;
    public static final float MASKED_SPRITE_X = VIEWPORT_SIZE.halfWidth;
    public static final float MASKED_SPRITE_Y = VIEWPORT_SIZE.height * 0.25f;
    public static final float MASK_X = MASKED_SPRITE_X;
    public static final float MASK_Y = MASKED_SPRITE_Y;

    // Layered Masking
    public static final float LAYERED_CIRCLE_RADIUS = VIEWPORT_SIZE.halfHeight * 0.5f;
    public static final float SHAPE_SIZE = 100f;
    public static final int GRID_COLUMNS = 10, GRID_ROWS = 10;

    // Shape Renderer Masking
    public static final float MASKED_CIRCLE_RADIUS = 200f;
    public static final float CIRCLE_MASK_RADIUS = 100f;
}