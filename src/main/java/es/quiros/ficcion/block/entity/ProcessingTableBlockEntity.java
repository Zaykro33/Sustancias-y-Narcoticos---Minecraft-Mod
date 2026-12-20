package es.quiros.ficcion.block.entity;

import es.quiros.ficcion.block.ModBlockEntities;
import es.quiros.ficcion.block.ModBlocks;
import es.quiros.ficcion.block.StationKind;
import es.quiros.ficcion.block.StationRecipe;
import es.quiros.ficcion.block.StationRecipeRegistry;
import es.quiros.ficcion.screen.MachineScreenHandler;
import es.quiros.ficcion.screen.ModScreenHandlers;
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
import net.minecraft.text.Text;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ProcessingTableBlockEntity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(3, ItemStack.EMPTY);
    private final boolean mixing;
    private int progress;
    private final PropertyDelegate properties = new PropertyDelegate() {
        @Override public int size() { return 2; }
        @Override public int get(int index) {
            if (index == 0) return progress;
            StationRecipe recipe = currentRecipe();
            return recipe == null ? 1 : recipe.ticks();
        }
        @Override public void set(int index, int value) {
            if (index == 0) progress = Math.max(0, value);
        }
    };

    public ProcessingTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean mixing) {
        super(type, pos, state);
        this.mixing = mixing;
    }

    public boolean isMixing() { return mixing; }
    public int getProgress() { return progress; }
    public PropertyDelegate getPropertyDelegate() { return properties; }

    private StationKind stationKind() {
        return mixing ? StationKind.MIXING_TABLE : StationKind.CIGARETTE_TABLE;
    }

    private StationRecipe currentRecipe() {
        return StationRecipeRegistry.find(world, stationKind(), this);
    }

    public static void tick(World world, BlockPos pos, BlockState state, ProcessingTableBlockEntity table) {
        if (world.isClient) return;
        StationRecipe recipe = table.currentRecipe();
        if (recipe == null || !table.canProcess(recipe)) {
            if (table.progress != 0) {
                table.progress = 0;
                table.markDirty();
            }
            return;
        }
        table.progress++;
        if (table.progress >= recipe.ticks()) table.finishProcess(recipe);
        if (table.progress % 5 == 0 || table.progress == 0) table.markDirty();
    }

    private boolean canProcess(StationRecipe recipe) {
        if (!recipe.matches(this)) return false;
        StationRecipe.Result result = recipe.createResult(recipe.inputCopies(this));
        if (!result.byproduct().isEmpty()) return false;
        ItemStack existing = inventory.get(2);
        ItemStack incoming = result.output();
        return existing.isEmpty() || (ItemStack.canCombine(existing, incoming)
                && existing.getCount() + incoming.getCount() <= Math.min(getMaxCountPerStack(), existing.getMaxCount()));
    }

    private void finishProcess(StationRecipe expectedRecipe) {
        StationRecipe recipe = currentRecipe();
        if (recipe == null || !recipe.getId().equals(expectedRecipe.getId()) || !canProcess(recipe)) {
            progress = 0;
            return;
        }
        StationRecipe.Result result = recipe.createResult(recipe.inputCopies(this));
        for (int slot = 0; slot < recipe.requirements().size(); slot++) {
            inventory.get(slot).decrement(recipe.requirements().get(slot).count());
            if (inventory.get(slot).isEmpty()) inventory.set(slot, ItemStack.EMPTY);
        }
        if (inventory.get(2).isEmpty()) inventory.set(2, result.output().copy());
        else inventory.get(2).increment(result.output().getCount());
        progress = 0;
        markDirty();
        if (world != null) world.updateListeners(pos, getCachedState(), getCachedState(), 3);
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
        return slot >= 0 && slot < 2 && StationRecipeRegistry.accepts(world, stationKind(), slot, stack);
    }
    @Override public void clear() { inventory.clear(); progress = 0; markDirty(); }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putInt("Progress", Math.max(0, progress));
        nbt.putBoolean("Mixing", mixing);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Inventories.readNbt(nbt, inventory);
        progress = Math.max(0, Math.min(72000, nbt.getInt("Progress")));
    }

    @Override public Text getDisplayName() {
        return Text.translatable(mixing ? "container.ficcion.mixing_table" : "container.ficcion.cigarette_table");
    }
    @Override public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new MachineScreenHandler(syncId, playerInventory, this, mixing);
    }
    @Override public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBlockPos(pos);
    }
}
