package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.common.IStrongholdGenerator;
import com.ishland.c2me.fixes.worldgen.threading_issues.common.XPieceDataExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.PieceWeight;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.StrongholdPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StrongholdPieces.class)
public class MixinStrongholdGenerator implements IStrongholdGenerator {
   @Unique
   private static final ThreadLocal<List<PieceWeight>> possiblePiecesThreadLocal = ThreadLocal.withInitial(() -> new ArrayList<>());
   @Unique
   private static final ThreadLocal<Integer> totalWeightThreadLocal = ThreadLocal.withInitial(() -> 0);
   @Unique
   private static final ThreadLocal<Class<? extends StrongholdPiece>> activePieceTypeThreadLocal = new ThreadLocal<>();

   @Redirect(
      method = "resetPieces",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;currentPieces:Ljava/util/List;",
         opcode = 179
      ),
      require = 1
   )
   private static void redirectSetPossiblePieces(List<PieceWeight> value) {
      possiblePiecesThreadLocal.set(value);
   }

   @Redirect(
      method = {"resetPieces", "updatePieceWeight", "generatePieceFromSmallDoor"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;currentPieces:Ljava/util/List;",
         opcode = 178
      ),
      require = 4
   )
   private static List<PieceWeight> redirectGetPossiblePieces() {
      return possiblePiecesThreadLocal.get();
   }

   @Redirect(
      method = {"updatePieceWeight", "generatePieceFromSmallDoor"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces$PieceWeight;placeCount:I", opcode = 180),
      require = 2
   )
   private static int redirectGetGeneratedCount(PieceWeight instance) {
      return ((XPieceDataExtension)instance).c2me$getGeneratedCountThreadLocal().get();
   }

   @Redirect(
      method = {"resetPieces", "generatePieceFromSmallDoor"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces$PieceWeight;placeCount:I", opcode = 181),
      require = 2
   )
   private static void redirectSetGeneratedCount(PieceWeight pieceData, int value) {
      if (value == 0) {
         ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().remove();
      } else {
         ((XPieceDataExtension)pieceData).c2me$getGeneratedCountThreadLocal().set(value);
      }
   }

   @Redirect(
      method = "updatePieceWeight",
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;totalWeight:I", opcode = 179)
   )
   private static void redirectSetTotalWeight(int value) {
      totalWeightThreadLocal.set(value);
   }

   @Redirect(
      method = {"generatePieceFromSmallDoor", "updatePieceWeight"},
      at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;totalWeight:I", opcode = 178)
   )
   private static int redirectGetTotalWeight() {
      return totalWeightThreadLocal.get();
   }

   @Redirect(
      method = "generatePieceFromSmallDoor",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;imposedPiece:Ljava/lang/Class;",
         opcode = 179
      )
   )
   private static void redirectSetActivePieceType(Class<? extends StrongholdPiece> value) {
      activePieceTypeThreadLocal.set(value);
   }

   @Redirect(
      method = "generatePieceFromSmallDoor",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;imposedPiece:Ljava/lang/Class;",
         opcode = 178
      )
   )
   private static Class<? extends StrongholdPiece> redirectGetActivePieceType() {
      return activePieceTypeThreadLocal.get();
   }

   @Override
   public ThreadLocal<Class<? extends StrongholdPiece>> getActivePieceTypeThreadLocal() {
      return activePieceTypeThreadLocal;
   }
}
