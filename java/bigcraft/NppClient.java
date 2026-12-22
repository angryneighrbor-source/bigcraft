package bigcraft;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "bigcraft", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class NppClient {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(MothModel.LAYER, MothModel::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Npp.GUARD.get(), ctx -> new Human<Guard>(ctx, "guard"));
        e.registerEntityRenderer(Npp.SCIENTIST.get(), ctx -> new Human<Scientist>(ctx, "scientist"));
        e.registerEntityRenderer(Npp.MOTH.get(), MothRenderer::new);
    }

    static class Human<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
        private final ResourceLocation skin;

        Human(EntityRendererProvider.Context ctx, String name) {
            super(ctx, new HumanoidModel<T>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
            skin = new ResourceLocation("bigcraft", "textures/entity/" + name + ".png");
        }

        @Override public ResourceLocation getTextureLocation(T e) { return skin; }
    }

    static class MothRenderer extends MobRenderer<Moth, MothModel> {
        MothRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new MothModel(ctx.bakeLayer(MothModel.LAYER)), 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(Moth e) {
            return new ResourceLocation("bigcraft", "textures/entity/moth.png");
        }
    }
}
