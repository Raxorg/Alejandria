package com.epicness.fundamentals.logic.fallingblocks;

import java.util.Arrays;

/** Bottom-up rows include the hidden spawn buffer. Empty cells are null. */
final class FallingBlocksField<P extends BlockPiece> {
    private BlockPiece[] cells;
    int width, height;
    final int buffer;
    private final int minColumns;

    FallingBlocksField(int width, int height, int buffer, int minColumns) {
        this.buffer = buffer;
        this.minColumns = minColumns;
        if (!validSize(width, height)) throw new IllegalArgumentException("Invalid falling-block field dimensions");
        resize(width, height);
    }

    @SuppressWarnings("unchecked")
    P at(int x, int y) { return (P) cells[y * width + x]; }

    boolean contains(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height + buffer;
    }

    boolean occupied(int x, int y) {
        return !contains(x, y) || at(x, y) != null;
    }

    boolean fits(P piece, int rotation, int x, int y) {
        for (int i = 0; i < piece.blockCount(); i++) {
            if (occupied(x + piece.x(rotation, i), y + piece.y(rotation, i))) return false;
        }
        return true;
    }

    boolean fitsSize(int columns, int rows) {
        if (!validSize(columns, rows)) return false;
        if (columns >= width && rows >= height) return true;
        for (int y = 0; y < height + buffer; y++) {
            for (int x = y >= rows + buffer ? 0 : columns; x < width; x++) {
                if (at(x, y) != null) return false;
            }
        }
        return true;
    }

    private boolean validSize(int columns, int rows) {
        return columns >= minColumns && rows > 0 && (long) columns * (rows + (long) buffer) <= Integer.MAX_VALUE;
    }

    void resize(int columns, int rows) {
        BlockPiece[] resized = new BlockPiece[columns * (rows + buffer)];
        if (cells != null) {
            for (int y = 0; y < Math.min(height, rows) + buffer; y++) {
                System.arraycopy(cells, y * width, resized, y * columns, Math.min(width, columns));
            }
        }
        cells = resized;
        width = columns;
        height = rows;
    }

    void set(int x, int y, P value) { cells[y * width + x] = value; }

    int clearFullRows() {
        int write = 0;
        for (int read = 0; read < height + buffer; read++) {
            int x = 0;
            while (x < width && at(x, read) != null) x++;
            if (x == width) continue;
            if (write != read) System.arraycopy(cells, read * width, cells, write * width, width);
            write++;
        }
        Arrays.fill(cells, write * width, cells.length, null);
        return height + buffer - write;
    }

    boolean empty() {
        for (int i = 0; i < cells.length; i++) if (cells[i] != null) return false;
        return true;
    }

    void clear() { Arrays.fill(cells, null); }
}