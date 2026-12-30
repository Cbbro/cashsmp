package com.bubbleaero.client;

import com.bubbleaero.BubbleAero;
import com.bubbleaero.entity.FloatingCreature;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class FloatingModel<T extends FloatingCreature> extends HierarchicalModel<T> {
    public static final ModelLayerLocation BUTTERFLY = layer("butterfly");
    public static final ModelLayerLocation JELLY = layer("sky_jelly");
    public static final ModelLayerLocation BUBBLE = layer("bubble_sprite");

    private final ModelPart root;

    public FloatingModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(BubbleAero.MODID, name), "main");
    }

    public static LayerDefinition butterfly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -4F, 1, 1, 8),
                PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 16).addBox(0F, 0F, -5F, 8, 0, 10),
                PartPose.offset(0.5F, 20F, 0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-8F, 0F, -5F, 8, 0, 10),
                PartPose.offset(-0.5F, 20F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition jelly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -6F, 12, 8, 12),
                PartPose.offset(0F, 14F, 0F));
        for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0) ? -3F : 3F;
            float z = (i < 2) ? -3F : 3F;
            root.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, 0F, -0.5F, 1, 8, 1),
                    PartPose.offset(x, 16F, z));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition bubble() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("orb", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -6F, 12, 12, 12),
                PartPose.offset(0F, 18F, 0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        if (root.hasChild("left_wing")) {
            float flap = Mth.cos(age * 1.1F) * 0.9F;
            root.getChild("left_wing").zRot = flap;
            root.getChild("right_wing").zRot = -flap;
        }
        for (int i = 0; i < 4; i++) {
            if (root.hasChild("tentacle" + i)) {
                root.getChild("tentacle" + i).xRot = Mth.sin(age * 0.12F + i) * 0.35F;
            }
        }
        if (root.hasChild("orb")) {
            root.getChild("orb").y += Mth.sin(age * 0.1F) * 1.5F;
        }
    }
}
