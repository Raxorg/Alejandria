package com.epicness.fundamentals.utils;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public final class PixmapUtilsPlus {

    private PixmapUtilsPlus() {
    }

    /** Copies an unflipped region. The caller owns the returned pixmap. */
    public static Pixmap convertToPixmap(TextureRegion region) {
        Texture texture = region.getTexture();
        Pixmap source = PixmapUtils.convertToPixmap(texture);
        int width = region.getRegionWidth();
        int height = region.getRegionHeight();

        Pixmap result = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        result.drawPixmap(source, 0, 0, region.getRegionX(), region.getRegionY(), width, height);

        if (texture.getTextureData().disposePixmap()) {
            source.dispose();
        }
        return result;
    }
}