package com.epicness.alejandria.showcase.modules.patterns;

import static com.badlogic.gdx.graphics.Color.BLACK;
import static com.badlogic.gdx.graphics.Color.BLUE;
import static com.badlogic.gdx.graphics.Color.RED;
import static com.epicness.alejandria.showcase.constants.PatternsConstants.DRAGON_RECURSIONS;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_HALF_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;

public class DragonCurveDrawable implements ModuleDrawable {

    private static final int POINT_COUNT = (int) Math.pow(2, DRAGON_RECURSIONS + 1);

    private final float[] points = new float[POINT_COUNT * 2];
    private final Color color = new Color(BLUE);
    private int visibleSegments;

    public DragonCurveDrawable() {
        points[0] = SHOWCASE_HALF_SIZE - 170f;
        points[1] = SHOWCASE_HALF_SIZE + 10f;
        Vector2 heading = new Vector2(0f, 20f);

        for (int i = 1; i < POINT_COUNT; i++) {
            // Halve the step number until it's odd. The remainder after dividing by 4 gives the turn.
            int step = i;
            while (step % 2 == 0) {
                step /= 2;
            }
            heading.rotate90(step % 4 == 1 ? -1 : 1);
            int index = i * 2;
            points[index] = points[index - 2] + heading.x;
            points[index + 1] = points[index - 1] + heading.y;
        }
    }

    public void revealNextSegment() {
        if (visibleSegments < POINT_COUNT - 1) {
            visibleSegments++;
            color.set(BLUE).lerp(RED, (visibleSegments - 1f) / (POINT_COUNT - 2));
        }
    }

    public void restart() {
        visibleSegments = 0;
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        ScreenUtils.clear(BLACK);
        if (visibleSegments == 0) return;

        spriteBatch.begin();
        float previousColor = shapeDrawer.setColor(color);
        shapeDrawer.path(points, 0, (visibleSegments + 1) * 2, 2f, true);
        shapeDrawer.setColor(previousColor);
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
    }
}