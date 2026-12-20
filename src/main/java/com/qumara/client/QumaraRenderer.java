package com.qumara.client;

import com.qumara.QumaraMod;
import com.qumara.entity.QumaraEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Busca: geo/entity/qumara.geo.json, animations/entity/qumara.animation.json, textures/entity/qumara.png */
public class QumaraRenderer extends GeoEntityRenderer<QumaraEntity> {
    public QumaraRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(QumaraMod.id("qumara")));
        this.shadowRadius = 2.5f;
    }
}
