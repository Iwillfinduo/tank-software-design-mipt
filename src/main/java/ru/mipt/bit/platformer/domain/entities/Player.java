package ru.mipt.bit.platformer.domain.entities;
import ru.mipt.bit.platformer.domain.entities.states.TankStatePolicy;

public class Player extends Tank {
    public Player(int x, int y) {
        super(x, y);
    }

    public Player(int x, int y, TankStatePolicy statePolicy) {
        super(x, y, statePolicy);
    }
}
