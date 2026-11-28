package com.patomob.client;

import com.patomob.PatoMob;
import com.patomob.entity.DuckEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class DuckRenderer extends MobEntityRenderer<DuckEntity, DuckModel> {
    private static final Identifier TEXTURE =
            Identifier.of(PatoMob.MOD_ID, "textures/entity/duck.png");

    public DuckRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new DuckModel(ctx.getPart(PatoMobClient.DUCK_LAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(DuckEntity entity) {
        return TEXTURE;
    }
}
