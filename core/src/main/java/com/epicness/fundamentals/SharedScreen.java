package com.epicness.fundamentals;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.epicness.fundamentals.automation.AutomationDirector;
import com.epicness.fundamentals.logic.Logic;
import com.epicness.fundamentals.rendering.Renderer;

public class SharedScreen extends ScreenAdapter {

    // Structure
    private Logic logic;
    private Renderer<?> renderer;
    // Screen related
    private final ViewportSize viewportSize;
    private final OrthographicCamera dynamicCamera, staticCamera;

    public SharedScreen(ViewportSize viewportSize) {
        this.viewportSize = viewportSize;
        dynamicCamera = new OrthographicCamera();
        dynamicCamera.setToOrtho(false, viewportSize.width, viewportSize.height);
        staticCamera = new OrthographicCamera();
        staticCamera.setToOrtho(false, viewportSize.width, viewportSize.height);
    }

    @Override
    public void render(float delta) {
        logic.update();
        renderer.render();
        AutomationDirector.get().postRender();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
        logic.resize(width, height);
    }

    @Override
    public void pause() {
        logic.pause();
    }

    public ViewportSize getViewportSize() {
        return viewportSize;
    }

    public OrthographicCamera getDynamicCamera() {
        return dynamicCamera;
    }

    public OrthographicCamera getStaticCamera() {
        return staticCamera;
    }

    // Structure
    public void setLogic(Logic logic) {
        this.logic = logic;
    }

    public void setRenderer(Renderer<?> renderer) {
        this.renderer = renderer;
    }
}