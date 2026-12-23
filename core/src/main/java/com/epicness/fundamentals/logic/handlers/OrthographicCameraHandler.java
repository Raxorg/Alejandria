package com.epicness.fundamentals.logic.handlers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.IntIntMap;
import com.epicness.fundamentals.input.LogicInputHandler;

/**
 * Takes an {@link OrthographicCamera} and controls it via w,a,s,d (pan), q/e (zoom), mouse wheel (zoom) and mouse drag (pan).
 * Panning speed scales with the current zoom so movement feels constant on screen.
 */
@SuppressWarnings("rawtypes")
public class OrthographicCameraHandler extends LogicInputHandler {

    private OrthographicCamera camera;
    protected final IntIntMap keys = new IntIntMap();
    public int leftKey = Keys.A;
    public int rightKey = Keys.D;
    public int upKey = Keys.W;
    public int downKey = Keys.S;
    public int zoomInKey = Keys.Q;
    public int zoomOutKey = Keys.E;
    /**
     * Mouse button used for drag-panning.
     */
    public int dragButton = Buttons.LEFT;
    public boolean autoUpdate = true;
    public float velocity = 300f;
    protected float zoomSpeed = 1f;
    protected float scrollZoomFactor = 0.1f;
    protected float minZoom = 0.1f;
    protected float maxZoom = 10f;
    protected boolean dragging;
    protected final Vector3 tmp = new Vector3();

    @Override
    protected void init() {
    }

    @Override
    protected void update(float delta) {
        float step = delta * velocity * camera.zoom;
        if (keys.containsKey(upKey)) {
            camera.position.add(tmp.set(0, step, 0));
        }
        if (keys.containsKey(downKey)) {
            camera.position.add(tmp.set(0, -step, 0));
        }
        if (keys.containsKey(leftKey)) {
            camera.position.add(tmp.set(-step, 0, 0));
        }
        if (keys.containsKey(rightKey)) {
            camera.position.add(tmp.set(step, 0, 0));
        }
        if (keys.containsKey(zoomInKey)) {
            camera.zoom -= camera.zoom * zoomSpeed * delta;
            clampZoom();
        }
        if (keys.containsKey(zoomOutKey)) {
            camera.zoom += camera.zoom * zoomSpeed * delta;
            clampZoom();
        }
        if (autoUpdate) camera.update();
    }

    @Override
    public void scrolled(float amountX, float amountY) {
        // amountY > 0 = scroll down = zoom out
        camera.zoom *= 1 + amountY * scrollZoomFactor;
        clampZoom();
    }

    @Override
    public void touchDown(float x, float y, int button) {
        if (button == dragButton) {
            dragging = true;
        }
    }

    @Override
    public void touchDragged(float x, float y) {
        if (!dragging) return;
        // Screen y points down, world y points up. Move the camera opposite to the drag.
        float deltaX = -Gdx.input.getDeltaX() * camera.zoom;
        float deltaY = Gdx.input.getDeltaY() * camera.zoom;
        camera.position.add(deltaX, deltaY, 0);
    }

    @Override
    public void touchUp(float x, float y, int button) {
        if (button == dragButton) {
            dragging = false;
        }
    }

    @Override
    public void keyDown(int keycode) {
        keys.put(keycode, keycode);
    }

    @Override
    public void keyUp(int keycode) {
        keys.remove(keycode, 0);
    }

    /**
     * Sets how fast the zoom keys change the zoom (fraction of current zoom per second).
     */
    public void setZoomSpeed(float zoomSpeed) {
        this.zoomSpeed = zoomSpeed;
    }

    /**
     * Sets how much each mouse wheel notch changes the zoom (fraction of current zoom).
     */
    public void setScrollZoomFactor(float scrollZoomFactor) {
        this.scrollZoomFactor = scrollZoomFactor;
    }

    /**
     * Sets the allowed zoom range. Lower zoom = closer in.
     */
    public void setZoomLimits(float minZoom, float maxZoom) {
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
        clampZoom();
    }

    private void clampZoom() {
        camera.zoom = MathUtils.clamp(camera.zoom, minZoom, maxZoom);
    }

    public void setCamera(OrthographicCamera camera) {
        this.camera = camera;
    }
}