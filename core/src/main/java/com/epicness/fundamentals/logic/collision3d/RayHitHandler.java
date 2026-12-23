package com.epicness.fundamentals.logic.collision3d;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import com.epicness.fundamentals.logic.LogicHandler;
import com.epicness.fundamentals.stuff.shapes.tridimensional.Hit2D;
import com.epicness.fundamentals.stuff.shapes.tridimensional.Line3D;
import com.epicness.fundamentals.stuff.shapes.tridimensional.Screen3D;
import com.epicness.fundamentals.stuff.shapes.tridimensional.ScreenHit3D;
import com.epicness.fundamentals.utils.CollisionUtils;
import com.epicness.fundamentals.utils.HitCalculator;

@SuppressWarnings("rawtypes")
public class RayHitHandler extends LogicHandler {

    private Line3D line;
    private float lineLength;
    private DelayedRemovalArray<ScreenHit3D> hits;
    private Hit2D hit2D;
    private ScreenHit3D closestHit3D;
    // Optimization
    private Vector3 aux;

    @Override
    protected void init() {
        line = new Line3D();
        closestHit3D = null;
        lineLength = 50f;
        hits = new DelayedRemovalArray<>();
        aux = new Vector3();
        hit2D = new Hit2D();
    }

    public void setRayLength(float lineLength) {
        this.lineLength = lineLength;
    }

    public Hit2D calculate2DHit(PerspectiveCamera camera, DelayedRemovalArray<Screen3D<?>> screens) {
        calculateHits(camera.getPickRay(Gdx.input.getX(), Gdx.input.getY()), screens);
        if (hits.isEmpty()) return null;
        calculateClosest3DHit(camera);
        return processClosestHit();
    }

    public ScreenHit3D calculate3DHit(PerspectiveCamera camera, DelayedRemovalArray<Screen3D<?>> screens) {
        calculateHits(camera.getPickRay(Gdx.input.getX(), Gdx.input.getY()), screens);
        if (hits.isEmpty()) return null;
        calculateClosest3DHit(camera);
        return closestHit3D;
    }

    private void calculateHits(Ray ray, DelayedRemovalArray<Screen3D<?>> screens) {
        line.set(ray.origin, ray.direction.cpy().scl(lineLength).add(ray.origin));

        hits.clear();
        hits.begin();
        Screen3D<?> screen;
        for (int i = 0; i < screens.size; i++) {
            screen = screens.get(i);
            if (CollisionUtils.intersects(ray, screen, aux)) {
                hits.add(new ScreenHit3D(aux.cpy(), screen));
            }
        }
        hits.end();
    }

    private void calculateClosest3DHit(PerspectiveCamera camera) {
        closestHit3D = hits.first();
        if (hits.size > 1) {
            for (int i = 0; i < hits.size; i++) {
                if (hits.get(i).location().dst(camera.position) < closestHit3D.location().dst(camera.position)) {
                    closestHit3D = hits.get(i);
                }
            }
        }
    }

    private Hit2D processClosestHit() {
        Screen3D<?> screen = closestHit3D.screen();
        hit2D.setScreen(screen);
        HitCalculator.calculateHit(screen, closestHit3D.location(), hit2D, this.screen.getViewportSize());
        return hit2D;
    }
}