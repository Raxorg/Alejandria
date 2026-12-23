package com.epicness.fundamentals.constants;

import com.badlogic.gdx.math.Vector2;
import com.epicness.fundamentals.ViewportSize;

public class SharedConstants {

    public static final float DEFAULT_VIEWPORT_WIDTH = 800f;
    public static final float DEFAULT_VIEWPORT_HEIGHT = 800f;
    public static final ViewportSize DEFAULT_VIEWPORT_SIZE = new ViewportSize(DEFAULT_VIEWPORT_WIDTH, DEFAULT_VIEWPORT_HEIGHT);

    // Directions
    public static final Vector2[] COMPASS_DIRECTIONS = {
        new Vector2(1f, 0f),    // East
        new Vector2(1f, 1f),    // North East
        new Vector2(0f, 1f),    // North
        new Vector2(-1f, 1f),   // North West
        new Vector2(-1f, 0f),   // West
        new Vector2(-1f, -1f),  // South West
        new Vector2(0f, -1f),   // South
        new Vector2(1f, -1f)    // South East
    };

    public static final Vector2[] CARDINAL_DIRECTIONS = {
        new Vector2(1f, 0f),    // East
        new Vector2(0f, 1f),    // North
        new Vector2(-1f, 0f),   // West
        new Vector2(0f, -1f)    // South
    };

    public static final Vector2[] DIAGONAL_DIRECTIONS = {
        new Vector2(1f, 1f),    // North East
        new Vector2(-1f, 1f),   // North West
        new Vector2(-1f, -1f),  // South West
        new Vector2(1f, -1f)    // South East
    };
}