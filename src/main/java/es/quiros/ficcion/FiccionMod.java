package es.quiros.ficcion;

import es.quiros.ficcion.block.ModBlockEntities;
import es.quiros.ficcion.block.ModBlocks;
import es.quiros.ficcion.block.StationRecipeRegistry;
import es.quiros.ficcion.effect.ModEffects;
import es.quiros.ficcion.item.ModItems;
import es.quiros.ficcion.screen.ModScreenHandlers;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FiccionMod implements ModInitializer {
    public static final String MOD_ID = "ficcion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        DrugcraftConfig.load();
        ModEffects.register();
        ModBlocks.register();
        ModItems.register();
        DrugcraftContent.register();
        StationRecipeRegistry.registerDefaults();
        ModBlockEntities.register();
        ModScreenHandlers.register();
        DrugcraftLoot.register();
        DrugcraftWorldGen.register();
        DrugcraftInteractions.register();
        DrugcraftEvents.register();
        LOGGER.info("Drugcraft: contenido, estaciones y sistemas jugables registrados.");
    }
}
