package es.quiros.ficcion.block.entity;

import es.quiros.ficcion.FiccionMod;
import es.quiros.ficcion.block.ModBlockEntities;
import es.quiros.ficcion.block.StationKind;
import es.quiros.ficcion.block.StationRecipe;
import es.quiros.ficcion.block.StationRecipeRegistry;
import es.quiros.ficcion.screen.ModScreenHandlers;
import es.quiros.ficcion.screen.StationScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class StationProcessorBlockEntity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(6, ItemStack.EMPTY);
    private final StationKind kind;
    private int progress;
    private final PropertyDelegate properties = new PropertyDelegate() {
        @Override public int size() { return 2; }
        @Override public int get(int index) {
            StationRecipe recipe = currentRecipe();
            return index == 0 ? progress : recipe == null ? 1 : recipe.ticks();
        }
        @Override public void set(int index, int value) { if (index == 0) progress = Math.max(0, value); }
    };

    public StationProcessorBlockEntity(BlockPos pos, BlockState state, StationKind kind) {
        super(ModBlockEntities.STATIONS, pos, state);
        this.kind = kind;
    }

    public StationKind getKind() { return kind; }
    public int getProgress() { return progress; }
    public PropertyDelegate getPropertyDelegate() { return properties; }

    private StationRecipe currentRecipe() { return StationRecipeRegistry.find(world, kind, this); }

    public static void tick(World world, BlockPos pos, BlockState state, StationProcessorBlockEntity station) {
        if (world.isClient) return;
        StationRecipe recipe = station.currentRecipe();
        if (recipe == null || !station.canFinish(recipe)) {
            if (station.progress != 0) { station.progress = 0; station.markDirty(); }
            return;
        }
        station.progress++;
        if (station.progress >= recipe.ticks()) station.finish(recipe);
        if (station.progress % 5 == 0) station.markDirty();
    }

    private boolean canFinish(StationRecipe recipe) {
        StationRecipe.Result result = recipe.createResult(inputCopies(recipe));
        return fits(4, result.output()) && fits(5, result.byproduct());
    }

    private List<ItemStack> inputCopies(StationRecipe recipe) {
        List<ItemStack> result = new ArrayList<>();
        for (int i = 0; i < recipe.requirements().size(); i++) result.add(inventory.get(i).copy());
        return result;
    }

    private boolean fits(int slot, ItemStack incoming) {
        if (incoming.isEmpty()) return true;
        ItemStack existing = inventory.get(slot);
        return existing.isEmpty() || (ItemStack.canCombine(existing, incoming)
                && existing.getCount() + incoming.getCount() <= Math.min(getMaxCountPerStack(), existing.getMaxCount()));
    }

    private void merge(int slot, ItemStack incoming) {
        if (incoming.isEmpty()) return;
        if (inventory.get(slot).isEmpty()) inventory.set(slot, incoming.copy());
        else inventory.get(slot).increment(incoming.getCount());
    }

    private void finish(StationRecipe recipe) {
        if (currentRecipe() != recipe || !canFinish(recipe)) { progress = 0; return; }
        StationRecipe.Result result = recipe.createResult(inputCopies(recipe));
        for (int i = 0; i < recipe.requirements().size(); i++) {
            inventory.get(i).decrement(recipe.requirements().get(i).count());
            if (inventory.get(i).isEmpty()) inventory.set(i, ItemStack.EMPTY);
        }
        merge(4, result.output());
        merge(5, result.byproduct());
        progress = 0;
        markDirty();
        if (world != null) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 0.7f, 1.0f);
        }
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getStack(int slot) { return inventory.get(slot); }
    @Override public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(inventory, slot, amount);
        if (!result.isEmpty()) markDirty();
        return result;
    }
    @Override public ItemStack removeStack(int slot) {
        ItemStack result = Inventories.removeStack(inventory, slot);
        if (!result.isEmpty()) markDirty();
        return result;
    }
    @Override public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) stack.setCount(getMaxCountPerStack());
        progress = 0;
        markDirty();
    }
    @Override public boolean canPlayerUse(PlayerEntity player) {
        return world != null && world.getBlockEntity(pos) == this
                && player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
    @Override public boolean isValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < 4 && StationRecipeRegistry.accepts(world, kind, slot, stack);
    }
    @Override public void clear() { inventory.clear(); progress = 0; markDirty(); }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putInt("Progress", Math.max(0, progress));
        nbt.putString("Station", kind.id());
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Inventories.readNbt(nbt, inventory);
        progress = Math.max(0, Math.min(72000, nbt.getInt("Progress")));
    }

    @Override public Text getDisplayName() { return Text.translatable(kind.translationKey()); }
    @Override public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new StationScreenHandler(syncId, playerInventory, this);
    }
    @Override public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) { buf.writeBlockPos(pos); }
}
