package com.epicness.alejandria.showcase.constants;

import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_HALF_SIZE;

public class RenderingConstants {

    // Shape Rendering
    public static final int COLOR_STEPS = 25;
    public static final int COILS = 20;
    public static final float X_STEP = VIEWPORT_SIZE.halfWidth / COILS;
    public static final float Y_STEP = SHOWCASE_HALF_SIZE / COILS;
}