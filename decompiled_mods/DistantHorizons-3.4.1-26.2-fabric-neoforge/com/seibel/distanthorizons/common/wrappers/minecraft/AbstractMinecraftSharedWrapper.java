package com.seibel.distanthorizons.common.wrappers.minecraft;

import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractMinecraftSharedWrapper implements IMinecraftSharedWrapper {
   public static boolean supportsSurfaceGeneration = false;

   @Nullable
   protected ResourceKey<Level> deserializeDimensionResourceKey(String dimensionResourceLocation) {
      Identifier dimResourceLocation = Identifier.tryParse(dimensionResourceLocation);
      return dimResourceLocation == null ? null : ResourceKey.create(Registries.DIMENSION, dimResourceLocation);
   }

   @Override
   public boolean isServerThreadHealthy() {
      long[] nanoTicks = this.getServerTickTimesNano();
      if (nanoTicks == null) {
         return true;
      }

      long[] sortedNanoTicks = (long[])nanoTicks.clone();
      Arrays.sort(sortedNanoTicks);
      int p99Index = (int)Math.ceil(0.99 * sortedNanoTicks.length) - 1;
      double p99Ms = sortedNanoTicks[Math.max(0, p99Index)] * 1.0E-6;
      double avgMs = Arrays.stream(sortedNanoTicks).average().orElse(0.0) * 1.0E-6;
      return avgMs < 25.0 && p99Ms < 50.0;
   }

   private long @Nullable [] getServerTickTimesNano() {
      if (this.isDedicatedServer()) {
         return null;
      } else {
         return Minecraft.getInstance().getSingleplayerServer() == null ? null : Minecraft.getInstance().getSingleplayerServer().getTickTimesNanos();
      }
   }

   @Override
   public boolean supportsSurfaceGeneration() {
      return supportsSurfaceGeneration;
   }
}
