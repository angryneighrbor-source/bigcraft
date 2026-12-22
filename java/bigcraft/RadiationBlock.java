package bigcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class RadiationBlock extends Block {
    public RadiationBlock(Properties p) { super(p); }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Block.box(0, 0, 0, 16, 1, 16);
    }

    @Override
    public void entityInside(BlockState s, Level level, BlockPos pos, Entity e) {
        if (!level.isClientSide && e instanceof Player p) Radiation.infect(p);
    }

    @Override
    public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0) {
            level.addParticle(new DustParticleOptions(new Vector3f(0.2F, 1F, 0.1F), 1F),
                pos.getX() + random.nextDouble(), pos.getY() + 0.3, pos.getZ() + random.nextDouble(), 0, 0, 0);
        }
    }
}
