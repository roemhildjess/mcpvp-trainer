package com.example.pvpmod.server.bot;

import com.example.pvpmod.technique.Technique;

/**
 * Configures bot behavior for a specific technique.
 * Each technique has its own approach distance, timing, and reaction parameters.
 */
public class BotBehavior {

    private final String techniqueId;
    private final String mode;
    private final double approachDistance;
    private final int windupTicks;
    private final int recoverTicks;
    private final double aggression; // 0.0 = passive, 1.0 = aggressive

    public BotBehavior(Technique technique) {
        this.techniqueId = technique.getId();
        this.mode = technique.getMode();
        this.approachDistance = 2.5; // default optimal range
        this.windupTicks = Math.max(5, technique.getCooldownTicks() / 2);
        this.recoverTicks = 10;
        this.aggression = 0.5;
    }

    public String getTechniqueId() { return techniqueId; }
    public String getMode() { return mode; }
    public double getApproachDistance() { return approachDistance; }
    public int getWindupTicks() { return windupTicks; }
    public int getRecoverTicks() { return recoverTicks; }
    public double getAggression() { return aggression; }

    /**
     * Create a behavior tuned for a specific technique.
     */
    public static BotBehavior forTechnique(Technique technique) {
        return new BotBehavior(technique);
    }
}