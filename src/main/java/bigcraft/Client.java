package bigcraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "bigcraft", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            MenuScreens.register(BigCraft.TABLE_MENU.get(), TableScreen::new);
            MenuScreens.register(BigCraft.REACTOR_MENU.get(), ReactorScreen::new);
        });
        MinecraftForge.EVENT_BUS.addListener(Client::armorBar);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(BigCraft.PEARL_ENTITY.get(), ctx -> new ThrownItemRenderer<>(ctx, 2F, false));
        e.registerEntityRenderer(BigCraft.LIMB.get(), BodyRenderer::new);
        e.registerEntityRenderer(BigCraft.CREATURE.get(), BodyRenderer::new);
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item e) {
        e.register((stack, layer) -> layer > 0 ? -1 : 0xFFE000, BigCraft.SUIT.get());
        BigCraft.ARMOR.values().forEach(r -> {
            if (r.get() instanceof DyeableLeatherItem d) {
                e.register((stack, layer) -> layer > 0 ? -1 : d.getColor(stack), r.get());
            }
        });
    }

    // Золотые значки поверх полной шкалы брони
    private static void armorBar(RenderGuiOverlayEvent.Post e) {
        if (e.getOverlay() != VanillaGuiOverlay.ARMOR_LEVEL.type()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer() || mc.options.hideGui) return;
        int extra = mc.player.getArmorValue() - 20;
        if (extra <= 0) return;
        GuiGraphics g = e.getGuiGraphics();
        int left = g.guiWidth() / 2 - 91;
        int top = g.guiHeight() - ((ForgeGui) mc.gui).leftHeight + 10;
        ResourceLocation icons = new ResourceLocation("textures/gui/icons.png");
        g.setColor(1F, 0.75F, 0.05F, 1F);
        for (int i = 0; i * 2 < extra && i < 10; i++) {
            g.blit(icons, left + i * 8, top, i * 2 + 1 < extra ? 34 : 25, 9, 9, 9);
        }
        g.setColor(1F, 1F, 1F, 1F);
    }
}
