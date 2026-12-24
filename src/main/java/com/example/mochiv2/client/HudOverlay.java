package com.example.mochiv2.client;

import com.example.mochiv2.MochiV2Mod;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumMap;
import java.util.Map;

public class HudOverlay implements HudRenderCallback {
    public enum SkillSlot {
        Z, X, C, V, F
    }

    private record CooldownState(long readyAtMs, long totalMs) {
        static final CooldownState EMPTY = new CooldownState(0L, 0L);
    }

    private static final Map<SkillSlot, CooldownState> STATES = new EnumMap<>(SkillSlot.class);
    private static final int SLOT_SIZE = 24;
    private static final int SLOT_GAP = 4;
    private static final int MARGIN_RIGHT = 12;
    private static final int MARGIN_BOTTOM = 16;
    private static final boolean WIPE_FROM_TOP = true;

    static {
        for (SkillSlot slot : SkillSlot.values()) {
            STATES.put(slot, CooldownState.EMPTY);
        }
    }

    public static void syncCooldowns(
        long zRem, long zTot,
        long xRem, long xTot,
        long cRem, long cTot,
        long vRem, long vTot,
        long fRem, long fTot
    ) {
        long now = System.currentTimeMillis();
        STATES.put(SkillSlot.Z, toState(now, zRem, zTot));
        STATES.put(SkillSlot.X, toState(now, xRem, xTot));
        STATES.put(SkillSlot.C, toState(now, cRem, cTot));
        STATES.put(SkillSlot.V, toState(now, vRem, vTot));
        STATES.put(SkillSlot.F, toState(now, fRem, fTot));
    }

    private static CooldownState toState(long now, long remMs, long totalMs) {
        long clampedRem = Math.max(0L, remMs);
        if (clampedRem == 0L) return CooldownState.EMPTY;
        long effectiveTotal = Math.max(clampedRem, totalMs);
        return new CooldownState(now + clampedRem, effectiveTotal);
    }

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        if (!isHoldingMochiFruit(client.player)) return;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        SkillSlot[] slots = SkillSlot.values();
        int totalW = slots.length * SLOT_SIZE + (slots.length - 1) * SLOT_GAP;
        int startX = screenW - MARGIN_RIGHT - totalW;
        int startY = screenH - MARGIN_BOTTOM - SLOT_SIZE;

        TextRenderer textRenderer = client.textRenderer;
        long now = System.currentTimeMillis();

        context.drawTextWithShadow(textRenderer, "MOCHI V2", startX, startY - 11, 0xFFF4A6D7);

        for (int i = 0; i < slots.length; i++) {
            SkillSlot slot = slots[i];
            int x = startX + i * (SLOT_SIZE + SLOT_GAP);
            int y = startY;

            CooldownState state = STATES.getOrDefault(slot, CooldownState.EMPTY);
            long remainingMs = Math.max(0L, state.readyAtMs - now);
            boolean ready = remainingMs == 0L || state.totalMs <= 0L;

            int baseBg = ready ? 0xB83A1C4A : 0xB8241630;
            context.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, baseBg);

            if (!ready) {
                float ratio = Math.min(1.0F, Math.max(0.0F, (float) remainingMs / (float) state.totalMs));
                int innerSize = SLOT_SIZE - 2;
                int overlayH = Math.max(1, Math.round(innerSize * ratio));

                int overlayX = x + 1;
                int overlayY = WIPE_FROM_TOP ? (y + 1) : (y + SLOT_SIZE - 1 - overlayH);

                context.fill(overlayX, overlayY, overlayX + innerSize, overlayY + overlayH, 0xC80C0C14);
                int sweepLineY = WIPE_FROM_TOP ? (overlayY + overlayH - 1) : overlayY;
                context.fill(overlayX, sweepLineY, overlayX + innerSize, sweepLineY + 1, 0xCCFF8ED4);
            }

            int borderColor = ready ? 0xFFFF77C8 : 0xFF5A526B;
            drawBorder(context, x, y, SLOT_SIZE, SLOT_SIZE, borderColor);

            context.drawTextWithShadow(textRenderer, slot.name(), x + 3, y + 3, ready ? 0xFFFFFFFF : 0xFFBFB8CC);

            if (ready) {
                context.drawCenteredTextWithShadow(textRenderer, "OK", x + SLOT_SIZE / 2, y + 13, 0xFF7CFFB2);
            } else {
                String cdText = remainingMs >= 1000L
                    ? String.format("%.0fs", Math.ceil(remainingMs / 1000.0))
                    : String.format("%.1f", remainingMs / 1000.0);
                context.drawCenteredTextWithShadow(textRenderer, cdText, x + SLOT_SIZE / 2, y + 13, 0xFFFFC56B);
            }
        }
    }

    private static boolean isHoldingMochiFruit(PlayerEntity player) {
        return player.getMainHandStack().isOf(MochiV2Mod.MOCHI_V2_FRUIT)
            || player.getOffHandStack().isOf(MochiV2Mod.MOCHI_V2_FRUIT);
    }

    private static void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }
}
