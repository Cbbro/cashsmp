package com.bubbleaero.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** One model class for every creature; parts animate according to their names. */
public class AeroModel<T extends Mob> extends HierarchicalModel<T> {
    private final ModelPart root;

    public AeroModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    private ModelPart part(String name) {
        return root.hasChild(name) ? root.getChild(name) : null;
    }

    private void rotate(String name, float x, float y, float z) {
        ModelPart p = part(name);
        if (p != null) {
            p.xRot = x;
            p.yRot = y;
            p.zRot = z;
        }
    }

    @Override
    public void setupAnim(T entity, float swing, float amount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float flap = Mth.cos(age * 1.1F) * 0.9F;
        rotate("wing_l", 0, 0, flap);
        rotate("wing_r", 0, 0, -flap);
        float slow = Mth.sin(age * 0.12F);
        for (int i = 0; i < 4; i++) rotate("tentacle" + i, Mth.sin(age * 0.12F + i) * 0.35F, 0, 0);
        rotate("fin_l", 0, 0, slow * 0.3F);
        rotate("fin_r", 0, 0, -slow * 0.3F);
        rotate("flip_l", 0, 0, 0.4F + slow * 0.3F);
        rotate("flip_r", 0, 0, -0.4F - slow * 0.3F);
        String type = net.minecraft.world.entity.EntityType.getKey(entity.getType()).getPath();
        if (type.equals("glass_koi")) {
            rotate("tail", 0, Mth.sin(age * 0.6F) * 0.5F, 0);
        } else {
            rotate("tail", slow * 0.2F, 0, 0);
            rotate("fluke", slow * 0.2F, 0, 0);
        }
        float step = Mth.cos(swing * 0.66F) * 1.2F * amount;
        rotate("leg_l", step, 0, 0);
        rotate("leg_r", -step, 0, 0);
        rotate("leg_fl", step, 0, 0);
        rotate("leg_fr", -step, 0, 0);
        rotate("leg_bl", -step, 0, 0);
        rotate("leg_br", step, 0, 0);
        rotate("arm_l", -step, 0, 0);
        rotate("arm_r", step, 0, 0);
        ModelPart orb = part("orb");
        if (orb != null) {
            float bob = Mth.sin(age * 0.1F) * 1.5F;
            orb.y += bob;
            for (String eye : new String[]{"eye_l", "eye_r"}) {
                ModelPart p = part(eye);
                if (p != null) p.y += bob;
            }
        }
    }
}
