package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RandomizedIntStateProvider.class)
public abstract class MixinRandomizedIntBlockStateProvider {
   @Shadow
   @Nullable
   private IntegerProperty property;
   @Shadow
   @Final
   private BlockStateProvider source;
   @Shadow
   @Final
   private String propertyName;
   @Shadow
   @Final
   private IntProvider values;

   @Shadow
   @Nullable
   private static IntegerProperty findProperty(BlockState state, String propertyName) {
      throw new AbstractMethodError();
   }

   @Overwrite
   public BlockState getState(WorldGenLevel level, RandomSource random, BlockPos pos) {
      BlockState unmodifiedState = this.source.getState(level, random, pos);
      IntegerProperty propertyLocal = this.property;
      if (propertyLocal == null || !unmodifiedState.hasProperty(propertyLocal)) {
         IntegerProperty property = findProperty(unmodifiedState, this.propertyName);
         if (property == null) {
            return unmodifiedState;
         }

         propertyLocal = this.property = property;
      }

      return (BlockState)unmodifiedState.setValue(propertyLocal, this.values.sample(random));
   }
}
