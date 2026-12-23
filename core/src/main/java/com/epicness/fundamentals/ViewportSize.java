package com.epicness.fundamentals;

/**
 * Minimum world dimensions for a game's ExtendViewport, independent of the window size.
 */
public final class ViewportSize {

    public final float width, height;
    public final float halfWidth, halfHeight;

    public ViewportSize(float width, float height) {
        this.width = width;
        this.height = height;
        halfWidth = width * 0.5f;
        halfHeight = height * 0.5f;
    }
}