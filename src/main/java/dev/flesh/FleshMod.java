package dev.flesh;

import dev.flesh.entity.Predator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(FleshMod.MODID)
public class FleshMod {
    public static final String MODID = "flesh";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Predator>> PREDATOR =
            ENTITIES.register("predator", () -> EntityType.Builder.of(Predator::new, MobCategory.MONSTER)
                    .sized(1.6F, 1.6F)
                    .clientTrackingRange(32)
                    .build("predator"));

    public FleshMod(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        modEventBus.addListener(FleshMod::registerAttributes);
        LOGGER.info("Flesh mod is loading");
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(PREDATOR.get(), Predator.createAttributes().build());
    }
}
