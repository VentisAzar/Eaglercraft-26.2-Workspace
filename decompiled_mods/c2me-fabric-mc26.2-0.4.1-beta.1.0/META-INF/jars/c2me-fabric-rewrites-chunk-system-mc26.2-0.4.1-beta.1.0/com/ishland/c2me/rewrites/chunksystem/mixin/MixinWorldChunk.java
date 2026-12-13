package com.ishland.c2me.rewrites.chunksystem.mixin;

import com.ishland.c2me.rewrites.chunksystem.common.ducks.WorldChunkExtension;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LevelChunk.class)
public class MixinWorldChunk implements WorldChunkExtension {
   @Shadow
   @Final
   private Level level;
   @Unique
   private boolean c2me$blockTicking;

   @Override
   public boolean c2me$isBlockTicking() {
      return this.c2me$blockTicking;
   }

   @Override
   public void c2me$setBlockTicking(boolean blockTicking) {
      this.c2me$blockTicking = blockTicking;
   }

   @WrapMethod(method = "isTicking")
   private boolean wrapCanTickBlockEntity(BlockPos pos, Operation<Boolean> original) {
      return (this.level.isClientSide() || this.c2me$isBlockTicking()) && (Boolean)original.call(new Object[]{pos});
   }
}
