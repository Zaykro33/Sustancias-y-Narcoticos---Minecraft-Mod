package es.quiros.ficcion.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

import java.util.function.Supplier;

/** Cultivo de ocho etapas; loot tables gobiernan los drops al romperlo. */
public final class EightStageCropBlock extends CropBlock {
    private final Supplier<Item> seeds;
    private final Supplier<? extends ItemConvertible> crop;

    public EightStageCropBlock(Settings settings, Supplier<Item> seeds, Supplier<? extends ItemConvertible> crop) {
        super(settings);
        this.seeds = seeds;
        this.crop = crop;
    }

    @Override
    protected Item getSeedsItem() {
        return seeds.get();
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return new ItemStack(isMature(state) ? crop.get() : seeds.get());
    }
}
