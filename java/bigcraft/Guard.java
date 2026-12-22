package bigcraft;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Guard extends Monster {
    private int ammo, wait;

    public Guard(EntityType<? extends Guard> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        if (!level.isClientSide) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Npp.AK.get()));
            setDropChance(EquipmentSlot.MAINHAND, 0F);
        }
        ammo = random.nextBoolean() ? 10 : 60;
    }

    public static AttributeSupplier attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.FOLLOW_RANGE, 32).build();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
            e -> e instanceof Player p && !Slave.is(p)));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t instanceof Player p && Slave.is(p)) {
            setTarget(null);
            return;
        }
        if (wait > 0) wait--;
        if (t == null || !t.isAlive()) return;
        getLookControl().setLookAt(t, 30F, 30F);
        if (distanceToSqr(t) > 400 || !hasLineOfSight(t)) {
            getNavigation().moveTo(t, 1.0);
            return;
        }
        getNavigation().stop();
        if (wait > 0) return;
        double spread = 0.6;
        AkItem.shoot(this, t.getEyePosition().add((random.nextDouble() - 0.5) * spread,
            -0.3 + (random.nextDouble() - 0.5) * spread, (random.nextDouble() - 0.5) * spread).subtract(getEyePosition()),
            damageSources().mobAttack(this), 3F);
        wait = 8;
        if (--ammo <= 0) { // перезарядка 3 секунды
            wait = 60;
            ammo = random.nextBoolean() ? 10 : 60;
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean byPlayer) {
        super.dropCustomDeathLoot(source, looting, byPlayer);
        if (random.nextFloat() < 0.1F) spawnAtLocation(AkItem.random(random));
    }

    @Override protected boolean shouldDespawnInPeaceful() { return false; }
}
