package es.quiros.ficcion.block;

import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.item.SubstanceMixing;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.entity.effect.StatusEffects;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Recetas autoritativas del servidor para las estaciones de Drugcraft. */
public final class StationRecipeRegistry {
    private static final List<StationRecipe> RECIPES = new ArrayList<>();
    private static boolean registered;

    private StationRecipeRegistry() { }

    private static StationRecipe.Requirement item(Item item, int count) {
        return new StationRecipe.Requirement(Ingredient.ofItems(item), count);
    }
    private static StationRecipe.Requirement ingredients(int count, Item... items) {
        return new StationRecipe.Requirement(Ingredient.ofItems(items), count);
    }
    private static void add(String id, StationKind station, int ticks, Function<List<ItemStack>, StationRecipe.Result> out,
                            StationRecipe.Requirement... requirements) {
        RECIPES.add(new StationRecipe(id, station, List.of(requirements), ticks, out));
    }
    private static StationRecipe.Result result(Item item) { return new StationRecipe.Result(new ItemStack(item), ItemStack.EMPTY); }
    private static StationRecipe.Result result(Item item, Item byproduct) {
        return new StationRecipe.Result(new ItemStack(item), new ItemStack(byproduct));
    }

    public static void registerDefaults() {
        if (registered) return;
        registered = true;
        var allFlowers = ingredients(1, Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM,
                Items.AZURE_BLUET, Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP,
                Items.PINK_TULIP, Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY,
                Items.TORCHFLOWER, Items.WITHER_ROSE, Items.SUNFLOWER, Items.LILAC, Items.ROSE_BUSH, Items.PEONY);
        add("mystic_elixir", StationKind.MORTAR, 160,
                in -> result(DrugcraftContent.ELIXIR_MYSTICO, Items.BUCKET),
                item(Items.WATER_BUCKET, 1), item(DrugcraftContent.MYSTIC_FLOWER_ITEM, 1));
        add("mixing_powder", StationKind.MORTAR, 120,
                in -> result(DrugcraftContent.STIMULANT_POWDER), item(Items.SUGAR, 1), allFlowers);

        add("banana_candy", StationKind.PASTRY_OVEN, 160, in -> result(DrugcraftContent.BANANA_CANDY),
                item(Items.SUGAR, 1), item(DrugcraftContent.BANANA, 1));
        add("pepper_candy", StationKind.PASTRY_OVEN, 160, in -> result(DrugcraftContent.PEPPER_CANDY),
                item(Items.SUGAR, 1), item(DrugcraftContent.HOT_PEPPER, 1));
        add("broccoli_candy", StationKind.PASTRY_OVEN, 160, in -> result(DrugcraftContent.BROCCOLI_CANDY),
                item(Items.SUGAR, 1), item(DrugcraftContent.BROCCOLI, 1));

        add("radioactive_acid", StationKind.LABORATORY, 200,
                in -> result(DrugcraftContent.RADIOACTIVE_ACID, Items.GLASS_BOTTLE),
                item(DrugcraftContent.RADIOACTIVE_LIQUID_BOTTLE, 1));

        add("mushroom_joint", StationKind.JOINT_TABLE, 100,
                in -> result(DrugcraftContent.MUSHROOM_JOINT), item(DrugcraftContent.MAGIC_MUSHROOM, 1));
        add("kryptohuan_joint", StationKind.JOINT_TABLE, 140,
                in -> result(DrugcraftContent.KRYPTO_JOINT), item(DrugcraftContent.RADIOACTIVE_LETTUCE, 1));

        add("reincarnation_meat", StationKind.DNA_TABLE, 240, in -> result(DrugcraftContent.REINCARNATION_MEAT),
                item(Items.MUTTON, 1), item(Items.BEEF, 1), item(Items.PORKCHOP, 1), item(Items.EGG, 1));

        add("mutant_dragonfruit", StationKind.AGRICULTURAL_TABLE, 160,
                in -> result(DrugcraftContent.MUTANT_DRAGON_FRUIT),
                item(DrugcraftContent.DRAGONFRUIT, 1), item(DrugcraftContent.HORSE_MILK, 1));

        registerAdvancedModifiers();
    }

    private static void registerAdvancedModifiers() {
        Item[] products = {DrugcraftContent.ELIXIR_MYSTICO, DrugcraftContent.BANANA_CANDY,
                DrugcraftContent.PEPPER_CANDY, DrugcraftContent.BROCCOLI_CANDY,
                DrugcraftContent.RADIOACTIVE_ACID, DrugcraftContent.KRYPTO_JOINT,
                DrugcraftContent.MUSHROOM_JOINT, DrugcraftContent.STIMULANT_POWDER};
        for (Item product : products) {
            String id = net.minecraft.registry.Registries.ITEM.getId(product).getPath();
            add("night_vision_" + id, StationKind.ADVANCED_MIXER, 120,
                    in -> modify(in.get(0), stack -> SubstanceMixing.addEffect(stack, StatusEffects.NIGHT_VISION, 6000, 0, false)),
                    item(product, 1), item(DrugcraftContent.RADIOACTIVE_CRYSTAL, 1));
            add("clean_" + id, StationKind.ADVANCED_MIXER, 100,
                    in -> modify(in.get(0), SubstanceMixing::setCleanSideEffects),
                    item(product, 1), item(DrugcraftContent.HORSE_MILK, 1));
            add("spicy_" + id, StationKind.ADVANCED_MIXER, 100,
                    in -> modify(in.get(0), SubstanceMixing::setSpicyEnd),
                    item(product, 1), item(DrugcraftContent.SPICY_POWDER, 1));
            add("morph_" + id, StationKind.ADVANCED_MIXER, 140,
                    in -> modify(in.get(0), SubstanceMixing::setMorph),
                    item(product, 1), item(DrugcraftContent.REINCARNATION_MEAT, 1));
        }
    }

    private static StationRecipe.Result modify(ItemStack source, java.util.function.Consumer<ItemStack> change) {
        ItemStack output = source.copy();
        output.setCount(1);
        change.accept(output);
        return new StationRecipe.Result(output, ItemStack.EMPTY);
    }

    public static StationRecipe find(StationKind kind, net.minecraft.inventory.Inventory inventory) {
        for (StationRecipe recipe : RECIPES) if (recipe.station() == kind && recipe.matches(inventory)) return recipe;
        return null;
    }

    public static boolean accepts(StationKind kind, int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (StationRecipe recipe : RECIPES) {
            if (recipe.station() == kind && recipe.accepts(slot, stack)) return true;
        }
        return false;
    }

    public static List<StationRecipe> forStation(StationKind kind) {
        return RECIPES.stream().filter(recipe -> recipe.station() == kind).toList();
    }
}
