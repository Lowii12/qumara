package com.qumara.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.qumara.QumaraMod;
import com.qumara.entity.QumaraEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Barra de vida propia de Qumara (marco de enredadera con espinas + relleno verde por debajo). */
public final class QumaraBossBarHud {
    private static final ResourceLocation FRAME = QumaraMod.id("textures/gui/qumara_bar_frame.png");
    private static final ResourceLocation FILL  = QumaraMod.id("textures/gui/qumara_bar_fill.png");

    // medidas del PNG recortado (ver textures/gui)
    private static final int FRAME_W = 426, FRAME_H = 121;
    private static final int FILL_X = 107, FILL_Y = 62, FILL_W = 302, FILL_H = 11;
    private static final float SCALE = 0.7f;       // tamano en pantalla
    private static final double RANGE = 96.0;      // a cuantos bloques aparece la barra

    /** Jefe que se esta mostrando ahora (lo busca cada tick). */
    public static QumaraEntity current;
    private static float shownPct = 1f;            // para que la barra baje suave

    public static void updateBoss(Minecraft mc) {
        current = null;
        if (mc.level == null || mc.player == null) return;
        double best = RANGE * RANGE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof QumaraEntity q && !q.isRemoved()) {
                double d = q.distanceToSqr(mc.player);
                if (d < best) { best = d; current = q; }
            }
        }
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        QumaraEntity boss = current;
        if (boss == null || mc.options.hideGui) return;

        float target = Mth.clamp(boss.getHealth() / boss.getMaxHealth(), 0f, 1f);
        shownPct += (target - shownPct) * 0.12f;
        if (Math.abs(target - shownPct) < 0.002f) shownPct = target;

        float w = FRAME_W * SCALE;
        float x = (g.guiWidth() - w) / 2f;
        float y = 6f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(SCALE, SCALE, 1f);

        // 1) relleno (debajo del marco; las enredaderas del marco tapan los bordes)
        int fillPx = Math.round(FILL_W * shownPct);
        if (fillPx > 0) {
            if (target < 0.3f) RenderSystem.setShaderColor(1f, 0.45f, 0.40f, 1f); // poca vida: tono rojizo
            g.blit(FILL, FILL_X, FILL_Y, 0, 0, fillPx, FILL_H, FILL_W, FILL_H);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
        // 2) marco
        g.blit(FRAME, 0, 0, 0, 0, FRAME_W, FRAME_H, FRAME_W, FRAME_H);
        g.pose().popPose();

        // 3) nombre encima del riel
        float railCenterX = x + (FILL_X + FILL_W / 2f) * SCALE;
        float nameY = y + (FILL_Y - 12) * SCALE;
        g.drawCenteredString(mc.font, boss.getDisplayName(), Math.round(railCenterX), Math.round(nameY), 0xFFFFFF);

        RenderSystem.disableBlend();
    }

    private QumaraBossBarHud() {}
}
