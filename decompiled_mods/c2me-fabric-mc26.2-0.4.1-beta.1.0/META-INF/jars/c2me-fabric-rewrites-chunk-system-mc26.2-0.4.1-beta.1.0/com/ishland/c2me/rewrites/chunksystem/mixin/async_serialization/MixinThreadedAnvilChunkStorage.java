package com.ishland.c2me.rewrites.chunksystem.mixin.async_serialization;

import com.mojang.datafixers.DataFixer;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkHolder.PlayerProvider;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ChunkMap.class)
public abstract class MixinThreadedAnvilChunkStorage extends SimpleRegionStorage implements PlayerProvider {
   public MixinThreadedAnvilChunkStorage(RegionStorageInfo storageKey, Path path, DataFixer dataFixer, boolean bl, DataFixTypes dataFixTypes) {
      super(storageKey, path, dataFixer, bl, dataFixTypes);
   }

   @Shadow
   protected abstract CompoundTag upgradeChunkTag(CompoundTag var1);

   @Overwrite
   private CompletableFuture<Optional<CompoundTag>> readChunk(ChunkPos chunkPos) {
      return this.read(chunkPos)
         .thenCompose(
            nbt -> {
               if (nbt.isPresent()) {
                  CompoundTag compound = (CompoundTag)nbt.get();
                  return NbtUtils.getDataVersion(compound, -1) != SharedConstants.getCurrentVersion().dataVersion().version()
                     ? CompletableFuture.supplyAsync(() -> Optional.of(this.upgradeChunkTag(compound)), Util.backgroundExecutor())
                     : CompletableFuture.completedFuture((Optional<CompoundTag>)nbt);
               } else {
                  return CompletableFuture.completedFuture(Optional.empty());
               }
            }
         );
   }
}
