package bigcraft;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = "bigcraft")
public class Radiation {
    static final int STEP = 600; // 30 секунд

    public static void infect(Player p) {
        if (p.isCreative() || p.isSpectator() || !p.isAlive()) return;
        if (p.getItemBySlot(EquipmentSlot.CHEST).is(BigCraft.SUIT.get())) return; // костюм защищает
        if (p.getPersistentData().getInt("radT") == 0) p.getPersistentData().putInt("radT", 1);
    }

    // 0 здоров; 1, 2, 3 стадии; 4 и 5 = стадия 4 (без рук, без ног); 6 = только голова
    public static int phase(Player p) {
        MobEffectInstance e = p.getEffect(BigCraft.RADIATION.get());
        if (e == null) return 0;
        int a = e.getAmplifier();
        if (a < 3) return a + 1;
        if (a == 3) return e.isAmbient() ? 5 : 4;
        return 6;
    }

    private static void cure(Player p) {
        p.getPersistentData().remove("radT");
        p.removeEffect(BigCraft.RADIATION.get());
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Player p = e.player;
        int phase = phase(p);
        if (p.getPersistentData().getInt("radShown") != phase) {
            p.getPersistentData().putInt("radShown", phase);
            p.refreshDimensions();
        }
        if (phase == 6) p.setDeltaMovement(0, Math.min(0, p.getDeltaMovement().y), 0);
        if (p.level().isClientSide) return;
        int t = p.getPersistentData().getInt("radT");
        if (t == 0) return;
        if (!p.isAlive() || p.isCreative() || p.isSpectator()) { cure(p); return; }
        ServerLevel level = (ServerLevel) p.level();
        p.getPersistentData().putInt("radT", t + 1);

        int stage = Math.min(5, 1 + t / STEP);
        int amp = stage - 1;
        boolean noLegs = stage == 4 && t % STEP >= STEP / 2;
        MobEffectInstance now = p.getEffect(BigCraft.RADIATION.get());
        if (now == null || now.getAmplifier() != amp || now.isAmbient() != noLegs) {
            p.removeEffect(BigCraft.RADIATION.get());
            p.addEffect(new MobEffectInstance(BigCraft.RADIATION.get(), MobEffectInstance.INFINITE_DURATION, amp, noLegs, true));
            p.displayClientMessage(Component.literal(stage == 1 ? "Заражение! Выпей воды, пока не поздно"
                : "Радиация: стадия " + stage), true);
        }
        if (t % 10 == 0) {
            level.sendParticles(new DustParticleOptions(new Vector3f(0.2F, 1F, 0.1F), 1F),
                p.getX(), p.getY() + p.getBbHeight() / 2, p.getZ(), 5, 0.3, 0.4, 0.3, 0);
        }
        if (stage >= 2 && stage < 5) {
            if (t % 100 == 0) level.playSound(null, p.blockPosition(), SoundEvents.PANDA_SNEEZE, SoundSource.PLAYERS, 1F, 0.6F);
            if (t % 200 == 0) p.hurt(p.damageSources().magic(), 1F);
        }
        if (t == 3 * STEP) { spawnLimb(p, 0); spawnLimb(p, 1); }
        if (t == 3 * STEP + STEP / 2) { spawnLimb(p, 2); spawnLimb(p, 3); }
        if (t == 4 * STEP) spawnLimb(p, 4);
        if (t == 4 * STEP + 400) { // через 20 секунд
            level.getEntitiesOfClass(Limb.class, p.getBoundingBox().inflate(64)).forEach(l -> l.discard());
            Creature c = BigCraft.CREATURE.get().create(level);
            Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
            c.moveTo(p.getX() + look.x, p.getY(), p.getZ() + look.z, p.getYRot() + 180, 0);
            c.stomp(p);
            level.addFreshEntity(c);
        }
    }

    private static void spawnLimb(Player p, int kind) {
        Limb limb = BigCraft.LIMB.get().create(p.level());
        limb.setKind(kind);
        limb.moveTo(p.getX() + p.getRandom().nextDouble() - 0.5, p.getY() + 0.2, p.getZ() + p.getRandom().nextDouble() - 0.5, p.getYRot(), 0);
        p.level().addFreshEntity(limb);
    }

    @SubscribeEvent
    public static void drink(LivingEntityUseItemEvent.Finish e) {
        ItemStack s = e.getItem();
        if (e.getEntity() instanceof Player p && !p.level().isClientSide && s.is(Items.POTION)
                && PotionUtils.getPotion(s) == Potions.WATER && phase(p) == 1) {
            cure(p);
            p.displayClientMessage(Component.literal("Ты вылечился!"), true);
        }
    }

    @SubscribeEvent
    public static void jump(LivingEvent.LivingJumpEvent e) {
        if (e.getEntity() instanceof Player p && phase(p) >= 3) {
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x, phase(p) == 6 ? 0 : v.y * 0.6, v.z);
        }
    }

    @SubscribeEvent
    public static void size(EntityEvent.Size e) {
        if (!(e.getEntity() instanceof Player p) || !p.isAddedToWorld()) return;
        int phase = phase(p);
        if (phase < 3) return;
        float k = phase == 6 ? 0.3F : 0.5F;
        EntityDimensions d = e.getNewSize();
        e.setNewSize(d.scale(k));
        e.setNewEyeHeight(e.getNewEyeHeight() * k);
    }
}
