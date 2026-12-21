package bigcraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

// Рисует убегающие части тела и кракозябру из частей модели игрока
public class BodyRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation SKIN = new ResourceLocation("textures/entity/player/wide/steve.png");
    private static final String[] NAMES = {"right_arm", "left_arm", "right_leg", "left_leg", "body"};
    private final ModelPart root;

    public BodyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        root = ctx.bakeLayer(ModelLayers.PLAYER);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) { return SKIN; }

    // x, y, z в блоках; a - наклон вбок, b - вперёд-назад
    private void part(PoseStack ps, VertexConsumer v, int light, int kind, float x, float y, float z, float a, float b) {
        ModelPart p = root.getChild(NAMES[kind]);
        p.resetPose();
        p.setPos(0, 0, 0);
        ps.pushPose();
        ps.translate(x, y, z);
        ps.mulPose(Axis.ZP.rotationDegrees(180 + a));
        ps.mulPose(Axis.XP.rotationDegrees(b));
        ps.translate(0, -0.3, 0);
        p.render(ps, v, light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }

    @Override
    public void render(T e, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN));
        float time = e.tickCount + partial;
        float swing = Mth.sin(time * 0.7F) * 40;
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-yaw));
        Entity en = e;
        if (en instanceof Limb limb) {
            part(ps, v, light, limb.getKind(), 0, 0.4F + Math.abs(Mth.sin(time * 0.6F)) * 0.25F, 0, 0, swing);
        } else if (en instanceof Creature c) {
            int s = c.getStompTime();
            float lift = s > 8 ? 0.7F : 0;
            part(ps, v, light, 4, 0, 1.3F, 0, 25, 0);
            part(ps, v, light, 0, -0.45F, 1.9F, 0, 140 + swing / 2, 0);
            part(ps, v, light, 1, 0.5F, 1.4F, 0, -70, swing);
            part(ps, v, light, 2, -0.3F, 0.5F, 0, 15, s > 0 ? 0 : swing);
            part(ps, v, light, 3, 0.35F, 0.5F + lift, lift, -15, s > 8 ? -70 : -swing);
        }
        ps.popPose();
        super.render(e, yaw, partial, ps, buffers, light);
    }
}
