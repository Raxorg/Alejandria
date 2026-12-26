package com.epicness.fundamentals.stuff;

import static com.badlogic.gdx.graphics.Color.GREEN;

import com.badlogic.gdx.math.Polygon;
import com.epicness.fundamentals.rendering.PolygonSpriteClipper;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.stuff.interfaces.Rotatable;
import com.epicness.fundamentals.stuff.interfaces.Transformable;

import java.util.Arrays;

/**
 * A convex clip region that is moved and rotated like a sprite.
 * <p>
 * The zone's position (Movable's x/y) is the bottom-left corner of its bounding box before rotation,
 * like a Sprite's, and rotation happens around the center of that box unless you move the pivot with
 * {@link #setOrigin}. Rotation is in degrees, like {@link Rotatable}.
 * {@link #rect} and {@link #octagonal} build common shapes.
 * <p>
 * Resizing rescales the whole shape proportionally, starting from the shape as it was last defined
 * (construction, {@link #setRect} or {@link #setOctagonal}), and keeps the pivot at the same relative
 * spot of the bounding box. Any policy about how a shape should change on resize, such as keeping
 * corners a fixed size, belongs to the caller.
 */
public final class PolygonClipZone implements Transformable {

    private final PolygonSpriteClipper clipper;
    private final Polygon outline;
    private final float[] baseShape; // vertices at baseWidth x baseHeight, the reference for resizing
    private final int vertexCount;
    private float baseWidth, baseHeight;
    private float width, height;
    private boolean dirty = true;

    /**
     * @param x     x of the bottom-left corner of the shape's bounding box
     * @param y     y of the bottom-left corner of the shape's bounding box
     * @param shape convex polygon as x,y pairs in perimeter order, in any coordinates: it is shifted so the
     *              bottom-left corner of its bounding box lands on (x, y)
     */
    public PolygonClipZone(float x, float y, float[] shape) {
        if (shape == null || shape.length < 6 || (shape.length & 1) != 0) {
            throw new IllegalArgumentException("shape must hold at least 3 x,y pairs");
        }

        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < shape.length; i += 2) {
            minX = Math.min(minX, shape[i]);
            maxX = Math.max(maxX, shape[i]);
            minY = Math.min(minY, shape[i + 1]);
            maxY = Math.max(maxY, shape[i + 1]);
        }
        float boundsWidth = maxX - minX;
        float boundsHeight = maxY - minY;
        if (!(boundsWidth > 0f) || !(boundsHeight > 0f)) {
            throw new IllegalArgumentException("shape must have a positive width and height");
        }

        baseShape = new float[shape.length];
        for (int i = 0; i < shape.length; i += 2) {
            baseShape[i] = shape[i] - minX;
            baseShape[i + 1] = shape[i + 1] - minY;
        }
        baseWidth = width = boundsWidth;
        baseHeight = height = boundsHeight;
        vertexCount = shape.length >> 1;
        outline = new Polygon(Arrays.copyOf(baseShape, baseShape.length));
        outline.setOrigin(width * 0.5f, height * 0.5f); // rotate around the center by default
        outline.setPosition(x, y);
        clipper = new PolygonSpriteClipper(vertexCount);

        getClipper(); // fail fast: convexity is validated here, not in the middle of a frame
    }

    /**
     * A rectangle with its bottom-left corner at (x, y).
     */
    public static PolygonClipZone rect(float x, float y, float width, float height) {
        requirePositiveSize(width, height);
        float[] vertices = new float[8];
        writeRect(vertices, width, height);
        return new PolygonClipZone(x, y, vertices);
    }

    /**
     * An octagonal (8-sided) box with chamfered corners. The corner must be positive and smaller than
     * half of the shorter side.
     */
    public static PolygonClipZone octagonal(float x, float y, float width, float height, float corner) {
        requirePositiveSize(width, height);
        float[] vertices = new float[16];
        writeOctagon(vertices, width, height, corner);
        return new PolygonClipZone(x, y, vertices);
    }

    /**
     * Redefines this 4-vertex zone as a rectangle. Later resizes scale from this shape.
     */
    public void setRect(float width, float height) {
        if (vertexCount != 4) {
            throw new IllegalStateException("Clip-zone was not created with 4 vertices for rect shape");
        }
        requirePositiveSize(width, height);
        writeRect(baseShape, width, height);
        redefineBase(width, height);
    }

    /**
     * Redefines this 8-vertex zone as an octagon. Later resizes scale from this shape.
     * The corner must be positive and smaller than half of the shorter side.
     */
    public void setOctagonal(float width, float height, float corner) {
        if (vertexCount != 8) {
            throw new IllegalStateException("Clip-zone was not created with 8 vertices for octagonal shape");
        }
        requirePositiveSize(width, height);
        writeOctagon(baseShape, width, height, corner);
        redefineBase(width, height);
    }

    @Override
    public void setSize(float width, float height) {
        requirePositiveSize(width, height);
        float scaleX = width / baseWidth;
        float scaleY = height / baseHeight;
        float[] vertices = outline.getVertices();
        for (int i = 0; i < baseShape.length; i += 2) {
            vertices[i] = baseShape[i] * scaleX;
            vertices[i + 1] = baseShape[i + 1] * scaleY;
        }

        // Keep the pivot at the same relative spot of the bounding box (the center, by default)
        float pivotX = outline.getOriginX() / this.width;
        float pivotY = outline.getOriginY() / this.height;
        this.width = width;
        this.height = height;
        outline.setOrigin(pivotX * width, pivotY * height); // also invalidates the transformed vertices
        dirty = true;
    }

    @Override
    public void setWidth(float width) {
        setSize(width, height);
    }

    @Override
    public void setHeight(float height) {
        setSize(width, height);
    }

    @Override
    public void stretchWidth(float amount) {
        setSize(width + amount, height);
    }

    @Override
    public void stretchHeight(float amount) {
        setSize(width, height + amount);
    }

    @Override
    public float getWidth() {
        return width;
    }

    @Override
    public float getHeight() {
        return height;
    }

    public void drawOutline(ShapeDrawerPlus shapeDrawer) {
        shapeDrawer.polygon(outline, GREEN);
    }

    @Override
    public float getX() {
        return outline.getX();
    }

    @Override
    public void translateX(float amount) {
        outline.translate(amount, 0f);
        dirty = true;
    }

    @Override
    public float getY() {
        return outline.getY();
    }

    @Override
    public void translateY(float amount) {
        outline.translate(0f, amount);
        dirty = true;
    }

    @Override
    public float getRotation() {
        return outline.getRotation();
    }

    @Override
    public void rotate(float degrees) {
        outline.rotate(degrees);
        dirty = true;
    }

    /**
     * Moves the pivot that rotation works around. Measured from the bottom-left corner of the shape's
     * bounding box (the default pivot is its center); the position itself does not move.
     */
    public void setOrigin(float originX, float originY) {
        outline.setOrigin(originX, originY);
        dirty = true;
    }

    public float getOriginX() {
        return outline.getOriginX();
    }

    public float getOriginY() {
        return outline.getOriginY();
    }

    /**
     * Returns the live outline for inspection. Use the zone's methods to change its geometry.
     */
    public Polygon getOutline() {
        return outline;
    }

    /**
     * The clipper for this zone's current world-space polygon. It is rebuilt only if the zone was
     * moved, rotated or resized since the last call.
     */
    public PolygonSpriteClipper getClipper() {
        if (dirty) {
            dirty = false;
            clipper.setPolygon(outline.getTransformedVertices(), vertexCount);
        }
        return clipper;
    }

    private void redefineBase(float width, float height) {
        baseWidth = width;
        baseHeight = height;
        setSize(width, height); // scale is exactly 1: copies baseShape into the outline
    }

    private static void requirePositiveSize(float width, float height) {
        if (!(width > 0f) || !(height > 0f)) {
            throw new IllegalArgumentException("Clip-zone width and height must be positive.");
        }
    }

    private static void writeRect(float[] out, float width, float height) {
        out[0] = 0f;
        out[1] = 0f;
        out[2] = width;
        out[3] = 0f;
        out[4] = width;
        out[5] = height;
        out[6] = 0f;
        out[7] = height;
    }

    private static void writeOctagon(float[] out, float width, float height, float corner) {
        if (!(corner > 0f) || corner * 2f >= Math.min(width, height)) {
            throw new IllegalArgumentException("Octagon corner must be positive and smaller than half of the shorter side.");
        }
        out[0] = corner;
        out[1] = 0f;
        out[2] = width - corner;
        out[3] = 0f;
        out[4] = width;
        out[5] = corner;
        out[6] = width;
        out[7] = height - corner;
        out[8] = width - corner;
        out[9] = height;
        out[10] = corner;
        out[11] = height;
        out[12] = 0f;
        out[13] = height - corner;
        out[14] = 0f;
        out[15] = corner;
    }
}