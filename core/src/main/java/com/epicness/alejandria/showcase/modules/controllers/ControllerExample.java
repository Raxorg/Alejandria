package com.epicness.alejandria.showcase.modules.controllers;

import static com.badlogic.gdx.controllers.ControllerMapping.UNDEFINED;
import static com.badlogic.gdx.graphics.Color.BLUE;
import static com.badlogic.gdx.graphics.Color.CLEAR;
import static com.badlogic.gdx.graphics.Color.WHITE;
import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.DESKTOP_L2_AXIS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.DESKTOP_R2_AXIS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_RADIUS;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_SPEED;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_START_X;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.MOVABLE_CIRCLE_START_Y;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.STICK_DEADZONE;
import static com.epicness.alejandria.showcase.constants.ControllersConstants.TRIGGER_THRESHOLD;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_TOP;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_Y;
import static com.epicness.fundamentals.utils.TextUtils.copyOf;

import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.epicness.alejandria.showcase.logic.Module;
import com.epicness.fundamentals.stuff.Text;
import com.epicness.fundamentals.stuff.shapes.bidimensional.CirclePlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.RectanglePlus;

public class ControllerExample extends Module<ControllerExampleDrawable> {

    private CirclePlus movableCircle;
    private CirclePlus buttonA, buttonB, buttonX, buttonY;
    private RectanglePlus buttonL1, buttonR1, buttonL2, buttonR2;
    private Text statusText;
    private float circleX, circleY;

    public ControllerExample() {
        super(
            "Controllers",
            "Move the red circle with the left stick or D-pad.\n\n" +
                "Press the 4 face buttons or L1, L2, R1 and R2 to turn them blue.\n\n" +
                "On HTML, press a button on the controller so the browser detects it."
        );
    }

    @Override
    protected ControllerExampleDrawable setup() {
        drawable = new ControllerExampleDrawable(copyOf(sharedAssets.getPixelFont()));
        movableCircle = drawable.getMovableCircle();
        buttonA = drawable.getButtonA();
        buttonB = drawable.getButtonB();
        buttonX = drawable.getButtonX();
        buttonY = drawable.getButtonY();
        buttonL1 = drawable.getButtonL1();
        buttonR1 = drawable.getButtonR1();
        buttonL2 = drawable.getButtonL2();
        buttonR2 = drawable.getButtonR2();
        statusText = drawable.getStatusText();
        circleX = MOVABLE_CIRCLE_START_X;
        circleY = MOVABLE_CIRCLE_START_Y;
        return drawable;
    }

    @Override
    public void update(float delta) {
        Array<Controller> controllers = Controllers.getControllers();
        if (controllers.isEmpty()) {
            statusText.setColor(WHITE);
            resetButtons();
            return;
        }
        statusText.setColor(CLEAR);

        Controller controller = controllers.first();
        ControllerMapping mapping = controller.getMapping();

        float moveX = getAxis(controller, mapping.axisLeftX);
        float moveY = -getAxis(controller, mapping.axisLeftY);
        if (Math.abs(moveX) < STICK_DEADZONE) moveX = 0f;
        if (Math.abs(moveY) < STICK_DEADZONE) moveY = 0f;

        if (moveX == 0f) {
            if (isButtonPressed(controller, mapping.buttonDpadLeft)) moveX = -1f;
            else if (isButtonPressed(controller, mapping.buttonDpadRight)) moveX = 1f;
        }
        if (moveY == 0f) {
            if (isButtonPressed(controller, mapping.buttonDpadDown)) moveY = -1f;
            else if (isButtonPressed(controller, mapping.buttonDpadUp)) moveY = 1f;
        }

        circleX = MathUtils.clamp(
            circleX + moveX * MOVABLE_CIRCLE_SPEED * delta,
            MOVABLE_CIRCLE_RADIUS,
            VIEWPORT_SIZE.width - MOVABLE_CIRCLE_RADIUS
        );
        circleY = MathUtils.clamp(
            circleY + moveY * MOVABLE_CIRCLE_SPEED * delta,
            SHOWCASE_Y + MOVABLE_CIRCLE_RADIUS,
            SHOWCASE_TOP - MOVABLE_CIRCLE_RADIUS
        );
        movableCircle.setCenterBasedPosition(circleX, circleY);

        buttonA.setFillColor(isButtonPressed(controller, mapping.buttonA) ? BLUE : WHITE);
        buttonB.setFillColor(isButtonPressed(controller, mapping.buttonB) ? BLUE : WHITE);
        buttonX.setFillColor(isButtonPressed(controller, mapping.buttonX) ? BLUE : WHITE);
        buttonY.setFillColor(isButtonPressed(controller, mapping.buttonY) ? BLUE : WHITE);

        buttonL1.setFillColor(isButtonPressed(controller, mapping.buttonL1) ? BLUE : WHITE);
        buttonR1.setFillColor(isButtonPressed(controller, mapping.buttonR1) ? BLUE : WHITE);
        buttonL2.setFillColor(isTriggerPressed(controller, mapping.buttonL2, DESKTOP_L2_AXIS) ? BLUE : WHITE);
        buttonR2.setFillColor(isTriggerPressed(controller, mapping.buttonR2, DESKTOP_R2_AXIS) ? BLUE : WHITE);
    }

    private void resetButtons() {
        buttonA.setFillColor(WHITE);
        buttonB.setFillColor(WHITE);
        buttonX.setFillColor(WHITE);
        buttonY.setFillColor(WHITE);
        buttonL1.setFillColor(WHITE);
        buttonR1.setFillColor(WHITE);
        buttonL2.setFillColor(WHITE);
        buttonR2.setFillColor(WHITE);
    }

    private boolean isButtonPressed(Controller controller, int buttonCode) {
        return buttonCode != UNDEFINED && controller.getButton(buttonCode);
    }

    private boolean isTriggerPressed(Controller controller, int buttonCode, int fallbackAxisCode) {
        if (buttonCode != UNDEFINED) {
            return controller.getButton(buttonCode);
        }
        return getAxis(controller, fallbackAxisCode) > TRIGGER_THRESHOLD;
    }

    private float getAxis(Controller controller, int axisCode) {
        if (axisCode < 0 || axisCode >= controller.getAxisCount()) {
            return 0f;
        }
        return controller.getAxis(axisCode);
    }
}