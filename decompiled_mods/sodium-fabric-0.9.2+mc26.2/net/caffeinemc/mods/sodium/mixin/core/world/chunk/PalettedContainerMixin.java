package net.caffeinemc.mods.sodium.mixin.core.world.chunk;

import java.util.Objects;
import net.caffeinemc.mods.sodium.client.world.BitStorageExtension;
import net.caffeinemc.mods.sodium.client.world.PalettedContainerROExtension;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.chunk.PalettedContainer.Data;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PalettedContainer.class)
public abstract class PalettedContainerMixin<T> implements PalettedContainerROExtension<T> {
   @Shadow
   private volatile Data<T> data;
   @Shadow
   @Final
   private Strategy<T> strategy;

   @Shadow
   public abstract PalettedContainer<T> copy();

   @Override
   public void sodium$unpack(T[] values) {
      Strategy<T> strategy = Objects.requireNonNull(this.strategy);
      if (values.length != strategy.entryCount()) {
         throw new IllegalArgumentException("Array is wrong size");
      }

      Data<T> data = Objects.requireNonNull(this.data, "PalettedContainer must have data");
      BitStorageExtension storage = (BitStorageExtension)data.storage();
      storage.sodium$unpack(values, data.palette());
   }

   @Override
   public void sodium$unpack(T[] values, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
      Strategy<T> strategy = Objects.requireNonNull(this.strategy);
      if (values.length != strategy.entryCount()) {
         throw new IllegalArgumentException("Array is wrong size");
      }

      Data<T> data = Objects.requireNonNull(this.data, "PalettedContainer must have data");
      BitStorage storage = data.storage();
      Palette<T> palette = data.palette();

      for (int y = minY; y <= maxY; y++) {
         for (int z = minZ; z <= maxZ; z++) {
            for (int x = minX; x <= maxX; x++) {
               int localBlockIndex = strategy.getIndex(x, y, z);
               int paletteIndex = storage.get(localBlockIndex);
               T paletteValue = (T)palette.valueFor(paletteIndex);
               values[localBlockIndex] = paletteValue;
            }
         }
      }
   }

   @Override
   public PalettedContainerRO<T> sodium$copy() {
      return this.copy();
   }
}
