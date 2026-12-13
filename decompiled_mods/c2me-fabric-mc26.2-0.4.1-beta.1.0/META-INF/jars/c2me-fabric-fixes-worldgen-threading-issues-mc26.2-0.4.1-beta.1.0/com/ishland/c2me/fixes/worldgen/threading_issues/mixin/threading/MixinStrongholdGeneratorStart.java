package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import com.ishland.c2me.fixes.worldgen.threading_issues.asm.MakeVolatile;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.PieceWeight;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.PortalRoom;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.StartPiece;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StartPiece.class)
public class MixinStrongholdGeneratorStart {
   @Mutable
   @Shadow
   @Final
   public List<StructurePiece> pendingChildren;
   @Shadow
   @MakeVolatile
   public volatile PieceWeight previousPiece;
   @Shadow
   @MakeVolatile
   @Nullable
   public PortalRoom portalRoomPiece;

   @Inject(method = "<init>*", at = @At("RETURN"))
   private void onInit(CallbackInfo info) {
      this.pendingChildren = Collections.synchronizedList(this.pendingChildren);
   }
}
