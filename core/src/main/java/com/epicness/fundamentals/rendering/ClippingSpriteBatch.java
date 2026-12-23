package com.epicness.fundamentals.rendering;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Affine2;

/**
 * A custom SpriteBatch extension that supports transforming and clipping sprites in local space.
 * Local-space clipping and transforms apply to the raw-vertex draw overload used by
 * {@link com.badlogic.gdx.graphics.g2d.Sprite#draw(com.badlogic.gdx.graphics.g2d.Batch)}.
 * Other draw overloads retain their standard SpriteBatch behavior.
 */
public class ClippingSpriteBatch extends SpriteBatch {

    private static final int SPRITE_FLOATS = 20, VERTEX_FLOATS = 5;

    private final float[] scratch = new float[SPRITE_FLOATS];
    private final float[] clipInput = new float[SPRITE_FLOATS];
    private Affine2 transform;
    private PolygonSpriteClipper clipper;
    private boolean active, submitting;

    /**
     * While active, quads are clipped by the optional local-space clipper, then
     * transformed by {@code transform} (read live on every draw).
     * Supply the clip polygon in the same coordinate space as the sprite vertices.
     */
    public void setLocalSpace(Affine2 transform, PolygonSpriteClipper clipper) {
        this.transform = transform;
        this.clipper = clipper;
        active = true;
    }

    public void clearLocalSpace() {
        active = false;
    }

    @Override
    public void draw(Texture texture, float[] spriteVertices, int offset, int count) {
        if (!active) {
            super.draw(texture, spriteVertices, offset, count);
            return;
        }
        if (clipper == null || submitting) { // The clipper submits its output through this method.
            drawTransformed(texture, spriteVertices, offset, count);
            return;
        }

        submitting = true;
        try {
            for (int o = offset, end = offset + count; o + SPRITE_FLOATS <= end; o += SPRITE_FLOATS) {
                if (o == 0) {
                    clipper.draw(this, texture, spriteVertices);
                } else {
                    System.arraycopy(spriteVertices, o, clipInput, 0, SPRITE_FLOATS);
                    clipper.draw(this, texture, clipInput);
                }
            }
        } finally {
            submitting = false;
        }
    }

    private void drawTransformed(Texture texture, float[] vertices, int offset, int count) {
        Affine2 t = transform;
        for (int o = offset, end = offset + count; o + SPRITE_FLOATS <= end; o += SPRITE_FLOATS) {
            for (int i = 0; i < SPRITE_FLOATS; i += VERTEX_FLOATS) {
                float x = vertices[o + i], y = vertices[o + i + 1];
                scratch[i] = t.m00 * x + t.m01 * y + t.m02;
                scratch[i + 1] = t.m10 * x + t.m11 * y + t.m12;
                scratch[i + 2] = vertices[o + i + 2];
                scratch[i + 3] = vertices[o + i + 3];
                scratch[i + 4] = vertices[o + i + 4];
            }
            super.draw(texture, scratch, 0, SPRITE_FLOATS);
        }
    }
}