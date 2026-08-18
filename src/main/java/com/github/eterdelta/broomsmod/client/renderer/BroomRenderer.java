package com.github.eterdelta.broomsmod.client.renderer;

import com.github.eterdelta.broomsmod.entity.WoodenBroomEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public abstract class BroomRenderer<T extends WoodenBroomEntity> extends EntityRenderer<T, BroomRenderer.BroomRenderState> {
    public BroomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public BroomRenderState createRenderState() {
        return new BroomRenderState();
    }

    @Override
    public void extractRenderState(T broomEntity, BroomRenderState state, float partialTick) {
        super.extractRenderState(broomEntity, state, partialTick);
        state.yRot = Mth.rotLerp(partialTick, broomEntity.yRotO, broomEntity.getYRot());
        state.hurtTime = broomEntity.getHurtTime() - partialTick;
        state.enchanted = broomEntity.getItem().isEnchanted();
        state.hasPassengers = !broomEntity.getPassengers().isEmpty();
    }

    @Override
    public void render(BroomRenderState state, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.5D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.yRot));

        if (state.hurtTime > 0.0F) {
            float swingDegrees = Mth.sin(state.hurtTime) * state.hurtTime * 2.5F / 10.0F;
            poseStack.mulPose(Axis.XP.rotationDegrees(swingDegrees));
            poseStack.mulPose(Axis.ZP.rotationDegrees(swingDegrees));
        }

        EntityModel<BroomRenderState> broomModel = this.getBroomModel();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        broomModel.setupAnim(state);
        VertexConsumer vertexConsumer = this.getBuffer(state, broomModel, this.getTextureLocation(state), bufferSource);
        broomModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(state, poseStack, bufferSource, packedLight);
    }

    public VertexConsumer getBuffer(BroomRenderState state, EntityModel<BroomRenderState> broomModel,
                                    ResourceLocation broomTexture, MultiBufferSource bufferSource) {
        if (state.enchanted) {
            return VertexMultiConsumer.create(bufferSource.getBuffer(RenderType.entityGlint()),
                    bufferSource.getBuffer(broomModel.renderType(broomTexture)));
        }
        return bufferSource.getBuffer(broomModel.renderType(broomTexture));
    }

    public abstract EntityModel<BroomRenderState> getBroomModel();

    public abstract ResourceLocation getTextureLocation(BroomRenderState state);

    public static class BroomRenderState extends EntityRenderState {
        public float yRot;
        public float hurtTime;
        public boolean enchanted;
        public boolean hasPassengers;
    }
}
