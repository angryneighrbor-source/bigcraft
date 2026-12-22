package bigcraft;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// На стороне игрока: кнопки не работают, камера от третьего лица
@Mod.EventBusSubscriber(modid = "bigcraft", value = Dist.CLIENT)
public class SlaveClient {
    private static CameraType before;

    @SubscribeEvent
    public static void move(MovementInputUpdateEvent e) {
        if (!Slave.is(e.getEntity())) return;
        Input in = e.getInput();
        in.forwardImpulse = 0;
        in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void click(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && Slave.is(mc.player)) {
            e.setSwingHand(false);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void camera(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean slave = Slave.is(mc.player);
        if (slave && before == null) {
            before = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!slave && before != null) {
            mc.options.setCameraType(before);
            before = null;
        }
    }
}
