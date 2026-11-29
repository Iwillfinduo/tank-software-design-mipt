package ru.mipt.bit.platformer.domain.entities.states;

/**
 * Domain port for movement and firing modifiers. A {@link TankStatePolicy}
 * selects the state, and the tank applies the modifiers to its own actions.
 */
public interface TankState {
    /** Returns a finite positive speed factor. A value of {@code 0.5} halves the speed. */
    float movementSpeedMultiplier();

    /** Indicates whether this state permits firing. The tank also checks health and cooldown. */
    boolean canShoot();

    /** Returns a finite non-negative delay factor. A value of {@code 2} doubles the delay. */
    float fireCooldownMultiplier();
}
