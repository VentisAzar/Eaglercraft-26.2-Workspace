package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import net.minecraft.world.level.levelgen.structure.structures.NetherFortressPieces.MonsterThrone;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MonsterThrone.class)
public class MixinNetherFortressGeneratorBridgePlatform {
   @Shadow
   @MakeVolatile
   private boolean hasPlacedSpawner;
}
