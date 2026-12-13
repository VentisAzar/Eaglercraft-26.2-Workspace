package com.geckolib.mixin.client;

import com.geckolib.GeckoLibConstants;
import com.geckolib.renderer.internal.GeckolibItemSpecialRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs.LateBoundIdMapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpecialModelRenderers.class)
public class SpecialModelRenderersMixin {
   @Shadow
   @Final
   private static LateBoundIdMapper<Identifier, MapCodec<? extends Unbaked<?>>> ID_MAPPER;

   @Inject(method = "bootstrap", at = @At("TAIL"))
   private static void geckolib$addSpecialRenderer(CallbackInfo ci) {
      ID_MAPPER.put(GeckoLibConstants.id("geckolib"), GeckolibItemSpecialRenderer.Unbaked.MAP_CODEC);
   }
}
