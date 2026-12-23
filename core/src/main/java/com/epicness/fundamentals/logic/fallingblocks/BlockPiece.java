package com.epicness.fundamentals.logic.fallingblocks;

/** Immutable piece geometry. Orientations 0 through 3 turn clockwise around the origin. Positive Y is up. */
public interface BlockPiece {
    int blockCount();

    int x(int rotation, int block);

    int y(int rotation, int block);
}