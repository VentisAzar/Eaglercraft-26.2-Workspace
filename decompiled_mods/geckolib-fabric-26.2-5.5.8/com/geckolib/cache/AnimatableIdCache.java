package com.geckolib.cache;

import com.geckolib.GeckoLibConstants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class AnimatableIdCache extends SavedData {
   private static final Codec<AnimatableIdCache> CODEC = RecordCodecBuilder.create(
      builder -> builder.group(Codec.LONG.fieldOf("last_id").forGetter(cache -> cache.lastId)).apply(builder, AnimatableIdCache::new)
   );
   public static final SavedDataType<AnimatableIdCache> TYPE = new SavedDataType(
      GeckoLibConstants.id("animatable_id_ticker"), AnimatableIdCache::new, CODEC, null
   );
   private long lastId;

   private AnimatableIdCache() {
      this(0L);
   }

   private AnimatableIdCache(long lastId) {
      this.lastId = lastId;
   }

   public static long getFreeId(ServerLevel level) {
      return getCache(level.getServer().overworld()).getNextId();
   }

   private long getNextId() {
      this.setDirty();
      return ++this.lastId;
   }

   private static AnimatableIdCache getCache(ServerLevel level) {
      return (AnimatableIdCache)level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
   }
}
