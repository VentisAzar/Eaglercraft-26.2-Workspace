package net.fabricmc.fabric.mixin.client.indigo.renderer;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemFeatureRenderer.class)
public interface ItemFeatureRendererAccessor {
   @Invoker("computeFoilDecalPose")
   static Pose fabric_computeFoilDecalPose(ItemDisplayContext type, Pose pose) {
      throw new AssertionError();
   }

   @Invoker("useTransparentGlint")
   static boolean fabric_useTransparentGlint(RenderType renderType) {
      throw new AssertionError();
   }
}
