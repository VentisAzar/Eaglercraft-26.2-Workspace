package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.CastleSmallCorridorLeftTurnPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CastleSmallCorridorLeftTurnPiece.class)
public class MixinNetherFortressGeneratorCorridorLeftTurn {
   @Shadow
   @MakeVolatile
   private boolean isNeedingChest;
}
