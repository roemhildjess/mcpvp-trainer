package com.example.pvpmod.server.stats;

import com.example.pvpmod.technique.Technique;
import com.example.pvpmod.technique.TechniqueRegistry;

import java.io.*;
import java.util.*;

/**
 * Persists training statistics per technique: attempts, successes, best/worst times.
 * Stored as a simple key-value file that is flushed periodically.
 */
public class StatsStore {

    private static final StatsStore INSTANCE = new StatsStore();
    private final Map<String, TechniqueStats> stats = new HashMap<>();

    private StatsStore() {}

    public static StatsStore get() {
        return INSTANCE;
    }

    public TechniqueStats getStats(String mode, String techniqueId) {
        String key = mode + ":" + techniqueId;
        return stats.computeIfAbsent(key, k -> new TechniqueStats(mode, techniqueId));
    }

    /**
     * Record a training attempt. The technique registry holds live metrics;
     * this store persists them to disk for durability.
     */
    public void recordAttempt(String mode, String techniqueId, boolean success, long durationMs) {
        TechniqueStats ts = getStats(mode, techniqueId);
        ts.totalAttempts++;
        if (success) ts.successfulAttempts++;
        if (durationMs > 0) {
            if (durationMs < ts.bestTimeMs) ts.bestTimeMs = durationMs;
            if (durationMs > ts.worstTimeMs) ts.worstTimeMs = durationMs;
        }
        Technique technique = TechniqueRegistry.getTechniqueById(mode, techniqueId);
        if (technique != null) {
            technique.recordAttempt(durationMs, success);
        }
    }

    public List<TechniqueStats> getAllStats() {
        return new ArrayList<>(stats.values());
    }

    public TechniqueStats getStatsSafe(String mode, String techniqueId) {
        return stats.get(mode + ":" + techniqueId);
    }

    // Persist stats to a file
    public void save(File file) {
        try (PrintWriter pw = new PrintWriter(file)) {
            for (TechniqueStats ts : stats.values()) {
                pw.println(ts.mode + "|" + ts.techniqueId + "|" + ts.totalAttempts + "|" + ts.successfulAttempts + "|" + ts.bestTimeMs + "|" + ts.worstTimeMs);
            }
        } catch (IOException e) {
            System.err.println("Failed to save stats: " + e.getMessage());
        }
    }

    public void load(File file) {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;
                String mode = parts[0];
                String techniqueId = parts[1];
                int total = Integer.parseInt(parts[2]);
                int successful = Integer.parseInt(parts[3]);
                long best = Long.parseLong(parts[4]);
                long worst = Long.parseLong(parts[5]);
                TechniqueStats ts = getStats(mode, techniqueId);
                ts.totalAttempts = total;
                ts.successfulAttempts = successful;
                ts.bestTimeMs = best;
                ts.worstTimeMs = worst;
            }
        } catch (IOException e) {
            System.err.println("Failed to load stats: " + e.getMessage());
        }
    }

    /**
     * Aggregate statistics for a single technique.
     */
    public static class TechniqueStats {
        public final String mode;
        public final String techniqueId;
        public int totalAttempts = 0;
        public int successfulAttempts = 0;
        public long bestTimeMs = Long.MAX_VALUE;
        public long worstTimeMs = 0;

        public TechniqueStats(String mode, String techniqueId) {
            this.mode = mode;
            this.techniqueId = techniqueId;
        }

        public double getSuccessRate() {
            if (totalAttempts == 0) return 0.0;
            return (double) successfulAttempts / totalAttempts * 100.0;
        }
    }
}