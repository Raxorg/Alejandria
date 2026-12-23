package com.epicness.fundamentals.logic.fallingblocks;

/** Deterministic scenarios that use the engine's package-private board and scoring APIs. */
public final class TetrisChecks {

    private TetrisChecks() {
    }

    public static void run(FallingBlocksRules<Tetromino> rules) {
        bags();
        kicks(rules);
        lines(rules);
        holdAndResize(rules);
        timing(rules);
        scoring(rules);
        spins(rules);
        blockOut(rules);
        customRules();
    }

    private static void bags() {
        ShuffledPieceBag<Tetromino> bag = TetrisPresets.newBag();
        bag.reset(1);
        String expected = "OJILSTZTOLJSIZ";
        for (int i = 0; i < expected.length(); i++) {
            for (int j = 0; j < 5 && i + j < expected.length(); j++) {
                check(bag.peek(j).name().charAt(0) == expected.charAt(i + j), "Bag lookahead");
            }
            check(bag.take().name().charAt(0) == expected.charAt(i), "Bag order");
        }
        bag.reset(1);
        check(bag.take() == Tetromino.O, "Reseed");
    }

    private static void kicks(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksEngine<Tetromino> t = groundedT(rules);
        int x = t.x();
        check(t.rotate(1) && t.x() == x - 1 && t.y() == 1, "T clockwise third floor test");
        t = groundedT(rules);
        check(t.rotate(-1) && t.x() == x + 1 && t.y() == 1, "T counterclockwise floor kick");
        t = groundedT(rules);
        check(t.rotate(2) && t.x() == x && t.y() == 1, "T 180 lift");

        FallingBlocksEngine<Tetromino> i = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 11, 10, 20);
        x = i.x();
        int y = i.y();
        i.field.set(x + 1, y + 1, Tetromino.Z);
        check(i.rotate(1) && i.x() == x + 1 && i.y() == y, "SRS+ I chooses right before left");
        i = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 11, 10, 20);
        i.field.set(x + 2, y - 1, Tetromino.Z);
        check(i.rotate(2) && i.x() == x && i.y() == y + 1, "I 180 lift");
        check(rules.kicks.offsets(Tetromino.I, 0, 2).length == 4, "I has only two 180 tests");

        t = groundedT(rules);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < t.columns(); col++) t.field.set(col, row, Tetromino.Z);
        }
        for (int block = 0; block < 4; block++) {
            t.field.set(t.x() + t.active().x(0, block), t.y() + t.active().y(0, block), null);
        }
        check(!t.rotate(2) && t.rotation() == 0 && t.x() == x && t.y() == 0, "Blocked rotation is atomic");
    }

    private static FallingBlocksEngine<Tetromino> groundedT(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksEngine<Tetromino> t = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 3, 10, 20);
        t.setSoftDrop(true);
        for (int n = 0; n < 200 && t.y() > 0; n++) t.tick();
        check(t.y() == 0 && t.active() == Tetromino.T, "Grounded T fixture");
        return t;
    }

    private static void lines(FallingBlocksRules<Tetromino> rules) {
        for (int count = 1; count <= 4; count++) {
            FallingBlocksEngine<Tetromino> e = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 11, 4, 8);
            e.rotate(1);
            for (int row = 0; row < count; row++) {
                for (int x = 0; x < 4; x++) if (x != 2) e.field.set(x, row, Tetromino.S);
            }
            e.field.set(0, count + 1, Tetromino.J);
            e.hardDrop();
            check(e.score().lines() == count && e.score().attack() == rules.clearAttack[count], "Clear " + count);
            check(e.cell(0, 1) == Tetromino.J, "Uncleared rows compact down");
        }
        FallingBlocksEngine<Tetromino> hidden = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 1, 4, 8);
        hidden.field.set(0, 9, Tetromino.Z);
        hidden.resize(6, 10);
        check(hidden.cell(0, 9) == Tetromino.Z, "Growing reveals hidden stack");
    }

    private static void holdAndResize(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksEngine<Tetromino> e = groundedT(rules);
        check(!e.hold(), "Missing hold");
        e.setHoldEnabled(true);
        check(e.hold() && e.held() == Tetromino.T && e.active() == Tetromino.J, "First hold consumes next");
        e.setHoldEnabled(false);
        e.setHoldEnabled(true);
        check(!e.hold(), "Reconnect preserves hold limit");
        e.hardDrop();
        Tetromino next = e.preview(0);
        check(e.hold() && e.active() == Tetromino.T && e.preview(0) == next, "Swap preserves bag");
        int x = e.x(), y = e.y();
        check(e.resize(12, 22) && e.x() == x && e.y() == y && e.cell(4, 0) == Tetromino.J, "Growth preserves stack and piece");
        e.field.set(11, 0, Tetromino.O);
        check(!e.resize(10, 22) && e.columns() == 12 && e.cell(11, 0) == Tetromino.O, "Refuse destructive shrink");

        FallingBlocksEngine<Tetromino> grounded = groundedT(rules);
        for (int n = 0; n < rules.lockTicks - 2; n++) grounded.tick();
        grounded.resize(12, 24);
        grounded.tick();
        check(grounded.active() != Tetromino.T, "Resize preserves lock deadline");

        FallingBlocksEngine<Tetromino> limited = groundedT(rules);
        for (int n = 0; n < rules.moveResetLimit; n++) limited.move(n % 2 == 0 ? 1 : -1);
        limited.tick();
        check(limited.active() != Tetromino.T, "Move reset limit");
    }

    private static void timing(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksEngine<Tetromino> reference = timed(rules, 60);
        int[] rates = {15, 30, 120, 144};
        for (int n = 0; n < rates.length; n++) {
            FallingBlocksEngine<Tetromino> e = timed(rules, rates[n]);
            check(e.active() == reference.active() && e.x() == reference.x() && e.y() == reference.y(), "FPS pose");
            for (int y = 0; y < e.rows() + rules.bufferRows; y++) {
                for (int x = 0; x < e.columns(); x++) check(e.cell(x, y) == reference.cell(x, y), "FPS stack");
            }
        }
    }

    private static FallingBlocksEngine<Tetromino> timed(FallingBlocksRules<Tetromino> rules, int fps) {
        FallingBlocksEngine<Tetromino> e = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 7, 10, 20);
        e.setSoftDrop(true);
        for (int frame = 0; frame < fps * 4; frame++) {
            if (frame == fps) e.rotate(1);
            if (frame == 2 * fps) e.setDirection(-1);
            if (frame == 3 * fps) e.setDirection(0);
            e.advance(1f / fps);
        }
        return e;
    }

    private static void spins(FallingBlocksRules<Tetromino> rules) {
        for (int kind = 0; kind < 3; kind++) {
            boolean square = kind == 2;
            FallingBlocksEngine<Tetromino> e = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), square ? 1 : 3, 10, 20);
            e.rotate(1);
            e.setSoftDrop(true);
            for (int frame = 0; frame < 200 && e.y() > 1; frame++) e.tick();
            check(e.y() == 1, "Spin fixture height");
            int x = e.x();
            int left = square ? x : x - 1;
            for (int column = 0; column < e.columns(); column++) {
                if (column < left || column > x + 1) e.field.set(column, 1, Tetromino.Z);
            }
            if (square) {
                e.field.set(x, 3, Tetromino.Z);
                e.field.set(x, 0, Tetromino.Z);
            } else {
                e.field.set(x - 1, 0, Tetromino.Z);
                e.field.set(x - 1, 2, Tetromino.Z);
                e.field.set(x + 1, kind == 0 ? 2 : 0, Tetromino.Z);
            }
            check(e.rotate(-1), "Spin setup");
            e.hardDrop();
            check(e.score().lines() == 1 && e.score().backToBack() == 1, "Spin starts B2B");
            check(e.score().attack() == (kind == 0 ? 2 : 0), "Full T, mini T, immobile O attack");
        }
    }

    private static void blockOut(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksEngine<Tetromino> e = new FallingBlocksEngine<>(rules, TetrisPresets.newBag(), 11, 4, 8);
        e.rotate(1);
        for (int x = 0; x < 4; x++) if (x != 2) e.field.set(x, 0, Tetromino.Z);
        // The next S overlaps this cell after the clear compacts it one row.
        e.field.set(0, 10, Tetromino.J);
        e.hardDrop();
        check(!e.isOver() && e.y() > e.rows() + 1, "Clutch clear raises blocked spawn");
        e.restart(11);
        e.rotate(1);
        e.field.set(0, 9, Tetromino.J);
        e.hardDrop();
        check(e.isOver(), "Blocked spawn without a clear tops out");
        e.restart(11);
        check(!e.isOver() && e.cell(0, 9) == null, "Restart clears hidden rows");
    }

    private static void scoring(FallingBlocksRules<Tetromino> rules) {
        FallingBlocksScore score = new FallingBlocksScore(rules);
        score.place(2, FallingBlocksScore.Spin.FULL, false, 0);
        score.place(0, FallingBlocksScore.Spin.NONE, false, 0);
        score.place(2, FallingBlocksScore.Spin.MINI, false, 0);
        check(score.attack() == 6, "Spin attack and back-to-back across no-clear lock");
        score.reset();
        for (int n = 0; n < 5; n++) {
            score.place(4, FallingBlocksScore.Spin.NONE, false, 0);
            score.place(0, FallingBlocksScore.Spin.NONE, false, 0);
        }
        score.place(1, FallingBlocksScore.Spin.NONE, false, 0);
        check(score.attack() == 28, "Four-line surge on breaking B2B x4");
        score.reset();
        score.place(4, FallingBlocksScore.Spin.NONE, true, 0);
        check(score.attack() == 9, "Quad all clear");
    }

    private static void customRules() {
        FallingBlocksRules<SmallPiece> rules = new FallingBlocksRules<>();
        rules.bufferRows = 3;
        rules.minColumns = 2;
        rules.spawnRowOffset = 0;
        rules.clearAttack = new int[] {0, 3};
        int[] forbidden = {}, inPlace = {0, 0};
        rules.kicks = (piece, from, to) -> to == 2 ? forbidden : inPlace;
        FallingBlocksEngine<SmallPiece> e = new FallingBlocksEngine<>(rules,
            new ShuffledPieceBag<>(SmallPiece.values()), 1, 2, 4);
        rules.clearAttack[1] = 9;
        rules.bufferRows = 0;

        check(e.bufferRows() == 3 && e.y() == 4, "Board owns its dimensions and spawn rules");
        check(!e.rotate(2) && e.rotation() == 0, "Custom turn policy");
        check(!e.setSettledCell(0, e.y(), SmallPiece.DOMINO), "Cannot overwrite the active piece");
        check(e.setSettledCell(0, 1, SmallPiece.DOMINO) && e.landingY() == 2, "External field edit affects landing");
        check(e.setSettledCell(0, 1, null) && e.landingY() == 0, "External field edit can remove a cell");
        int[] placements = {0};
        e.setPlacementListener((piece, x, y, rotation, lines, spin, allClear) -> {
            check(piece == SmallPiece.DOMINO && lines == 1 && allClear, "Custom shape placement event");
            check(x == 0 && y == 0 && rotation == 0, "Placement reports the locked pose");
            check(e.score().attack() == 3, "Board owns its score table");
            placements[0]++;
        });
        e.hardDrop();
        check(placements[0] == 1 && e.cell(0, 0) == null, "Two-cell piece clears a two-column field");
    }

    private enum SmallPiece implements BlockPiece {
        DOMINO;

        @Override
        public int blockCount() { return 2; }
        @Override
        public int x(int rotation, int block) { return rotation % 2 == 0 ? block : 0; }
        @Override
        public int y(int rotation, int block) { return rotation % 2 == 0 ? 0 : block; }
    }

    private static void check(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }
}