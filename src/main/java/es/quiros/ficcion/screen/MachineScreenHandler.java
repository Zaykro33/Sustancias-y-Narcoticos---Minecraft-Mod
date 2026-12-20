package es.quiros.ficcion.screen;

import es.quiros.ficcion.block.ModBlocks;
import es.quiros.ficcion.block.entity.ProcessingTableBlockEntity;
import es.quiros.ficcion.item.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;

public final class MachineScreenHandler extends ScreenHandler {
    private final ProcessingTableBlockEntity table;
    private final boolean mixing;
    private final ScreenHandlerContext context;
    private final PropertyDelegate syncedProperties;

    public MachineScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf, boolean mixing) {
        this(syncId, playerInventory, getTable(playerInventory, buf), mixing);
    }

    public MachineScreenHandler(int syncId, PlayerInventory playerInventory, ProcessingTableBlockEntity table, boolean mixing) {
        super(mixing ? ModScreenHandlers.MIXING_TABLE : ModScreenHandlers.CIGARETTE_TABLE, syncId);
        if (table == null) throw new IllegalStateException("No se encontró la entidad de la mesa");
        this.table = table;
        this.mixing = mixing;
        this.context = ScreenHandlerContext.create(table.getWorld(), table.getPos());
        this.syncedProperties = table.getPropertyDelegate();
        addTableSlots(table);
        addProperties(syncedProperties);
        addPlayerSlots(playerInventory);
    }

    private static ProcessingTableBlockEntity getTable(PlayerInventory inventory, PacketByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        if (inventory.player.getWorld().getBlockEntity(pos) instanceof ProcessingTableBlockEntity table) return table;
        throw new IllegalStateException("No se encontró la mesa del menú en " + pos);
    }

    private void addTableSlots(Inventory inventory) {
        addSlot(new Slot(inventory, 0, 47, 35) {
            @Override public boolean canInsert(ItemStack stack) {
                return mixing ? stack.isOf(ModItems.NARCOTIC_BERRIES) : stack.isOf(ModItems.MAGIC_MUSHROOM);
            }
        });
        addSlot(new Slot(inventory, 1, 77, 35) {
            @Override public boolean canInsert(ItemStack stack) {
                return mixing && stack.isOf(ModItems.MIXING_POWDER);
            }
        });
        addSlot(new Slot(inventory, 2, 137, 35) {
            @Override public boolean canInsert(ItemStack stack) { return false; }
        });
    }

    private void addPlayerSlots(PlayerInventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    public boolean isMixing() { return mixing; }
    public int getProgress() { return syncedProperties.get(0); }
    public int getMaxProgress() { return Math.max(1, syncedProperties.get(1)); }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasStack()) return moved;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        if (index < 3) {
            if (!insertItem(stack, 3, slots.size(), true)) return ItemStack.EMPTY;
        } else if (mixing && stack.isOf(ModItems.NARCOTIC_BERRIES)) {
            if (!insertItem(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (mixing && stack.isOf(ModItems.MIXING_POWDER)) {
            if (!insertItem(stack, 1, 2, false)) return ItemStack.EMPTY;
        } else if (!mixing && stack.isOf(ModItems.MAGIC_MUSHROOM)) {
            if (!insertItem(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (index < 30) {
            if (!insertItem(stack, 30, 39, false)) return ItemStack.EMPTY;
        } else if (!insertItem(stack, 3, 30, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
        else slot.markDirty();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTakeItem(player, stack);
        return original;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return ScreenHandler.canUse(context, player,
                mixing ? ModBlocks.MIXING_TABLE : ModBlocks.CIGARETTE_TABLE);
    }
}
