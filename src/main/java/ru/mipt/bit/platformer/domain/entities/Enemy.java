package ru.mipt.bit.platformer.domain.entities;

import ru.mipt.bit.platformer.domain.entities.states.TankStatePolicy;

public class Enemy extends Tank {
    public Enemy(int x, int y) {
        super(x, y);
    }

    public Enemy(int x, int y, TankStatePolicy statePolicy) {
        super(x, y, statePolicy);
    }
}
