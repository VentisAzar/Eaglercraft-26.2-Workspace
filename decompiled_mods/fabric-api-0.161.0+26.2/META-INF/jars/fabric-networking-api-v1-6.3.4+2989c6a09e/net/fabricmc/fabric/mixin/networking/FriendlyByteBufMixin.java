package net.fabricmc.fabric.mixin.networking;

import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FriendlyByteBuf.class)
public class FriendlyByteBufMixin {
   @ModifyArg(
      method = {
            "readCollection",
            "readMap(Ljava/util/function/IntFunction;Lnet/minecraft/network/codec/StreamDecoder;Lnet/minecraft/network/codec/StreamDecoder;)Ljava/util/Map;"
      },
      at = @At(value = "INVOKE", target = "Ljava/util/function/IntFunction;apply(I)Ljava/lang/Object;"),
      index = 0,
      require = 2
   )
   private int limitInitialCapacity(int value) {
      return Math.min(value, 65536);
   }
}
