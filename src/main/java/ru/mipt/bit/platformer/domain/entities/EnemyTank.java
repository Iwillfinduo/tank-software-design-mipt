package ru.mipt.bit.platformer.domain.entities;

import ru.mipt.bit.platformer.domain.entities.states.TankStatePolicy;

/** Вдруг будут самолеты)) */
public final class EnemyTank extends Enemy {
    public EnemyTank(int x, int y) {
        super(x, y);
    }

    public EnemyTank(int x, int y, TankStatePolicy statePolicy) {
        super(x, y, statePolicy);
    }
}
