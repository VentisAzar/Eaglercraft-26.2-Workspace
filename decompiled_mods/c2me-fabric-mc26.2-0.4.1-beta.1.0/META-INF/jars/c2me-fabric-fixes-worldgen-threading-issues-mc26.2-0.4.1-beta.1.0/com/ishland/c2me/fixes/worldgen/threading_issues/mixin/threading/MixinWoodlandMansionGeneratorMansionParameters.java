package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.common.ConcurrentFlagMatrix;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid;
import net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.SimpleGrid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MansionGrid.class)
public class MixinWoodlandMansionGeneratorMansionParameters {
   @Redirect(method = "<init>", at = @At(value = "NEW", target = "Lnet/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$SimpleGrid;"))
   private SimpleGrid redirectNewMatrix(int n, int m, int fallback) {
      return new ConcurrentFlagMatrix(n, m, fallback);
   }
}
