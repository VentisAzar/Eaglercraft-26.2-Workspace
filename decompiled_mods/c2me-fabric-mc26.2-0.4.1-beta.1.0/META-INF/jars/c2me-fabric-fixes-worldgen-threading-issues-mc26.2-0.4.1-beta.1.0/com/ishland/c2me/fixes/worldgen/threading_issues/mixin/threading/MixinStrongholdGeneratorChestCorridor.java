package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.ChestCorridor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ChestCorridor.class)
public class MixinStrongholdGeneratorChestCorridor {
   @Shadow
   @MakeVolatile
   private boolean hasPlacedChest;
}
