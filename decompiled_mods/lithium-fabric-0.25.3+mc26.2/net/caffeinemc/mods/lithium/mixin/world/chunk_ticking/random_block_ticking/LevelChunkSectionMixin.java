package net.caffeinemc.mods.lithium.mixin.world.chunk_ticking.random_block_ticking;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Objects;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlags;
import net.caffeinemc.mods.lithium.common.world.section.LithiumSectionData;
import net.caffeinemc.mods.lithium.common.world.section.RandomTickingSectionDataHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.PalettedContainer.CountConsumer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements LithiumSectionData {
   @Shadow
   @Final
   private PalettedContainer<BlockState> states;

   @Inject(method = "<init>(Lnet/minecraft/world/level/chunk/PalettedContainerFactory;)V", at = @At("RETURN"))
   private void initAirSection(PalettedContainerFactory palettedContainerFactory, CallbackInfo ci) {
      LithiumSectionData.SectionData sectionData = this.lithium$getSectionData();
      if (sectionData.getRandomTickableBlocksByY() != null) {
         throw new IllegalStateException("RandomTickableBlocksByY already initialized!");
      }

      sectionData.setRandomTickableBlocksByY(new byte[RandomTickingSectionDataHelper.BYTE_COUNT]);
      if (this.states.maybeHas(BlockStateFlags.RANDOM_TICKING)) {
         RandomTickingSectionDataHelper.initDataForAllRandomTickingSection(sectionData);
      } else {
         RandomTickingSectionDataHelper.initNonRandomTickingSection(sectionData);
      }
   }

   @Inject(method = "recalcBlockCounts()V", at = @At("HEAD"))
   private void createFlagCounters(CallbackInfo ci) {
      this.lithium$getSectionData().setRandomTickableBlocksByY(new byte[RandomTickingSectionDataHelper.BYTE_COUNT]);
   }

   @WrapOperation(
      method = "recalcBlockCounts()V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/chunk/PalettedContainer;count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V"
      )
   )
   private void initFlagCountersAndRecalcBlockCounts(PalettedContainer<BlockState> blockStates, CountConsumer<BlockState> output, Operation<Void> original) {
      byte[] randomTickableBlocksByY = Objects.requireNonNull(this.lithium$getSectionData().getRandomTickableBlocksByY());
      if (output instanceof RandomTickingSectionDataHelper.LithiumRandomTickingBlockCounter lithiumRandomTickingBlockCounter) {
         lithiumRandomTickingBlockCounter.lithium$initRandomTickingBlockCounter(randomTickableBlocksByY);
      }

      original.call(new Object[]{blockStates, output});
      if (output instanceof RandomTickingSectionDataHelper.LithiumRandomTickingBlockCounter lithiumRandomTickingBlockCounter) {
         lithiumRandomTickingBlockCounter.lithium$handleAfterCounting((LevelChunkSection)this);
      } else {
         RandomTickingSectionDataHelper.naiveInitializeData(blockStates, randomTickableBlocksByY);
      }
   }

   @Inject(
      method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("RETURN")
   )
   private void updateRandomTickableBlockCounts(
      int x, int y, int z, BlockState newState, boolean lock, CallbackInfoReturnable<BlockState> cir, @Local(name = "previous") BlockState oldState
   ) {
      int prevFlags = ((BlockStateFlagHolder)oldState).lithium$getAllFlags();
      int flags = ((BlockStateFlagHolder)newState).lithium$getAllFlags();
      int mask = 1 << BlockStateFlags.RANDOM_TICKING.getIndex();
      if ((prevFlags & mask) != (flags & mask)) {
         if ((prevFlags & mask) != 0) {
            RandomTickingSectionDataHelper.removeAt(x, y, z, this.lithium$getSectionDataDirect().getRandomTickableBlocksByY());
         } else {
            RandomTickingSectionDataHelper.addAt(x, y, z, this.lithium$getSectionDataDirect().getRandomTickableBlocksByY());
         }
      }
   }
}
