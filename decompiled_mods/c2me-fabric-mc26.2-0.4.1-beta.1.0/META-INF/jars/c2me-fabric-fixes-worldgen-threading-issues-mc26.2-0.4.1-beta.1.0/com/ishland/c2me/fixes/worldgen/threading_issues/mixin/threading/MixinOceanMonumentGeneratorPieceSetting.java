package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces.RoomDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RoomDefinition.class)
public class MixinOceanMonumentGeneratorPieceSetting {
   @Shadow
   @MakeVolatile
   private boolean claimed;
   @Shadow
   @MakeVolatile
   private boolean isSource;
   @Shadow
   @MakeVolatile
   private int scanIndex;
}
