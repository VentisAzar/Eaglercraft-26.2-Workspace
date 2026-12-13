package ca.fxco.moreculling.api.renderers.modelsubmit;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public final class BlockModelSubmitForFace extends MorecullingBlockModelSubmit {
   private final Direction forFace;

   public BlockModelSubmitForFace(
      Pose pose,
      RenderType renderType,
      List<BlockStateModelPart> modelParts,
      int[] tintLayers,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      @Nullable Pose sheetedDecalPose,
      Object mesh,
      Direction forFace
   ) {
      super(pose, renderType, modelParts, tintLayers, lightCoords, overlayCoords, outlineColor, sheetedDecalPose, mesh);
      this.forFace = forFace;
   }

   @Override
   public boolean shouldCull(Direction face) {
      return face != this.forFace;
   }
}
