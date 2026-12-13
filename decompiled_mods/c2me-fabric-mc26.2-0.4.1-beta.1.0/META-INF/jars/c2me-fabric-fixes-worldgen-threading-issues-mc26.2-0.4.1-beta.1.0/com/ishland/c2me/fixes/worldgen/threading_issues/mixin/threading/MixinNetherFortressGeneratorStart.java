package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import com.ishland.c2me.fixes.worldgen.threading_issues.common.XPieceDataExtension;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.PieceWeight;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.StartPiece;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StartPiece.class)
public class MixinNetherFortressGeneratorStart {
   @Shadow
   @Final
   @Mutable
   public List<PieceWeight> availableBridgePieces;
   @Shadow
   @Final
   @Mutable
   public List<PieceWeight> availableCastlePieces;
   @Shadow
   @MakeVolatile
   public PieceWeight previousPiece;

   @Redirect(
      method = "<init>(Lnet/minecraft/util/RandomSource;II)V",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/NetherFortressPieces$PieceWeight;placeCount:I",
         opcode = 181
      ),
      require = 2
   )
   private void redirectSetPieceDataGeneratedCount(PieceWeight pieceData, int value) {
      if (value == 0) {
         ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().remove();
      } else {
         ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().set(value);
      }
   }

   @Inject(method = "<init>*", at = @At("RETURN"))
   private void onInit(CallbackInfo info) {
      this.availableBridgePieces = Collections.synchronizedList(this.availableBridgePieces);
      this.availableCastlePieces = Collections.synchronizedList(this.availableCastlePieces);
   }
}
