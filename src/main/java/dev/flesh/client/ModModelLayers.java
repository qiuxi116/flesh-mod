package dev.flesh.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ModModelLayers {

    public static final ModelLayerLocation PREDATOR =
            new ModelLayerLocation(ResourceLocation.parse("flesh:predator"), "main");

    private ModModelLayers() {
    }
}
