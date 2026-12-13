package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces.MonumentBuilding;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces.RoomDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MonumentBuilding.class)
public class MixinOceanMonumentGeneratorBase {
   @Shadow
   @MakeVolatile
   private RoomDefinition sourceRoom;
   @Shadow
   @MakeVolatile
   private RoomDefinition coreRoom;
}
