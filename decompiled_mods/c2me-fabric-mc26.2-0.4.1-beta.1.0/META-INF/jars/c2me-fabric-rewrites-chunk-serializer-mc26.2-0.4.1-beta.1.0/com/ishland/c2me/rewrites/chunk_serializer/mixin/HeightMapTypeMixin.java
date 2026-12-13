package com.ishland.c2me.rewrites.chunk_serializer.mixin;

import com.ishland.c2me.rewrites.chunk_serializer.common.HeightMapTypeAccessor;
import com.ishland.c2me.rewrites.chunk_serializer.common.NbtWriter;
import java.util.function.Predicate;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.Heightmap.Usage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Types.class)
public class HeightMapTypeMixin implements HeightMapTypeAccessor {
   private byte[] nameBytes;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postInit(String enum$name, int enum$ordinal, int ordinal, String name, Usage purpose, Predicate<?> blockPredicate, CallbackInfo ci) {
      this.nameBytes = NbtWriter.getStringBytes(name);
   }

   @Override
   public byte[] getNameBytes() {
      return this.nameBytes;
   }
}
