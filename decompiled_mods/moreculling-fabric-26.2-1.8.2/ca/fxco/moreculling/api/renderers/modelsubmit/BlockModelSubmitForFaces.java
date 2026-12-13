package ca.fxco.moreculling.api.renderers.modelsubmit;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public final class BlockModelSubmitForFaces extends MorecullingBlockModelSubmit {
   private final Direction[] faces;

   public BlockModelSubmitForFaces(
      Pose pose,
      RenderType renderType,
      List<BlockStateModelPart> modelParts,
      int[] tintLayers,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      @Nullable Pose sheetedDecalPose,
      Object mesh,
      Direction[] faces
   ) {
      super(pose, renderType, modelParts, tintLayers, lightCoords, overlayCoords, outlineColor, sheetedDecalPose, mesh);
      this.faces = faces;
   }

   @Override
   public boolean shouldCull(Direction face) {
      for (Direction direction : this.faces) {
         if (face == direction) {
            return false;
         }
      }

      return true;
   }
}
