package com.example.pvpmod.technique;

/**
 * Represents a single PvP technique with all its properties.
 * This is the data model for techniques that can be trained in the mod.
 */
public class Technique {

    private final String id;
    private final String name;
    private final String mode;
    private final String category;
    private final String type; // Damage, Knockaway, Utility, Stun, etc.
    private final String description;
    private final int cooldownTicks;
    private final int minChargePercent;
    private final int maxChargePercent;
    private final int minRangeBlocks;
    private final int maxRangeBlocks;
    private final String whenUseful;
    private final String whenNotUseful;
    private final String typicalCounters;

    // Training metrics
    private int successfulAttempts = 0;
    private int totalAttempts = 0;
    private long bestTimeMs = 0;
    private long worstTimeMs = Long.MAX_VALUE;

    public Technique(String id, String name, String mode, String category,
                     String type, String description, int cooldownTicks,
                     int minChargePercent, int maxChargePercent,
                     int minRangeBlocks, int maxRangeBlocks,
                     String whenUseful, String whenNotUseful, String typicalCounters) {
        this.id = id;
        this.name = name;
        this.mode = mode;
        this.category = category;
        this.type = type;
        this.description = description;
        this.cooldownTicks = cooldownTicks;
        this.minChargePercent = minChargePercent;
        this.maxChargePercent = maxChargePercent;
        this.minRangeBlocks = minRangeBlocks;
        this.maxRangeBlocks = maxRangeBlocks;
        this.whenUseful = whenUseful;
        this.whenNotUseful = whenNotUseful;
        this.typicalCounters = typicalCounters;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getMode() { return mode; }
    public String getCategory() { return category; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public int getCooldownTicks() { return cooldownTicks; }
    public int getMinChargePercent() { return minChargePercent; }
    public int getMaxChargePercent() { return maxChargePercent; }
    public int getMinRangeBlocks() { return minRangeBlocks; }
    public int getMaxRangeBlocks() { return maxRangeBlocks; }
    public String getWhenUseful() { return whenUseful; }
    public String getWhenNotUseful() { return whenNotUseful; }
    public String getTypicalCounters() { return typicalCounters; }

    // Training metrics
    public int getSuccessfulAttempts() { return successfulAttempts; }
    public int getTotalAttempts() { return totalAttempts; }
    public double getSuccessRate() {
        if (totalAttempts == 0) return 0.0;
        return (double) successfulAttempts / totalAttempts * 100.0;
    }
    public long getBestTimeMs() { return bestTimeMs; }
    public long getWorstTimeMs() { return worstTimeMs; }
    public long getAverageTimeMs() {
        if (totalAttempts == 0) return 0;
        return bestTimeMs / totalAttempts;
    }

    // Increment metrics
    public void recordAttempt(long timeMs, boolean success) {
        totalAttempts++;
        if (success) successfulAttempts++;
        if (timeMs > 0) {
            if (timeMs < bestTimeMs) bestTimeMs = timeMs;
            if (timeMs > worstTimeMs) worstTimeMs = timeMs;
        }
    }

    @Override
    public String toString() {
        return "Technique{" +
               "id='" + id + '\'' +
               ", name='" + name + '\'' +
               ", mode=" + mode +
               ", type=" + type +
               '}';
    }
}