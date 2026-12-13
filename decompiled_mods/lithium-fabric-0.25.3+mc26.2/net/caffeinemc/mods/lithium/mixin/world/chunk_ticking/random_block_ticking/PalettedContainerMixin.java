package net.caffeinemc.mods.lithium.mixin.world.chunk_ticking.random_block_ticking;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.function.IntConsumer;
import net.caffeinemc.mods.lithium.common.world.section.RandomTickingSectionDataHelper;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainer.CountConsumer;
import net.minecraft.world.level.chunk.PalettedContainer.Data;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PalettedContainer.class)
public class PalettedContainerMixin<T> {
   @Shadow
   private volatile Data<T> data;

   @ModifyArg(
      method = "count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/BitStorage;getAll(Ljava/util/function/IntConsumer;)V")
   )
   private IntConsumer initializeRandomTickExtraData(
      final IntConsumer originalConsumer,
      @Local(argsOnly = true) CountConsumer<T> output,
      @Local(name = "counts") final Int2IntOpenHashMap counts,
      @Share(value = "countsArray", namespace = "lithium") final LocalRef<short[]> countsRef
   ) {
      if (output instanceof RandomTickingSectionDataHelper.LithiumRandomTickingBlockCounter lithiumRandomTickingBlockCounter) {
         final Palette<T> palette = this.data.palette();
         return new IntConsumer() {
            int index = 0;

            @Override
            public void accept(int value) {
               originalConsumer.accept(value);
               this.index++;
               if (this.index % 248 == 0 || this.index == 4096) {
                  lithiumRandomTickingBlockCounter.lithium$finishedCountingMinisection(counts, (short[])countsRef.get(), palette);
               }
            }
         };
      } else {
         return originalConsumer;
      }
   }

   @WrapOperation(
      method = "count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;accept(Ljava/lang/Object;I)V")
   )
   private void handleWholeSectionSingleBlock(CountConsumer<T> countConsumer, T singleBlockState, int count, Operation<Void> original) {
      if (countConsumer instanceof RandomTickingSectionDataHelper.LithiumRandomTickingBlockCounter lithiumRandomTickingBlockCounter) {
         lithiumRandomTickingBlockCounter.lithium$wholeSectionSingleBlock(singleBlockState, count);
      }

      original.call(new Object[]{countConsumer, singleBlockState, count});
   }
}
