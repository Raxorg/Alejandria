package com.epicness.fundamentals.logic.fallingblocks;

import com.epicness.fundamentals.logic.fallingblocks.FallingBlocksScore.Spin;

import java.util.Objects;

/** Deterministic single-board simulation. Stepping and locking reuse the board and piece source. */
public final class FallingBlocksEngine<P extends BlockPiece> implements FallingBlocksPreview<P> {
    @FunctionalInterface
    public interface PlacementListener<P extends BlockPiece> {
        /** Runs after scoring and spawning. The listener may read the board or queue actions for later. */
        void placed(P piece, int x, int y, int rotation, int clearedLines, Spin spin, boolean allClear);
    }

    private PlacementListener<P> placementListener;
    private final FallingBlocksRules<P> rules;
    private final PieceSource<P> source;
    final FallingBlocksField<P> field;
    private final FallingBlocksScore score;
    private P piece, held;
    private int x, y, rotation, lowestY, lockTicks, resets, rotations;
    private long ticks;
    private double elapsedTicks, fall;
    private boolean usedHold, holdEnabled, lastClear, over;
    private Spin spin = Spin.NONE;
    private int lastKick;
    private int direction, repeatTicks;
    private boolean softDrop;

    public FallingBlocksEngine(FallingBlocksRules<P> rules, PieceSource<P> source, long seed, int columns, int rows) {
        this.rules = rules.snapshot();
        this.source = Objects.requireNonNull(source, "source");
        field = new FallingBlocksField<>(columns, rows, this.rules.bufferRows, this.rules.minColumns);
        score = new FallingBlocksScore(this.rules);
        source.reset(seed);
        spawn(source.take());
    }

    private void spawn(P next) {
        piece = Objects.requireNonNull(next, "piece source returned null");
        rotation = lockTicks = resets = rotations = 0;
        x = (field.width - 1) / 2 + rules.spawnColumnOffset;
        y = field.height + rules.spawnRowOffset;
        fall = rules.spawnFallFraction;
        spin = Spin.NONE;
        if (lastClear && rules.clutchClear) {
            while (y < field.height + field.buffer - 1 && !fits(x, y)) y++;
        }
        over = !fits(x, y);
        lowestY = y;
        settleAtHighGravity();
    }

    public void restart(long seed) {
        field.clear();
        source.reset(seed);
        score.reset();
        clearInput();
        ticks = 0;
        elapsedTicks = 0;
        usedHold = lastClear = false;
        held = null;
        spawn(source.take());
    }

    private boolean fits(int atX, int atY) { return field.fits(piece, rotation, atX, atY); }

    public void advance(double seconds) {
        if (over || seconds <= 0) return;
        double ticksToRun = seconds * rules.ticksPerSecond;
        if (!Double.isFinite(elapsedTicks + ticksToRun)) throw new IllegalArgumentException("Elapsed time must be finite");
        elapsedTicks += ticksToRun;
        while (elapsedTicks + 1e-10 >= 1 && !over) {
            elapsedTicks--;
            tick();
        }
    }

    public void tick() {
        if (over) return;
        ticks++;
        if (direction != 0 && --repeatTicks <= 0) {
            if (rules.arrTicks == 0) {
                while (move(direction)) { /* instant shift to the wall */ }
            } else {
                move(direction);
            }
            repeatTicks = rules.arrTicks;
        }
        double gravity = gravityPerTick();
        if (gravity >= field.height) settleAtHighGravity();
        gravity += rules.extraRotationGravity * Math.max(0, rotations - rules.moveResetLimit - rules.extraRotationLimit);
        fall += gravity;
        while (fall >= 1 && fits(x, y - 1)) {
            y--;
            fall--;
            descended();
        }
        if (!fits(x, y - 1)) {
            fall = 0;
            if (++lockTicks >= rules.lockTicks || (rules.moveResetLimit > 0 && resets >= rules.moveResetLimit)) lock();
        }
    }

    private double gravityPerTick() {
        double gravity = rules.gravity + Math.max(0L, ticks - rules.gravityMarginTicks) *
            rules.gravityIncreasePerSecond / rules.ticksPerSecond;
        return softDrop ? Math.max(gravity, rules.softDropMinimum) * rules.softDropFactor : gravity;
    }

    private void settleAtHighGravity() {
        if (over || gravityPerTick() < field.height) return;
        y = landingY();
        descended();
    }

    private void descended() {
        if (y < lowestY) {
            lowestY = y;
            resets = rotations = lockTicks = 0;
        }
    }

    public void setDirection(int value) {
        if (value < -1 || value > 1) throw new IllegalArgumentException("Direction must be -1, 0, or 1");
        if (direction == value) return;
        direction = value;
        repeatTicks = rules.dasTicks;
        if (value != 0) move(value);
    }

    public void clearInput() {
        direction = repeatTicks = 0;
        softDrop = false;
    }

    public void setSoftDrop(boolean pressed) { softDrop = pressed; }

    public boolean move(int step) {
        if (over || (step != -1 && step != 1) || !fits(x + step, y)) return false;
        x += step;
        spin = Spin.NONE;
        resetLock();
        settleAtHighGravity();
        return true;
    }

    private void resetLock() {
        if (++resets < rules.moveResetLimit) lockTicks = 0;
    }

    public boolean rotate(int turns) {
        if (over || (turns != -1 && turns != 1 && turns != 2)) return false;
        int next = (rotation + turns + 4) % 4;
        int[] kicks = rules.kicks.offsets(piece, rotation, next);
        for (int i = 0; i < kicks.length; i += 2) {
            int nx = x + kicks[i], ny = y + kicks[i + 1];
            if (!field.fits(piece, next, nx, ny)) continue;
            x = nx;
            y = ny;
            rotation = next;
            rotations++;
            resetLock();
            lastKick = i / 2;
            spin = detectSpin(lastKick);
            settleAtHighGravity();
            return true;
        }
        return false;
    }

    private Spin detectSpin(int kick) {
        if (fits(x, y - 1)) return Spin.NONE;
        if (piece == rules.cornerSpinPiece) {
            boolean nw = field.occupied(x - 1, y + 1), ne = field.occupied(x + 1, y + 1);
            boolean se = field.occupied(x + 1, y - 1), sw = field.occupied(x - 1, y - 1);
            if ((nw ? 1 : 0) + (ne ? 1 : 0) + (se ? 1 : 0) + (sw ? 1 : 0) >= 3) {
                boolean front = rotation == 0 ? nw && ne : rotation == 1 ? ne && se : rotation == 2 ? se && sw : sw && nw;
                return front || kick == rules.fullSpinKick ? Spin.FULL : Spin.MINI;
            }
        }
        if (rules.immobileMinis && !fits(x - 1, y) && !fits(x + 1, y) && !fits(x, y + 1)) return Spin.MINI;
        return Spin.NONE;
    }

    public int landingY() {
        int landing = y;
        while (field.fits(piece, rotation, x, landing - 1)) landing--;
        return landing;
    }

    public void hardDrop() {
        if (over) return;
        y = landingY();
        lock();
    }

    private void lock() {
        P placed = piece;
        int placedX = x, placedY = y, placedRotation = rotation;
        Spin placedSpin = spin;
        for (int i = 0; i < placed.blockCount(); i++) field.set(x + placed.x(rotation, i), y + placed.y(rotation, i), placed);
        int cleared = field.clearFullRows();
        lastClear = cleared > 0;
        boolean allClear = lastClear && field.empty();
        score.place(cleared, placedSpin, allClear, ticks);
        usedHold = false;
        spawn(source.take());
        if (placementListener != null) placementListener.placed(placed, placedX, placedY, placedRotation, cleared, placedSpin, allClear);
    }

    public void setPlacementListener(PlacementListener<P> listener) { placementListener = listener; }

    public void setHoldEnabled(boolean enabled) { holdEnabled = enabled; }

    public boolean hold() {
        if (over || !holdEnabled || usedHold) return false;
        P next = held == null ? source.take() : held;
        held = piece;
        usedHold = true;
        spawn(next);
        return true;
    }

    public boolean canResize(int columns, int rows) {
        if (!field.fitsSize(columns, rows)) return false;
        if (over) return true;
        for (int i = 0; i < piece.blockCount(); i++) {
            if (x + piece.x(rotation, i) >= columns || y + piece.y(rotation, i) >= rows + field.buffer) return false;
        }
        return true;
    }

    public boolean resize(int columns, int rows) {
        if (field.width == columns && field.height == rows) return true;
        if (!canResize(columns, rows)) return false;
        field.resize(columns, rows);
        if (spin != Spin.NONE) spin = detectSpin(lastKick);
        return true;
    }

    /** Places or clears a settled cell. Returns false outside the field or inside the active piece. */
    public boolean setSettledCell(int column, int row, P value) {
        if (!field.contains(column, row)) return false;
        if (value != null && !over) {
            for (int i = 0; i < piece.blockCount(); i++) {
                if (column == x + piece.x(rotation, i) && row == y + piece.y(rotation, i)) return false;
            }
        }
        field.set(column, row, value);
        if (spin != Spin.NONE) spin = detectSpin(lastKick);
        return true;
    }

    public int bufferRows() { return field.buffer; }

    public P cell(int column, int row) { return field.at(column, row); }
    public P active() { return piece; }
    public P held() { return held; }
    public P preview(int slot) { return source.peek(slot); }
    public FallingBlocksScore score() { return score; }
    public int columns() { return field.width; }
    public int rows() { return field.height; }
    public int x() { return x; }
    public int y() { return y; }
    public int rotation() { return rotation; }
    public boolean isOver() { return over; }
}