package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.common.XPieceDataExtension;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.NetherBridgePiece;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.PieceWeight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NetherBridgePiece.class)
public class MixinNetherFortressGeneratorPiece {
   @Redirect(
      method = {"updatePieceWeight", "generatePiece"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressPieces$PieceWeight;placeCount:I",
         opcode = 180
      )
   )
   private int redirectGetPieceDataGeneratedCount(PieceWeight pieceData) {
      return ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().get();
   }

   @Redirect(
      method = "generatePiece",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressPieces$PieceWeight;placeCount:I",
         opcode = 181
      )
   )
   private void redirectIncrementPieceDataGeneratedCount(PieceWeight pieceData, int value) {
      ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().set(value);
   }
}
