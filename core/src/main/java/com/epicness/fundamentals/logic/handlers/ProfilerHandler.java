package com.epicness.fundamentals.logic.handlers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.profiling.GLProfiler;
import com.badlogic.gdx.utils.Align;
import com.epicness.fundamentals.logic.LogicHandler;

/** Samples GL counters once per update and optionally refreshes a caller-owned overlay cache. */
@SuppressWarnings({"rawtypes", "GDXJavaProfilingCode"})
public final class ProfilerHandler extends LogicHandler {

    private final StringBuilder text = new StringBuilder(80);
    private final GlyphLayout layout = new GlyphLayout();
    private GLProfiler profiler;
    private BitmapFontCache overlay;
    private float scale, x, bottomY;
    private int lastFps, lastDrawCalls, lastTextureBindings;

    @Override
    protected void init() {
        if (profiler != null) profiler.reset();
    }

    public void enable() {
        if (profiler == null) profiler = new GLProfiler(Gdx.graphics);
        if (profiler.isEnabled()) return;
        profiler.reset();
        profiler.enable();
    }

    public void disable() {
        if (profiler != null) profiler.disable();
    }

    /** Configures a dedicated cache to draw at the given left and bottom coordinates. */
    public void setOverlay(BitmapFontCache overlay, float scale, float x, float bottomY) {
        if (this.overlay != null) this.overlay.clear();
        this.overlay = overlay;
        this.scale = scale;
        this.x = x;
        this.bottomY = bottomY;
        if (overlay != null) refreshOverlay(lastFps, lastDrawCalls, lastTextureBindings);
    }

    /** Returns live draw calls since the last update, including draws submitted after it. */
    public int getDrawCalls() {
        return profiler == null || !profiler.isEnabled() ? 0 : profiler.getDrawCalls();
    }

    @Override
    protected void update(float delta) {
        if (profiler == null || !profiler.isEnabled()) return;
        if (overlay != null) {
            int fps = Gdx.graphics.getFramesPerSecond();
            int drawCalls = profiler.getDrawCalls();
            int textureBindings = profiler.getTextureBindings();
            if (fps != lastFps || drawCalls != lastDrawCalls || textureBindings != lastTextureBindings) {
                refreshOverlay(fps, drawCalls, textureBindings);
            }
        }
        profiler.reset();
    }

    private void refreshOverlay(int fps, int drawCalls, int textureBindings) {
        lastFps = fps;
        lastDrawCalls = drawCalls;
        lastTextureBindings = textureBindings;
        text.setLength(0);
        text.append("FPS: ").append(fps)
            .append("\nDraw calls: ").append(drawCalls)
            .append("\nTexture bindings: ").append(textureBindings);

        overlay.clear();
        BitmapFont font = overlay.getFont();
        BitmapFont.BitmapFontData data = font.getData();
        float oldScaleX = data.scaleX, oldScaleY = data.scaleY;
        data.setScale(scale);
        layout.setText(font, text, overlay.getColor(), 0f, Align.left, false);
        overlay.addText(layout, x, bottomY + layout.height);
        data.setScale(oldScaleX, oldScaleY);
    }
}