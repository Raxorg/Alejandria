package com.epicness.fundamentals.logic.navigation;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.utils.IntArray;

import java.util.Arrays;

/**
 * Shared shortest routes to ordered goals on a four-connected grid. Rebuild after inputs change,
 * then query any number of agents. The first goal wins equal distances. A field owns its axes
 * and scratch buffers and is initially empty. All queries are allocation-free.
 */
public final class FlowField {

    /** Optional per-cell obstacle source, sampled once per represented cell during rebuild. */
    public interface Blocker {
        boolean blocks(int column, int row);
    }

    /** Reusable rectangles with inclusive endpoints. All blockers take precedence over goals. */
    public static final class Inputs {
        private final IntArray blockers = new IntArray(), goals = new IntArray();
        private Blocker terrain;

        public void clear() {
            blockers.clear();
            goals.clear();
            terrain = null;
        }

        public void setTerrain(Blocker terrain) {
            this.terrain = terrain;
        }

        public void block(int column, int row) {
            block(column, row, column, row);
        }

        public void block(int left, int bottom, int right, int top) {
            blockers.add(left, bottom, right, top);
        }

        public void goal(int column, int row) {
            goal(column, row, column, row);
        }

        /** Each call adds one goal, numbered from zero, even if all of its cells are blocked. */
        public void goal(int left, int bottom, int right, int top) {
            goals.add(left, bottom, right, top);
        }
    }

    private final IntArray columns = new IntArray(), rows = new IntArray();
    private boolean[] blocked = new boolean[0];
    private long[] distance = new long[0];
    private int[] goal = new int[0], next = new int[0];
    private int[] heap = new int[0], heapIndex = new int[0];
    private int heapSize;

    /** Discard all routes and coordinates without releasing reusable storage. */
    public void clear() {
        columns.clear();
        rows.clear();
    }

    /** Rebuild a full grid from its minimum cell and positive dimensions. */
    public void rebuild(int left, int bottom, int width, int height, Inputs inputs) {
        checkSize(width, height);
        if ((long) left + width - 1 > Integer.MAX_VALUE || (long) bottom + height - 1 > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Grid coordinates overflow");
        fillAxis(columns, left, width);
        fillAxis(rows, bottom, height);
        solve(inputs, true);
    }

    /**
     * Rebuild on strictly increasing axes. Retain obstacle and goal boundaries, adjacent open
     * lanes and every coordinate to be queried. Rectangle endpoints must be represented in both
     * modes. Lookup is exact. The caller must ensure that each edge between walkable endpoints
     * spans a clear straight segment. Its cost is its Manhattan length, including skipped cells.
     * Axes are copied, so the caller can reuse them immediately.
     */
    public void rebuild(IntArray columns, IntArray rows, Inputs inputs) {
        checkSize(columns.size, rows.size);
        checkAxis(columns);
        checkAxis(rows);
        clear();
        this.columns.addAll(columns);
        this.rows.addAll(rows);
        solve(inputs, false);
    }

    private static void checkSize(int width, int height) {
        if (width <= 0 || height <= 0 || (long) width * height > Integer.MAX_VALUE - 8)
            throw new IllegalArgumentException("Invalid grid dimensions");
    }

    private static void checkAxis(IntArray axis) {
        for (int i = 1; i < axis.size; i++) {
            if (axis.items[i] <= axis.items[i - 1]) throw new IllegalArgumentException("Axes must be strictly increasing");
        }
    }

    private static void fillAxis(IntArray axis, int first, int size) {
        axis.setSize(size);
        for (int i = 0; i < size; i++) axis.items[i] = first + i;
    }

    public int columnCount() {
        return columns.size;
    }

    public int rowCount() {
        return rows.size;
    }

    public int columnAt(int index) {
        return columns.get(index);
    }

    public int rowAt(int index) {
        return rows.get(index);
    }

    /** Returns a retained index or a negative value if absent. */
    public int columnIndex(long column) {
        return findIndex(columns, column);
    }

    /** Returns a retained index or a negative value if absent. */
    public int rowIndex(long row) {
        return findIndex(rows, row);
    }

    public boolean isReachable(int column, int row) {
        return distance(column, row) != Long.MAX_VALUE;
    }

    public boolean isGoal(int column, int row) {
        return distance(column, row) == 0;
    }

    /** Returns Long.MAX_VALUE for missing, blocked or unreachable cells. */
    public long distance(int column, int row) {
        int node = nodeAt(column, row);
        return node < 0 ? Long.MAX_VALUE : distance[node];
    }

    /** Returns the zero-based goal number, or -1 if unreachable. */
    public int selectedGoal(int column, int row) {
        int node = nodeAt(column, row);
        return node < 0 || distance[node] == Long.MAX_VALUE ? -1 : goal[node];
    }

    /** A compressed waypoint can be several cells away. On failure leaves out unchanged. */
    public boolean nextWaypoint(int column, int row, GridPoint2 out) {
        int node = nodeAt(column, row);
        if (node < 0 || next[node] < 0) return false;
        int target = next[node];
        out.set(columns.items[target % columns.size], rows.items[target / columns.size]);
        return true;
    }

    private void solve(Inputs inputs, boolean unitSteps) {
        int size = Math.multiplyExact(columns.size, rows.size);
        if (blocked.length < size) {
            int capacity = (int) Math.min(Integer.MAX_VALUE - 8L, Math.max(size, blocked.length + blocked.length / 2L));
            blocked = new boolean[capacity];
            distance = new long[capacity];
            goal = new int[capacity];
            next = new int[capacity];
            heap = new int[capacity];
            heapIndex = new int[capacity];
        }
        Arrays.fill(distance, 0, size, Long.MAX_VALUE);
        Arrays.fill(goal, 0, size, Integer.MAX_VALUE);
        Arrays.fill(next, 0, size, -1);
        if (!unitSteps) Arrays.fill(heapIndex, 0, size, -1);
        heapSize = 0;

        if (inputs.terrain == null) Arrays.fill(blocked, 0, size, false);
        else {
            for (int y = 0; y < rows.size; y++) {
                for (int x = 0; x < columns.size; x++) {
                    blocked[y * columns.size + x] = inputs.terrain.blocks(columns.items[x], rows.items[y]);
                }
            }
        }
        for (int i = 0; i < inputs.blockers.size; i += 4) mark(inputs.blockers.items, i, -1, unitSteps);
        for (int i = 0; i < inputs.goals.size; i += 4) mark(inputs.goals.items, i, i / 4, unitSteps);
        if (unitSteps) {
            floodUnitGrid();
            return;
        }

        // Every obstruction boundary is retained, so an edge between adjacent axis coordinates
        // and two walkable endpoints can span open cells at their exact Manhattan cost.
        while (heapSize > 0) {
            int node = pop();
            int x = node % columns.size, y = node / columns.size;
            if (x > 0) relax(node, node - 1, (long) columns.items[x] - columns.items[x - 1]);
            if (x + 1 < columns.size) relax(node, node + 1, (long) columns.items[x + 1] - columns.items[x]);
            if (y > 0) relax(node, node - columns.size, (long) rows.items[y] - rows.items[y - 1]);
            if (y + 1 < rows.size) relax(node, node + columns.size, (long) rows.items[y + 1] - rows.items[y]);
        }
    }

    // Seeds are queued in goal order, preserving the nearest-goal tie break at every BFS layer.
    private void floodUnitGrid() {
        int width = columns.size, count = width * rows.size;
        for (int head = 0; head < heapSize; head++) {
            int node = heap[head], x = node % width;
            if (x > 0) visit(node, node - 1);
            if (x + 1 < width) visit(node, node + 1);
            if (node >= width) visit(node, node - width);
            if (node < count - width) visit(node, node + width);
        }
    }

    private void visit(int from, int to) {
        if (blocked[to] || next[to] != -1 || distance[to] == 0) return;
        next[to] = from;
        distance[to] = distance[from] + 1;
        goal[to] = goal[from];
        heap[heapSize++] = to;
    }

    private void mark(int[] rectangles, int offset, int goalOrder, boolean unitSteps) {
        int left = columnIndex(rectangles[offset]), right = columnIndex(rectangles[offset + 2]);
        int bottom = rowIndex(rectangles[offset + 1]), top = rowIndex(rectangles[offset + 3]);
        if (left < 0 || bottom < 0 || right < left || top < bottom)
            throw new IllegalArgumentException("Invalid or unrepresented rectangle endpoints");
        for (int y = bottom; y <= top; y++) {
            if (goalOrder < 0) {
                Arrays.fill(blocked, y * columns.size + left, y * columns.size + right + 1, true);
                continue;
            }
            for (int x = left; x <= right; x++) {
                int node = y * columns.size + x;
                if (blocked[node] || distance[node] == 0) continue;
                distance[node] = 0;
                goal[node] = goalOrder;
                if (unitSteps) heap[heapSize++] = node;
                else push(node);
            }
        }
    }

    private void relax(int from, int to, long cost) {
        if (blocked[to]) return;
        long candidate = distance[from] + cost;
        if (candidate > distance[to] || (candidate == distance[to] && goal[from] >= goal[to])) return;

        distance[to] = candidate;
        goal[to] = goal[from];
        next[to] = from;
        push(to);
    }

    private int nodeAt(int column, int row) {
        int x = findIndex(columns, column), y = findIndex(rows, row);
        return x < 0 || y < 0 ? -1 : y * columns.size + x;
    }

    private int findIndex(IntArray coordinates, long coordinate) {
        if (coordinate < Integer.MIN_VALUE || coordinate > Integer.MAX_VALUE) return -1;
        return Arrays.binarySearch(coordinates.items, 0, coordinates.size, (int) coordinate);
    }

    // Each node occupies at most one slot. Updating a route only decreases its priority key.
    private void push(int node) {
        int index = heapIndex[node];
        if (index < 0) index = heapSize++;
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (!comesBefore(node, heap[parent])) break;
            setHeapNode(index, heap[parent]);
            index = parent;
        }
        setHeapNode(index, node);
    }

    private int pop() {
        int head = heap[0], tail = heap[--heapSize];
        heapIndex[head] = -1;
        if (heapSize == 0) return head;

        int index = 0;
        while (index < heapSize / 2) {
            int child = index * 2 + 1, other = child + 1;
            if (other < heapSize && comesBefore(heap[other], heap[child])) child = other;
            if (!comesBefore(heap[child], tail)) break;
            setHeapNode(index, heap[child]);
            index = child;
        }
        setHeapNode(index, tail);
        return head;
    }

    private void setHeapNode(int index, int node) {
        heap[index] = node;
        heapIndex[node] = index;
    }

    private boolean comesBefore(int a, int b) {
        if (distance[a] != distance[b]) return distance[a] < distance[b];
        if (goal[a] != goal[b]) return goal[a] < goal[b];
        return a < b;
    }
}