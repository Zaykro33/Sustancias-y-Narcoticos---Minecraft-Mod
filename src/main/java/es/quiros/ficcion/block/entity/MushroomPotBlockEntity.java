package es.quiros.ficcion.block.entity;

import es.quiros.ficcion.block.MushroomPotBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class MushroomPotBlockEntity extends BlockEntity {
    public static final int GROWTH_TICKS = 20 * 60;
    private boolean planted;
    private int growthTicks;

    public MushroomPotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasPlant() {
        return planted;
    }

    public boolean isMature() {
        return planted && growthTicks >= GROWTH_TICKS;
    }

    public void plantSeed() {
        planted = true;
        growthTicks = 0;
        markDirty();
        syncStage();
    }

    public void harvest() {
        planted = false;
        growthTicks = 0;
        markDirty();
        syncStage();
    }

    public static void tick(World world, BlockPos pos, BlockState state, MushroomPotBlockEntity pot) {
        if (!pot.planted || pot.growthTicks >= GROWTH_TICKS) return;
        pot.growthTicks++;
        if (pot.growthTicks % 5 == 0) pot.markDirty();
        if (pot.growthTicks % (GROWTH_TICKS / 3) == 0 || pot.growthTicks == GROWTH_TICKS) {
            pot.syncStage();
        }
    }

    private void syncStage() {
        if (world == null || world.isClient || !world.getBlockState(pos).contains(MushroomPotBlock.AGE)) return;
        int stage = planted ? Math.min(3, growthTicks * 3 / GROWTH_TICKS) : 0;
        BlockState current = world.getBlockState(pos);
        if (current.get(MushroomPotBlock.AGE) != stage) {
            world.setBlockState(pos, current.with(MushroomPotBlock.AGE, stage), 3);
        }
        world.updateListeners(pos, current, world.getBlockState(pos), 3);
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("Planted", planted);
        nbt.putInt("GrowthTicks", growthTicks);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        planted = nbt.getBoolean("Planted");
        growthTicks = Math.max(0, Math.min(GROWTH_TICKS, nbt.getInt("GrowthTicks")));
    }
}
