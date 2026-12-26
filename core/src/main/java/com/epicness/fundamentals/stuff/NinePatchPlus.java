package com.epicness.fundamentals.stuff;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.stuff.interfaces.SpriteBatchDrawable;
import com.epicness.fundamentals.stuff.interfaces.Transformable;

public class NinePatchPlus implements SpriteBatchDrawable, Transformable {

    private final NinePatch ninePatch;
    private float x, y, w, h, originX, originY, scaleX, scaleY, rotation;

    public NinePatchPlus(NinePatch ninePatch) {
        this.ninePatch = ninePatch;
        scaleX = 1f;
        scaleY = 1f;
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        ninePatch.draw(spriteBatch, x, y, originX, originY, w, h, scaleX, scaleY, rotation);
    }

    @Override
    public void drawDebug(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer) {
    }

    @Override
    public float getX() {
        return x;
    }

    @Override
    public void translateX(float amount) {
        x += amount;
    }

    @Override
    public float getY() {
        return y;
    }

    @Override
    public void translateY(float amount) {
        y += amount;
    }

    @Override
    public void stretchWidth(float amount) {
        w += amount;
    }

    @Override
    public void stretchHeight(float amount) {
        h += amount;
    }

    @Override
    public float getWidth() {
        return w;
    }

    @Override
    public float getHeight() {
        return h;
    }

    @Override
    public float getRotation() {
        return rotation;
    }

    @Override
    public void rotate(float degrees) {
        rotation += degrees;
    }

    public void setOrigin(float originX, float originY) {
        this.originX = originX;
        this.originY = originY;
    }

    public void setScale(float scaleX, float scaleY) {
        this.scaleX = scaleX;
        this.scaleY = scaleY;
    }

    public void setScale(float scale) {
        setScale(scale, scale);
    }

    public float getScaleX() {
        return scaleX;
    }

    public float getScaleY() {
        return scaleY;
    }

    public void setColor(Color color) {
        ninePatch.setColor(color);
    }
}