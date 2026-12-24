package com.example.mochiv2.network;

import com.example.mochiv2.MochiV2Mod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class SkillPayloads {
    public record UseSkillPayload(String skillId) implements CustomPayload {
        public static final Id<UseSkillPayload> ID =
            new Id<>(Identifier.of(MochiV2Mod.MOD_ID, "use_skill"));

        public static final PacketCodec<RegistryByteBuf, UseSkillPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, UseSkillPayload::skillId, UseSkillPayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record CooldownSyncPayload(
        long zRemainingMs, long zTotalMs,
        long xRemainingMs, long xTotalMs,
        long cRemainingMs, long cTotalMs,
        long vRemainingMs, long vTotalMs,
        long fRemainingMs, long fTotalMs
    ) implements CustomPayload {
        public static final Id<CooldownSyncPayload> ID =
            new Id<>(Identifier.of(MochiV2Mod.MOD_ID, "cooldown_sync"));

        public static final PacketCodec<RegistryByteBuf, CooldownSyncPayload> CODEC =
            PacketCodec.tuple(
                PacketCodecs.VAR_LONG, CooldownSyncPayload::zRemainingMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::zTotalMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::xRemainingMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::xTotalMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::cRemainingMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::cTotalMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::vRemainingMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::vTotalMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::fRemainingMs,
                PacketCodecs.VAR_LONG, CooldownSyncPayload::fTotalMs,
                CooldownSyncPayload::new
            );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
