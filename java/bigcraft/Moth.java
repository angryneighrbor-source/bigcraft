package bigcraft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// Королева-мотылёк: кто смотрит на неё 5 секунд, становится рабом
public class Moth extends Monster {
    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Королева-мотылёк"),
        BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);
    private final Map<UUID, Integer> stare = new HashMap<>();
    private BlockPos home;
    private Vec3 point;

    public Moth(EntityType<? extends Moth> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoGravity(true);
    }

    public static AttributeSupplier attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1).build();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (home == null) home = blockPosition();
        if (point == null || tickCount % 60 == 0) {
            point = Vec3.atCenterOf(home).add(random.nextInt(17) - 8, random.nextInt(3) - 1, random.nextInt(17) - 8);
        }
        Vec3 way = point.subtract(position());
        setDeltaMovement(way.length() > 0.5 ? way.normalize().scale(0.12) : Vec3.ZERO);
        bar.setProgress(getHealth() / getMaxHealth());
        for (Player player : level().players()) {
            if (!(player instanceof ServerPlayer p) || p.isCreative() || p.isSpectator() || Slave.is(p)) continue;
            Vec3 to = getBoundingBox().getCenter().subtract(p.getEyePosition());
            boolean looks = to.length() < 32 && p.getLookAngle().dot(to.normalize()) > 0.96 && p.hasLineOfSight(this);
            int n = Math.max(0, stare.getOrDefault(p.getUUID(), 0) + (looks ? 1 : -2));
            if (looks && n == 60) p.displayClientMessage(Component.literal("Отведи взгляд!"), true);
            if (n >= 100) {
                Slave.enslave(p);
                n = 0;
            }
            stare.put(p.getUUID(), n);
        }
    }

    // Пустое ведро + правая кнопка = молоко королевы
    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        if (!held.is(Items.BUCKET)) return super.mobInteract(p, hand);
        p.setItemInHand(hand, ItemUtils.createFilledResult(held, p, new ItemStack(Npp.MILK.get())));
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        bar.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.putLong("home", home.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("home")) home = BlockPos.of(tag.getLong("home"));
    }
}
