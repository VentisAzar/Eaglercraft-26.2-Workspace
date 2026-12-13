package com.ishland.c2me.opts.allocs.mixin;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CompoundTag.class)
public class MixinNbtCompound {
   @Shadow
   @Final
   private Map<String, Tag> tags;

   @Overwrite
   public CompoundTag copy() {
      Map<String, Tag> map = new Object2ObjectOpenHashMap(Maps.transformValues(this.tags, Tag::copy));
      return new CompoundTag(map);
   }

   @ModifyArg(method = "<init>()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;<init>(Ljava/util/Map;)V"), index = 0)
   private static Map<String, Tag> modifyMap(Map<String, Tag> map) {
      return new Object2ObjectOpenHashMap();
   }
}
