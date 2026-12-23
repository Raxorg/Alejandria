package com.epicness.alejandria.showcase.modules.html;

import static com.epicness.alejandria.showcase.constants.HTMLConstants.ALERT_BUTTON_HEIGHT;
import static com.epicness.alejandria.showcase.constants.HTMLConstants.ALERT_BUTTON_THICKNESS;
import static com.epicness.alejandria.showcase.constants.HTMLConstants.ALERT_BUTTON_WIDTH;
import static com.epicness.alejandria.showcase.constants.HTMLConstants.ALERT_BUTTON_X;
import static com.epicness.alejandria.showcase.constants.HTMLConstants.ALERT_BUTTON_Y;
import static com.epicness.fundamentals.constants.ColorConstants.LIGHT_DIRT;

import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.RectanglePlus;

public class AlertDrawable implements ModuleDrawable {

    private final NinePatch button;
    private final RectanglePlus bounds;

    public AlertDrawable(Sprite buttonSprite) {
        button = new NinePatch(buttonSprite, 1, 1, 1, 1);
        button.setTopHeight(ALERT_BUTTON_THICKNESS);
        button.setRightWidth(ALERT_BUTTON_THICKNESS);
        button.setBottomHeight(ALERT_BUTTON_THICKNESS);
        button.setLeftWidth(ALERT_BUTTON_THICKNESS);
        button.setColor(LIGHT_DIRT);

        bounds = new RectanglePlus(ALERT_BUTTON_X, ALERT_BUTTON_Y, ALERT_BUTTON_WIDTH, ALERT_BUTTON_HEIGHT);
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        spriteBatch.begin();
        button.draw(spriteBatch, ALERT_BUTTON_X, ALERT_BUTTON_Y, ALERT_BUTTON_WIDTH, ALERT_BUTTON_HEIGHT);
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
        bounds.drawDebug(null, shapeDrawer);
    }

    public NinePatch getButton() {
        return button;
    }

    public RectanglePlus getBounds() {
        return bounds;
    }
}