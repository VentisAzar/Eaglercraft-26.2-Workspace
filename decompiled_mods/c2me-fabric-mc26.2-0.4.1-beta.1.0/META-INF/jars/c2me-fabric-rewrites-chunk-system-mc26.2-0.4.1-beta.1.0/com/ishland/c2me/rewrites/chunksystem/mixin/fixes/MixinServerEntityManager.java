package com.ishland.c2me.rewrites.chunksystem.mixin.fixes;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PersistentEntitySectionManager.class)
public abstract class MixinServerEntityManager {
   @Mutable
   @Shadow
   @Final
   private LongSet chunksToUnload;

   @Shadow
   protected abstract boolean processChunkUnload(long var1);

   @Inject(method = "<init>", at = @At("RETURN"))
   private void replacePendingUnloads(CallbackInfo ci) {
      this.chunksToUnload = new LongLinkedOpenHashSet(this.chunksToUnload);
   }

   @Overwrite
   private void processUnloads() {
      LongSet pendingUnloads = this.chunksToUnload;
      if (!(pendingUnloads instanceof LongLinkedOpenHashSet)) {
         pendingUnloads = this.chunksToUnload = new LongLinkedOpenHashSet(pendingUnloads);
      }

      LongLinkedOpenHashSet linkedOpenHashSet = (LongLinkedOpenHashSet)pendingUnloads;

      while (!linkedOpenHashSet.isEmpty()) {
         long pos = linkedOpenHashSet.removeFirstLong();
         this.processChunkUnload(pos);
      }
   }
}
