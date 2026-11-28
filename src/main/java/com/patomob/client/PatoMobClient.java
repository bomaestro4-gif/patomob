package com.patomob.client;

import com.patomob.ModEntities;
import com.patomob.PatoMob;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.util.Identifier;

public class PatoMobClient implements ClientModInitializer {
    public static final EntityModelLayer DUCK_LAYER =
            new EntityModelLayer(Identifier.of(PatoMob.MOD_ID, "duck"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(DUCK_LAYER, DuckModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.DUCK, DuckRenderer::new);
    }
}
