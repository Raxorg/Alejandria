package com.epicness.alejandria.showcase.modules.fun;

import static com.badlogic.gdx.graphics.Color.CLEAR;
import static com.epicness.alejandria.showcase.constants.FunConstants.SAND_DIMENSION;
import static com.epicness.alejandria.showcase.constants.FunConstants.SAND_SIZE;
import static com.epicness.alejandria.showcase.constants.FunConstants.SAND_UPDATE_RATE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_SIZE;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_X;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.SHOWCASE_Y;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.epicness.alejandria.showcase.logic.Module;
import com.epicness.fundamentals.stuff.shapes.bidimensional.RectanglePlus;

public class FallingSand extends Module<FallingSandDrawable> {

    private final Color spawnColor = new Color(1f, 1f, 1f, 1f);
    private boolean[][] grid;
    private RectanglePlus[][] sandMatrix;
    private float sandTimer;
    private boolean spawningSand;
    private float mouseX, mouseY;
    private float hue;

    public FallingSand() {
        super(
            "Falling Sand",
            "Who doesn't love falling sand! :D\n\n" +
                "Click or drag to spawn sand\n\n" +
                "Space to clear the sand"
        );
    }

    @Override
    protected FallingSandDrawable setup() {
        drawable = new FallingSandDrawable();

        grid = new boolean[SAND_DIMENSION][SAND_DIMENSION];
        sandMatrix = drawable.getSandMatrix();

        return drawable;
    }

    @Override
    public void update(float delta) {
        if (spawningSand) {
            handleSandSpawning();
        }

        sandTimer += delta;
        if (sandTimer >= SAND_UPDATE_RATE) {
            evaluateSand();
            sandTimer = 0f;
        }
    }

    private void handleSandSpawning() {
        float x = mouseX - SHOWCASE_X;
        float y = mouseY - SHOWCASE_Y;
        if (x < 0 || x > SHOWCASE_SIZE || y < 0 || y > SHOWCASE_SIZE) return;

        // On shared edges, the original hit test picked the lower index.
        int column = Math.max(0, (int) Math.ceil(x / SAND_SIZE) - 1);
        int row = Math.max(0, (int) Math.ceil(y / SAND_SIZE) - 1);
        spawnColor.fromHsv(hue, 1f, 1f);
        spawnSand(column, row, spawnColor);
        if (column > 0) spawnSand(column - 1, row, spawnColor);
        if (column < SAND_DIMENSION - 1) spawnSand(column + 1, row, spawnColor);
        if (row > 0) spawnSand(column, row - 1, spawnColor);
        if (row < SAND_DIMENSION - 1) spawnSand(column, row + 1, spawnColor);
        hue = (hue + 0.25f) % 360f;
    }

    private void evaluateSand() {
        for (int row = 1; row < SAND_DIMENSION; row++) {
            for (int column = 0; column < SAND_DIMENSION; column++) {
                if (!grid[column][row]) continue;

                if (!grid[column][row - 1]) {
                    spawnSand(column, row - 1, sandMatrix[column][row].fillColor);
                    clearSand(column, row);
                    continue;
                }

                boolean left = column > 0 && !grid[column - 1][row - 1];
                boolean right = column < SAND_DIMENSION - 1 && !grid[column + 1][row - 1];
                if (!left && !right) continue;

                int direction = left && (!right || MathUtils.randomBoolean()) ? -1 : 1;
                spawnSand(column + direction, row - 1, sandMatrix[column][row].fillColor);
                clearSand(column, row);
            }
        }
    }

    private void clearSand(int column, int row) {
        grid[column][row] = false;
        sandMatrix[column][row].fillColor.set(CLEAR);
    }

    private void spawnSand(int column, int row, Color color) {
        grid[column][row] = true;
        sandMatrix[column][row].fillColor.set(color);
    }

    @Override
    public void keyDown(int keycode) {
        if (keycode == Input.Keys.SPACE) {
            for (int column = 0; column < SAND_DIMENSION; column++) {
                for (int row = 0; row < SAND_DIMENSION; row++) {
                    clearSand(column, row);
                }
            }
        }
    }

    @Override
    public void touchDown(float x, float y, int button) {
        touchDragged(x, y);
    }

    @Override
    public void touchDragged(float x, float y) {
        mouseX = x;
        mouseY = y;
        spawningSand = true;
    }

    @Override
    public void touchUp(float x, float y, int button) {
        spawningSand = false;
    }
}