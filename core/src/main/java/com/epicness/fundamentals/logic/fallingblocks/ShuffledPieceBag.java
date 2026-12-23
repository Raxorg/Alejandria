package com.epicness.fundamentals.logic.fallingblocks;

import java.util.Arrays;
import java.util.Objects;

/** Seeded shuffle bag. Lookahead of up to one full bag is available across a shuffle boundary. */
public final class ShuffledPieceBag<P extends BlockPiece> implements PieceSource<P> {
    private final P[] order;
    private P[] current, next;
    private int index;
    private long seed;

    public ShuffledPieceBag(P[] order) {
        if (order.length == 0) throw new IllegalArgumentException("Bag must contain at least one piece");
        this.order = Arrays.copyOf(order, order.length);
        for (int i = 0; i < order.length; i++) Objects.requireNonNull(this.order[i], "bag entry");
        current = Arrays.copyOf(order, order.length);
        next = Arrays.copyOf(order, order.length);
    }

    @Override
    public void reset(long value) {
        seed = value % 2147483647L;
        if (seed <= 0) seed += 2147483646L;
        if (seed == 0) seed = 1;
        shuffle(current);
        shuffle(next);
        index = 0;
    }

    private void shuffle(P[] bag) {
        System.arraycopy(order, 0, bag, 0, bag.length);
        for (int i = bag.length - 1; i > 0; i--) {
            seed = seed * 16807 % 2147483647;
            int j = (int) ((seed - 1) / 2147483646.0 * (i + 1));
            P swap = bag[i];
            bag[i] = bag[j];
            bag[j] = swap;
        }
    }

    @Override
    public P peek(int offset) {
        if (offset < 0 || offset >= order.length) throw new IndexOutOfBoundsException("Index out of range: " + offset);
        int slot = index + offset;
        return slot < current.length ? current[slot] : next[slot - current.length];
    }

    @Override
    public P take() {
        P piece = current[index++];
        if (index == current.length) {
            P[] used = current;
            current = next;
            next = used;
            shuffle(next);
            index = 0;
        }
        return piece;
    }
}