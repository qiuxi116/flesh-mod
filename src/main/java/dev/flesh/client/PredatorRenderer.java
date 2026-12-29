package dev.flesh.client;

import dev.flesh.entity.Predator;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PredatorRenderer extends MobRenderer<Predator, PredatorModel> {

    private static final ResourceLocation TEXTURE =
        ResourceLocation.parse("flesh:textures/entity/predator.png");

    public PredatorRenderer(EntityRendererProvider.Context context) {
        super(context, new PredatorModel(context.bakeLayer(ModModelLayers.PREDATOR)), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(Predator entity) {
        return TEXTURE;
    }
}
