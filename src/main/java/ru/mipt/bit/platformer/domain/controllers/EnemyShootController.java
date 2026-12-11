package ru.mipt.bit.platformer.domain.controllers;

import java.util.Random;
import ru.mipt.bit.platformer.domain.entities.Enemy;
import ru.mipt.bit.platformer.domain.world.GameWorld;

/** Requests enemy shots at random. The tank controls the minimum interval between shots. */
public final class EnemyShootController implements Controller {
    private final GameWorld world;
    private final Enemy enemy;
    private final Random random;
    private final float chancePerSecond;
    public EnemyShootController(GameWorld world, Enemy enemy, Random random, float chancePerSecond) {
        if (!Float.isFinite(chancePerSecond) || chancePerSecond < 0f) {
            throw new IllegalArgumentException("Chance must be finite and non-negative");
        }
        this.world = world; this.enemy = enemy; this.random = random; this.chancePerSecond = chancePerSecond;
    }
    /** Standalone update. In the game loop, the world advances the clock after command collection. */
    @Override public void update(float deltaTime) {
        enemy.advanceFireCooldown(deltaTime);
        java.util.List<Command> commands = new java.util.ArrayList<>();
        collectCommands(deltaTime, commands);
        commands.forEach(Command::execute);
    }
    /** Samples a shot request with probability {@code min(1, chancePerSecond * deltaTime)}. */
    @Override public void collectCommands(float deltaTime, java.util.Collection<Command> commands) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("Delta time must be finite and non-negative");
        }
        if (enemy.canShoot() && random.nextFloat() < chancePerSecond * deltaTime) {
            commands.add(new ShootCommand(world, enemy));
        }
    }
}
