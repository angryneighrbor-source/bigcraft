package bigcraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MothModel extends EntityModel<Moth> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("bigcraft", "moth"), "main");
    private final ModelPart root, right, left;

    public MothModel(ModelPart root) {
        this.root = root;
        right = root.getChild("right");
        left = root.getChild("left");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-3, -8, -3, 6, 18, 6)
            .texOffs(24, 0).addBox(-4, -15, -4, 8, 7, 8)
            .texOffs(56, 0).addBox(-3, -23, -1, 1, 8, 1)
            .texOffs(56, 0).addBox(2, -23, -1, 1, 8, 1), PartPose.offset(0, 4, 0));
        p.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 32).addBox(-24, -14, 0, 24, 26, 1),
            PartPose.offset(-3, 4, 2));
        p.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0, -14, 0, 24, 26, 1),
            PartPose.offset(3, 4, 2));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Moth e, float swing, float amount, float age, float headYaw, float headPitch) {
        float flap = Mth.sin(age * 0.5F) * 0.6F;
        right.yRot = flap;
        left.yRot = -flap;
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer v, int light, int overlay, float r, float g, float b, float a) {
        root.render(ps, v, light, overlay, r, g, b, a);
    }
}
