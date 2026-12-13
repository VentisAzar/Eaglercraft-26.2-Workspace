package ca.fxco.moreculling.api.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;

public interface ExtendedBlockModelRenderState {
   void moreculling$submitModelWithoutFace(RenderType var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, int var6, Direction var7);

   void moreculling$submitModelForFace(RenderType var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, int var6, Direction var7);

   void moreculling$submitModelFor3Faces(
      RenderType var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, int var6, Direction var7, Direction var8, Direction var9
   );

   void moreculling$submitModelForFaces(RenderType var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, int var6, Direction[] var7);
}
