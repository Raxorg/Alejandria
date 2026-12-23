package com.epicness.fundamentals.automation;

import com.badlogic.gdx.Gdx;
import com.epicness.fundamentals.input.SharedInput;

import java.util.ArrayDeque;
import java.util.Queue;

public class AutomationDirector {

    private static final AutomationDirector instance = new AutomationDirector();

    public static AutomationDirector get() {
        return instance;
    }

    public enum ActionType {
        WAIT,
        SNAPSHOT,
        PRESS_KEY,
        MOVE_POINTER,
        CLICK,
        EXIT
    }

    public static class AutomationAction {
        public final ActionType type;
        public final String name;
        public final int keycode;
        public final int times;
        public final float x, y;
        public final int frameCount;

        private AutomationAction(ActionType type, String name, int keycode, int times, float x, float y, int frameCount) {
            this.type = type;
            this.name = name;
            this.keycode = keycode;
            this.times = times;
            this.x = x;
            this.y = y;
            this.frameCount = frameCount;
        }

        public static AutomationAction waitFrames(int frames) {
            return new AutomationAction(ActionType.WAIT, null, 0, 0, 0, 0, frames);
        }

        public static AutomationAction snapshot(String name) {
            return new AutomationAction(ActionType.SNAPSHOT, name, 0, 0, 0, 0, 0);
        }

        public static AutomationAction pressKey(int keycode, int times) {
            return new AutomationAction(ActionType.PRESS_KEY, null, keycode, times, 0, 0, 0);
        }

        public static AutomationAction movePointer(int x, int y) {
            return new AutomationAction(ActionType.MOVE_POINTER, null, 0, 0, x, y, 0);
        }

        public static AutomationAction click(float x, float y) {
            return new AutomationAction(ActionType.CLICK, null, 0, 0, x, y, 0);
        }

        public static AutomationAction exit() {
            return new AutomationAction(ActionType.EXIT, null, 0, 0, 0, 0, 0);
        }
    }

    private final Queue<AutomationAction> queue = new ArrayDeque<>();
    private boolean enabled = true;
    private boolean failOnCaptureError;
    private SharedInput input;
    private int waitCounter = 0;
    private String screenshotDirectory = "G:/Projects/libGDX/DreamProjects/NeonCards/NeonCardsRepo/.artifacts/screenshots/";

    private AutomationDirector() {
    }

    public AutomationDirector setEnabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public AutomationDirector setInput(SharedInput input) {
        this.input = input;
        return this;
    }

    public AutomationDirector setScreenshotDirectory(String directory) {
        this.screenshotDirectory = directory;
        return this;
    }

    public AutomationDirector setFailOnCaptureError(boolean failOnCaptureError) {
        this.failOnCaptureError = failOnCaptureError;
        return this;
    }

    public AutomationDirector waitFrames(int frames) {
        queue.add(AutomationAction.waitFrames(frames));
        return this;
    }

    public AutomationDirector snapshot(String name) {
        queue.add(AutomationAction.snapshot(name));
        return this;
    }

    public AutomationDirector pressKey(int keycode) {
        return pressKey(keycode, 1);
    }

    public AutomationDirector pressKey(int keycode, int times) {
        queue.add(AutomationAction.pressKey(keycode, times));
        return this;
    }

    public AutomationDirector movePointer(int x, int y) {
        queue.add(AutomationAction.movePointer(x, y));
        return this;
    }

    public AutomationDirector click(float x, float y) {
        queue.add(AutomationAction.click(x, y));
        return this;
    }

    public void exitGame() {
        queue.add(AutomationAction.exit());
    }

    public void clear() {
        queue.clear();
        waitCounter = 0;
    }

    public void postRender() {
        if (!enabled) return;

        if (waitCounter > 0) {
            waitCounter--;
            return;
        }

        while (!queue.isEmpty()) {
            AutomationAction action = queue.poll();
            switch (action.type) {
                case WAIT:
                    if (action.frameCount > 1) {
                        waitCounter = action.frameCount - 1;
                    }
                    return;
                case SNAPSHOT:
                    takeSnapshot(action.name);
                    break;
                case PRESS_KEY:
                    if (input != null) {
                        for (int i = 0; i < action.times; i++) {
                            input.keyDown(action.keycode);
                            input.keyUp(action.keycode);
                        }
                    }
                    break;
                case MOVE_POINTER:
                    int x = (int) action.x, y = (int) action.y;
                    Gdx.input.setCursorPosition(x, y);
                    if (input != null) input.mouseMoved(x, y);
                    break;
                case CLICK:
                    if (input != null) {
                        input.touchDown((int) action.x, (int) action.y, 0, 0);
                        input.touchUp((int) action.x, (int) action.y, 0, 0);
                    }
                    break;
                case EXIT:
                    Gdx.app.exit();
                    return;
            }
        }
    }

    private void takeSnapshot(String name) {
        try {
            String fileNameWithExt = name.endsWith(".png") ? name : name + ".png";
            String path = SnapshotCapture.write(screenshotDirectory, fileNameWithExt);
            Gdx.app.log("AutomationDirector", "Snapshot saved to: " + path);
        } catch (RuntimeException exception) {
            if (failOnCaptureError) {
                throw new IllegalStateException("Failed to take snapshot: " + name, exception);
            }
            Gdx.app.error("AutomationDirector", "Failed to take snapshot: " + name, exception);
        }
    }
}