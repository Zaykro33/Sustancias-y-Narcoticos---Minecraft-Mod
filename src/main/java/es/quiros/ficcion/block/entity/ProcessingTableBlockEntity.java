package es.quiros.ficcion.block.entity;

import es.quiros.ficcion.block.ModBlockEntities;
import es.quiros.ficcion.block.ModBlocks;
import es.quiros.ficcion.item.ModItems;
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
    public static final int PROCESS_TICKS = 100;
    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(3, ItemStack.EMPTY);
    private final boolean mixing;
    private int progress;
    private final PropertyDelegate properties = new PropertyDelegate() {
        @Override public int size() { return 2; }
        @Override public int get(int index) { return index == 0 ? progress : PROCESS_TICKS; }
        @Override public void set(int index, int value) { if (index == 0) progress = value; }
    };

    public ProcessingTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean mixing) {
        super(type, pos, state);
        this.mixing = mixing;
    }

    public boolean isMixing() { return mixing; }
    public int getProgress() { return progress; }
    public PropertyDelegate getPropertyDelegate() { return properties; }

    public static void tick(World world, BlockPos pos, BlockState state, ProcessingTableBlockEntity table) {
        if (world.isClient) return;
        if (table.canProcess()) {
            table.progress++;
            if (table.progress >= PROCESS_TICKS) table.finishProcess();
            if (table.progress % 5 == 0 || table.progress == 0) table.markDirty();
        } else if (table.progress != 0) {
            table.progress = 0;
            table.markDirty();
        }
    }

    private boolean canProcess() {
        ItemStack first = inventory.get(0);
        ItemStack second = inventory.get(1);
        if (mixing) {
            if (!first.isOf(ModItems.NARCOTIC_BERRIES) || !second.isOf(ModItems.MIXING_POWDER)) return false;
        } else if (!first.isOf(ModItems.MAGIC_MUSHROOM)) {
            return false;
        }
        ItemStack result = mixing ? ModItems.STIMULANT_POWDER.getDefaultStack() : ModItems.MUSHROOM_JOINT.getDefaultStack();
        ItemStack output = inventory.get(2);
        return output.isEmpty() || (output.isOf(result.getItem()) && output.getCount() < output.getMaxCount());
    }

    private void finishProcess() {
        inventory.get(0).decrement(1);
        if (mixing) inventory.get(1).decrement(1);
        ItemStack result = (mixing ? ModItems.STIMULANT_POWDER : ModItems.MUSHROOM_JOINT).getDefaultStack();
        if (inventory.get(2).isEmpty()) inventory.set(2, result);
        else inventory.get(2).increment(1);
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
        markDirty();
    }
    @Override public boolean canPlayerUse(PlayerEntity player) {
        return world != null && world.getBlockEntity(pos) == this
                && player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
    @Override public boolean isValid(int slot, ItemStack stack) {
        if (slot == 0) return stack.isOf(mixing ? ModItems.NARCOTIC_BERRIES : ModItems.MAGIC_MUSHROOM);
        if (slot == 1) return mixing && stack.isOf(ModItems.MIXING_POWDER);
        return false;
    }
    @Override public void clear() {
        inventory.clear();
        progress = 0;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putInt("Progress", progress);
        nbt.putBoolean("Mixing", mixing);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Inventories.readNbt(nbt, inventory);
        progress = Math.max(0, Math.min(PROCESS_TICKS, nbt.getInt("Progress")));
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
