package com.epicness.fundamentals.logic.fallingblocks;

/** Read-only access to held and upcoming pieces. */
public interface FallingBlocksPreview<P extends BlockPiece> {
    P held();

    P preview(int slot);
}