package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.Palette;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureEntityInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureTemplate.class)
public class MixinStructure {
   @Mutable
   @Shadow
   @Final
   private List<Palette> palettes;
   @Mutable
   @Shadow
   @Final
   private List<StructureEntityInfo> entityInfoList;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      this.palettes = Collections.synchronizedList(this.palettes);
      this.entityInfoList = Collections.synchronizedList(this.entityInfoList);
   }
}
