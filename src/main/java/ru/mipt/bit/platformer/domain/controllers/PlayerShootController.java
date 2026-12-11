package ru.mipt.bit.platformer.domain.controllers;

import ru.mipt.bit.platformer.domain.controllers.handlers.KeyInput;
import ru.mipt.bit.platformer.domain.entities.Player;
import ru.mipt.bit.platformer.domain.entities.Tank;
import ru.mipt.bit.platformer.domain.world.GameWorld;

/** Converts each new fire-key press into a shot request. The tank controls the firing interval. */
public final class PlayerShootController implements Controller {
    public static final float DEFAULT_COOLDOWN = Tank.DEFAULT_FIRE_COOLDOWN;

    private final GameWorld world;
    private final Player player;
    private final KeyInput input;
    private final int key;
    private final float cooldown;
    private boolean wasPressed;

    public PlayerShootController(GameWorld world, Player player, KeyInput input, int key) {
        this(world, player, input, key, DEFAULT_COOLDOWN);
    }

    public PlayerShootController(
            GameWorld world,
            Player player,
            KeyInput input,
            int key,
            float cooldown
    ) {
        if (!Float.isFinite(cooldown) || cooldown < 0f) {
            throw new IllegalArgumentException("Cooldown must be finite and non-negative");
        }
        this.world = world;
        this.player = player;
        this.input = input;
        this.key = key;
        this.cooldown = cooldown;
    }

    /** Standalone update. In the game loop, the world advances the clock after command collection. */
    @Override public void update(float deltaTime) {
        player.advanceFireCooldown(deltaTime);
        java.util.List<Command> commands = new java.util.ArrayList<>();
        collectCommands(deltaTime, commands);
        commands.forEach(Command::execute);
    }

    @Override public void collectCommands(float deltaTime, java.util.Collection<Command> commands) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("Delta time must be finite and non-negative");
        }
        boolean pressed = input.isPressed(key);
        if (pressed && !wasPressed) {
            commands.add(new ShootCommand(world, player, cooldown));
        }
        wasPressed = pressed;
    }
}
