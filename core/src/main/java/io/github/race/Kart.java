package io.github.race;

import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;

/**
 * A class for storing information about the go-kart.
 * @author Carsen Gafford
 */
public class Kart {
    private float carRotation = 0f;
    private float carSpeed = 0f;
    private float acceleration;
    private float deceleration;
    private float maxSpeed;
    private float turnSpeed;
    private ModelInstance instance;
    private Vector3 carPosition = new Vector3(0, 0, 0);

    public Kart(Model model, float acceleration, float deceleration, float maxSpeed, float turnSpeed) {
        this.acceleration = acceleration;
        this.deceleration = deceleration;
        this.maxSpeed = maxSpeed;
        this.turnSpeed = turnSpeed;
        this.instance = new ModelInstance(model);
    }

    /**
     * accelerates the kart.
     */
    public void accelerate() {
        this.carSpeed += this.acceleration;
    }

    /**
     * decelerates the kart.
     */
    public void deceleration() {
        this.carSpeed -= this.acceleration;
    }

    /**
     * returns the deceleration of the kart.
     * @return the deceleration of the cart.
     */
    public float getDeceleration() {
        return this.deceleration;
    }

    /**
     * returns the current speed of the car
     * @return the current car speed
     */
    public float getCarSpeed() {
        return this.carSpeed;
    }

    /**
     * sets the speed of the kart.
     * @param speed the speed
     */
    public void setCarSpeed(float speed) {
        this.carSpeed = speed;
    }

    /**
     * returns the maximum speed of the kart.
     * @return the maximum speed of the kart.
     */
    public float getMaxSpeed() {
        return this.maxSpeed;
    }

    /**
     * returns the rotation of the kart.
     * @return the rotation of the kart.
     */
    public float getCarRotation() {
        return this.carRotation;
    }

    /**
     * sets the rotation of the kart.
     * @param rotation the rotation.
     */
    public void setCarRotation(float rotation) {
        this.carRotation = rotation;
    }

    /**
     * gets the turn speed of the car
     * @return the turn speed of the car
     */
    public float getTurnSpeed() {
        return this.turnSpeed;
    }

    /**
     * returns the current position of the kart
     * @return the karts current position
     */
    public Vector3 getCarPosition() {
        return this.carPosition;
    }

    /**
     * returns an instance of the kart model
     * @return the kart model instance
     */
    public ModelInstance getInstance() {
        return this.instance;
    }
}
