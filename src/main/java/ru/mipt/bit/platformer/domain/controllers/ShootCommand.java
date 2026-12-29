package ru.mipt.bit.platformer.domain.controllers;

import ru.mipt.bit.platformer.domain.entities.Tank;
import ru.mipt.bit.platformer.domain.world.GameWorld;
import ru.mipt.bit.platformer.util.Direction;

/** Attempts to fire one bullet from a tank. */
public final class ShootCommand implements Command {
    private final GameWorld world;
    private final Tank tank;
    private final Direction direction;
    private final float baseCooldown;
    public ShootCommand(GameWorld world, Tank tank) {
        this(world, tank, null, Tank.DEFAULT_FIRE_COOLDOWN);
    }
    public ShootCommand(GameWorld world, Tank tank, Direction direction) {
        this(world, tank, direction, Tank.DEFAULT_FIRE_COOLDOWN);
    }
    public ShootCommand(GameWorld world, Tank tank, float baseCooldown) {
        this(world, tank, null, baseCooldown);
    }
    private ShootCommand(GameWorld world, Tank tank, Direction direction, float baseCooldown) {
        this.world = world;
        this.tank = tank;
        this.direction = direction;
        this.baseCooldown = baseCooldown;
    }
    @Override public void execute() {
        if (direction == null) world.shoot(tank, baseCooldown);
        else world.shoot(tank, direction);
    }
}
