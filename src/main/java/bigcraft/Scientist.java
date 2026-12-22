package bigcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

// Учёный-зомби: носит охлаждение из сундуков к ядру реактора
public class Scientist extends Monster {
    public Scientist(EntityType<? extends Scientist> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.27)
            .add(Attributes.FOLLOW_RANGE, 96).add(Attributes.ATTACK_DAMAGE, 3).build();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (getTarget() instanceof Player p && Slave.is(p)) setTarget(null);
        if (getTarget() != null || tickCount % 10 != 0) return;
        ServerLevel level = (ServerLevel) level();
        Wasteland.Data d = Wasteland.data(level.getServer().overworld(), blockPosition());
        ItemStack held = getMainHandItem();
        boolean carrying = !held.isEmpty();
        if (d.exploded || (!carrying && d.heat < 5000)) return;
        BlockPos goal = carrying ? Wasteland.core(d, blockPosition()) : Wasteland.chest(d, blockPosition());
        if (blockPosition().distSqr(goal) > 9) {
            getNavigation().moveTo(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 1.0);
            return;
        }
        swing(InteractionHand.MAIN_HAND);
        if (carrying) {
            Wasteland.cool(d, held.is(Items.WATER_BUCKET) ? 800 : 300);
            setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        } else {
            setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(random.nextBoolean() ? Items.WATER_BUCKET : Items.SNOWBALL));
        }
    }

    @Override protected boolean shouldDespawnInPeaceful() { return false; }
}
