package net.caffeinemc.mods.sodium.mixin.frapi;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemFeatureRenderer.class)
public interface ItemFeatureRendererAccessor {
   @Invoker("useTransparentGlint")
   static boolean fabric_useTransparentGlint(RenderType renderType) {
      throw new AssertionError();
   }

   @Invoker("computeFoilDecalPose")
   static Pose fabric_computeFoilDecalPose(ItemDisplayContext type, Pose pose) {
      throw new AssertionError();
   }
}
