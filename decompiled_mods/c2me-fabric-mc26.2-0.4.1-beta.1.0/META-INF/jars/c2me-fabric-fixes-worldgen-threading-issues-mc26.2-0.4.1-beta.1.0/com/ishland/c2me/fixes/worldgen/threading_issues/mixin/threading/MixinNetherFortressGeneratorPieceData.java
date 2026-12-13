package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.common.XPieceDataExtension;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.PieceWeight;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PieceWeight.class)
public class MixinNetherFortressGeneratorPieceData implements XPieceDataExtension {
   @Unique
   private final ThreadLocal<Integer> generatedCountThreadLocal = ThreadLocal.withInitial(() -> 0);

   @Redirect(
      method = "*",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressPieces$PieceWeight;placeCount:I",
         opcode = 180
      )
   )
   @Dynamic
   private int redirectGetGeneratedCount(PieceWeight pieceData) {
      return this.generatedCountThreadLocal.get();
   }

   @Redirect(
      method = "*",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressPieces$PieceWeight;placeCount:I",
         opcode = 181
      ),
      require = 0,
      expect = 0
   )
   @Dynamic
   private void redirectSetGeneratedCount(PieceWeight pieceData, int value) {
      if (value == 0) {
         this.generatedCountThreadLocal.remove();
      } else {
         this.generatedCountThreadLocal.set(value);
      }
   }

   @Override
   public ThreadLocal<Integer> c2me$getGeneratedCountThreadLocal() {
      return this.generatedCountThreadLocal;
   }
}
