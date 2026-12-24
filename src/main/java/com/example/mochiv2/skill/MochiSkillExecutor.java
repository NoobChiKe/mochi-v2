package com.example.mochiv2.skill;

import com.example.mochiv2.MochiV2Mod;
import com.example.mochiv2.network.SkillPayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MochiSkillExecutor {
    private static final Map<String, Long> COOLDOWNS_MS = Map.of(
        "M1", 450L,
        "Z", 6000L,
        "X", 11000L,
        "C", 15000L,
        "V", 18000L,
        "F", 7000L
    );

    private static final Map<UUID, Map<String, Long>> PLAYER_CD = new ConcurrentHashMap<>();

    public static void execute(ServerPlayerEntity player, String skillId) {
        if (!player.getMainHandStack().isOf(MochiV2Mod.MOCHI_V2_FRUIT)
            && !player.getOffHandStack().isOf(MochiV2Mod.MOCHI_V2_FRUIT)) {
            return;
        }

        long now = System.currentTimeMillis();
        Map<String, Long> map = PLAYER_CD.computeIfAbsent(player.getUuid(), k -> new ConcurrentHashMap<>());
        long readyAt = map.getOrDefault(skillId, 0L);
        if (now < readyAt) {
            double left = (readyAt - now) / 1000.0;
            player.sendMessage(Text.literal(String.format("§d[Mochi V2] %s hồi sau %.1fs", skillId, left)), true);
            syncCooldowns(player);
            return;
        }
        map.put(skillId, now + COOLDOWNS_MS.getOrDefault(skillId, 3000L));
        syncCooldowns(player);

        ServerWorld world = (ServerWorld) player.getEntityWorld();
        Vec3d look = player.getRotationVec(1.0F).normalize();

        switch (skillId) {
            case "M1" -> runM1(world, player, look);
            case "Z"  -> runMissileJab(world, player, look);
            case "X"  -> runPastryRiver(world, player, look);
            case "C"  -> runPiercingClothesline(world, player, look);
            case "V"  -> runDoughFistFusillade(world, player, look);
            case "F"  -> runScorchingDonut(world, player, look);
            default -> {}
        }
    }

    public static void syncCooldowns(ServerPlayerEntity player) {
        long now = System.currentTimeMillis();
        Map<String, Long> map = PLAYER_CD.computeIfAbsent(player.getUuid(), k -> new ConcurrentHashMap<>());
        ServerPlayNetworking.send(player, new SkillPayloads.CooldownSyncPayload(
            Math.max(0L, map.getOrDefault("Z", 0L) - now), COOLDOWNS_MS.getOrDefault("Z", 0L),
            Math.max(0L, map.getOrDefault("X", 0L) - now), COOLDOWNS_MS.getOrDefault("X", 0L),
            Math.max(0L, map.getOrDefault("C", 0L) - now), COOLDOWNS_MS.getOrDefault("C", 0L),
            Math.max(0L, map.getOrDefault("V", 0L) - now), COOLDOWNS_MS.getOrDefault("V", 0L),
            Math.max(0L, map.getOrDefault("F", 0L) - now), COOLDOWNS_MS.getOrDefault("F", 0L)
        ));
    }

    private static void runM1(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 1.0F, 1.2F);
        Vec3d center = player.getEyePos().add(look.multiply(2.8));
        damageArea(world, player, center, 2.2, 6.0F, look.multiply(0.7).add(0, 0.25, 0), 10);
        world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 12, 0.4, 0.3, 0.4, 0.04);
    }

    private static void runMissileJab(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.1F, 1.3F);
        Vec3d impact = player.getEyePos().add(look.multiply(12.0));
        for (int i = 1; i <= 12; i++) {
            Vec3d p = player.getEyePos().add(look.multiply(i));
            world.spawnParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 4, 0.15, 0.15, 0.15, 0.02);
        }
        damageArea(world, player, impact, 4.2, 14.0F, look.multiply(1.1).add(0, 0.5, 0), 20);
        world.spawnParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 2, 0.3, 0.3, 0.3, 0.0);
        player.addVelocity(look.multiply(-0.65));
        player.velocityModified = true;
    }

    private static void runPastryRiver(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        boolean airborne = !player.isOnGround();
        Vec3d targetPos = player.getEntityPos().add(look.multiply(5.5));
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.8F, 0.8F);

        for (double y = 0; y <= 4.5; y += 0.5) {
            world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, targetPos.x, targetPos.y + y, targetPos.z, 5, 0.4, 0.1, 0.4, 0.01);
        }
        Vec3d slam = airborne ? new Vec3d(0, -1.6, 0) : new Vec3d(0, -0.9, 0);
        damageArea(world, player, targetPos.add(0, 1.2, 0), 3.8, airborne ? 16.0F : 13.0F, slam, 35);
    }

    private static void runPiercingClothesline(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2F, 0.7F);
        player.addVelocity(look.multiply(1.8).add(0, 0.25, 0));
        player.velocityModified = true;
        Vec3d mid = player.getEntityPos().add(look.multiply(3.5));
        damageArea(world, player, mid, 3.6, 12.0F, new Vec3d(0, 0.45, 0), 40);
        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, mid.x, mid.y + 1.0, mid.z, 8, 1.2, 0.5, 1.2, 0.05);
    }

    private static void runDoughFistFusillade(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.7F, 1.5F);
        Vec3d zone = player.getEyePos().add(look.multiply(7.0));
        for (int wave = 0; wave < 4; wave++) {
            Vec3d offset = zone.add((wave - 1.5) * 1.1, 0, 0);
            damageArea(world, player, offset, 3.4, 4.5F, Vec3d.ZERO, 25);
            world.spawnParticles(ParticleTypes.END_ROD, offset.x, offset.y, offset.z, 10, 0.6, 0.6, 0.6, 0.05);
        }
    }

    private static void runScorchingDonut(ServerWorld world, ServerPlayerEntity player, Vec3d look) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_2, SoundCategory.PLAYERS, 1.0F, 1.1F);
        player.addVelocity(look.multiply(2.1).add(0, 0.35, 0));
        player.velocityModified = true;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 100, 0, false, false));
        damageArea(world, player, player.getEntityPos().add(0, 1.0, 0), 3.2, 8.0F, look.multiply(0.8), 15);
        world.spawnParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 0.5, player.getZ(), 14, 0.5, 0.2, 0.5, 0.05);
    }

    private static void damageArea(ServerWorld world, ServerPlayerEntity attacker, Vec3d center,
                                   double radius, float amount, Vec3d knockback, int stunTicks) {
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        List<LivingEntity> targets = world.getEntitiesByClass(
            LivingEntity.class, box, e -> e != attacker && e.isAlive()
        );
        for (LivingEntity target : targets) {
            target.damage(world, world.getDamageSources().playerAttack(attacker), amount);
            target.addVelocity(knockback);
            target.velocityModified = true;
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, stunTicks, 6, false, false));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, stunTicks, 1, false, false));
        }
    }
}
