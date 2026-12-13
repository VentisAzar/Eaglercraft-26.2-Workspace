package net.caffeinemc.mods.sodium.mixin.core.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.List;
import net.caffeinemc.mods.sodium.api.vertex.format.VertexFormatExtensions;
import net.caffeinemc.mods.sodium.api.vertex.format.VertexFormatRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VertexFormat.class)
public class VertexFormatMixin implements VertexFormatExtensions {
   @Unique
   private int sodium$globalId;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void afterInit(List<VertexFormatElement> elements, int vertexSize, int stepRate, CallbackInfo ci) {
      this.sodium$globalId = VertexFormatRegistry.instance().allocateGlobalId((VertexFormat)this);
   }

   @Unique
   @Override
   public int sodium$getGlobalId() {
      return this.sodium$globalId;
   }
}
