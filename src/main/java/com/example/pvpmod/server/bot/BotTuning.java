package com.example.pvpmod.server.bot;

import com.example.pvpmod.technique.Technique;

/**
 * Per-technique bot tuning parameters.
 * Adjusts approach distance, timing, and aggression based on technique type.
 */
public class BotTuning {

    public final double approachDistance;
    public final int windupTicks;
    public final int recoverTicks;
    public final double aggression;
    public final boolean autoHit;
    public final boolean shieldEnabled;

    private BotTuning(Builder b) {
        this.approachDistance = b.approachDistance;
        this.windupTicks = b.windupTicks;
        this.recoverTicks = b.recoverTicks;
        this.aggression = b.aggression;
        this.autoHit = b.autoHit;
        this.shieldEnabled = b.shieldEnabled;
    }

    public static Builder fromTechnique(Technique t) {
        Builder b = new Builder();
        b.approachDistance = 2.5;
        b.windupTicks = Math.max(5, t.getCooldownTicks() / 2);
        b.recoverTicks = 10;
        b.aggression = 0.5;
        b.autoHit = false;
        b.shieldEnabled = true;

        // Technique-specific tuning
        String type = t.getType();
        if (type != null) {
            if (type.equalsIgnoreCase("Damage")) b.aggression = 0.7;
            if (type.equalsIgnoreCase("Stun")) b.aggression = 0.5;
            if (type.equalsIgnoreCase("Knockaway")) b.approachDistance = 3.0;
            if (type.equalsIgnoreCase("Escape")) b.aggression = 0.3;
            if (type.equalsIgnoreCase("Spacing")) b.approachDistance = 2.0;
        }
        return b;
    }

    public static class Builder {
        public double approachDistance = 2.5;
        public int windupTicks = 10;
        public int recoverTicks = 10;
        public double aggression = 0.5;
        public boolean autoHit = false;
        public boolean shieldEnabled = true;

        public BotTuning build() { return new BotTuning(this); }
    }
}