package es.quiros.ficcion.block;

import es.quiros.ficcion.DrugcraftConfig;
import es.quiros.ficcion.DrugcraftContent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.FireChargeItem;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** TNT de potencia propia. El fuse se resuelve como tick del bloque para evitar entidades sin límite. */
public final class TieredTntBlock extends Block {
    public static final BooleanProperty PRIMED = BooleanProperty.of("primed");
    public enum Tier { SUPER, MEGA, HYPER, NUCLEAR }
    private final Tier tier;
    private final int nominalPower;

    public TieredTntBlock(Settings settings, Tier tier, int nominalPower) {
        super(settings);
        this.tier = tier;
        this.nominalPower = nominalPower;
        setDefaultState(getStateManager().getDefaultState().with(PRIMED, false));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(PRIMED);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!isIgniter(player.getStackInHand(hand))) return ActionResult.PASS;
        prime(state, world, pos);
        if (!world.isClient) player.getStackInHand(hand).damage(1, player, p -> p.sendToolBreakStatus(hand));
        return ActionResult.success(world.isClient);
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block neighborBlock,
                               BlockPos neighborPos, boolean moved) {
        if (!world.isClient && !state.get(PRIMED) && world.isReceivingRedstonePower(pos)) prime(state, world, pos);
        super.neighborUpdate(state, world, pos, neighborBlock, neighborPos, moved);
    }

    private void prime(BlockState state, World world, BlockPos pos) {
        if (world.isClient || state.get(PRIMED)) return;
        world.setBlockState(pos, state.with(PRIMED, true), 3);
        world.scheduleBlockTick(pos, this, 60);
        world.playSound(null, pos, net.minecraft.sound.SoundEvents.ENTITY_TNT_PRIMED,
                net.minecraft.sound.SoundCategory.BLOCKS, 1.0f, 0.75f);
    }

    @Override
    public void scheduledTick(BlockState state, net.minecraft.server.world.ServerWorld world, BlockPos pos,
                              net.minecraft.util.math.random.Random random) {
        if (!state.get(PRIMED)) return;
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        float power = Math.min(nominalPower, DrugcraftConfig.NUCLEAR_MAX_POWER);
        world.createExplosion(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, power,
                World.ExplosionSourceType.TNT);
        if (tier == Tier.NUCLEAR) {
            world.playSound(null, pos, DrugcraftContent.NUCLEAR_BOOM, net.minecraft.sound.SoundCategory.BLOCKS,
                    6.0f, 0.7f);
            for (int i = 0; i < 48; i++) {
                double dx = (random.nextDouble() - 0.5) * 8.0;
                double dy = random.nextDouble() * 5.0;
                double dz = (random.nextDouble() - 0.5) * 8.0;
                world.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME,
                        pos.getX() + 0.5 + dx, pos.getY() + dy, pos.getZ() + 0.5 + dz,
                        2, 0.2, 0.15, 0.2, 0.015);
            }
            spreadNuclearBlocks(world, pos, random);
        }
    }

    private void spreadNuclearBlocks(net.minecraft.server.world.ServerWorld world, BlockPos center,
                                     net.minecraft.util.math.random.Random random) {
        if (!DrugcraftConfig.ENABLE_NUCLEAR_FALLOUT || DrugcraftConfig.NUCLEAR_FALLOUT_BLOCK_LIMIT <= 0) return;
        int changed = 0;
        int radius = DrugcraftConfig.NUCLEAR_FALLOUT_RADIUS;
        int attempts = Math.min(DrugcraftConfig.NUCLEAR_FALLOUT_BLOCK_LIMIT * 6, 24000);
        for (int i = 0; i < attempts && changed < DrugcraftConfig.NUCLEAR_FALLOUT_BLOCK_LIMIT; i++) {
            int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
            int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
            if ((x - center.getX()) * (x - center.getX()) + (z - center.getZ()) * (z - center.getZ()) > radius * radius) continue;
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
            BlockPos target = new BlockPos(x, y, z);
            if (y >= world.getBottomY() && y < world.getTopY() - 1
                    && world.getBlockState(target).isAir() && world.getBlockState(target.down()).isSolidBlock(world, target.down())) {
                world.setBlockState(target, DrugcraftContent.NUCLEAR_BLOCK.getDefaultState(), 3);
                changed++;
            }
        }
    }

    private static boolean isIgniter(net.minecraft.item.ItemStack stack) {
        return stack.getItem() instanceof FlintAndSteelItem || stack.getItem() instanceof FireChargeItem;
    }
}
