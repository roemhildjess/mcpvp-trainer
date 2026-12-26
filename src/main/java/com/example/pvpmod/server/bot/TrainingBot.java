package com.example.pvpmod.server.bot;

import com.example.pvpmod.technique.Technique;
import com.example.pvpmod.server.TrainingManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * The training bot entity. Spawns in the training arena and executes
 * the technique it is configured for with perfect timing.
 */
public class TrainingBot extends Mob {

    private final String techniqueId;
    private final String mode;
    private BotState state = BotState.IDLE;
    private long stateStartTick = 0;
    private int ticksInState = 0;

    public TrainingBot(EntityType<? extends Mob> type, Level level, String mode, String techniqueId) {
        super(type, level);
        this.mode = mode;
        this.techniqueId = techniqueId;
        this.setNoAi(false);
    }

    public String getTechniqueId() { return techniqueId; }
    public String getMode() { return mode; }
    public BotState getState() { return state; }

    /**
     * Tick the bot AI. Uses a state machine: IDLE -> APPROACH -> WINDUP -> SWING -> RECOVER -> IDLE.
     */
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        ticksInState++;
        switch (state) {
            case IDLE -> {
                if (ticksInState > 20) {
                    state = BotState.APPROACH;
                    ticksInState = 0;
                }
            }
            case APPROACH -> {
                // Move toward player at technique-specific range
                if (ticksInState > 40) {
                    state = BotState.WINDUP;
                    ticksInState = 0;
                }
            }
            case WINDUP -> {
                // Wait for cooldown to charge
                if (ticksInState > 20) {
                    state = BotState.SWING;
                    ticksInState = 0;
                }
            }
            case SWING -> {
                // Execute the technique swing
                if (ticksInState > 5) {
                    state = BotState.RECOVER;
                    ticksInState = 0;
                }
            }
            case RECOVER -> {
                if (ticksInState > 10) {
                    state = BotState.IDLE;
                    ticksInState = 0;
                }
            }
        }
    }

    public void reset() {
        state = BotState.IDLE;
        ticksInState = 0;
        stateStartTick = 0;
    }

    public enum BotState {
        IDLE, APPROACH, WINDUP, SWING, RECOVER, RESET
    }
}