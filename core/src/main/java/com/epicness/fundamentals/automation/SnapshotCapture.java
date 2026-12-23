package com.epicness.fundamentals.automation;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;

final class SnapshotCapture {

    private SnapshotCapture() {
    }

    static String write(String directory, String fileName) {
        FileHandle file = Gdx.files.absolute(directory).child(fileName);
        int width = Gdx.graphics.getBackBufferWidth();
        int height = Gdx.graphics.getBackBufferHeight();
        byte[] pixels = ScreenUtils.getFrameBufferPixels(0, 0, width, height, true);
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        try {
            BufferUtils.copy(pixels, 0, pixmap.getPixels(), pixels.length);
            file.parent().mkdirs();
            PixmapIO.writePNG(file, pixmap);
        } finally {
            pixmap.dispose();
        }
        return file.path();
    }
}