package com.example.pvpmod.network;

import com.example.pvpmod.PvpMod;
import com.example.pvpmod.server.TrainingManager;
import com.example.pvpmod.technique.TechniqueRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

/**
 * Packet identifiers and codecs retained for the existing packet data model.
 *
 * Note: this class does not register Fabric play payload handlers. The current
 * project must migrate to CustomPacketPayload/PayloadTypeRegistry before these
 * packet objects can be sent over a live 26.2 connection.
 */
public final class PvpPackets {
    public static final Identifier START_TRAINING =
            Identifier.fromNamespaceAndPath(PvpMod.MOD_ID, "start_training");
    public static final Identifier STOP_TRAINING =
            Identifier.fromNamespaceAndPath(PvpMod.MOD_ID, "stop_training");
    public static final Identifier TRAINING_RESULT =
            Identifier.fromNamespaceAndPath(PvpMod.MOD_ID, "training_result");

    private PvpPackets() {
    }

    public static class StartTrainingC2S {
        public final String mode;
        public final String techniqueId;

        public StartTrainingC2S(String mode, String techniqueId) {
            this.mode = mode;
            this.techniqueId = techniqueId;
        }

        public static void encode(StartTrainingC2S packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.mode);
            buffer.writeUtf(packet.techniqueId);
        }

        public static StartTrainingC2S decode(FriendlyByteBuf buffer) {
            return new StartTrainingC2S(buffer.readUtf(), buffer.readUtf());
        }

        public static void handle(StartTrainingC2S packet, net.minecraft.server.level.ServerPlayer player) {
            if (!TechniqueRegistry.contains(packet.mode, packet.techniqueId)) {
                System.out.println("[PvP] Unknown technique: " + packet.mode + ":" + packet.techniqueId);
                return;
            }
            TrainingManager.get().startSession(
                    player.getUUID().toString(), packet.mode, packet.techniqueId);
            System.out.println("[PvP] Training started: " + packet.mode + " / " + packet.techniqueId);
        }
    }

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

        public static void encode(TrainingResultS2C packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.mode);
            buffer.writeUtf(packet.techniqueId);
            buffer.writeBoolean(packet.success);
            buffer.writeLong(packet.durationMs);
        }

        public static TrainingResultS2C decode(FriendlyByteBuf buffer) {
            return new TrainingResultS2C(
                    buffer.readUtf(), buffer.readUtf(), buffer.readBoolean(), buffer.readLong());
        }

        public static void handle(TrainingResultS2C packet, net.minecraft.client.Minecraft client) {
            System.out.println("[PvP] Result: " + packet.mode + "/" + packet.techniqueId
                    + " success=" + packet.success + " time=" + packet.durationMs + "ms");
        }
    }
}
