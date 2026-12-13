package net.caffeinemc.mods.lithium.mixin.chunk.serialization;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntConsumer;
import java.util.stream.LongStream;
import net.caffeinemc.mods.lithium.common.world.chunk.CompactingPackedIntegerArray;
import net.caffeinemc.mods.lithium.common.world.chunk.LithiumHashPalette;
import net.caffeinemc.mods.lithium.mixin.util.accessors.StrategyAccessor;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.Configuration;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.chunk.PalettedContainer.CountConsumer;
import net.minecraft.world.level.chunk.PalettedContainer.Data;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PalettedContainer.class, priority = 50)
public abstract class PalettedContainerMixin<T> {
   private static final ThreadLocal<short[]> CACHED_ARRAY_4096 = ThreadLocal.withInitial(() -> new short[4096]);
   private static final ThreadLocal<short[]> CACHED_ARRAY_64 = ThreadLocal.withInitial(() -> new short[64]);
   @Shadow
   private volatile Data<T> data;

   @Shadow
   public abstract void acquire();

   @Shadow
   protected abstract T get(int var1);

   @Shadow
   public abstract void release();

   @Overwrite
   public PackedData<T> pack(Strategy<T> strategy) {
      this.acquire();
      LithiumHashPalette<T> hashPalette = null;
      Optional<LongStream> data = Optional.empty();
      List<T> elements = null;
      Palette<T> palette = this.data.palette();
      BitStorage storage = this.data.storage();
      if (storage instanceof ZeroBitStorage || palette.getSize() == 1) {
         elements = List.of((T)palette.valueFor(0));
      } else if (palette instanceof LithiumHashPalette<T> lithiumHashPalette) {
         hashPalette = lithiumHashPalette;
      }

      if (elements == null) {
         LithiumHashPalette<T> compactedPalette = new LithiumHashPalette<>(storage.getBits());
         short[] array = this.getOrCreate(strategy.entryCount());
         ((CompactingPackedIntegerArray)storage).lithium$compact(this.data.palette(), compactedPalette, array);
         Configuration origConfig;
         if (hashPalette != null
            && hashPalette.getSize() == compactedPalette.getSize()
            && !(origConfig = ((StrategyAccessor)strategy).lithium$getConfigurationForPaletteSize(hashPalette.getSize())).alwaysRepack()
            && storage.getBits() == origConfig.bitsInStorage()) {
            data = this.asOptional((long[])storage.getRaw().clone());
            elements = hashPalette.getElements();
         } else {
            int bits = ((StrategyAccessor)strategy).lithium$getConfigurationForPaletteSize(compactedPalette.getSize()).bitsInStorage();
            if (bits != 0) {
               SimpleBitStorage copy = new SimpleBitStorage(bits, array.length);

               for (int i = 0; i < array.length; i++) {
                  copy.set(i, array[i]);
               }

               data = this.asOptional(copy.getRaw());
            }

            elements = compactedPalette.getElements();
         }
      }

      this.release();
      return new PackedData(elements, data);
   }

   private Optional<LongStream> asOptional(long[] data) {
      return Optional.of(Arrays.stream(data));
   }

   private short[] getOrCreate(int size) {
      return switch (size) {
         case 64 -> (short[])CACHED_ARRAY_64.get();
         case 4096 -> (short[])CACHED_ARRAY_4096.get();
         default -> new short[size];
      };
   }

   @WrapOperation(
      method = "count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V",
      at = @At(value = "NEW", target = "()Lit/unimi/dsi/fastutil/ints/Int2IntOpenHashMap;")
   )
   private Int2IntOpenHashMap returnDummyInstance(Operation<Int2IntOpenHashMap> original) {
      int len = this.data.palette().getSize();
      return len > 4096 ? (Int2IntOpenHashMap)original.call(new Object[0]) : null;
   }

   @ModifyArg(
      method = "count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/BitStorage;getAll(Ljava/util/function/IntConsumer;)V")
   )
   private IntConsumer getFastCountingLambda(
      IntConsumer output, @Local(name = "counts") Int2IntOpenHashMap counts, @Share(value = "countsArray", namespace = "lithium") LocalRef<short[]> countsRef
   ) {
      if (counts != null) {
         return output;
      }

      short[] countsArray = new short[this.data.palette().getSize()];
      countsRef.set(countsArray);
      return i -> countsArray[i]++;
   }

   @Inject(
      method = "count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V",
      at = @At(
         value = "INVOKE",
         target = "Lit/unimi/dsi/fastutil/ints/Int2IntOpenHashMap;int2IntEntrySet()Lit/unimi/dsi/fastutil/ints/Int2IntMap$FastEntrySet;"
      ),
      cancellable = true
   )
   private void fastForEachAndCancelMethod(
      CountConsumer<T> output,
      CallbackInfo ci,
      @Local(name = "counts") Int2IntOpenHashMap counts,
      @Share(value = "countsArray", namespace = "lithium") LocalRef<short[]> countsRef
   ) {
      if (counts == null) {
         ci.cancel();
         short[] countsArray = Objects.requireNonNull((short[])countsRef.get());

         for (int i = 0; i < countsArray.length; i++) {
            output.accept(this.data.palette().valueFor(i), countsArray[i]);
         }
      }
   }
}
