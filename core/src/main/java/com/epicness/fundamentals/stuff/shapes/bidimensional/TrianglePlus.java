package com.epicness.fundamentals.stuff.shapes.bidimensional;

import static com.badlogic.gdx.graphics.Color.WHITE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.stuff.interfaces.HasCenter;
import com.epicness.fundamentals.stuff.interfaces.Movable;
import com.epicness.fundamentals.stuff.interfaces.ShapeDrawable;

import space.earlygrey.shapedrawer.ShapeDrawer;

public class TrianglePlus implements ShapeDrawable, Movable, HasCenter {

    private float x1, y1, x2, y2, x3, y3;
    private final Color borderColor, fillColor;
    private float thickness;

    public TrianglePlus(float x1, float y1, float x2, float y2, float x3, float y3,
                        Color borderColor, Color fillColor, float thickness) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.x3 = x3;
        this.y3 = y3;
        this.borderColor = new Color(borderColor);
        this.fillColor = new Color(fillColor);
        this.thickness = thickness;
    }

    public TrianglePlus(float x1, float y1, float x2, float y2, float x3, float y3,
                        Color borderColor, Color fillColor) {
        this(x1, y1, x2, y2, x3, y3, borderColor, fillColor, 3f);
    }

    public TrianglePlus(float x1, float y1, float x2, float y2, float x3, float y3,
                        Color color, float thickness) {
        this(x1, y1, x2, y2, x3, y3, color, color, thickness);
    }

    public TrianglePlus(float x1, float y1, float x2, float y2, float x3, float y3, Color color) {
        this(x1, y1, x2, y2, x3, y3, color, color, 3f);
    }

    public TrianglePlus(float x1, float y1, float x2, float y2, float x3, float y3) {
        this(x1, y1, x2, y2, x3, y3, WHITE, WHITE, 3f);
    }

    public TrianglePlus(float[] vertices, Color borderColor, Color fillColor, float thickness) {
        this(vertices[0], vertices[1], vertices[2], vertices[3], vertices[4], vertices[5],
            borderColor, fillColor, thickness);
    }

    public TrianglePlus(float[] vertices, Color color) {
        this(vertices, color, color, 3f);
    }

    public TrianglePlus(float[] vertices) {
        this(vertices, WHITE, WHITE, 3f);
    }

    public void drawFilled(ShapeDrawer shapeDrawer) {
        shapeDrawer.filledTriangle(x1, y1, x2, y2, x3, y3, fillColor);
    }

    public void drawBorder(ShapeDrawerPlus shapeDrawer) {
        shapeDrawer.triangle(x1, y1, x2, y2, x3, y3, thickness, borderColor.toFloatBits());
    }

    @Override
    public void draw(ShapeDrawerPlus shapeDrawer) {
        drawFilled(shapeDrawer);
        drawBorder(shapeDrawer);
    }

    public void draw(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(borderColor);
        shapeRenderer.triangle(x1, y1, x2, y2, x3, y3);
    }

    @Override
    public void drawDebug(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer) {
        shapeDrawer.triangle(x1, y1, x2, y2, x3, y3, 1.5f, WHITE.toFloatBits());
    }

    @Override
    public float getX() {
        return x1;
    }

    public float getEndX() {
        return Math.max(Math.max(x1, x2), x3);
    }

    @Override
    public void translateX(float amount) {
        x1 += amount;
        x2 += amount;
        x3 += amount;
    }

    @Override
    public float getY() {
        return y1;
    }

    public float getEndY() {
        return Math.max(Math.max(y1, y2), y3);
    }

    @Override
    public void translateY(float amount) {
        y1 += amount;
        y2 += amount;
        y3 += amount;
    }

    @Override
    public float getCenterX() {
        return (x1 + x2 + x3) / 3f;
    }

    @Override
    public float getCenterY() {
        return (y1 + y2 + y3) / 3f;
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor.set(borderColor);
    }

    public Color getFillColor() {
        return fillColor;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor.set(fillColor);
    }

    public void setColor(Color color) {
        borderColor.set(color);
        fillColor.set(color);
    }

    public float getThickness() {
        return thickness;
    }

    public void setThickness(float thickness) {
        this.thickness = thickness;
    }
}
