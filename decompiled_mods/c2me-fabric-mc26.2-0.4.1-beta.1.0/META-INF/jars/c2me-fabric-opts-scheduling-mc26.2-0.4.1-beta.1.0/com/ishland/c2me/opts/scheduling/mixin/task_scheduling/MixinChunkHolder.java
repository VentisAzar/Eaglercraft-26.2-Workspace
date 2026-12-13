package com.ishland.c2me.opts.scheduling.mixin.task_scheduling;

import com.ishland.c2me.opts.scheduling.common.DuckChunkHolder;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicIntegerArray;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkHolder.LevelChangeListener;
import net.minecraft.server.level.ChunkHolder.PlayerProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkHolder.class)
public abstract class MixinChunkHolder implements DuckChunkHolder {
   @Shadow
   @Final
   private LevelLightEngine lightEngine;
   private AtomicIntegerArray[] c2me$dirtyLightSections;
   private final AtomicBoolean c2me$scheduledLightUndirty = new AtomicBoolean(false);

   @Shadow
   public abstract boolean sectionLightChanged(LightLayer var1, int var2);

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(
      ChunkPos pos,
      int level,
      LevelHeightAccessor world,
      LevelLightEngine lightingProvider,
      LevelChangeListener levelUpdateListener,
      PlayerProvider playersWatchingChunkProvider,
      CallbackInfo ci
   ) {
      this.c2me$dirtyLightSections = new AtomicIntegerArray[LightLayer.values().length];

      for (int i = 0; i < this.c2me$dirtyLightSections.length; i++) {
         this.c2me$dirtyLightSections[i] = new AtomicIntegerArray(this.lightEngine.getMaxLightSection() - this.lightEngine.getMinLightSection() + 1);
      }
   }

   @Override
   public void c2me$queueLightSectionDirty(LightLayer lightType, int sectionY) {
      if (sectionY >= this.lightEngine.getMinLightSection() && sectionY <= this.lightEngine.getMaxLightSection()) {
         this.c2me$dirtyLightSections[lightType.ordinal()].set(sectionY - this.lightEngine.getMinLightSection(), 1);
      }
   }

   @Override
   public boolean c2me$shouldScheduleUndirty() {
      return this.c2me$scheduledLightUndirty.compareAndSet(false, true);
   }

   @Override
   public boolean c2me$undirtyLight() {
      if (!this.c2me$scheduledLightUndirty.compareAndSet(true, false)) {
         return false;
      }

      boolean hasDirtyLight = false;
      AtomicIntegerArray[] me$dirtyLightSections = this.c2me$dirtyLightSections;
      int bottomY = this.lightEngine.getMinLightSection();
      int __i = 0;

      for (int me$dirtyLightSectionsLength = me$dirtyLightSections.length; __i < me$dirtyLightSectionsLength; __i++) {
         AtomicIntegerArray section = me$dirtyLightSections[__i];
         LightLayer lightType = LightLayer.values()[__i];

         for (int j = 0; j < section.length(); j++) {
            if (section.compareAndSet(j, 1, 0)) {
               hasDirtyLight |= this.sectionLightChanged(lightType, j + bottomY);
            }
         }
      }

      return hasDirtyLight;
   }
}
