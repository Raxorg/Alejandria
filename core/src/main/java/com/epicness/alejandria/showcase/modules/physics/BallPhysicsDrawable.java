package com.epicness.alejandria.showcase.modules.physics;

import static com.badlogic.gdx.graphics.Color.BLACK;
import static com.badlogic.gdx.physics.box2d.BodyDef.BodyType.StaticBody;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.FLOOR_X1;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.FLOOR_X2;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.FLOOR_Y1;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.FLOOR_Y2;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.GRAVITY;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_FLOOR_X1;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_FLOOR_X2;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_FLOOR_Y1;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_FLOOR_Y2;
import static com.epicness.alejandria.showcase.constants.PhysicsConstants.PHYSICS_SCALE_FACTOR;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.epicness.alejandria.showcase.stuff.modules.ModuleDrawable;
import com.epicness.fundamentals.rendering.ShapeDrawerPlus;
import com.epicness.fundamentals.rendering.ShapeRendererPlus;
import com.epicness.fundamentals.stuff.box2d.BodyPlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.CirclePlus;
import com.epicness.fundamentals.stuff.shapes.bidimensional.Line;
import com.epicness.fundamentals.utils.ShapeBuilder;

public class BallPhysicsDrawable implements ModuleDrawable {

    private final Box2DDebugRenderer debugRenderer;
    private final Matrix4 physicsProjectionMatrix;
    private final World world;
    private final Array<BodyPlus> circleBodies;
    private final Array<CirclePlus> circles;
    private final Line floor;

    public BallPhysicsDrawable() {
        debugRenderer = new Box2DDebugRenderer();
        physicsProjectionMatrix = new Matrix4();
        world = new World(new Vector2(0, GRAVITY), true);
        circleBodies = new Array<>();
        circles = new Array<>();

        new BodyPlus(world, StaticBody, ShapeBuilder.buildLine(
            PHYSICS_FLOOR_X1, PHYSICS_FLOOR_Y1, PHYSICS_FLOOR_X2, PHYSICS_FLOOR_Y2
        ));

        floor = new Line(FLOOR_X1, FLOOR_Y1, FLOOR_X2, FLOOR_Y2, 7.5f, BLACK);
    }

    @Override
    public void draw(SpriteBatch spriteBatch, ShapeDrawerPlus shapeDrawer, ShapeRendererPlus shapeRenderer) {
        spriteBatch.begin();
        for (int i = 0; i < circles.size; i++) {
            circles.get(i).draw(shapeDrawer);
        }
        floor.draw(shapeDrawer);
        spriteBatch.end();
    }

    @Override
    public void drawDebug(ShapeDrawerPlus shapeDrawer) {
        physicsProjectionMatrix.set(shapeDrawer.getBatch().getProjectionMatrix()).scl(PHYSICS_SCALE_FACTOR);
        debugRenderer.render(world, physicsProjectionMatrix);
    }

    public World getWorld() {
        return world;
    }

    public Array<BodyPlus> getCircleBodies() {
        return circleBodies;
    }

    public Array<CirclePlus> getCircles() {
        return circles;
    }
}