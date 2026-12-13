package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.PlacementData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PlacementData.class)
public class MixinWoodlandMansionGeneratorGenerationPiece {
   @Shadow
   @MakeVolatile
   public Rotation rotation;
   @Shadow
   @MakeVolatile
   public BlockPos position;
   @Shadow
   @MakeVolatile
   public String wallType;
}
