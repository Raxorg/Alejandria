package com.epicness.fundamentals.logic.behaviors;

import static com.badlogic.gdx.Input.Buttons.LEFT;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.epicness.fundamentals.input.LogicInputHandler;
import com.epicness.fundamentals.logic.ResultListener;
import com.epicness.fundamentals.stuff.shapes.tridimensional.Line3D;

/**
 * Sends full-window pick rays on left-button presses and drags.
 */
@SuppressWarnings("rawtypes")
public class RayCaster extends LogicInputHandler {

    private final Vector3 lineEnd = new Vector3();
    private PerspectiveCamera camera;
    private Line3D line;
    private float lineLength = 15f;
    private boolean leftButtonPressed;
    private ResultListener<Ray> pressListener, dragListener;

    @Override
    protected void init() {
        leftButtonPressed = Gdx.input.isButtonPressed(LEFT);
    }

    @Override
    public void touchDown(float x, float y, int button) {
        if (button != LEFT) return;
        leftButtonPressed = true;
        castRay(pressListener);
    }

    @Override
    public void touchDragged(float x, float y) {
        if (leftButtonPressed) {
            castRay(dragListener);
        }
    }

    @Override
    public void touchUp(float x, float y, int button) {
        if (button == LEFT) leftButtonPressed = false;
    }

    @Override
    public void touchCancelled(float x, float y) {
        leftButtonPressed = false;
    }

    private void castRay(ResultListener<Ray> listener) {
        if (line == null && listener == null) return;

        Ray ray = camera.getPickRay(Gdx.input.getX(), Gdx.input.getY());
        if (line != null) {
            lineEnd.set(ray.origin).mulAdd(ray.direction, lineLength);
            line.set(ray.origin, lineEnd);
        }
        if (listener != null) {
            listener.onResult(ray);
        }
    }

    public void setCamera(PerspectiveCamera camera) {
        this.camera = camera;
    }

    public void setLine(Line3D line) {
        this.line = line;
    }

    public void setLineLength(float lineLength) {
        this.lineLength = lineLength;
    }

    public void setPressListener(ResultListener<Ray> listener) {
        pressListener = listener;
    }

    public void setDragListener(ResultListener<Ray> listener) {
        dragListener = listener;
    }
}