package com.ishland.c2me.rewrites.chunkio.mixin;

import com.ishland.c2me.base.common.scheduler.IVanillaChunkManager;
import com.ishland.c2me.rewrites.chunkio.common.C2MEStorageVanillaInterface;
import java.nio.file.Path;
import net.minecraft.world.level.chunk.storage.IOWorker;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SimpleRegionStorage.class)
public class MixinVersionedChunkStorage {
   @Redirect(
      method = "<init>",
      at = @At(
         value = "NEW",
         target = "(Lnet/minecraft/world/level/chunk/storage/RegionStorageInfo;Ljava/nio/file/Path;Z)Lnet/minecraft/world/level/chunk/storage/IOWorker;"
      )
   )
   private IOWorker redirectStorageIoWorker(RegionStorageInfo arg, Path path, boolean bl) {
      return this instanceof IVanillaChunkManager vanillaChunkManager
         ? new C2MEStorageVanillaInterface(arg, path, bl, pos -> vanillaChunkManager.c2me$getSchedulingManager().positionedExecutor(pos))
         : new C2MEStorageVanillaInterface(arg, path, bl, null);
   }
}
