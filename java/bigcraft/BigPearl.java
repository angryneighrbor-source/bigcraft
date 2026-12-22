package bigcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;

public class BigPearl extends ThrowableItemProjectile {
    private double startX, startZ;

    public BigPearl(EntityType<? extends BigPearl> type, Level level) { super(type, level); }

    public BigPearl(LivingEntity owner, Level level) {
        super(BigCraft.PEARL_ENTITY.get(), owner, level);
        startX = owner.getX();
        startZ = owner.getZ();
    }

    @Override
    protected Item getDefaultItem() { return BigCraft.PEARL.get(); }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide || isRemoved()) return;
        if (getOwner() instanceof ServerPlayer player && player.level() == level() && player.isAlive()) {
            ServerLevel level = (ServerLevel) level();
            WorldBorder border = level.getWorldBorder();
            double x = Mth.clamp(startX + (hit.getLocation().x - startX) * 10, border.getMinX() + 1, border.getMaxX() - 1);
            double z = Mth.clamp(startZ + (hit.getLocation().z - startZ) * 10, border.getMinZ() + 1, border.getMaxZ() - 1);
            double y = safeY(level, BlockPos.containing(x, hit.getLocation().y + 0.1, z));
            player.stopRiding();
            player.teleportTo(x, y, z);
            player.resetFallDistance();
            player.hurt(damageSources().fall(), 5F);
            level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 1F);
        }
        discard();
    }

    private static boolean free(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty()
            && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
    }

    private static int safeY(ServerLevel level, BlockPos p) {
        level.getChunk(p); // загружаем чанк в точке прилёта
        int min = level.getMinBuildHeight();
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
        if (free(level, p)) {
            // в воздухе: опускаемся на землю
            for (BlockPos q = p; q.getY() > min; q = q.below()) {
                if (!free(level, q.below())) return q.getY();
            }
            return Math.max(top, p.getY());
        }
        // внутри блоков: на вершину (в Незере ищем первое свободное место выше)
        if (!level.dimensionType().hasCeiling()) return top;
        BlockPos q = p;
        while (!free(level, q) && q.getY() < level.getMaxBuildHeight()) q = q.above();
        return q.getY();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("sx", startX);
        tag.putDouble("sz", startZ);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        startX = tag.getDouble("sx");
        startZ = tag.getDouble("sz");
    }
}
