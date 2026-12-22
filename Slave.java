package bigcraft;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// Рабство: тело игрока ходит само
@Mod.EventBusSubscriber(modid = "bigcraft")
public class Slave {
    public static boolean is(Player p) { return p.hasEffect(BigCraft.SLAVE.get()); }

    public static void enslave(ServerPlayer p) {
        CompoundTag t = p.getPersistentData();
        t.putInt("slaveCount", t.getInt("slaveCount") + 1);
        t.putInt("slaveT", 1200); // 1 минута
        apply(p);
        p.displayClientMessage(Component.literal("Королева подчинила тебя!"), true);
    }

    public static void forever(ServerPlayer p) {
        p.getPersistentData().putInt("slaveT", -1);
        apply(p);
        p.displayClientMessage(Component.literal("Ты раб навсегда..."), true);
    }

    private static void apply(ServerPlayer p) {
        p.stopUsingItem();
        p.addEffect(new MobEffectInstance(BigCraft.SLAVE.get(), MobEffectInstance.INFINITE_DURATION, 0, false, false));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        CompoundTag t = p.getPersistentData();
        int left = t.getInt("slaveT");
        if (left == 0) return;
        if (!p.isAlive() || p.isCreative() || p.isSpectator() || left == 1) {
            t.remove("slaveT");
            t.remove("slaveLoad");
            p.removeEffect(BigCraft.SLAVE.get());
            return;
        }
        if (!is(p)) apply(p);
        if (left > 0) t.putInt("slaveT", left - 1);

        ServerLevel level = (ServerLevel) p.level();
        Wasteland.Data d = Wasteland.data(p.server.overworld(), p.blockPosition());
        List<Moth> moths = level.getEntitiesOfClass(Moth.class, p.getBoundingBox().inflate(48));
        Moth queen = moths.isEmpty() ? null : moths.get(0);
        int count = t.getInt("slaveCount");

        // тело помнит гипноз и само не даёт себе освободиться
        if (left > 0 && left <= 200 && count >= 3 && queen != null) {
            if (count > 5) {
                forever(p);
                p.displayClientMessage(Component.literal("Ты сам выпил молоко королевы..."), true);
            } else if (walk(p, d, queen.position()) < 4) {
                enslave(p);
            }
            return;
        }
        if (queen != null && (d.exploded || d.heat < 5000)) { // массаж королеве
            if (walk(p, d, queen.position()) < 2.5 && p.tickCount % 10 == 0) {
                queen.heal(2F);
                p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            }
            return;
        }
        if (d.exploded || d.y == 0) return;
        boolean load = t.getBoolean("slaveLoad");
        BlockPos goal = load ? Wasteland.core(d, p.blockPosition()) : Wasteland.chest(d, p.blockPosition());
        if (walk(p, d, Vec3.atBottomCenterOf(goal)) < 2) {
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            if (load) Wasteland.cool(d, 500);
            t.putBoolean("slaveLoad", !load);
        }
    }

    // Делает один шаг к цели (через лестницу, если нужен другой этаж). Возвращает расстояние до цели
    private static double walk(ServerPlayer p, Wasteland.Data d, Vec3 target) {
        double distance = p.position().distanceTo(target);
        Vec3 to = target;
        if (Math.abs(target.y - p.getY()) > 4 && d.y != 0) {
            double lx = d.x + 11.5, lz = d.z + 0.5;
            boolean atLadder = Math.abs(p.getX() - lx) < 0.3 && Math.abs(p.getZ() - lz) < 0.3;
            to = atLadder ? new Vec3(lx, target.y > p.getY() ? d.y + 31 : d.y + 1, lz) : new Vec3(lx, p.getY(), lz);
        }
        Vec3 way = to.subtract(p.position());
        if (way.length() > 0.1) {
            Vec3 step = way.length() > 0.2 ? way.normalize().scale(0.2) : way;
            float yaw = (float) (Math.toDegrees(Math.atan2(way.z, way.x)) - 90);
            p.connection.teleport(p.getX() + step.x, p.getY() + step.y, p.getZ() + step.z, yaw, 0);
        }
        p.fallDistance = 0;
        return distance;
    }

    // Раб сам ничего делать не может
    @SubscribeEvent
    public static void attack(AttackEntityEvent e) { if (is(e.getEntity())) e.setCanceled(true); }

    @SubscribeEvent
    public static void breaking(BlockEvent.BreakEvent e) { if (is(e.getPlayer())) e.setCanceled(true); }

    @SubscribeEvent
    public static void block(PlayerInteractEvent.RightClickBlock e) { if (is(e.getEntity())) e.setCanceled(true); }

    @SubscribeEvent
    public static void item(PlayerInteractEvent.RightClickItem e) { if (is(e.getEntity())) e.setCanceled(true); }

    @SubscribeEvent
    public static void entity(PlayerInteractEvent.EntityInteract e) { if (is(e.getEntity())) e.setCanceled(true); }
}
