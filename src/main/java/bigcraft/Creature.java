package bigcraft;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;

public class Creature extends Monster {
    private Player victim;
    private int stompTime;

    public Creature(EntityType<? extends Creature> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.27)
            .add(Attributes.ATTACK_DAMAGE, 5).build();
    }

    public void stomp(Player p) {
        victim = p;
        stompTime = 60;
        setNoAi(true);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 100) stompTime = 60; // анимация удара на клиенте
        else super.handleEntityEvent(id);
    }

    public int getStompTime() { return stompTime; }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && stompTime == 60) level().broadcastEntityEvent(this, (byte) 100);
        if (stompTime > 0) {
            stompTime--;
            if (!level().isClientSide && stompTime == 0) {
                setNoAi(false);
                if (victim != null && victim.isAlive() && distanceTo(victim) < 8) {
                    playSound(SoundEvents.ANVIL_LAND, 1F, 0.5F);
                    victim.hurt(damageSources().genericKill(), Float.MAX_VALUE);
                }
                victim = null;
            }
        }
    }

    @Override
    protected boolean shouldDespawnInPeaceful() { return false; }
}
