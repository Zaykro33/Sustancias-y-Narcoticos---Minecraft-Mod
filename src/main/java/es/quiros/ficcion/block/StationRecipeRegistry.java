package es.quiros.ficcion.block;

import net.minecraft.inventory.Inventory;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;

/** Puente entre los procesadores de estación y las recetas JSON del RecipeManager de Minecraft. */
public final class StationRecipeRegistry {
    public static final RecipeType<StationRecipe> TYPE = RecipeType.register("ficcion:station_processing");
    public static final RecipeSerializer<StationRecipe> SERIALIZER = RecipeSerializer.register(
            "ficcion:station_processing", new StationRecipe.Serializer());

    private StationRecipeRegistry() { }

    /** Fuerza la inicialización del tipo y serializador antes de cargar datapacks y recetas. */
    public static void register() { }

    public static StationRecipe find(World world, StationKind kind, Inventory inventory) {
        if (world == null) return null;
        return world.getRecipeManager().listAllOfType(TYPE).stream()
                .filter(recipe -> recipe.station() == kind && recipe.matches(inventory, world))
                .findFirst().orElse(null);
    }

    public static boolean accepts(World world, StationKind kind, int slot, ItemStack stack) {
        if (world == null || stack.isEmpty()) return false;
        return world.getRecipeManager().listAllOfType(TYPE).stream()
                .anyMatch(recipe -> recipe.station() == kind && recipe.accepts(slot, stack));
    }
}
