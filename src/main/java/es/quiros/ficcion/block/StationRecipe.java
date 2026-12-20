package es.quiros.ficcion.block;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import java.util.List;
import java.util.function.Function;

public final class StationRecipe {
    public record Requirement(Ingredient ingredient, int count) {
        public boolean matches(ItemStack stack) { return !stack.isEmpty() && ingredient.test(stack) && stack.getCount() >= count; }
        public boolean accepts(ItemStack stack) { return !stack.isEmpty() && ingredient.test(stack); }
    }
    public record Result(ItemStack output, ItemStack byproduct) {
        public Result { output = output == null ? ItemStack.EMPTY : output; byproduct = byproduct == null ? ItemStack.EMPTY : byproduct; }
    }

    private final String id;
    private final StationKind station;
    private final List<Requirement> requirements;
    private final int ticks;
    private final Function<List<ItemStack>, Result> resultFactory;

    public StationRecipe(String id, StationKind station, List<Requirement> requirements, int ticks,
                         Function<List<ItemStack>, Result> resultFactory) {
        this.id = id;
        this.station = station;
        this.requirements = List.copyOf(requirements);
        this.ticks = Math.max(1, ticks);
        this.resultFactory = resultFactory;
    }

    public String id() { return id; }
    public StationKind station() { return station; }
    public List<Requirement> requirements() { return requirements; }
    public int ticks() { return ticks; }
    public Result createResult(List<ItemStack> inputs) { return resultFactory.apply(inputs); }

    public boolean matches(Inventory inventory) {
        if (requirements.size() > 4) return false;
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (slot < requirements.size()) {
                if (!requirements.get(slot).matches(stack)) return false;
            } else if (!stack.isEmpty()) return false;
        }
        return true;
    }

    public boolean accepts(int slot, ItemStack stack) {
        return slot >= 0 && slot < requirements.size() && requirements.get(slot).accepts(stack);
    }

    public List<ItemStack> inputCopies(Inventory inventory) {
        return requirements.stream().map(req -> ItemStack.EMPTY).toList();
    }
}
