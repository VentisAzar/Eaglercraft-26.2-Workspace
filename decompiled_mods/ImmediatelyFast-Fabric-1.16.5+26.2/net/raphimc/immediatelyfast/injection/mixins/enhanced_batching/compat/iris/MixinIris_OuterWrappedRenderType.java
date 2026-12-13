package net.raphimc.immediatelyfast.injection.mixins.enhanced_batching.compat.iris;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.raphimc.immediatelyfast.injection.interfaces.IIris_OuterWrappedRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.layer.OuterWrappedRenderType")
public abstract class MixinIris_OuterWrappedRenderType implements IIris_OuterWrappedRenderType {
   @Shadow
   @Final
   private RenderType wrapped;

   @Override
   public RenderType immediatelyFast$getWrapped() {
      return this.wrapped;
   }
}
