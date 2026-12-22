package bigcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BigTableBlock extends Block {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 7);

    public BigTableBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(PART, 0));
    }

    private static BlockPos offset(BlockPos origin, int i) {
        return origin.offset(i & 1, (i >> 1) & 1, (i >> 2) & 1);
    }

    private static BlockPos origin(BlockPos pos, int i) {
        return pos.offset(-(i & 1), -((i >> 1) & 1), -((i >> 2) & 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(PART); }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return s.getValue(PART) == 0 ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        for (int i = 0; i < 8; i++) {
            BlockPos p = offset(ctx.getClickedPos(), i);
            if (ctx.getLevel().isOutsideBuildHeight(p) || !ctx.getLevel().getBlockState(p).canBeReplaced(ctx)) return null;
        }
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity who, ItemStack stack) {
        for (int i = 1; i < 8; i++) level.setBlock(offset(pos, i), state.setValue(PART, i), 3);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this)) {
            BlockPos o = origin(pos, state.getValue(PART));
            for (int i = 0; i < 8; i++) {
                BlockPos p = offset(o, i);
                BlockState s = level.getBlockState(p);
                if (s.is(this) && s.getValue(PART) == i) level.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new BigTableMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                Component.translatable("block.bigcraft.big_table")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
