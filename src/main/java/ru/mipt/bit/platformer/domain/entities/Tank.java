package ru.mipt.bit.platformer.domain.entities;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.domain.entities.states.TankState;
import ru.mipt.bit.platformer.domain.entities.states.TankStatePolicy;
import ru.mipt.bit.platformer.util.Direction;

import java.util.Objects;

import static com.badlogic.gdx.math.MathUtils.isEqual;

/** Domain entity responsible for health, movement progress, and the interval between shots. */
public abstract class Tank implements Entity {
    public static final float DEFAULT_FIRE_COOLDOWN = 0.5f;
    private static final int MAX_HEALTH = 100;
    private final GridPoint2 position;
    private final GridPoint2 destination;
    private final TankStatePolicy statePolicy;
    private float movementProgress = 1f;
    private float rotation;
    private int health = MAX_HEALTH;
    private TankState state;
    private double fireCooldownRemaining;

    protected Tank(int x, int y) {
        this(x, y, TankStatePolicy::byHealth);
    }

    /** Creates a tank with an explicit policy for selecting its initial and subsequent states. */
    protected Tank(int x, int y, TankStatePolicy statePolicy) {
        position = new GridPoint2(x, y);
        destination = new GridPoint2(x, y);
        this.statePolicy = Objects.requireNonNull(statePolicy, "statePolicy");
        updateState();
    }

    public GridPoint2 getPosition() { return position; }
    public GridPoint2 getDestination() { return destination; }
    public float getMovementProgress() { return movementProgress; }
    public float getRotation() { return rotation; }
    public boolean isMoving() { return movementProgress < 1f; }
    public void setMovementProgress(float value) { movementProgress = value; }
    public void setRotation(float value) { rotation = value; }
    public void reachDestination() { position.set(destination); }

    /**
     * Advances normalized cell progress within {@code [0, 1]}. The world commits the cell change.
     *
     * @param deltaTime non-negative finite elapsed time in seconds
     * @param baseCellDuration positive finite base duration of one cell in seconds
     * @return whether the tank completed a move on this call
     * @throws IllegalArgumentException if the elapsed time or base duration is outside its range
     */
    public boolean updateMovement(float deltaTime, float baseCellDuration) {
        requireElapsedTime(deltaTime);
        if (!Float.isFinite(baseCellDuration) || baseCellDuration <= 0f) {
            throw new IllegalArgumentException("Cell duration must be finite and positive");
        }
        if (!isMoving()) return false;

        double progress = movementProgress + (double) deltaTime * state.movementSpeedMultiplier() / baseCellDuration;
        movementProgress = (float) Math.max(0, Math.min(1, progress));
        return movementProgress == 1f;
    }
    public int getHealth() { return health; }
    public int getMaxHealth() { return MAX_HEALTH; }
    /** Returns the current State-pattern object controlling tank behaviour. */
    public TankState getState() { return state; }
    public float getMovementSpeedMultiplier() { return state.movementSpeedMultiplier(); }
    /** Returns whether the tank is alive, its state permits firing, and its cooldown has elapsed. */
    public boolean canShoot() { return isAlive() && state.canShoot() && fireCooldownRemaining == 0f; }
    public float getFireCooldownMultiplier() { return state.fireCooldownMultiplier(); }
    public boolean isAlive() { return health > 0; }
    public void takeDamage(int damage) {
        if (damage < 0) throw new IllegalArgumentException("Damage must not be negative");
        health = Math.max(0, health - damage);
        updateState();
    }

    /** Advances the weapon clock by a finite, non-negative number of seconds. */
    public void advanceFireCooldown(float deltaTime) {
        requireElapsedTime(deltaTime);
        fireCooldownRemaining = Math.max(0f, fireCooldownRemaining - deltaTime);
    }

    /** Attempts to create a projectile with the default base cooldown. */
    public Bullet shoot(Direction direction) {
        return shoot(direction, DEFAULT_FIRE_COOLDOWN);
    }

    public Bullet shoot() {
        return shoot(DEFAULT_FIRE_COOLDOWN);
    }

    /**
     * Attempts to fire in the current direction with a finite, non-negative base cooldown in seconds.
     * The current state scales the delay after a successful shot. The world registers the resulting projectile.
     *
     * @param baseCooldown delay in seconds before applying the state multiplier
     * @return a new projectile, or {@code null} if the tank cannot fire
     * @throws IllegalArgumentException if the base cooldown is negative or non-finite
     */
    public Bullet shoot(float baseCooldown) {
        Direction direction = Direction.RIGHT;
        if (isEqual(rotation, Direction.UP.getRotation())) direction = Direction.UP;
        else if (isEqual(rotation, Direction.LEFT.getRotation())) direction = Direction.LEFT;
        else if (isEqual(rotation, Direction.DOWN.getRotation())) direction = Direction.DOWN;
        return shoot(direction, baseCooldown);
    }

    private Bullet shoot(Direction direction, float baseCooldown) {
        if (!Float.isFinite(baseCooldown) || baseCooldown < 0f) {
            throw new IllegalArgumentException("Cooldown must be finite and non-negative");
        }
        if (direction == null || !canShoot()) return null;

        Bullet bullet = new Bullet(this, direction);
        fireCooldownRemaining = (double) baseCooldown * state.fireCooldownMultiplier();
        return bullet;
    }

    private void updateState() {
        state = Objects.requireNonNull(statePolicy.select(health, MAX_HEALTH), "tank state");
    }

    private static void requireElapsedTime(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("Delta time must be finite and non-negative");
        }
    }
}
