package com.bubbleaero.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class AeroModels {
    public static LayerDefinition butterfly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1F, -4F, 1, 1, 8), PartPose.offset(0F, 21F, 0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(18, 0).addBox(0F, 0F, -5F, 8, 0, 10), PartPose.offset(0.5F, 20F, 0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(54, 0).addBox(-8F, 0F, -5F, 8, 0, 10), PartPose.offset(-0.5F, 20F, 0F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition sky_jelly() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -6F, 12, 8, 12), PartPose.offset(0F, 14F, 0F));
        root.addOrReplaceChild("tentacle0", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, 0F, -0.5F, 1, 8, 1), PartPose.offset(-3F, 16F, -3F));
        root.addOrReplaceChild("tentacle1", CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, 0F, -0.5F, 1, 8, 1), PartPose.offset(3F, 16F, -3F));
        root.addOrReplaceChild("tentacle2", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, 0F, -0.5F, 1, 8, 1), PartPose.offset(-3F, 16F, 3F));
        root.addOrReplaceChild("tentacle3", CubeListBuilder.create().texOffs(60, 0).addBox(-0.5F, 0F, -0.5F, 1, 8, 1), PartPose.offset(3F, 16F, 3F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition bubble_sprite() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("orb", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -6F, 12, 12, 12), PartPose.offset(0F, 18F, 0F));
        root.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(48, 0).addBox(1F, -2F, -6.5F, 2, 3, 1), PartPose.offset(0F, 18F, 0F));
        root.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(54, 0).addBox(-3F, -2F, -6.5F, 2, 3, 1), PartPose.offset(0F, 18F, 0F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition cloud_whale() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-12F, -14F, -18F, 24, 14, 32), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 46).addBox(-10F, 0F, -16F, 20, 3, 28), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 77).addBox(-3F, -4F, 0F, 6, 5, 14), PartPose.offset(0F, 16F, 14F));
        root.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(40, 77).addBox(-10F, -2F, 12F, 20, 2, 8), PartPose.offset(0F, 16F, 14F));
        root.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(0, 96).addBox(0F, 0F, -4F, 12, 2, 8), PartPose.offset(12F, 18F, -4F));
        root.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(40, 96).addBox(-12F, 0F, -4F, 12, 2, 8), PartPose.offset(-12F, 18F, -4F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition glass_koi() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -4F, -6F, 4, 5, 10), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5F, -3F, 0F, 1, 5, 5), PartPose.offset(0F, 23F, 4F));
        root.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -7F, -3F, 1, 3, 5), PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition aero_dolphin() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -9F, -10F, 10, 9, 20), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(60, 0).addBox(-2F, -4F, -16F, 4, 3, 6), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(80, 0).addBox(-2F, -2F, 0F, 4, 3, 10), PartPose.offset(0F, 20F, 10F));
        root.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(0, 29).addBox(-6F, -1F, 8F, 12, 1, 5), PartPose.offset(0F, 20F, 10F));
        root.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(34, 29).addBox(-1F, -14F, -3F, 2, 5, 7), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("flip_l", CubeListBuilder.create().texOffs(52, 29).addBox(0F, 0F, -2F, 7, 1, 4), PartPose.offset(5F, 21F, -3F));
        root.addOrReplaceChild("flip_r", CubeListBuilder.create().texOffs(74, 29).addBox(-7F, 0F, -2F, 7, 1, 4), PartPose.offset(-5F, 21F, -3F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition eco_frog() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -7F, -5F, 10, 6, 10), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(40, 0).addBox(1F, -10F, -5F, 3, 3, 3), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(52, 0).addBox(-4F, -10F, -5F, 3, 3, 3), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(64, 0).addBox(-1F, 0F, -1F, 2, 3, 2), PartPose.offset(4F, 21F, -3F));
        root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(72, 0).addBox(-1F, 0F, -1F, 2, 3, 2), PartPose.offset(-4F, 21F, -3F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(80, 0).addBox(-1F, 0F, -1F, 3, 3, 4), PartPose.offset(4F, 21F, 3F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(94, 0).addBox(-2F, 0F, -1F, 3, 3, 4), PartPose.offset(-4F, 21F, 3F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition helper_bot() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -15F, -3F, 10, 10, 6), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-6F, -23F, -5F, 12, 8, 9), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(74, 0).addBox(-5F, -21F, -5.5F, 10, 4, 1), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("antenna", CubeListBuilder.create().texOffs(96, 0).addBox(-0.5F, -27F, -0.5F, 1, 4, 1), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(100, 0).addBox(0F, 0F, -1F, 2, 9, 2), PartPose.offset(5F, 10F, 0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(108, 0).addBox(-2F, 0F, -1F, 2, 9, 2), PartPose.offset(-5F, 10F, 0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(116, 0).addBox(-1.5F, 0F, -1.5F, 3, 5, 3), PartPose.offset(2.5F, 19F, 0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, 0F, -1.5F, 3, 5, 3), PartPose.offset(-2.5F, 19F, 0F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition fluff_bunny() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -9F, -4F, 8, 7, 9), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-3F, -13F, -8F, 6, 6, 6), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(58, 0).addBox(0.5F, -19F, -6F, 2, 6, 1), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(64, 0).addBox(-2.5F, -19F, -6F, 2, 6, 1), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("puff", CubeListBuilder.create().texOffs(70, 0).addBox(-2F, -8F, 5F, 4, 4, 3), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(84, 0).addBox(-1F, 0F, -1F, 2, 2, 4), PartPose.offset(2.5F, 22F, 2F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(96, 0).addBox(-1F, 0F, -1F, 2, 2, 4), PartPose.offset(-2.5F, 22F, 2F));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition glow_snail() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -8F, 6, 3, 15), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(42, 0).addBox(-4F, -13F, -2F, 8, 10, 10), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(78, 0).addBox(-2F, -7F, -9F, 4, 5, 4), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("stalk_l", CubeListBuilder.create().texOffs(94, 0).addBox(0.5F, -12F, -9F, 1, 5, 1), PartPose.offset(0F, 24F, 0F));
        root.addOrReplaceChild("stalk_r", CubeListBuilder.create().texOffs(98, 0).addBox(-1.5F, -12F, -9F, 1, 5, 1), PartPose.offset(0F, 24F, 0F));
        return LayerDefinition.create(mesh, 128, 32);
    }
}
