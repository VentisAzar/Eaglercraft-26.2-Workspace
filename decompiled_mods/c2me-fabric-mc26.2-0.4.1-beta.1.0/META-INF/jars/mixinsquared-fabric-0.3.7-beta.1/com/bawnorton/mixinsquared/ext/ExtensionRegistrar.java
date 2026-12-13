package com.bawnorton.mixinsquared.ext;

import org.jetbrains.annotations.ApiStatus.Internal;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;

@Internal
public final class ExtensionRegistrar {
   public static void register(IExtension extension) {
      IMixinTransformer transformer = (IMixinTransformer)MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
      Extensions extensions = (Extensions)transformer.getExtensions();
      extensions.add(extension);
   }
}
