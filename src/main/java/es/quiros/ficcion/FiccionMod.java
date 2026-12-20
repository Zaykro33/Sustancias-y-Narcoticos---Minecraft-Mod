package es.quiros.ficcion;

import es.quiros.ficcion.block.ModBlockEntities;
import es.quiros.ficcion.block.ModBlocks;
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
        ModEffects.register();
        ModBlocks.register();
        ModItems.register();
        ModBlockEntities.register();
        ModScreenHandlers.register();
        LOGGER.info("El mod Ficción está listo: objetos y efectos de fantasía registrados.");
    }
}
