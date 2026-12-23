package com.epicness.fundamentals.stuff.effects;

import com.crashinvaders.vfx.VfxRenderContext;
import com.crashinvaders.vfx.effects.ShaderVfxEffect;
import com.crashinvaders.vfx.framebuffer.VfxFrameBuffer;

public class DualKawaseCombineEffect extends ShaderVfxEffect {

    private static final String U_TEXTURE0 = "u_texture0";
    private static final String U_TEXTURE1 = "u_texture1";
    private static final String U_SOURCE0_INTENSITY = "u_src0Intensity";
    private static final String U_SOURCE0_SATURATION = "u_src0Saturation";
    private static final String U_SOURCE1_INTENSITY = "u_src1Intensity";
    private static final String U_SOURCE1_SATURATION = "u_src1Saturation";

    private float s1i = 1f, s1s = 1f, s2i = 1f, s2s = 1f;

    public DualKawaseCombineEffect() {
        super(DualKawaseShaders.compile("bloom_combine.frag"));
        rebind();
    }

    @Override
    public void rebind() {
        super.rebind();
        program.bind();
        program.setUniformi(U_TEXTURE0, TEXTURE_HANDLE0);
        program.setUniformi(U_TEXTURE1, TEXTURE_HANDLE1);
        program.setUniformf(U_SOURCE0_INTENSITY, s1i);
        program.setUniformf(U_SOURCE1_INTENSITY, s2i);
        program.setUniformf(U_SOURCE0_SATURATION, s1s);
        program.setUniformf(U_SOURCE1_SATURATION, s2s);
    }

    public void render(VfxRenderContext context, VfxFrameBuffer src0, VfxFrameBuffer src1, VfxFrameBuffer dst) {
        src0.getTexture().bind(TEXTURE_HANDLE0);
        src1.getTexture().bind(TEXTURE_HANDLE1);
        renderShader(context, dst);
    }

    public float getSource1Intensity() {
        return s1i;
    }

    public void setSource1Intensity(float intensity) {
        s1i = intensity;
        setUniform(U_SOURCE0_INTENSITY, intensity);
    }

    public float getSource2Intensity() {
        return s2i;
    }

    public void setSource2Intensity(float intensity) {
        s2i = intensity;
        setUniform(U_SOURCE1_INTENSITY, intensity);
    }

    public float getSource1Saturation() {
        return s1s;
    }

    public void setSource1Saturation(float saturation) {
        s1s = saturation;
        setUniform(U_SOURCE0_SATURATION, saturation);
    }

    public float getSource2Saturation() {
        return s2s;
    }

    public void setSource2Saturation(float saturation) {
        s2s = saturation;
        setUniform(U_SOURCE1_SATURATION, saturation);
    }
}