package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.common.IStrongholdGenerator;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.StairsDown;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.StrongholdPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StairsDown.class)
public class MixinStrongholdGeneratorSpiralStaircase {
   @Redirect(
      method = "addChildren",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/levelgen/structure/structures/StrongholdPieces;imposedPiece:Ljava/lang/Class;",
         opcode = 179
      )
   )
   private void redirectGetActivePieceType(Class<? extends StrongholdPiece> value) {
      IStrongholdGenerator.Holder.INSTANCE.getActivePieceTypeThreadLocal().set(value);
   }
}
