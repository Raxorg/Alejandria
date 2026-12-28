package com.epicness.alejandria.showcase.modules.collisions;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;
import com.epicness.fundamentals.stuff.SpritePlus;
import com.epicness.fundamentals.utils.PixmapUtilsPlus;

public class PixelPerfectCollisionDrawable implements ModuleDrawable, Disposable {

    private final Pixmap pixmap;
    private final SpritePlus[] shapes;

    public PixelPerfectCollisionDrawable(Sprite weirdShape) {
        pixmap = PixmapUtilsPlus.convertToPixmap(weirdShape);
        shapes = new SpritePlus[5];
        for (int i = 0; i < shapes.length; i++) {
            shapes[i] = new SpritePlus(weirdShape);
            shapes[i].setSize(MathUtils.random(175, 225));
        }
        shapes[0].useBilinearFilter();
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        spriteBatch.begin();
        for (int i = 0; i < shapes.length; i++) {
            shapes[i].draw(spriteBatch);
        }
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
        for (int i = 0; i < shapes.length; i++) {
            shapes[i].drawDebug(shapeDrawer);
        }
    }

    @Override
    public void dispose() {
        pixmap.dispose();
    }

    public Pixmap getPixmap() {
        return pixmap;
    }

    public SpritePlus[] getShapes() {
        return shapes;
    }
}