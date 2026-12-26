package com.example.pvpmod.network;

import com.example.pvpmod.PvpMod;
import com.example.pvpmod.technique.TechniqueRegistry;
import com.example.pvpmod.server.TrainingManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Custom packets for client-server communication.
 */
public class PvpPackets {

    public static final ResourceLocation START_TRAINING =
            new ResourceLocation(PvpMod.MOD_ID, "start_training");
    public static final ResourceLocation STOP_TRAINING =
            new ResourceLocation(PvpMod.MOD_ID, "stop_training");
    public static final ResourceLocation TRAINING_RESULT =
            new ResourceLocation(PvpMod.MOD_ID, "training_result");

    /**
     * Client sends: mode + techniqueId to start a training session.
     */
    public static class StartTrainingC2S {
        public final String mode;
        public final String techniqueId;

        public StartTrainingC2S(String mode, String techniqueId) {
            this.mode = mode;
            this.techniqueId = techniqueId;
        }

        public static void encode(StartTrainingC2S pkt, FriendlyByteBuf buf) {
            buf.writeUtf(pkt.mode);
            buf.writeUtf(pkt.techniqueId);
        }

        public static StartTrainingC2S decode(FriendlyByteBuf buf) {
            return new StartTrainingC2S(buf.readUtf(), buf.readUtf());
        }

        public static void handle(StartTrainingC2S pkt, net.minecraft.server.level.ServerPlayer player) {
            if (!TechniqueRegistry.contains(pkt.mode, pkt.techniqueId)) {
                System.out.println("[PvP] Unknown technique: " + pkt.mode + ":" + pkt.techniqueId);
                return;
            }
            TrainingManager.get().startSession(player.getUUID().toString(), pkt.mode, pkt.techniqueId);
            System.out.println("[PvP] Training started: " + pkt.mode + " / " + pkt.techniqueId);
        }
    }

    /**
     * Server sends: success + duration for a completed attempt.
     */
    public static class TrainingResultS2C {
        public final String mode;
        public final String techniqueId;
        public final boolean success;
        public final long durationMs;

        public TrainingResultS2C(String mode, String techniqueId, boolean success, long durationMs) {
            this.mode = mode;
            this.techniqueId = techniqueId;
            this.success = success;
            this.durationMs = durationMs;
        }

        public static void encode(TrainingResultS2C pkt, FriendlyByteBuf buf) {
            buf.writeUtf(pkt.mode);
            buf.writeUtf(pkt.techniqueId);
            buf.writeBoolean(pkt.success);
            buf.writeLong(pkt.durationMs);
        }

        public static TrainingResultS2C decode(FriendlyByteBuf buf) {
            return new TrainingResultS2C(buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readLong());
        }

        public static void handle(TrainingResultS2C pkt, net.minecraft.client.Minecraft client) {
            // Client-side: update stats UI
            System.out.println("[PvP] Result: " + pkt.mode + "/" + pkt.techniqueId
                    + " success=" + pkt.success + " time=" + pkt.durationMs + "ms");
        }
    }
}