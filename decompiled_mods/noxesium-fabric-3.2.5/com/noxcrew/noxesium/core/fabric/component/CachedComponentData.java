package com.noxcrew.noxesium.core.fabric.component;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CachedComponentData<T> {
   private final Tag tag;
   @Nullable
   private Codec<T> codec;
   @Nullable
   private T object;

   public CachedComponentData(Tag tag, @NotNull Codec<T> codec) {
      this.tag = tag;
      this.codec = codec;
   }

   @Nullable
   public T load() {
      if (this.codec == null) {
         return this.object;
      }

      DataResult<Pair<T, Tag>> result = this.codec.decode(NbtOps.INSTANCE, this.tag);
      if (result.hasResultOrPartial()) {
         this.object = result.resultOrPartial().<T>map(Pair::getFirst).orElse(null);
      }

      this.codec = null;
      return this.object;
   }
}
