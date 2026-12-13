package com.ishland.c2me.client.uncapvd.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientInformation.class)
public class MixinSyncedClientOptions {
   @WrapOperation(method = "write", at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ClientInformation;viewDistance:I", opcode = 180))
   private int wrapRenderDistance(ClientInformation instance, Operation<Integer> original) {
      return Mth.clamp(instance.viewDistance(), 2, 127);
   }
}
