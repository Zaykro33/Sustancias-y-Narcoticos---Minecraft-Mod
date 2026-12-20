package es.quiros.ficcion.screen;

import es.quiros.ficcion.FiccionMod;
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {
    public static final ScreenHandlerType<MachineScreenHandler> CIGARETTE_TABLE =
            ScreenHandlerRegistry.registerExtended(new Identifier(FiccionMod.MOD_ID, "mesa_de_cigarrillos"),
                    (syncId, playerInventory, buf) -> new MachineScreenHandler(syncId, playerInventory, buf, false));
    public static final ScreenHandlerType<MachineScreenHandler> MIXING_TABLE =
            ScreenHandlerRegistry.registerExtended(new Identifier(FiccionMod.MOD_ID, "mesa_de_mezclas"),
                    (syncId, playerInventory, buf) -> new MachineScreenHandler(syncId, playerInventory, buf, true));
    public static final ScreenHandlerType<StationScreenHandler> STATIONS =
            ScreenHandlerRegistry.registerExtended(new Identifier(FiccionMod.MOD_ID, "estaciones_drugcraft"),
                    StationScreenHandler::new);

    private ModScreenHandlers() { }
    public static void register() { FiccionMod.LOGGER.info("Pantallas de las estaciones registradas"); }
}
