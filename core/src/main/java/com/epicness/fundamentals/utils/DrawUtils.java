package com.epicness.fundamentals.utils;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.stuff.interfaces.Drawable2D;
import com.epicness.fundamentals.stuff.interfaces.SpriteBatchDrawable;

public class DrawUtils {

    public static void drawArray(Array<? extends SpriteBatchDrawable> array, SpriteBatch spriteBatch) {
        for (int i = 0; i < array.size; i++) {
            array.get(i).draw(spriteBatch);
        }
    }

    public static void drawArray(Array<? extends Drawable2D> array, SpriteBatch spriteBatch,
                                 ShapeDrawerPlus shapeDrawer) {
        for (int i = 0; i < array.size; i++) {
            array.get(i).draw(spriteBatch, shapeDrawer);
        }
    }

    public static void drawArrayDebug(Array<? extends Drawable2D> array, SpriteBatch spriteBatch,
                                 ShapeDrawerPlus shapeDrawer) {
        for (int i = 0; i < array.size; i++) {
            array.get(i).drawDebug(spriteBatch, shapeDrawer);
        }
    }
}