package com.epicness.alejandria.showcase.modules.patterns;

import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.PatternsConstants.FADE_DURATION;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import com.epicness.alejandria.showcase.logic.Module;
import com.epicness.alejandria.showcase.stuff.modules.animations.LinedBall;
import com.epicness.fundamentals.stuff.shapes.bidimensional.Line;

public class Spirograph extends Module<SpirographDrawable> {

    private static final float FIXED_STEP = 1f / 120f;

    private LinedBall[] linedBalls;
    private DelayedRemovalArray<Line> trailLines;
    // Optimization
    private Color auxColor;
    private float[] hsv;

    public Spirograph() {
        super("Spirograph", "A circle rotating around a circle rotating around the center");
    }

    @Override
    protected SpirographDrawable setup() {
        drawable = new SpirographDrawable();
        linedBalls = drawable.getLinedBalls();
        trailLines = drawable.getTrailLines();
        auxColor = new Color();
        hsv = new float[3];

        linedBalls[0].setCenter(VIEWPORT_SIZE.halfWidth, VIEWPORT_SIZE.halfHeight);
        linedBalls[0].lastTrackedPosition.set(linedBalls[0].getEnd());
        for (int i = 1; i < linedBalls.length; i++) {
            linedBalls[i].setCenter(linedBalls[i - 1].getCenter().x + linedBalls[i - 1].getLength(), VIEWPORT_SIZE.halfHeight);
            linedBalls[i].lastTrackedPosition.set(linedBalls[i].getEnd());
        }
        trailLines.clear();

        return drawable;
    }

    @Override
    public void update(float delta) {
        updateColors(delta);
        stepSimulation(delta);
        fadeLines(delta);
    }

    private void updateColors(float delta) {
        for (int i = 0; i < linedBalls.length; i++) {
            auxColor.set(linedBalls[i].color.fromHsv(linedBalls[i].color.toHsv(hsv)[0] + delta * 2f % 360f, 1f, 1f));
            linedBalls[i].color.set(auxColor);
        }
    }

    private void stepSimulation(float delta) {
        LinedBall ball = linedBalls[1];
        ball.timer += delta;
        while (ball.timer >= FIXED_STEP) {
            moveCircles();
            addTrailLine(ball);
            ball.timer -= FIXED_STEP;
        }
    }

    private void moveCircles() {
        for (int i = 0; i < linedBalls.length; i++) {
            linedBalls[i].rotate(FIXED_STEP * linedBalls[i].speed);
            if (i == 0) continue;
            linedBalls[i].setCenter(linedBalls[i - 1].getEnd());
        }
    }

    private void addTrailLine(LinedBall ball) {
        trailLines.add(new Line(
            ball.lastTrackedPosition.x,
            ball.lastTrackedPosition.y,
            ball.getEnd().x,
            ball.getEnd().y,
            1.8f,
            ball.color.cpy()
        ));
        ball.lastTrackedPosition.set(ball.getEnd());
    }

    private void fadeLines(float delta) {
        Color color;
        trailLines.begin();
        Line line;
        for (int i = 0; i < trailLines.size; i++) {
            line = trailLines.get(i);
            color = line.getColorA();
            color.a -= delta / FADE_DURATION;
            line.setColor(color);
            if (color.a <= 0f) {
                trailLines.removeValue(line, true);
            }
        }
        trailLines.end();
    }
}