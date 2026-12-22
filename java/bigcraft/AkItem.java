package bigcraft;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class AkItem extends Item {
    public AkItem(Properties p) { super(p); }

    public static ItemStack random(RandomSource r) {
        ItemStack s = new ItemStack(Npp.AK.get());
        int mag = r.nextBoolean() ? 10 : 60;
        s.getOrCreateTag().putInt("mag", mag);
        s.getOrCreateTag().putInt("ammo", mag);
        s.setDamageValue(r.nextInt(280));
        return s;
    }

    private static int mag(ItemStack s) { return s.getOrCreateTag().getInt("mag") == 60 ? 60 : 10; }

    private static int ammo(ItemStack s) { return s.getOrCreateTag().contains("ammo") ? s.getOrCreateTag().getInt("ammo") : mag(s); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack s) { return 72000; }

    @Override
    public void onUseTick(Level level, LivingEntity who, ItemStack stack, int left) {
        if (level.isClientSide || !(who instanceof Player p) || left % 4 != 0) return;
        if (p.getCooldowns().isOnCooldown(this)) return;
        int ammo = ammo(stack);
        if (ammo <= 0) {
            stack.getOrCreateTag().putInt("ammo", mag(stack));
            return;
        }
        shoot(who, who.getLookAngle(), who.damageSources().playerAttack(p), 5F);
        stack.getOrCreateTag().putInt("ammo", ammo - 1);
        if (ammo == 1) {
            p.getCooldowns().addCooldown(this, 60);
            p.displayClientMessage(Component.literal("Перезарядка..."), true);
        }
        stack.hurtAndBreak(1, p, x -> x.broadcastBreakEvent(p.getUsedItemHand()));
    }

    // Мгновенный выстрел по прямой
    public static void shoot(LivingEntity who, Vec3 dir, DamageSource source, float damage) {
        ServerLevel level = (ServerLevel) who.level();
        Vec3 from = who.getEyePosition();
        Vec3 to = from.add(dir.normalize().scale(48));
        to = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, who, from, to,
            who.getBoundingBox().expandTowards(to.subtract(from)).inflate(1),
            e -> e instanceof LivingEntity && e.isAlive() && e != who);
        if (hit != null) {
            hit.getEntity().hurt(source, damage);
            to = hit.getLocation();
        }
        Vec3 step = to.subtract(from);
        for (int i = 2; i < step.length(); i += 2) {
            Vec3 at = from.add(step.normalize().scale(i));
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y - 0.2, at.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, who.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 1F, 1.6F);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) { return with.is(Items.IRON_BLOCK); }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slotChanged) {
        return slotChanged || a.getItem() != b.getItem();
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, TooltipFlag flag) {
        int mag = s.getTag() != null && s.getTag().getInt("mag") == 60 ? 60 : 10;
        int ammo = s.getTag() != null && s.getTag().contains("ammo") ? s.getTag().getInt("ammo") : mag;
        tip.add(Component.literal("Патроны: " + ammo + " / " + mag));
        tip.add(Component.literal("Чинить на наковальне железными блоками"));
    }
}
