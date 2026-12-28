package com.epicness.alejandria.showcase.modules.collisions;

import static com.badlogic.gdx.Input.Keys.SPACE;
import static com.badlogic.gdx.graphics.Color.BLUE;
import static com.badlogic.gdx.graphics.Color.RED;
import static com.badlogic.gdx.graphics.Color.WHITE;
import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_Y;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.math.MathUtils;
import com.epicness.alejandria.showcase.logic.Module;
import com.epicness.fundamentals.stuff.SpritePlus;

public class PixelPerfectCollision extends Module<PixelPerfectCollisionDrawable> {

    private Pixmap pixmap;
    private SpritePlus[] shapes;

    public PixelPerfectCollision() {
        super(
            "Pixel Perfect Collision",
            "Clicking on a transparent pixel inside the regular bounding box will turn the shape red\n\n" +
                "Clicking on a non transparent pixel will turn it blue\n\n" +
                "Press space to rearrange shapes"
        );
    }

    @Override
    public PixelPerfectCollisionDrawable setup() {
        drawable = new PixelPerfectCollisionDrawable(sharedAssets.getWeirdShape());
        pixmap = drawable.getPixmap();
        shapes = drawable.getShapes();
        for (int i = 0; i < shapes.length; i++) {
            randomizePosition(shapes[i]);
        }
        return drawable;
    }

    @Override
    public void touchDown(float x, float y, int button) {
        for (int i = 0; i < shapes.length; i++) {
            SpritePlus shape = shapes[i];
            shape.setColor(WHITE);
            if (!shape.getBoundingRectangle().contains(x, y)) {
                continue;
            }
            // Pixmap rows start at the top, while world Y increases upward.
            float u = (x - shape.getX()) / shape.getWidth();
            float v = (shape.getY() + shape.getHeight() - y) / shape.getHeight();
            int pixmapX = MathUtils.clamp((int) (u * pixmap.getWidth()), 0, pixmap.getWidth() - 1);
            int pixmapY = MathUtils.clamp((int) (v * pixmap.getHeight()), 0, pixmap.getHeight() - 1);
            Color pixelColor = new Color();
            Color.rgba8888ToColor(pixelColor, pixmap.getPixel(pixmapX, pixmapY));
            if (pixelColor.a == 0) {
                shape.setColor(RED);
            } else {
                shape.setColor(BLUE);
            }
        }
    }

    @Override
    public void keyDown(int keycode) {
        if (keycode != SPACE) return;

        for (int i = 0; i < shapes.length; i++) {
            randomizePosition(shapes[i]);
        }
    }

    @Override
    protected void exit() {
        drawable.dispose();
        pixmap = null;
        shapes = null;
    }

    private void randomizePosition(SpritePlus shape) {
        float size = shape.getWidth();
        shape.setX(MathUtils.random(0f, VIEWPORT_SIZE.width - size));
        shape.setY(MathUtils.random(SHOWCASE_Y, SHOWCASE_Y + SHOWCASE_SIZE - size));
    }
}