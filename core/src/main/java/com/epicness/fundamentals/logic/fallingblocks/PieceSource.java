package com.epicness.fundamentals.logic.fallingblocks;

/** A board-owned sequence of non-null pieces. Reset establishes a new sequence before the first draw. */
public interface PieceSource<P extends BlockPiece> {
    void reset(long seed);

    P take();

    /** Returns a piece without consuming it. Implementations define their supported lookahead. */
    P peek(int offset);
}