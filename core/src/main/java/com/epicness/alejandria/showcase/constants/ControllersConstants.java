package com.epicness.alejandria.showcase.constants;

import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_STRIPE_HEIGHT;

public class ControllersConstants {

    public static final float CONTROLLER_OUTLINE_THICKNESS = 6f;

    public static final float MOVABLE_CIRCLE_RADIUS = 45f;
    public static final float MOVABLE_CIRCLE_START_X = 240f;
    public static final float MOVABLE_CIRCLE_START_Y = 440f;
    public static final float MOVABLE_CIRCLE_SPEED = 400f;

    public static final float BUTTON_RADIUS = 38f;
    public static final float BUTTON_CLUSTER_X = 760f;
    public static final float BUTTON_CLUSTER_Y = 440f;
    public static final float BUTTON_SPREAD = 85f;

    public static final float TRIGGER_WIDTH = 160f;
    public static final float TRIGGER_HEIGHT = 45f;
    public static final float LEFT_TRIGGER_X = MOVABLE_CIRCLE_START_X - TRIGGER_WIDTH * 0.5f;
    public static final float RIGHT_TRIGGER_X = BUTTON_CLUSTER_X - TRIGGER_WIDTH * 0.5f;
    public static final float L1_R1_Y = 755f;
    public static final float L2_R2_Y = 820f;

    public static final float STATUS_TEXT_Y = SHOWCASE_STRIPE_HEIGHT + 90f;
    public static final float STATUS_TEXT_WIDTH = VIEWPORT_SIZE.width;
    public static final float STATUS_TEXT_SCALE = 4f;

    public static final float STICK_DEADZONE = 0.15f;
    public static final float TRIGGER_THRESHOLD = 0.5f;
    public static final int DESKTOP_L2_AXIS = 4;
    public static final int DESKTOP_R2_AXIS = 5;
}