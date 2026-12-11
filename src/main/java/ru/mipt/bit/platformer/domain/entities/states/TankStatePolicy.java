package ru.mipt.bit.platformer.domain.entities.states;

/** Selects a tank state at construction and after damage. */
@FunctionalInterface
public interface TankStatePolicy {
    /**
     * @param health current health in the inclusive range from zero to {@code maxHealth}
     * @param maxHealth positive maximum health
     * @return non-null state for the given health
     */
    TankState select(int health, int maxHealth);

    /** Selects light above 70%, medium from 15% through 70%, and heavy below 15%. */
    static TankState byHealth(int health, int maxHealth) {
        float ratio = (float) health / maxHealth;
        if (ratio > 0.70f) return new LightTankState();
        if (ratio >= 0.15f) return new MediumTankState();
        return new HeavyTankState();
    }
}
