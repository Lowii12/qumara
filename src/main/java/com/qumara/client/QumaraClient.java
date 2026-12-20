package com.qumara.client;

import com.qumara.QumaraMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class QumaraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(QumaraMod.QUMARA, QumaraRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            QumaraBossBarHud.updateBoss(client);
            QumaraMusic.tick(client);
        });
        HudRenderCallback.EVENT.register(QumaraBossBarHud::render);
    }
}
