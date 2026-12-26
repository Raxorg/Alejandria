package com.epicness.alejandria.showcase.modules.physics;

import static com.badlogic.gdx.Input.Buttons.LEFT;
import static com.badlogic.gdx.graphics.Color.BLACK;
import static com.badlogic.gdx.physics.box2d.BodyDef.BodyType.DynamicBody;
import static com.epicness.alejandria.showcase.constants.AlejandriaConstants.VIEWPORT_SIZE;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.CIRCLE_RADIUS;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_CIRCLE_RADIUS;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_SCALE_FACTOR;
import static com.epicness.alejandria.showcase.constants.ShowcaseConstants.BASIC_COLORS;

import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.epicness.alejandria.showcase.logic.Module;
import com.epicness.fundamentals.stuff.box2d.BodyPlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.CirclePlus;
import com.epicness.fundamentals.utils.ShapeBuilder;

public class BallPhysics extends Module<BallPhysicsDrawable> {

    private World world;
    private Array<BodyPlus> circleBodies;
    private Array<CirclePlus> circles;

    public BallPhysics() {
        super("Ball Physics", "Click to spawn balls!\n\nUses Box2d");
    }

    @Override
    protected BallPhysicsDrawable setup() {
        drawable = new BallPhysicsDrawable();
        Box2D.init();
        world = drawable.getWorld();
        circleBodies = drawable.getCircleBodies();
        circles = drawable.getCircles();
        touchDown(VIEWPORT_SIZE.halfWidth, VIEWPORT_SIZE.halfHeight, LEFT);
        return drawable;
    }

    @Override
    public void update(float delta) {
        world.step(delta, 6, 2);
        for (int i = 0; i < circleBodies.size; i++) {
            BodyPlus body = circleBodies.get(i);
            circles.get(i).setCenterBasedPosition(body.getX() * PHYSICS_SCALE_FACTOR, body.getY() * PHYSICS_SCALE_FACTOR);
        }
    }

    @Override
    public void touchDown(float x, float y, int button) {
        BodyPlus body = new BodyPlus(world, DynamicBody, ShapeBuilder.buildCircle(PHYSICS_CIRCLE_RADIUS));
        body.setPosition(x / PHYSICS_SCALE_FACTOR, y / PHYSICS_SCALE_FACTOR);
        body.setDensity(1f);
        body.setFriction(0.3f);
        body.setRestitution(0.6f);
        circleBodies.add(body);

        CirclePlus circle = new CirclePlus(CIRCLE_RADIUS, BLACK, BASIC_COLORS[circles.size % BASIC_COLORS.length], 7.5f);
        circle.setCenterBasedPosition(x, y);
        circles.add(circle);
    }
}