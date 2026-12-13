package de.cristelknight.cristellib.mixin;

import de.cristelknight.cristellib.builtinpacks.BuiltInPackLoader;
import java.util.function.Consumer;
import net.fabricmc.fabric.impl.resource.ResourceLoaderImpl;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourceLoaderImpl.class)
public class ResourceLoaderImplMixin {
   @Inject(method = "registerBuiltinResourcePacks", at = @At("TAIL"))
   private static void cristellib$registerBuiltinResourcePacks(PackType type, Consumer<Pack> consumer, CallbackInfo ci) {
      BuiltInPackLoader.getPacks(consumer, type);
   }
}
