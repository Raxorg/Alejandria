package com.epicness.fundamentals.stuff;

import static com.badlogic.gdx.graphics.Color.BLACK;
import static com.badlogic.gdx.graphics.Color.NAVY;
import static com.epicness.fundamentals.constants.ColorConstants.BLACK_50;

import com.epicness.fundamentals.SharedScreen;
import com.epicness.fundamentals.ViewportSize;
import com.epicness.fundamentals.assets.SharedAssets;

public class SharedStuff extends Stuff<SharedAssets> {

    // Structure
    private SharedAssets assets;
    private SharedScreen screen;
    // Stuff
    private AnimatedBackgroundDeluxe animatedBackground;
    private SpritePlus fader;

    @Override
    public void initializeStuff() {
        ViewportSize size = screen.getViewportSize();
        animatedBackground = new AnimatedBackgroundDeluxe(
            0, 0,
            size.width, size.height,
            NAVY.cpy(),
            assets.getWeirdShape(),
            assets.getPixel(),
            screen.getStaticCamera(),
            24,
            12,
            20f
        );
        animatedBackground.setFollowBackgroundColor(false);
        animatedBackground.setSpriteColor(BLACK_50.cpy());

        fader = new SpritePlus(assets.getPixel());
        fader.setSize(size.width, size.height);
        fader.setColor(BLACK.cpy());
    }

    // Stuff
    public AnimatedBackgroundDeluxe getAnimatedBackground() {
        return animatedBackground;
    }

    public SpritePlus getFader() {
        return fader;
    }

    // Structure
    public void setAssets(SharedAssets assets) {
        this.assets = assets;
    }

    public void setScreen(SharedScreen screen) {
        this.screen = screen;
    }
}