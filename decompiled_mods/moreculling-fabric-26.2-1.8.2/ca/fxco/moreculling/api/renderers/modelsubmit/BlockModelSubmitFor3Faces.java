package ca.fxco.moreculling.api.renderers.modelsubmit;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public final class BlockModelSubmitFor3Faces extends MorecullingBlockModelSubmit {
   private final Direction faceX;
   private final Direction faceY;
   private final Direction faceZ;

   public BlockModelSubmitFor3Faces(
      Pose pose,
      RenderType renderType,
      List<BlockStateModelPart> modelParts,
      int[] tintLayers,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      @Nullable Pose sheetedDecalPose,
      Object mesh,
      Direction faceX,
      Direction faceY,
      Direction faceZ
   ) {
      super(pose, renderType, modelParts, tintLayers, lightCoords, overlayCoords, outlineColor, sheetedDecalPose, mesh);
      this.faceX = faceX;
      this.faceY = faceY;
      this.faceZ = faceZ;
   }

   @Override
   public boolean shouldCull(Direction face) {
      return face != this.faceX && face != this.faceY && face != this.faceZ;
   }
}
