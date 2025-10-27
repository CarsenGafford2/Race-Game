package io.github.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.math.collision.BoundingBox;

/**
 * Barrier class for the barrier object.
 * @author Carsen Gafford
 */
public class Barrier {
    private Vector3 startPos;
    private Vector3 stopPos;
    private ModelInstance instance;
    private static Model wallModel;
    private BoundingBox collision;

    public Barrier(Vector3 startPos, Vector3 stopPos) {
        this.startPos = new Vector3(startPos);
        this.stopPos = new Vector3(stopPos);

        if (wallModel == null) {
            ModelBuilder modelBuilder = new ModelBuilder();
            wallModel = modelBuilder.createBox(
                1f, 1f, 1f,
                new Material(ColorAttribute.createDiffuse(Color.GRAY)),
                Usage.Position | Usage.Normal
            );
        }

        instance = new ModelInstance(wallModel);

        Vector3 midpoint = new Vector3(startPos).add(stopPos).scl(0.5f);

        Vector3 dir = new Vector3(stopPos).sub(startPos);
        float length = dir.len();
        dir.nor();

        Vector3 defaultDir = new Vector3(1, 0, 0);

        Quaternion rotation;
        float dot = defaultDir.dot(dir);
        if (dot > -0.999999f) {
            Vector3 cross = new Vector3().set(defaultDir).crs(dir); // cross product
            rotation = new Quaternion(cross.x, cross.y, cross.z, 1f + dot);
            rotation.nor();
        } else {
            Vector3 axis = new Vector3(0, 1, 0);
            if (Math.abs(defaultDir.dot(axis)) > 0.999f) axis.set(0, 0, 1); // choose another if parallel
            rotation = new Quaternion(axis, 180f); // Quaternion(axis, degrees)
        }

        instance.transform.set(midpoint, rotation, new Vector3(length, 2f, 0.5f));

        this.collision = new BoundingBox();
        this.instance.calculateBoundingBox(this.collision);
        this.collision.mul(this.instance.transform);
    }

    /**
     * returns the instance of the barriers model.
     * @return
     */
    public ModelInstance getInstance() {
        return this.instance;
    }

    /**
     * gets the corners of the bounding box.
     * @param box the bounding box of the barrier
     * @return the corners.
     */
    public static Vector3[] getBoundingBoxCorners(BoundingBox box) {
        Vector3 min = box.min;
        Vector3 max = box.max;

        return new Vector3[]{
            new Vector3(min.x, min.y, min.z),
            new Vector3(min.x, min.y, max.z),
            new Vector3(min.x, max.y, min.z),
            new Vector3(min.x, max.y, max.z),
            new Vector3(max.x, min.y, min.z),
            new Vector3(max.x, min.y, max.z),
            new Vector3(max.x, max.y, min.z),
            new Vector3(max.x, max.y, max.z)
        };
    }

}
