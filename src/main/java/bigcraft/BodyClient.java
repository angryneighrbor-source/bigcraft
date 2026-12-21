package bigcraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "bigcraft", value = Dist.CLIENT)
public class BodyClient {
    @SubscribeEvent
    public static void before(RenderPlayerEvent.Pre e) {
        int phase = Radiation.phase(e.getEntity());
        e.getPoseStack().pushPose();
        if (phase >= 3) {
            float k = phase == 6 ? 1F : 0.5F;
            e.getPoseStack().scale(k, k, k);
        }
        PlayerModel<?> m = e.getRenderer().getModel();
        if (phase >= 4) m.rightArm.visible = m.leftArm.visible = m.rightSleeve.visible = m.leftSleeve.visible = false;
        if (phase >= 5) m.rightLeg.visible = m.leftLeg.visible = m.rightPants.visible = m.leftPants.visible = false;
        if (phase == 6) {
            m.body.visible = m.jacket.visible = false;
            e.getPoseStack().translate(0, -1.4, 0); // голова на земле
        }
    }

    @SubscribeEvent
    public static void after(RenderPlayerEvent.Post e) { e.getPoseStack().popPose(); }

    private static boolean noArms() {
        return Minecraft.getInstance().player != null && Radiation.phase(Minecraft.getInstance().player) >= 4;
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent e) { if (noArms()) e.setCanceled(true); }

    @SubscribeEvent
    public static void arm(RenderArmEvent e) { if (noArms()) e.setCanceled(true); }
}
