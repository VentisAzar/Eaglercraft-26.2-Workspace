package dev.architectury.core.item;

import dev.architectury.hooks.fluid.FluidBucketHooks;
import dev.architectury.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.material.Fluid;

public class ArchitecturyBucketItem extends BucketItem {
   public ArchitecturyBucketItem(Supplier<? extends Fluid> fluid, Properties properties) {
      super(checkPlatform(fluid).get(), properties);
   }

   private static <T> T checkPlatform(T obj) {
      if (Platform.isNeoForge()) {
         throw new IllegalStateException("This class should've been replaced on NeoForge!");
      } else {
         return obj;
      }
   }

   public final Fluid getContainedFluid() {
      return FluidBucketHooks.getFluid(this);
   }
}
