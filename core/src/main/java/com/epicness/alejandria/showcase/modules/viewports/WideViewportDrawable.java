package com.epicness.alejandria.showcase.modules.viewports;

import static com.badlogic.gdx.graphics.Color.RED;
import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.WINDOW_SIZE;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;

public class WideViewportDrawable implements ModuleDrawable {

    private final Matrix4 normalProjectionMatrix, wideProjectionMatrix;
    private final FrameBuffer frameBuffer;
    private final Sprite weirdShape, bufferSprite;

    public WideViewportDrawable(OrthographicCamera camera, Sprite weirdShapeSprite) {
        normalProjectionMatrix = camera.combined;
        camera.setToOrtho(false, VIEWPORT_SIZE.width * 2f, VIEWPORT_SIZE.height);
        wideProjectionMatrix = camera.combined.cpy();
        camera.setToOrtho(false, VIEWPORT_SIZE.width, VIEWPORT_SIZE.height); // Affects normalProjectionMatrix

        frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, WINDOW_SIZE, WINDOW_SIZE, false);

        weirdShape = new Sprite(weirdShapeSprite);
        weirdShape.setOriginCenter();
        weirdShape.setOriginBasedPosition(VIEWPORT_SIZE.width + VIEWPORT_SIZE.halfWidth, VIEWPORT_SIZE.halfHeight);

        bufferSprite = new Sprite();
        bufferSprite.setSize(800f, 400f); // Must have same aspect ratio as wideProjectionMatrix
        bufferSprite.setOriginCenter();
        bufferSprite.setOriginBasedPosition(VIEWPORT_SIZE.halfWidth, VIEWPORT_SIZE.halfHeight);
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        // Use the wide projection matrix with the frame buffer
        spriteBatch.setProjectionMatrix(wideProjectionMatrix);
        // Render whatever to the frame buffer
        frameBuffer.begin();
        ScreenUtils.clear(RED);
        spriteBatch.begin();
        weirdShape.draw(spriteBatch);
        spriteBatch.end();
        frameBuffer.end();
        // Buffer rendering done, back to un-stretched projection matrix
        spriteBatch.setProjectionMatrix(normalProjectionMatrix);
        // Get the texture from the frame buffer and render it
        Texture texture = frameBuffer.getColorBufferTexture();
        bufferSprite.setRegion(texture); // setTexture will not work
        spriteBatch.begin();
        bufferSprite.draw(spriteBatch);
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
    }
}