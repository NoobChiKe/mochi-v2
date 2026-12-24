package com.example.mochiv2;

import com.example.mochiv2.client.HudOverlay;
import com.example.mochiv2.network.SkillPayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MochiV2Client implements ClientModInitializer {
    private static KeyBinding keyZ;
    private static KeyBinding keyX;
    private static KeyBinding keyC;
    private static KeyBinding keyV;
    private static KeyBinding keyF;

    @Override
    public void onInitializeClient() {
        String cat = "category.mochi_v2.skills";
        keyZ = registerKey("key.mochi_v2.z", GLFW.GLFW_KEY_Z, cat);
        keyX = registerKey("key.mochi_v2.x", GLFW.GLFW_KEY_X, cat);
        keyC = registerKey("key.mochi_v2.c", GLFW.GLFW_KEY_C, cat);
        keyV = registerKey("key.mochi_v2.v", GLFW.GLFW_KEY_V, cat);
        keyF = registerKey("key.mochi_v2.f", GLFW.GLFW_KEY_F, cat);

        ClientPlayNetworking.registerGlobalReceiver(
            SkillPayloads.CooldownSyncPayload.ID,
            (payload, context) -> context.client().execute(() ->
                HudOverlay.syncCooldowns(
                    payload.zRemainingMs(), payload.zTotalMs(),
                    payload.xRemainingMs(), payload.xTotalMs(),
                    payload.cRemainingMs(), payload.cTotalMs(),
                    payload.vRemainingMs(), payload.vTotalMs(),
                    payload.fRemainingMs(), payload.fTotalMs()
                )
            )
        );

        HudRenderCallback.EVENT.register(new HudOverlay());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            if (keyZ.wasPressed()) send("Z");
            if (keyX.wasPressed()) send("X");
            if (keyC.wasPressed()) send("C");
            if (keyV.wasPressed()) send("V");
            if (keyF.wasPressed()) send("F");
            if (client.options.attackKey.wasPressed()) send("M1");
        });
    }

    private static KeyBinding registerKey(String id, int key, String category) {
        return KeyBindingHelper.registerKeyBinding(
            new KeyBinding(id, InputUtil.Type.KEYSYM, key, category)
        );
    }

    private static void send(String skillId) {
        ClientPlayNetworking.send(new SkillPayloads.UseSkillPayload(skillId));
    }
}
