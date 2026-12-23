package com.epicness.fundamentals.logic.fallingblocks;

import java.util.Arrays;

/** The seven tetromino shapes with coordinates relative to the rotation origin. */
public enum Tetromino implements BlockPiece {
    Z(3, -1,1, 0,1, 0,0, 1,0),
    L(3, 1,1, -1,0, 0,0, 1,0),
    O(2, 0,1, 1,1, 0,0, 1,0),
    S(3, 0,1, 1,1, -1,0, 0,0),
    I(4, -1,0, 0,0, 1,0, 2,0),
    J(3, -1,1, -1,0, 0,0, 1,0),
    T(3, 0,1, -1,0, 0,0, 1,0);

    private final int[][] cells = new int[4][];

    Tetromino(int boxSize, int... spawn) {
        cells[0] = spawn;
        for (int r = 1; r < 4; r++) {
            int[] previous = cells[r - 1];
            int[] rotated = Arrays.copyOf(previous, previous.length);
            for (int i = 0; i < rotated.length; i += 2) {
                if (boxSize == 2) continue;
                rotated[i] = previous[i + 1] + (boxSize == 4 ? 1 : 0);
                rotated[i + 1] = -previous[i];
            }
            cells[r] = rotated;
        }
    }

    @Override
    public int blockCount() { return cells[0].length / 2; }

    @Override
    public int x(int rotation, int block) { return cells[rotation][2 * block]; }

    @Override
    public int y(int rotation, int block) { return cells[rotation][2 * block + 1]; }
}