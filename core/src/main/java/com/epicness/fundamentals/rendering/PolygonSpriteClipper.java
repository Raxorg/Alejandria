package com.epicness.fundamentals.rendering;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.NumberUtils;

/**
 * Clips sprite quads against a convex polygon on the CPU.
 *
 * <p>Polygon vertices are supplied as consecutive x,y pairs in world space.
 * Vertices must describe a convex polygon in perimeter order, either clockwise
 * or counterclockwise.</p>
 *
 * <p>Allocation-free after construction during normal operation.
 * Not thread-safe: owns reusable scratch buffers.</p>
 *
 * <p>Expects convex sprite quads, such as Sprite.getVertices(). The quad's
 * color is taken from its first vertex and applied to every clipped vertex.</p>
 *
 * <h2>Performance notes</h2>
 * <ul>
 *   <li>The hot loops are written to avoid data-dependent branches, which
 *       dominate the cost at this scale (a handful of float operations per
 *       vertex). Per-edge classification and the clip step are branch-free
 *       apart from the "invisible" early return, so the speed does not depend
 *       on how inside/outside/clipped sprites are ordered.</li>
 *   <li>Edge data is packed into one array (start x/y, unit normal x/y), and
 *       only the edges that actually cut a quad are recorded and clipped.</li>
 *   <li>The first clip pass reads the sprite array directly. Scratch buffers
 *       already use the SpriteBatch layout (x, y, color, u, v), so clipped
 *       triangles and quads are submitted without any further copying.</li>
 *   <li>{@link #setPolygon} validates in two passes without {@code %} or
 *       repeated per-vertex work.</li>
 * </ul>
 */
@SuppressWarnings("UnnecessaryLocalVariable")
public final class PolygonSpriteClipper {

    private static final int SPRITE_FLOATS = 20;
    private static final int VERTEX_FLOATS = 5; // x, y, packed color, u, v
    private static final int EDGE_FLOATS = 4;   // startX, startY, normalX, normalY

    // Per edge: start x, start y, unit inward normal x, unit inward normal y.
    // Inside an edge means:
    // normalX * (x - startX) + normalY * (y - startY) >= 0
    private final float[] edges;

    // Edges (as float offsets into 'edges') that cut the current sprite.
    private final int[] clipEdges;

    // Scratch polygons in SpriteBatch vertex layout: x, y, color, u, v.
    // A quad clipped by an m-vertex convex polygon has at most m + 4 vertices.
    private final float[] a;
    private final float[] b;

    // Fan triangles are padded into quads for SpriteBatch.
    private final float[] quads;

    private int polygonVertexCount;

    /**
     * @param maxPolygonVertices maximum number of clipping-polygon vertices
     */
    public PolygonSpriteClipper(int maxPolygonVertices) {
        if (maxPolygonVertices < 3) {
            throw new IllegalArgumentException("maxPolygonVertices must be at least 3");
        }

        edges = new float[maxPolygonVertices * EDGE_FLOATS];
        clipEdges = new int[maxPolygonVertices];

        int maxOutputVertices = maxPolygonVertices + 4;

        // One spare vertex: clipEdge writes speculatively at the output cursor
        // before deciding whether to keep the vertex.
        a = new float[(maxOutputVertices + 1) * VERTEX_FLOATS];
        b = new float[(maxOutputVertices + 1) * VERTEX_FLOATS];

        int maxQuadCount = (maxOutputVertices - 1) >> 1;
        quads = new float[maxQuadCount * SPRITE_FLOATS];
    }

    /**
     * Sets the clipping polygon.
     *
     * @param xy          flat array containing x,y pairs
     * @param vertexCount number of polygon vertices, not float count
     */
    public void setPolygon(float[] xy, int vertexCount) {
        setPolygon(xy, 0, vertexCount);
    }

    /**
     * Sets the clipping polygon.
     *
     * @param xy          flat array containing x,y pairs
     * @param offset      starting float offset in xy
     * @param vertexCount number of polygon vertices, not float count
     */
    public void setPolygon(float[] xy, int offset, int vertexCount) {
        // An invalid update must not leave a partially updated polygon usable.
        polygonVertexCount = 0;

        if (xy == null) {
            throw new IllegalArgumentException("xy cannot be null");
        }

        if (vertexCount < 3 || vertexCount > clipEdges.length) {
            throw new IllegalArgumentException("vertexCount must be between 3 and " + clipEdges.length);
        }

        if (offset < 0 || offset > xy.length || vertexCount > (xy.length - offset) / 2) {
            throw new IllegalArgumentException("Polygon vertices exceed the supplied array");
        }

        final int end = offset + vertexCount * 2;

        // Pass 1: finiteness and signed area, relative to the first vertex.
        final float firstX = xy[offset];
        final float firstY = xy[offset + 1];

        if (!isFinite(firstX) || !isFinite(firstY)) {
            throw new IllegalArgumentException("Polygon coordinates must be finite");
        }

        double area2 = 0.0;
        double prevX = 0.0;
        double prevY = 0.0;

        for (int o = offset + 2; o <= end; o += 2) {
            double curX = 0.0; // the wrap-around step returns to vertex 0
            double curY = 0.0;

            if (o != end) {
                final float x = xy[o];
                final float y = xy[o + 1];

                if (!isFinite(x) || !isFinite(y)) {
                    throw new IllegalArgumentException("Polygon coordinates must be finite");
                }

                curX = (double) x - firstX;
                curY = (double) y - firstY;
            }

            area2 += prevX * curY - curX * prevY;

            prevX = curX;
            prevY = curY;
        }

        if (area2 == 0.0 || Double.isNaN(area2) || Double.isInfinite(area2)) {
            throw new IllegalArgumentException("Polygon must have nonzero area");
        }

        final boolean counterClockwise = area2 > 0.0;
        final double direction = counterClockwise ? 1.0 : -1.0;

        // Pass 2: convexity check and unit inward normal for every edge.
        // Collinear consecutive edges are allowed, but duplicate consecutive
        // vertices are not. Each edge vector is computed once and carried
        // over to the next iteration as the "previous" edge.
        // CCW polygons have their interior to the left of each directed edge.
        final float[] e = edges;

        int o0 = offset;
        int o1 = offset + 2;
        double dx1 = (double) xy[o1] - xy[o0];
        double dy1 = (double) xy[o1 + 1] - xy[o0 + 1];

        for (int i = 0, eo = 0; i < vertexCount; i++, eo += EDGE_FLOATS) {
            int o2 = o1 + 2;
            if (o2 == end) {
                o2 = offset;
            }

            final double dx2 = (double) xy[o2] - xy[o1];
            final double dy2 = (double) xy[o2 + 1] - xy[o1 + 1];

            final double turn = dx1 * dy2 - dy1 * dx2;

            if (counterClockwise ? turn < 0.0 : turn > 0.0) {
                throw new IllegalArgumentException("Vertices must describe a convex polygon in perimeter order");
            }

            final double length = Math.sqrt(dx1 * dx1 + dy1 * dy1);

            if (!(length > 0.0) || Double.isInfinite(length)) {
                throw new IllegalArgumentException("Consecutive polygon vertices must be distinct");
            }

            e[eo] = xy[o0];
            e[eo + 1] = xy[o0 + 1];
            e[eo + 2] = (float) (-dy1 / length * direction);
            e[eo + 3] = (float) (dx1 / length * direction);

            o0 = o1;
            o1 = o2;
            dx1 = dx2;
            dy1 = dy2;
        }

        polygonVertexCount = vertexCount;
    }

    /**
     * Sets the clipping polygon to a rectangle rotated {@code radians} counterclockwise around its
     * center. Skips setPolygon's validation and square roots: a rectangle's corners and unit inward
     * normals are known analytically. Sizes are clamped to a tiny positive value, so a collapsed
     * rectangle (card flip, scale-from-zero) shrinks to a 0.02-unit hairline (effectively invisible)
     * instead of making setPolygon throw. Skip the card's draw calls if you want it fully gone.
     */
    public void setRect(float centerX, float centerY, float width, float height, float radians) {
        final float hw = Math.max(width * 0.5f, 0.01f), hh = Math.max(height * 0.5f, 0.01f);
        final float cos = MathUtils.cos(radians), sin = MathUtils.sin(radians);
        final float wc = hw * cos, ws = hw * sin, hc = hh * cos, hs = hh * sin;
        final float[] e = edges;
        // bottom
        e[0] = centerX - wc + hs;
        e[1] = centerY - ws - hc;
        e[2] = -sin;
        e[3] = cos;
        // right
        e[4] = centerX + wc + hs;
        e[5] = centerY + ws - hc;
        e[6] = -cos;
        e[7] = -sin;
        // top
        e[8] = centerX + wc - hs;
        e[9] = centerY + ws + hc;
        e[10] = sin;
        e[11] = -cos;
        // left
        e[12] = centerX - wc - hs;
        e[13] = centerY - ws + hc;
        e[14] = cos;
        e[15] = sin;
        polygonVertexCount = 4;
    }

    /**
     * Draws one sprite clipped against the current polygon.
     *
     * @param batch          active SpriteBatch
     * @param texture        sprite texture
     * @param spriteVertices the 20 floats returned by Sprite.getVertices()
     */
    public void draw(SpriteBatch batch, Texture texture, float[] spriteVertices) {
        final int edgeCount = polygonVertexCount;

        if (edgeCount < 3) {
            throw new IllegalStateException("Call setPolygon() before draw()");
        }

        // Highest index first lets the JIT drop the remaining bounds checks.
        final float y3 = spriteVertices[16];
        final float x3 = spriteVertices[15];
        final float y2 = spriteVertices[11];
        final float x2 = spriteVertices[10];
        final float y1 = spriteVertices[6];
        final float x1 = spriteVertices[5];
        final float y0 = spriteVertices[1];
        final float x0 = spriteVertices[0];

        final float[] e = edges;
        final int[] clip = clipEdges;
        int clipCount = 0;

        for (int o = 0, end = edgeCount * EDGE_FLOATS; o < end; o += EDGE_FLOATS) {
            final float ax = e[o];
            final float ay = e[o + 1];
            final float nx = e[o + 2];
            final float ny = e[o + 3];

            // Signed distance of each vertex to this edge; the sign bit set
            // means "outside". (A distance of exactly -0.0 is treated as
            // outside too, which at worst costs one redundant clip pass that
            // returns the quad unchanged.)
            final int s0 = NumberUtils.floatToRawIntBits(nx * (x0 - ax) + ny * (y0 - ay));
            final int s1 = NumberUtils.floatToRawIntBits(nx * (x1 - ax) + ny * (y1 - ay));
            final int s2 = NumberUtils.floatToRawIntBits(nx * (x2 - ax) + ny * (y2 - ay));
            final int s3 = NumberUtils.floatToRawIntBits(nx * (x3 - ax) + ny * (y3 - ay));

            // Every vertex outside the same half-plane: invisible.
            if ((s0 & s1 & s2 & s3) < 0) {
                return;
            }

            // Any vertex outside: this edge cuts the quad. Branch-free append:
            // always store, advance only when needed.
            clip[clipCount] = o;
            clipCount += (s0 | s1 | s2 | s3) >>> 31;
        }

        // Fully inside: draw the original vertices without modifying them.
        if (clipCount == 0) {
            batch.draw(texture, spriteVertices, 0, SPRITE_FLOATS);
            return;
        }

        drawClipped(batch, texture, spriteVertices, clipCount);
    }

    private void drawClipped(SpriteBatch batch, Texture texture, float[] spriteVertices, int clipCount) {
        final float color = spriteVertices[2];
        final float[] e = edges;
        final int[] clip = clipEdges;

        // The first pass reads the sprite array directly, so no copy into a
        // scratch buffer is needed.
        float[] src = spriteVertices;
        float[] dst = a;
        int n = 4;

        // Clip against every half-plane that the original sprite violated.
        // Edges for which every original vertex was inside can be skipped:
        // clipping to other half-planes only forms convex combinations of
        // the original vertices, so those skipped half-planes stay satisfied.
        for (int k = 0; k < clipCount; k++) {
            final int o = clip[k];

            n = clipEdge(src, n, dst, e[o], e[o + 1], e[o + 2], e[o + 3], color);

            if (n < 3) {
                return;
            }

            src = dst;
            dst = dst == a ? b : a;
        }

        submit(batch, texture, src, n);
    }

    /**
     * Keeps the half-plane where signed distance >= 0.
     *
     * <p>Branch-free Sutherland-Hodgman step. Both arrays use the SpriteBatch
     * vertex layout (x, y, color, u, v). Every iteration writes a candidate
     * intersection vertex and then the current vertex at the output cursor,
     * advancing the cursor only for the ones that are actually kept.
     * Position and UVs are interpolated with the same t. Strict crossings
     * avoid duplicate vertices when an endpoint lies on the boundary. Every
     * output vertex receives {@code color}.</p>
     *
     * @return number of output vertices
     */
    private static int clipEdge(float[] in, int n, float[] out, float ax, float ay, float nx, float ny, float color) {
        int count = 0; // float offset into out
        int p = (n - 1) * VERTEX_FLOATS;

        float dp = nx * (in[p] - ax) + ny * (in[p + 1] - ay);

        for (int c = 0, end = n * VERTEX_FLOATS; c < end; c += VERTEX_FLOATS) {

            final float cx = in[c];
            final float cy = in[c + 1];
            final float dc = nx * (cx - ax) + ny * (cy - ay);

            final float px = in[p];
            final float py = in[p + 1];

            // Candidate intersection, kept only on a strict crossing. When
            // dp == dc the quotient is NaN/Inf, but it is then discarded.
            final float t = dp / (dp - dc);

            float x = px + (cx - px) * t;
            float y = py + (cy - py) * t;

            // Project the computed intersection onto the boundary to reduce
            // floating-point error along clipped edges. The stored normal has
            // unit length to within float rounding, so no extra normalization
            // factor is needed.
            final float residual = nx * (x - ax) + ny * (y - ay);

            x -= residual * nx;
            y -= residual * ny;

            out[count] = x;
            out[count + 1] = y;
            out[count + 2] = color;
            out[count + 3] = in[p + 3] + (in[c + 3] - in[p + 3]) * t;
            out[count + 4] = in[p + 4] + (in[c + 4] - in[p + 4]) * t;

            // Strict crossing: endpoints strictly on opposite sides.
            count += dp * dc < 0f ? VERTEX_FLOATS : 0;

            // Current vertex (only kept if on or inside the boundary).
            out[count] = cx;
            out[count + 1] = cy;
            out[count + 2] = color;
            out[count + 3] = in[c + 3];
            out[count + 4] = in[c + 4];

            count += dc >= 0f ? VERTEX_FLOATS : 0;

            p = c;
            dp = dc;
        }

        return count / VERTEX_FLOATS;
    }

    /**
     * Submits the clipped convex polygon (already in SpriteBatch vertex
     * layout) with a single SpriteBatch.draw() call. Triangles and quads go
     * straight from the scratch buffer; larger polygons are converted to fan
     * quads.
     */
    private void submit(SpriteBatch batch, Texture texture, float[] polygon, int n) {
        if (n == 4) {
            batch.draw(texture, polygon, 0, SPRITE_FLOATS);
            return;
        }

        if (n == 3) {
            // Pad the triangle into a quad by repeating its last vertex.
            polygon[15] = polygon[10];
            polygon[16] = polygon[11];
            polygon[17] = polygon[12];
            polygon[18] = polygon[13];
            polygon[19] = polygon[14];

            batch.draw(texture, polygon, 0, SPRITE_FLOATS);
            return;
        }

        final float[] q = quads;
        final int quadCount = (n - 1) >> 1;
        final int last = (n - 1) * VERTEX_FLOATS;

        final float pivotX = polygon[0];
        final float pivotY = polygon[1];
        final float pivotColor = polygon[2];
        final float pivotU = polygon[3];
        final float pivotV = polygon[4];

        for (int k = 0, o = 0, i1 = VERTEX_FLOATS; k < quadCount; k++, o += SPRITE_FLOATS, i1 += 2 * VERTEX_FLOATS) {
            final int i2 = Math.min(i1 + VERTEX_FLOATS, last);
            final int i3 = Math.min(i1 + 2 * VERTEX_FLOATS, last);

            q[o] = pivotX;
            q[o + 1] = pivotY;
            q[o + 2] = pivotColor;
            q[o + 3] = pivotU;
            q[o + 4] = pivotV;

            copyVertex(q, o + 5, polygon, i1);
            copyVertex(q, o + 10, polygon, i2);
            copyVertex(q, o + 15, polygon, i3);
        }

        batch.draw(texture, q, 0, quadCount * SPRITE_FLOATS);
    }

    private static void copyVertex(float[] dst, int dstOffset, float[] src, int srcOffset) {
        dst[dstOffset] = src[srcOffset];
        dst[dstOffset + 1] = src[srcOffset + 1];
        dst[dstOffset + 2] = src[srcOffset + 2];
        dst[dstOffset + 3] = src[srcOffset + 3];
        dst[dstOffset + 4] = src[srcOffset + 4];
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
}