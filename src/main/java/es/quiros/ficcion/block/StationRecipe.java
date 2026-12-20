package es.quiros.ficcion.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import es.quiros.ficcion.DrugcraftContent;
import es.quiros.ficcion.item.SubstanceMixing;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Una receta de estación almacenada en data/ficcion/recipes y cargada por el RecipeManager de Minecraft. */
public final class StationRecipe implements Recipe<Inventory> {
    public record Requirement(Ingredient ingredient, int count) {
        public Requirement {
            if (ingredient == null || ingredient.isEmpty() || count < 1) {
                throw new IllegalArgumentException("Ingrediente de estación vacío o cantidad no positiva");
            }
        }

        public boolean matches(ItemStack stack) {
            return !stack.isEmpty() && ingredient.test(stack) && stack.getCount() >= count;
        }

        public boolean accepts(ItemStack stack) {
            return !stack.isEmpty() && ingredient.test(stack);
        }
    }

    public record Result(ItemStack output, ItemStack byproduct) {
        public Result {
            output = output == null ? ItemStack.EMPTY : output;
            byproduct = byproduct == null ? ItemStack.EMPTY : byproduct;
        }
    }

    private enum Modifier {
        NONE("none"), NIGHT_VISION("night_vision"), CLEAN_SIDE_EFFECTS("clean_side_effects"),
        SPICY_END("spicy_end"), MORPH("morph");

        private final String id;
        Modifier(String id) { this.id = id; }

        private static Modifier fromId(String id) {
            for (Modifier modifier : values()) {
                if (modifier.id.equals(id)) return modifier;
            }
            throw new JsonSyntaxException("Modificador de receta de estación desconocido: " + id);
        }

        private void apply(ItemStack stack) {
            switch (this) {
                case NIGHT_VISION -> SubstanceMixing.addEffect(stack, StatusEffects.NIGHT_VISION, 6000, 0, false);
                case CLEAN_SIDE_EFFECTS -> SubstanceMixing.setCleanSideEffects(stack);
                case SPICY_END -> SubstanceMixing.setSpicyEnd(stack);
                case MORPH -> SubstanceMixing.setMorph(stack);
                case NONE -> { }
            }
        }
    }

    private final Identifier id;
    private final StationKind station;
    private final List<Requirement> requirements;
    private final int ticks;
    private final ItemStack output;
    private final ItemStack byproduct;
    private final int copyInput;
    private final Modifier modifier;

    private StationRecipe(Identifier id, StationKind station, List<Requirement> requirements, int ticks,
                          ItemStack output, ItemStack byproduct, int copyInput, Modifier modifier) {
        if (requirements.isEmpty() || requirements.size() > station.inputSlots()) {
            throw new IllegalArgumentException("Cantidad de ingredientes no válida para " + station.id());
        }
        if (ticks < 1) throw new IllegalArgumentException("El tiempo de receta debe ser positivo");
        if (copyInput < -1 || copyInput >= requirements.size()) {
            throw new IllegalArgumentException("copy_input no apunta a una ranura de ingrediente");
        }
        if (copyInput >= 0 && output != null && !output.isEmpty()) {
            throw new IllegalArgumentException("Una receta no puede definir result y copy_input a la vez");
        }
        if (copyInput < 0 && (output == null || output.isEmpty())) {
            throw new IllegalArgumentException("La receta debe definir result.item o result.copy_input");
        }
        this.id = id;
        this.station = station;
        this.requirements = List.copyOf(requirements);
        this.ticks = ticks;
        this.output = output == null ? ItemStack.EMPTY : output.copy();
        this.byproduct = byproduct == null ? ItemStack.EMPTY : byproduct.copy();
        this.copyInput = copyInput;
        this.modifier = modifier;
    }

    public StationKind station() { return station; }
    public List<Requirement> requirements() { return requirements; }
    public int ticks() { return ticks; }

    public Result createResult(List<ItemStack> inputs) {
        ItemStack result;
        if (copyInput >= 0) {
            if (copyInput >= inputs.size() || inputs.get(copyInput).isEmpty()) return new Result(ItemStack.EMPTY, ItemStack.EMPTY);
            result = inputs.get(copyInput).copy();
            result.setCount(1);
            modifier.apply(result);
        } else {
            result = output.copy();
        }
        return new Result(result, byproduct.copy());
    }

    public List<ItemStack> inputCopies(Inventory inventory) {
        List<ItemStack> copies = new ArrayList<>(requirements.size());
        for (int slot = 0; slot < requirements.size(); slot++) copies.add(inventory.getStack(slot).copy());
        return List.copyOf(copies);
    }

    public boolean matches(Inventory inventory) {
        if (station.inputSlots() > inventory.size()) return false;
        for (int slot = 0; slot < station.inputSlots(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (slot < requirements.size()) {
                if (!requirements.get(slot).matches(stack)) return false;
            } else if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return matches(inventory);
    }

    public boolean accepts(int slot, ItemStack stack) {
        return slot >= 0 && slot < requirements.size() && requirements.get(slot).accepts(stack);
    }

    @Override
    public ItemStack craft(Inventory inventory, DynamicRegistryManager registries) {
        return createResult(inputCopies(inventory)).output().copy();
    }

    @Override
    public boolean fits(int width, int height) {
        return requirements.size() <= station.inputSlots();
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager registries) {
        return output.copy();
    }

    @Override public Identifier getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return StationRecipeRegistry.SERIALIZER; }
    @Override public RecipeType<?> getType() { return StationRecipeRegistry.TYPE; }

    public static final class Serializer implements RecipeSerializer<StationRecipe> {
        @Override
        public StationRecipe read(Identifier id, JsonObject json) {
            try {
                StationKind station = StationKind.fromId(JsonHelper.getString(json, "station"));
                int ticks = JsonHelper.getInt(json, "time_ticks");
                JsonArray ingredientsJson = JsonHelper.getArray(json, "ingredients");
                List<Requirement> requirements = new ArrayList<>();
                for (JsonElement element : ingredientsJson) {
                    JsonObject ingredientObject = element.getAsJsonObject();
                    JsonElement ingredientJson = ingredientObject.get("ingredient");
                    if (ingredientJson == null) throw new JsonSyntaxException("Falta ingredients[].ingredient");
                    Ingredient ingredient = Ingredient.fromJson(ingredientJson);
                    int count = JsonHelper.getInt(ingredientObject, "count", 1);
                    requirements.add(new Requirement(ingredient, count));
                }

                JsonObject resultJson = JsonHelper.getObject(json, "result");
                int copyInput = JsonHelper.getInt(resultJson, "copy_input", -1);
                Modifier modifier = Modifier.fromId(JsonHelper.getString(resultJson, "modifier", "none"));
                ItemStack result = copyInput >= 0 ? ItemStack.EMPTY : readStack(resultJson);
                ItemStack byproduct = json.has("byproduct") ? readStack(JsonHelper.getObject(json, "byproduct")) : ItemStack.EMPTY;
                return new StationRecipe(id, station, requirements, ticks, result, byproduct, copyInput, modifier);
            } catch (JsonSyntaxException exception) {
                throw exception;
            } catch (RuntimeException exception) {
                throw new JsonSyntaxException("Receta de estación inválida " + id + ": " + exception.getMessage(), exception);
            }
        }

        private static ItemStack readStack(JsonObject json) {
            Identifier itemId = new Identifier(JsonHelper.getString(json, "item"));
            Item item = Registries.ITEM.get(itemId);
            if (item == Items.AIR) throw new JsonSyntaxException("Objeto desconocido en receta: " + itemId);
            int count = JsonHelper.getInt(json, "count", 1);
            if (count < 1 || count > item.getMaxCount()) throw new JsonSyntaxException("Cantidad no válida para " + itemId);
            return new ItemStack(item, count);
        }

        @Override
        public StationRecipe read(Identifier id, PacketByteBuf buf) {
            StationKind station = StationKind.fromId(buf.readString(128));
            int ticks = buf.readVarInt();
            int ingredientCount = buf.readVarInt();
            if (ingredientCount < 1 || ingredientCount > station.inputSlots()) {
                throw new IllegalArgumentException("Cantidad de ingredientes de estación no válida en paquete");
            }
            List<Requirement> requirements = new ArrayList<>(ingredientCount);
            for (int i = 0; i < ingredientCount; i++) {
                requirements.add(new Requirement(Ingredient.fromPacket(buf), buf.readVarInt()));
            }
            ItemStack output = buf.readItemStack();
            ItemStack byproduct = buf.readItemStack();
            int copyInput = buf.readVarInt();
            Modifier modifier = Modifier.fromId(buf.readString(128));
            return new StationRecipe(id, station, requirements, ticks, output, byproduct, copyInput, modifier);
        }

        @Override
        public void write(PacketByteBuf buf, StationRecipe recipe) {
            buf.writeString(recipe.station.id());
            buf.writeVarInt(recipe.ticks);
            buf.writeVarInt(recipe.requirements.size());
            for (Requirement requirement : recipe.requirements) {
                requirement.ingredient().write(buf);
                buf.writeVarInt(requirement.count());
            }
            buf.writeItemStack(recipe.output);
            buf.writeItemStack(recipe.byproduct);
            buf.writeVarInt(recipe.copyInput);
            buf.writeString(recipe.modifier.id);
        }
    }
}
