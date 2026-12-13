package ca.fxco.moreculling.api.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public interface ExtendedItemStackRenderState {
   void moreculling$submitBakedItemModelWithoutFace(PoseStack var1, SubmitNodeCollector var2, int var3, int var4, int var5, @Nullable Direction var6);

   void moreculling$submitBakedItemModelForFace(PoseStack var1, SubmitNodeCollector var2, int var3, int var4, int var5, Direction var6);

   void moreculling$submitBakedItemModelOnly3Faces(
      PoseStack var1, SubmitNodeCollector var2, int var3, int var4, int var5, Direction var6, Direction var7, Direction var8
   );

   void moreculling$submitItemFrameItem(PoseStack var1, SubmitNodeCollector var2, int var3, ItemFrameRenderState var4, Camera var5);
}
