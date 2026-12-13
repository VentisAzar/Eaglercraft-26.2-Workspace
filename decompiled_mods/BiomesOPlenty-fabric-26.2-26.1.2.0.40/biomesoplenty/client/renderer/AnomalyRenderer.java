package biomesoplenty.client.renderer;

import biomesoplenty.block.AnomalyBlock;
import biomesoplenty.block.entity.AnomalyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AnomalyRenderer implements BlockEntityRenderer<AnomalyBlockEntity, AnomalyRenderer.AnomalyRenderState> {
   public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
   private final BlockModelResolver blockModelResolver;

   public AnomalyRenderer(Context context) {
      this.blockModelResolver = context.blockModelResolver();
   }

   public AnomalyRenderer.AnomalyRenderState createRenderState() {
      return new AnomalyRenderer.AnomalyRenderState();
   }

   public void extractRenderState(
      AnomalyBlockEntity blockEntity, AnomalyRenderer.AnomalyRenderState renderState, float $$2, Vec3 $$3, @Nullable CrumblingOverlay $$4
   ) {
      BlockEntityRenderState.extractBase(blockEntity, renderState, $$4);
      renderState.state = blockEntity.getBlockState();
      this.blockModelResolver.update(renderState.anomalyRenderState, blockEntity.getRenderState(), BLOCK_DISPLAY_CONTEXT);
   }

   public void submit(AnomalyRenderer.AnomalyRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      BlockState state = renderState.state;
      if (state.getValue(AnomalyBlock.ANOMALY_TYPE) != AnomalyBlock.AnomalyType.STABLE) {
         try {
            poseStack.pushPose();
            renderState.anomalyRenderState.submit(poseStack, submitNodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
         } catch (Exception var7) {
         }
      }
   }

   public int getViewDistance() {
      return 32;
   }

   public static class AnomalyRenderState extends BlockEntityRenderState {
      public final BlockModelRenderState anomalyRenderState = new BlockModelRenderState();
      public BlockState state;
   }
}
