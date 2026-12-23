package com.epicness.fundamentals.rendering;

import static com.badlogic.gdx.math.MathUtils.degRad;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import space.earlygrey.shapedrawer.ShapeDrawer;

public class ShapeDrawerPlus extends ShapeDrawer {

    public ShapeDrawerPlus(SpriteBatch spriteBatch, Sprite sprite) {
        super(spriteBatch, sprite);
    }

    public void diamond(float x, float y, float radius, Color color) {
        float oldColor = setColor(color);
        filledTriangle(x - radius, y, x, y + radius, x + radius, y);
        filledTriangle(x - radius, y, x + radius, y, x, y - radius);
        setColor(oldColor);
    }

    public void circle(float x, float y, float radius, Color color) {
        circle(x, y, radius, getDefaultLineWidth(), color);
    }

    public void circle(float x, float y, float radius, float thickness, Color color) {
        float oldColor = setColor(color);
        circle(x, y, radius, thickness);
        setColor(oldColor);
    }

    public void arc(float centreX, float centreY, float radius, float startAngle, float radians, float lineWidth, Color color) {
        float oldColor = setColor(color);
        arc(centreX, centreY, radius, startAngle, radians, lineWidth);
        setColor(oldColor);
    }

    public void sector(float centreX, float centreY, float radius, float startAngle, float radians, Color color) {
        sector(centreX, centreY, radius, startAngle, radians, color, color);
    }

    public void rectangle(Rectangle rectangle, Color color, float thickness, float degrees) {
        float oldColor = setColor(color);
        rectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height, thickness, degrees * degRad);
        setColor(oldColor);
    }

    public void filledRectangle(Rectangle rectangle, Color color, float degrees) {
        float oldColor = setColor(color);
        filledRectangle(rectangle.x, rectangle.y, rectangle.width, rectangle.height, degrees * degRad);
        setColor(oldColor);
    }

    public void polygon(Polygon polygon, Color color) {
        polygon(polygon, color, getDefaultLineWidth());
    }

    public void polygon(Polygon polygon, Color color, float thickness) {
        float oldColor = setColor(color);
        polygon(polygon, thickness);
        setColor(oldColor);
    }

    public void filledPolygon(Polygon polygon, Color color) {
        float oldColor = setColor(color);
        filledPolygon(polygon);
        setColor(oldColor);
    }
}