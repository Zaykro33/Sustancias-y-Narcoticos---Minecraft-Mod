package es.quiros.ficcion.screen;

import es.quiros.ficcion.block.StationKind;
import es.quiros.ficcion.block.entity.StationProcessorBlockEntity;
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

public final class StationScreenHandler extends ScreenHandler {
    private final StationProcessorBlockEntity station;
    private final StationKind kind;
    private final ScreenHandlerContext context;
    private final PropertyDelegate properties;

    public StationScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, getStation(playerInventory, buf));
    }

    public StationScreenHandler(int syncId, PlayerInventory playerInventory, StationProcessorBlockEntity station) {
        super(ModScreenHandlers.STATIONS, syncId);
        if (station == null) throw new IllegalStateException("No se encontró la estación del menú");
        this.station = station;
        this.kind = station.getKind();
        this.context = ScreenHandlerContext.create(station.getWorld(), station.getPos());
        this.properties = station.getPropertyDelegate();
        addMachineSlots(station);
        addProperties(properties);
        addPlayerSlots(playerInventory);
    }

    private static StationProcessorBlockEntity getStation(PlayerInventory inventory, PacketByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        if (inventory.player.getWorld().getBlockEntity(pos) instanceof StationProcessorBlockEntity station) return station;
        throw new IllegalStateException("No se encontró la estación en " + pos);
    }

    private void addMachineSlots(Inventory inventory) {
        int[] xs = {28, 50, 72, 94};
        for (int i = 0; i < 4; i++) {
            final int slotIndex = i;
            addSlot(new Slot(inventory, i, xs[i], 40) {
                @Override public boolean canInsert(ItemStack stack) { return StationScreenHandler.this.station.isValid(slotIndex, stack); }
            });
        }
        addSlot(new Slot(inventory, 4, 145, 40) {
            @Override public boolean canInsert(ItemStack stack) { return false; }
        });
        addSlot(new Slot(inventory, 5, 169, 40) {
            @Override public boolean canInsert(ItemStack stack) { return false; }
        });
    }

    private void addPlayerSlots(PlayerInventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 20 + column * 18, 92 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 20 + column * 18, 150));
    }

    public StationKind getKind() { return kind; }
    public int getProgress() { return properties.get(0); }
    public int getMaxProgress() { return Math.max(1, properties.get(1)); }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        if (index < 6) {
            if (!insertItem(stack, 6, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean inserted = false;
            for (int input = 0; input < 4 && !stack.isEmpty(); input++) {
                if (slots.get(input).canInsert(stack) && insertItem(stack, input, input + 1, false)) {
                    inserted = true;
                    break;
                }
            }
            if (!inserted) {
                if (index < 33) {
                    if (!insertItem(stack, 33, 42, false)) return ItemStack.EMPTY;
                } else if (!insertItem(stack, 6, 33, false)) return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTakeItem(player, stack);
        return original;
    }

    @Override public boolean canUse(PlayerEntity player) { return station.canPlayerUse(player); }
}
