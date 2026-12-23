package com.epicness.alejandria.showcase.modules.shaders;

import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;
import com.epicness.fundamentals.stuff.SpritePlus;

public class RaymarchingShaderDrawable implements ModuleDrawable {

    private final ShaderProgram shader;
    private final SpritePlus canvas;

    public RaymarchingShaderDrawable(Sprite pixel, ShaderProgram raymarchingShader) {
        shader = raymarchingShader;
        ShaderProgram.pedantic = false;
        if (!shader.isCompiled()) {
            Gdx.app.error("SHADER", "Failed to compile shader");
        }
        if (!shader.getLog().isEmpty()) {
            Gdx.app.error("SHADER LOG:", shader.getLog());
        }

        canvas = new SpritePlus(pixel);
        canvas.setSize(VIEWPORT_SIZE.width, SHOWCASE_SIZE);
        canvas.setOriginCenter();
        canvas.setOriginBasedPosition(VIEWPORT_SIZE.halfWidth, VIEWPORT_SIZE.halfHeight);
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        spriteBatch.setShader(shader);
        spriteBatch.begin();
        canvas.draw(spriteBatch);
        spriteBatch.end();
        spriteBatch.setShader(null);
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
    }

    public ShaderProgram getShader() {
        return shader;
    }
}