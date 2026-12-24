package com.example.mochiv2;

import com.example.mochiv2.item.MochiFruitItem;
import com.example.mochiv2.network.SkillPayloads;
import com.example.mochiv2.skill.MochiSkillExecutor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class MochiV2Mod implements ModInitializer {
    public static final String MOD_ID = "mochi_v2";

    public static final RegistryKey<Item> MOCHI_KEY =
        RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "mochi_v2_fruit"));

    public static final Item MOCHI_V2_FRUIT = Registry.register(
        Registries.ITEM,
        MOCHI_KEY,
        new MochiFruitItem(new Item.Settings().registryKey(MOCHI_KEY).maxCount(1))
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
            .register(entries -> entries.add(MOCHI_V2_FRUIT));

        PayloadTypeRegistry.playC2S().register(
            SkillPayloads.UseSkillPayload.ID,
            SkillPayloads.UseSkillPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
            SkillPayloads.CooldownSyncPayload.ID,
            SkillPayloads.CooldownSyncPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            SkillPayloads.UseSkillPayload.ID,
            (payload, context) -> context.server().execute(() ->
                MochiSkillExecutor.execute(context.player(), payload.skillId())
            )
        );
    }
}
