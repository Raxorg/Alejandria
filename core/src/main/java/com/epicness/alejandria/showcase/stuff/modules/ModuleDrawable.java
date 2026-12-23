package com.epicness.alejandria.showcase.stuff.modules;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;

public interface ModuleDrawable {

    void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer);

    void drawDebug(ShapeDrawerPlus shapeDrawer);
}