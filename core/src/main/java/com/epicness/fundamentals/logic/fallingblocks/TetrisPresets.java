package com.epicness.fundamentals.logic.fallingblocks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/** League-inspired rules for a tetromino board. Keep the bag order stable for seeded boards. */
public final class TetrisPresets {
    private static final String SRS_PLUS_ASSET = "fundamentals/tetris/srs-plus.properties";
    private static final Tetromino[] BAG = {
        Tetromino.Z, Tetromino.L, Tetromino.O, Tetromino.S, Tetromino.I, Tetromino.J, Tetromino.T
    };

    private TetrisPresets() {}

    /** Uses the bundled SRS+ table. Call after libGDX has initialized its file service. */
    public static FallingBlocksRules<Tetromino> leagueInspired() {
        FileHandle table = Gdx.files.internal(SRS_PLUS_ASSET);
        if (!table.exists()) {
            table = Gdx.files.classpath(SRS_PLUS_ASSET);
        }
        return leagueInspired(new SrsPlusKickTable(table.readString("UTF-8")));
    }

    public static FallingBlocksRules<Tetromino> leagueInspired(FallingBlocksRules.Kicks<Tetromino> kicks) {
        FallingBlocksRules<Tetromino> rules = new FallingBlocksRules<>();
        rules.kicks = kicks;
        rules.ticksPerSecond = 60;
        rules.bufferRows = 20;
        rules.minColumns = 4;
        rules.spawnRowOffset = 1;
        rules.lockTicks = 30;
        rules.moveResetLimit = 15;
        rules.spawnFallFraction = 0.96;
        rules.gravity = 0.02;
        rules.gravityIncreasePerSecond = 0.0035;
        rules.gravityMarginTicks = 7200;
        rules.attackMarginTicks = 10800;
        rules.attackIncreasePerSecond = 0.008;
        rules.dasTicks = 10;
        rules.arrTicks = 2;
        rules.softDropFactor = 6;
        rules.softDropMinimum = 0.05;
        rules.extraRotationLimit = 15;
        rules.extraRotationGravity = 0.5;
        rules.clutchClear = true;
        rules.cornerSpinPiece = Tetromino.T;
        rules.fullSpinKick = 4;
        rules.immobileMinis = true;
        rules.clearAttack = new int[] {0, 0, 1, 2, 4};
        rules.miniAttack = new int[] {0, 0, 1, 2, 4};
        rules.spinAttack = new int[] {0, 2, 4, 6, 10};
        rules.extraLineAttack = 1;
        rules.difficultClearRows = 4;
        rules.allClearAttack = 5;
        rules.backToBackBonus = 1;
        rules.surgeThreshold = 4;
        rules.surgeBase = 3;
        rules.comboMultiplier = 0.25;
        rules.comboMinimumLog = 1.25;
        return rules;
    }

    public static ShuffledPieceBag<Tetromino> newBag() {
        return new ShuffledPieceBag<>(BAG);
    }
}