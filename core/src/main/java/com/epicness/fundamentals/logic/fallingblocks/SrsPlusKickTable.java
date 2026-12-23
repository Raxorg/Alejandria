package com.epicness.fundamentals.logic.fallingblocks;

/**
 * Ordered SRS+ offsets with TETR.IO-style 180-degree kicks.
 * Offsets are dx,dy pairs. Positive y is up, and orientations increase clockwise.
 */
public final class SrsPlusKickTable implements FallingBlocksRules.Kicks<Tetromino> {
    private final int[][][] offsets = new int[2][16][];
    private static final int[] IN_PLACE = {0, 0};

    public SrsPlusKickTable(String data) {
        String[] lines = data.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int separator = line.indexOf('=');
            int family = line.startsWith("I") ? 1 : 0;
            int from = line.charAt(separator - 2) - '0', to = line.charAt(separator - 1) - '0';
            String[] values = line.substring(separator + 1).split("[, ]+");
            if (values.length < 2 || values.length % 2 != 0) throw new IllegalArgumentException(line);
            int[] pairs = new int[values.length];
            for (int j = 0; j < pairs.length; j++) pairs[j] = Integer.parseInt(values[j]);
            offsets[family][from * 4 + to] = pairs;
        }
        for (int family = 0; family < offsets.length; family++) {
            for (int i = 0; i < 16; i++) {
                if (i / 4 != i % 4 && offsets[family][i] == null) {
                    throw new IllegalArgumentException("Missing kick table " + family + "/" + i);
                }
            }
        }
    }

    @Override
    public int[] offsets(Tetromino piece, int from, int to) {
        if (piece == Tetromino.O) return IN_PLACE;
        return offsets[piece == Tetromino.I ? 1 : 0][from * 4 + to];
    }
}