package com.epicness.alejandria.showcase.modules.controllers;

import static com.badlogic.gdx.graphics.Color.BLACK;
import static com.badlogic.gdx.graphics.Color.RED;
import static com.badlogic.gdx.graphics.Color.WHITE;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.BUTTON_CLUSTER_X;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.BUTTON_CLUSTER_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.BUTTON_RADIUS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.BUTTON_SPREAD;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.CONTROLLER_OUTLINE_THICKNESS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.L1_R1_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.L2_R2_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.LEFT_TRIGGER_X;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_RADIUS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_START_X;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_START_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.RIGHT_TRIGGER_X;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.STATUS_TEXT_SCALE;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.STATUS_TEXT_WIDTH;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.STATUS_TEXT_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.TRIGGER_HEIGHT;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.TRIGGER_WIDTH;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;
import com.epicness.fundamentals.stuff.Text;
import com.epicness.fundamentals.stuff.shapes.bidimensional.CirclePlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.RectanglePlus;

public class ControllerExampleDrawable implements ModuleDrawable {

    private final CirclePlus movableCircle;
    private final CirclePlus buttonA, buttonB, buttonX, buttonY;
    private final RectanglePlus buttonL1, buttonR1, buttonL2, buttonR2;
    private final Text statusText;

    public ControllerExampleDrawable(BitmapFont font) {
        movableCircle = new CirclePlus(MOVABLE_CIRCLE_RADIUS, BLACK, RED, CONTROLLER_OUTLINE_THICKNESS);
        movableCircle.setCenterBasedPosition(MOVABLE_CIRCLE_START_X, MOVABLE_CIRCLE_START_Y);

        buttonA = createButtonCircle(BUTTON_CLUSTER_X, BUTTON_CLUSTER_Y - BUTTON_SPREAD);
        buttonB = createButtonCircle(BUTTON_CLUSTER_X + BUTTON_SPREAD, BUTTON_CLUSTER_Y);
        buttonX = createButtonCircle(BUTTON_CLUSTER_X - BUTTON_SPREAD, BUTTON_CLUSTER_Y);
        buttonY = createButtonCircle(BUTTON_CLUSTER_X, BUTTON_CLUSTER_Y + BUTTON_SPREAD);

        buttonL2 = createTriggerRectangle(LEFT_TRIGGER_X, L2_R2_Y);
        buttonL1 = createTriggerRectangle(LEFT_TRIGGER_X, L1_R1_Y);
        buttonR2 = createTriggerRectangle(RIGHT_TRIGGER_X, L2_R2_Y);
        buttonR1 = createTriggerRectangle(RIGHT_TRIGGER_X, L1_R1_Y);

        statusText = new Text(font, "Controller not detected");
        statusText.setY(STATUS_TEXT_Y);
        statusText.setTargetWidth(STATUS_TEXT_WIDTH);
        statusText.hAlignCenter();
        statusText.setVerticallyCentered(true);
        statusText.setScale(STATUS_TEXT_SCALE);
    }

    private CirclePlus createButtonCircle(float centerX, float centerY) {
        CirclePlus circle = new CirclePlus(BUTTON_RADIUS, BLACK, WHITE, CONTROLLER_OUTLINE_THICKNESS);
        circle.setCenterBasedPosition(centerX, centerY);
        return circle;
    }

    private RectanglePlus createTriggerRectangle(float x, float y) {
        return new RectanglePlus(x, y, TRIGGER_WIDTH, TRIGGER_HEIGHT, BLACK, WHITE, CONTROLLER_OUTLINE_THICKNESS);
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        spriteBatch.begin();
        buttonL2.draw(shapeDrawer);
        buttonL1.draw(shapeDrawer);
        buttonR2.draw(shapeDrawer);
        buttonR1.draw(shapeDrawer);

        buttonA.draw(shapeDrawer);
        buttonB.draw(shapeDrawer);
        buttonX.draw(shapeDrawer);
        buttonY.draw(shapeDrawer);

        movableCircle.draw(shapeDrawer);
        statusText.draw(spriteBatch);
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
        statusText.drawDebug(shapeDrawer);
    }

    public CirclePlus getMovableCircle() {
        return movableCircle;
    }

    public CirclePlus getButtonA() {
        return buttonA;
    }

    public CirclePlus getButtonB() {
        return buttonB;
    }

    public CirclePlus getButtonX() {
        return buttonX;
    }

    public CirclePlus getButtonY() {
        return buttonY;
    }

    public RectanglePlus getButtonL1() {
        return buttonL1;
    }

    public RectanglePlus getButtonR1() {
        return buttonR1;
    }

    public RectanglePlus getButtonL2() {
        return buttonL2;
    }

    public RectanglePlus getButtonR2() {
        return buttonR2;
    }

    public Text getStatusText() {
        return statusText;
    }
}