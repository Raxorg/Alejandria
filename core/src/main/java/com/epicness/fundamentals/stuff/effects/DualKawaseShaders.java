package com.epicness.fundamentals.stuff.effects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.crashinvaders.vfx.gl.VfxGLUtils;

final class DualKawaseShaders {

    private DualKawaseShaders() {
    }

    static ShaderProgram compile(String fragmentName) {
        String fragmentPath = "fundamentals/shaders/" + fragmentName;
        FileHandle fragment = Gdx.files.internal(fragmentPath);
        if (!fragment.exists()) {
            fragment = Gdx.files.classpath(fragmentPath);
        }
        return VfxGLUtils.compileShader(Gdx.files.classpath("gdxvfx/shaders/screenspace.vert"), fragment);
    }
}