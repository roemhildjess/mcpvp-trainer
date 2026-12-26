package com.example.pvpmod.server;

import com.example.pvpmod.technique.Technique;
import com.example.pvpmod.technique.TechniqueRegistry;

import java.util.*;

/**
 * Manages training worlds, arenas, and sessions for the PvP Training Mod.
 * Each mode/technique pair has its own arena with a bot configured for that technique.
 */
public class TrainingManager {

    private static final TrainingManager INSTANCE = new TrainingManager();
    private final Map<String, TrainingArena> arenas = new HashMap<>();
    private final Map<TechniqueArenaKey, TrainingSession> activeSessions = new LinkedHashMap<>();

    private TrainingManager() {}

    public static TrainingManager get() {
        return INSTANCE;
    }

    /**
     * Create or retrieve the arena for a given technique.
     * The arena is pre-configured with the bot tuned for this technique.
     */
    public TrainingArena getOrCreateArena(String mode, String techniqueId) {
        String key = mode + ":" + techniqueId;
        return arenas.computeIfAbsent(key, k -> {
            Technique technique = TechniqueRegistry.getTechniqueById(mode, techniqueId);
            if (technique == null) {
                throw new IllegalArgumentException("Unknown technique: " + k);
            }
            return new TrainingArena(technique);
        });
    }

    /**
     * Start a training session with the player.
     */
    public TrainingSession startSession(String playerId, String mode, String techniqueId) {
        TechniqueArenaKey key = new TechniqueArenaKey(mode, techniqueId);
        if (activeSessions.containsKey(key)) {
            return activeSessions.get(key);
        }
        TrainingArena arena = getOrCreateArena(mode, techniqueId);
        TrainingSession session = new TrainingSession(playerId, techniqueId, arena);
        activeSessions.put(key, session);
        return session;
    }

    /**
     * End a training session and record the result.
     */
    public void endSession(String playerId, String mode, String techniqueId, boolean success, long durationMs) {
        TechniqueArenaKey key = new TechniqueArenaKey(mode, techniqueId);
        TrainingSession session = activeSessions.get(key);
        if (session == null) return;
        session.recordResult(success, durationMs);
        Technique technique = TechniqueRegistry.getTechniqueById(mode, techniqueId);
        if (technique != null) {
            technique.recordAttempt(durationMs, success);
        }
        activeSessions.remove(key);
    }

    public List<TrainingArena> getAllArenas() {
        return new ArrayList<>(arenas.values());
    }

    public Collection<TrainingSession> getActiveSessions() {
        return activeSessions.values();
    }

    public static class TechniqueArenaKey {
        private final String mode;
        private final String techniqueId;

        public TechniqueArenaKey(String mode, String techniqueId) {
            this.mode = mode;
            this.techniqueId = techniqueId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TechniqueArenaKey)) return false;
            TechniqueArenaKey other = (TechniqueArenaKey) o;
            return Objects.equals(mode, other.mode) && Objects.equals(techniqueId, other.techniqueId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(mode, techniqueId);
        }
    }

    /**
     * A training arena configured for a specific technique with a pre-tuned bot.
     */
    public static class TrainingArena {
        private final Technique technique;
        private final String botConfigId;
        private final int arenaSizeBlocks = 25;

        public TrainingArena(Technique technique) {
            this.technique = technique;
            this.botConfigId = technique.getMode() + ":" + technique.getId();
        }

        public Technique getTechnique() { return technique; }
        public String getBotConfigId() { return botConfigId; }
        public int getArenaSizeBlocks() { return arenaSizeBlocks; }
    }

    /**
     * An active training session between a player and the bot.
     */
    public static class TrainingSession {
        private final String playerId;
        private final String techniqueId;
        private final TrainingArena arena;
        private boolean running = true;
        private long startTimeMs = System.currentTimeMillis();

        public TrainingSession(String playerId, String techniqueId, TrainingArena arena) {
            this.playerId = playerId;
            this.techniqueId = techniqueId;
            this.arena = arena;
        }

        public void recordResult(boolean success, long durationMs) {
            this.running = false;
        }

        public boolean isRunning() { return running; }
        public String getPlayerId() { return playerId; }
        public String getTechniqueId() { return techniqueId; }
        public TrainingArena getArena() { return arena; }
        public long getStartTimeMs() { return startTimeMs; }
    }
}