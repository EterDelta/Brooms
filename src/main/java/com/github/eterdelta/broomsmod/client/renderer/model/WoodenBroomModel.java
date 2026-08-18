package com.github.eterdelta.broomsmod.client.renderer.model;

import com.github.eterdelta.broomsmod.BroomsMod;
import com.github.eterdelta.broomsmod.client.renderer.BroomRenderer.BroomRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class WoodenBroomModel extends EntityModel<BroomRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(BroomsMod.id("wooden_broom"), "main");
    private final ModelPart root;

    public WoodenBroomModel(ModelPart root) {
        super(root);
        this.root = root.getChild("root");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 4).addBox(7.75F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 14).addBox(6.75F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 19.0F, 0.25F, 0.0F, -1.5708F, 0.0F));

        root.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 20).addBox(-12.0F, -4.5F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-13.0F, -4.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.25F, 3.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(BroomRenderState state) {
        super.setupAnim(state);
        float f = state.ageInTicks * 0.1F;
        this.root.y = state.hasPassengers ? 3.0F : Mth.sin(f) * 1.8F;
        this.root.xRot = Mth.cos(f * 2) * 0.1F;
        this.root.zRot = Mth.sin(f * 2) * 0.1F;
    }
}
