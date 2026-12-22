package bigcraft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.Level;

public class Limb extends PathfinderMob {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Limb.class, EntityDataSerializers.INT);

    public Limb(EntityType<? extends Limb> type, Level level) { super(type, level); }

    public int getKind() { return entityData.get(KIND); }
    public void setKind(int k) { entityData.set(KIND, k); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(KIND, 0);
    }

    @Override
    protected void registerGoals() { goalSelector.addGoal(1, new RandomStrollGoal(this, 1.6, 1)); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 2000) discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("kind", getKind());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setKind(tag.getInt("kind"));
    }
}
