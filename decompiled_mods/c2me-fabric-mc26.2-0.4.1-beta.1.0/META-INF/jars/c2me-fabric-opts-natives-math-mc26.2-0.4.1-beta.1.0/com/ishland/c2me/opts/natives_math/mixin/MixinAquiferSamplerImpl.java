package com.ishland.c2me.opts.natives_math.mixin;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.ValueLayout;
import net.minecraft.world.level.levelgen.Aquifer.NoiseBasedAquifer;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NoiseBasedAquifer.class, priority = 1101)
public class MixinAquiferSamplerImpl {
   @Shadow
   @Dynamic
   private int c2me$packed1;
   @Shadow
   @Dynamic
   private int c2me$packed2;
   @Shadow
   @Dynamic
   private int c2me$packed3;
   @Shadow
   @Dynamic
   private int c2me$packed4;
   @Shadow
   @Dynamic
   private short[] c2me$packedBlockPositions;
   @Shadow
   @Final
   private int startX;
   @Shadow
   @Final
   private int startY;
   @Shadow
   @Final
   private int startZ;
   @Shadow
   @Final
   private int sizeX;
   @Shadow
   @Final
   private int sizeZ;
   @Unique
   private MemorySegment c2me$dataSegment;
   @Unique
   private MemorySegment c2me$aquiferData;
   @Unique
   private long c2me$aquiferDataAddress;
   @Unique
   private MemorySegment c2me$packedArraySegment;
   @Unique
   private long c2me$packedArraySegmentAddress;
   @Unique
   private MemorySegment c2me$packedBlockPositionsSegment;
   @Unique
   private long c2me$packedBlockPositionsSegmentAddress;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      int length = this.c2me$packedBlockPositions.length;
      this.c2me$dataSegment = Arena.ofAuto().allocate(32L + length * 2L, 64L);
      SegmentAllocator allocator = SegmentAllocator.slicingAllocator(this.c2me$dataSegment);
      this.c2me$aquiferData = allocator.allocate(20L);
      this.c2me$aquiferDataAddress = this.c2me$aquiferData.address();
      MemorySegment.copy(new int[]{this.startX, this.startY, this.startZ, this.sizeX, this.sizeZ}, 0, this.c2me$aquiferData, ValueLayout.JAVA_INT, 0L, 5);
      this.c2me$packedArraySegment = allocator.allocate(16L);
      this.c2me$packedArraySegmentAddress = this.c2me$packedArraySegment.address();
      this.c2me$packedBlockPositionsSegment = allocator.allocate(length * 2L);
      this.c2me$packedBlockPositionsSegmentAddress = this.c2me$packedBlockPositionsSegment.address();
      MemorySegment.copy(this.c2me$packedBlockPositions, 0, this.c2me$packedBlockPositionsSegment, ValueLayout.JAVA_SHORT, 0L, length);
   }

   @Overwrite
   @Dynamic
   private void aquiferExtracted$refreshDistPosIdx(int x, int y, int z) {
      Bindings.c2me_natives_aquifer_refreshDistPosIdx(
         this.c2me$packedBlockPositionsSegmentAddress, this.c2me$packedArraySegmentAddress, this.c2me$aquiferDataAddress, x, y, z
      );
      this.c2me$packed1 = this.c2me$packedArraySegment.get(ValueLayout.JAVA_INT, 0L);
      this.c2me$packed2 = this.c2me$packedArraySegment.get(ValueLayout.JAVA_INT, 4L);
      this.c2me$packed3 = this.c2me$packedArraySegment.get(ValueLayout.JAVA_INT, 8L);
      this.c2me$packed4 = this.c2me$packedArraySegment.get(ValueLayout.JAVA_INT, 12L);
   }
}
