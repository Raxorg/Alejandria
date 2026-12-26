package com.epicness.fundamentals.stuff;

import static com.badlogic.gdx.graphics.Texture.TextureFilter.Linear;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.stuff.interfaces.Buttonable;
import com.epicness.fundamentals.stuff.interfaces.SpriteBatchDrawable;
import com.epicness.fundamentals.stuff.interfaces.Transformable;

public class DualSprited implements Buttonable, SpriteBatchDrawable, Transformable {

    protected final Sprite background, foreground;
    private boolean backgroundButtonable;

    public DualSprited(Sprite backgroundSprite, Sprite foregroundSprite) {
        background = new Sprite(backgroundSprite);
        foreground = new Sprite(foregroundSprite);
        backgroundButtonable = true;
    }

    public void drawBackground(SpriteBatch spriteBatch) {
        background.draw(spriteBatch);
    }

    public void drawForeground(SpriteBatch spriteBatch) {
        foreground.draw(spriteBatch);
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        drawBackground(spriteBatch);
        drawForeground(spriteBatch);
    }

    @Override
    public void drawDebug(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer) {
        shapeDrawer.rectangle(background.getBoundingRectangle());
        shapeDrawer.rectangle(foreground.getBoundingRectangle());
    }

    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
        drawDebug(null, shapeDrawer);
    }

    @Override
    public boolean contains(float x, float y) {
        return backgroundButtonable
            ? background.getBoundingRectangle().contains(x, y)
            : foreground.getBoundingRectangle().contains(x, y);
    }

    public void setBackgroundButtonable(boolean backgroundButtonable) {
        this.backgroundButtonable = backgroundButtonable;
    }

    @Override
    public float getX() {
        return background.getX();
    }

    @Override
    public void translateX(float amount) {
        background.translateX(amount);
        foreground.translateX(amount);
    }

    @Override
    public float getY() {
        return background.getY();
    }

    @Override
    public void translateY(float amount) {
        background.translateY(amount);
        foreground.translateY(amount);
    }

    public void stretchBackgroundWidth(float amount) {
        background.setSize(background.getWidth() + amount, background.getHeight());
    }

    public void stretchForegroundWidth(float amount) {
        foreground.setSize(foreground.getWidth() + amount, foreground.getHeight());
    }

    @Override
    public void stretchWidth(float amount) {
        stretchBackgroundWidth(amount);
        stretchForegroundWidth(amount);
    }

    public void stretchBackgroundHeight(float amount) {
        background.setSize(background.getWidth(), background.getHeight() + amount);
    }

    public void stretchForegroundHeight(float amount) {
        foreground.setSize(foreground.getWidth(), foreground.getHeight() + amount);
    }

    @Override
    public void stretchHeight(float amount) {
        stretchBackgroundHeight(amount);
        stretchForegroundHeight(amount);
    }

    @Override
    public float getWidth() {
        if (background.getWidth() != foreground.getWidth())
            throw new UnsupportedOperationException(
                "Can't determine which width to return, get it from the individual components"
            );
        return background.getWidth();
    }

    @Override
    public void setWidth(float width) {
        stretchBackgroundWidth(width - background.getWidth());
        stretchForegroundWidth(width - foreground.getWidth());
    }

    @Override
    public float getHeight() {
        return background.getHeight();
    }

    @Override
    public void setHeight(float height) {
        stretchBackgroundHeight(height - background.getHeight());
        stretchForegroundHeight(height - foreground.getHeight());
    }

    public void rotateBackground(float degrees) {
        background.rotate(degrees);
    }

    public void rotateForeground(float degrees) {
        foreground.rotate(degrees);
    }

    @Override
    public float getRotation() {
        return background.getRotation();
    }

    @Override
    public void rotate(float degrees) {
        rotateBackground(degrees);
        rotateForeground(degrees);
    }

    public void setOriginBasedX(float x) {
        background.setOriginBasedPosition(x, background.getY() + background.getOriginY());
        foreground.setOriginBasedPosition(x, foreground.getY() + foreground.getOriginY());
    }

    public void setBackgroundOriginBasedPosition(float x, float y) {
        background.setOriginBasedPosition(x, y);
    }

    public void setForegroundOriginBasedPosition(float x, float y) {
        foreground.setOriginBasedPosition(x, y);
    }

    public void setOriginBasedPosition(float x, float y) {
        setBackgroundOriginBasedPosition(x, y);
        setForegroundOriginBasedPosition(x, y);
    }

    public void setOriginBasedPosition(Vector2 position) {
        setOriginBasedPosition(position.x, position.y);
    }

    public float getForegroundCenterX() {
        return foreground.getX() + foreground.getWidth() * 0.5f;
    }

    public float getForegroundCenterY() {
        return foreground.getY() + foreground.getHeight() * 0.5f;
    }

    public Vector2 getForegroundCenter() {
        return new Vector2(getForegroundCenterX(), getForegroundCenterY());
    }

    public void setBackgroundSize(float width, float height) {
        background.setSize(width, height);
    }

    public void setBackgroundSize(float size) {
        setBackgroundSize(size, size);
    }

    public void setForegroundSize(float width, float height) {
        foreground.setSize(width, height);
    }

    public void setForegroundSize(float size) {
        setForegroundSize(size, size);
    }

    public float getBackgroundWidth() {
        return background.getWidth();
    }

    public float getBackgroundHeight() {
        return background.getHeight();
    }

    public Vector2 getBackgroundSize() {
        return new Vector2(getBackgroundWidth(), getBackgroundHeight());
    }

    public Vector2 getBackgroundScale() {
        return new Vector2(background.getScaleX(), background.getScaleY());
    }

    public void setBackgroundScale(float scale) {
        background.setScale(scale);
    }

    public void setForegroundScale(float scale) {
        foreground.setScale(scale);
    }

    public void setScale(float scale) {
        setBackgroundScale(scale);
        setForegroundScale(scale);
    }

    public void setOriginX(float x) {
        background.setOrigin(x, background.getOriginY());
        foreground.setOrigin(x, foreground.getOriginY());
    }

    public void setOriginY(float y) {
        background.setOrigin(background.getOriginX(), y);
        foreground.setOrigin(foreground.getOriginX(), y);
    }

    public void setOrigin(float x, float y) {
        background.setOrigin(x, y);
        foreground.setOrigin(x, y);
    }

    public void setBackgroundOriginCenter() {
        background.setOriginCenter();
    }

    public void setForegroundOriginCenter() {
        foreground.setOriginCenter();
    }

    public void setOriginCenter() {
        setBackgroundOriginCenter();
        setForegroundOriginCenter();
    }

    public void centerBackgroundOnForeground() {
        background.setOriginCenter();
        background.setOriginBasedPosition(getForegroundCenterX(), getForegroundCenterY());
    }

    public void setFlip(boolean flipX, boolean flipY) {
        background.setFlip(flipX, flipY);
        foreground.setFlip(flipX, flipY);
    }

    public Color getBackgroundColor() {
        return background.getColor();
    }

    public Color getForegroundColor() {
        return foreground.getColor();
    }

    public void setBackgroundColor(Color color) {
        background.setColor(color);
    }

    public void setBackgroundColor(float r, float g, float b, float a) {
        background.setColor(r, g, b, a);
    }

    public void setBackgroundAlpha(float alpha) {
        background.setAlpha(alpha);
    }

    public void setForegroundColor(Color color) {
        foreground.setColor(color);
    }

    public void setForegroundColor(float r, float g, float b, float a) {
        foreground.setColor(r, g, b, a);
    }

    public void setForegroundAlpha(float alpha) {
        foreground.setAlpha(alpha);
    }

    public void setColor(Color color) {
        setBackgroundColor(color);
        setForegroundColor(color);
    }

    public float getBackgroundCenterX() {
        return background.getX() + background.getWidth() * 0.5f;
    }

    public float getBackgroundCenterY() {
        return background.getY() + background.getHeight() * 0.5f;
    }

    public Vector2 getBackgroundCenter() {
        return new Vector2(getBackgroundCenterX(), getBackgroundCenterY());
    }

    public void useBilinearFilter() {
        background.getTexture().setFilter(Linear, Linear);
        foreground.getTexture().setFilter(Linear, Linear);
    }
}