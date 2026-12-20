package es.quiros.ficcion;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Valores de servidor editables en config/ficcion-drugcraft.properties. */
public final class DrugcraftConfig {
    public static int ELIXIR_IMMORTALITY_TICKS = 200;
    public static int ELIXIR_PENALTY_TICKS = 600;
    public static int CANDY_TICKS = 1200;
    public static int ACID_TRIP_TICKS = 1200;
    public static int ACID_AFTER_TICKS = 6000;
    public static int KRYPTO_TICKS = 2400;
    public static int NUCLEAR_MAX_POWER = 400;
    public static int NUCLEAR_FALLOUT_BLOCK_LIMIT = 128;
    public static int NUCLEAR_FALLOUT_RADIUS = 12;
    public static boolean ENABLE_NUCLEAR_FALLOUT = true;

    private DrugcraftConfig() { }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("ficcion-drugcraft.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (var in = Files.newInputStream(file)) { p.load(in); }
            }
            ELIXIR_IMMORTALITY_TICKS = integer(p, "elixir_immortality_ticks", 200, 20, 12000);
            ELIXIR_PENALTY_TICKS = integer(p, "elixir_penalty_ticks", 600, 20, 24000);
            CANDY_TICKS = integer(p, "candy_effect_ticks", 1200, 20, 24000);
            ACID_TRIP_TICKS = integer(p, "acid_visual_phase_ticks", 1200, 20, 12000);
            ACID_AFTER_TICKS = integer(p, "acid_after_phase_ticks", 6000, 20, 72000);
            KRYPTO_TICKS = integer(p, "kryptohuan_effect_ticks", 2400, 20, 24000);
            NUCLEAR_MAX_POWER = integer(p, "nuclear_max_explosion_power", 400, 4, 400);
            NUCLEAR_FALLOUT_BLOCK_LIMIT = integer(p, "nuclear_fallout_block_limit", 128, 0, 4096);
            NUCLEAR_FALLOUT_RADIUS = integer(p, "nuclear_fallout_radius", 12, 0, 32);
            ENABLE_NUCLEAR_FALLOUT = Boolean.parseBoolean(p.getProperty("enable_nuclear_fallout", "true"));
            p.setProperty("elixir_immortality_ticks", Integer.toString(ELIXIR_IMMORTALITY_TICKS));
            p.setProperty("elixir_penalty_ticks", Integer.toString(ELIXIR_PENALTY_TICKS));
            p.setProperty("candy_effect_ticks", Integer.toString(CANDY_TICKS));
            p.setProperty("acid_visual_phase_ticks", Integer.toString(ACID_TRIP_TICKS));
            p.setProperty("acid_after_phase_ticks", Integer.toString(ACID_AFTER_TICKS));
            p.setProperty("kryptohuan_effect_ticks", Integer.toString(KRYPTO_TICKS));
            p.setProperty("nuclear_max_explosion_power", Integer.toString(NUCLEAR_MAX_POWER));
            p.setProperty("nuclear_fallout_block_limit", Integer.toString(NUCLEAR_FALLOUT_BLOCK_LIMIT));
            p.setProperty("nuclear_fallout_radius", Integer.toString(NUCLEAR_FALLOUT_RADIUS));
            p.setProperty("enable_nuclear_fallout", Boolean.toString(ENABLE_NUCLEAR_FALLOUT));
            Files.createDirectories(file.getParent());
            try (var out = Files.newOutputStream(file)) {
                p.store(out, "Drugcraft gameplay durations and server performance limits");
            }
        } catch (IOException exception) {
            FiccionMod.LOGGER.error("No se pudo cargar la configuración de Drugcraft", exception);
        }
    }

    private static int integer(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, Integer.toString(fallback)).trim())));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
