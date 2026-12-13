package com.noxcrew.noxesium.core.fabric.mixin.feature.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.noxcrew.noxesium.core.registry.CommonBlockEntityComponentTypes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState.Section;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeaconRenderer.class)
public class BeaconRendererMixin<T extends BlockEntity & BeaconBeamOwner> {
   @WrapOperation(
      method = "extract",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;sections:Ljava/util/List;", opcode = 181)
   )
   private static <T extends BlockEntity & BeaconBeamOwner> void extract(
      BeaconRenderState instance, List<Section> value, Operation<Void> original, @Local(argsOnly = true) T blockEntity
   ) {
      Integer override = (Integer)blockEntity.noxesium$getComponent(CommonBlockEntityComponentTypes.BEACON_BEAM_HEIGHT);
      int total = override == null ? 2048 : override + 1;
      int y = 0;
      ArrayList<Section> sections = new ArrayList<>();

      for (int i = 0; i < value.size(); i++) {
         Section section = value.get(i);
         int limit = Math.max(total - y, 0);
         boolean isLast = i == value.size() - 1;
         int height = Math.min(isLast ? 2048 : section.height(), limit);
         if (height <= 0) {
            break;
         }

         Section state = new Section(section.color(), height);
         sections.add(state);
         y += height;
      }

      original.call(new Object[]{instance, sections});
   }

   @WrapOperation(
      method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/blockentity/BeaconRenderer;submitBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;FFIII)V"
      )
   )
   private void submit(
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      float beamRadiusScale,
      float animationTime,
      int startY,
      int height,
      int color,
      Operation<Void> original,
      @Local Section section
   ) {
      original.call(new Object[]{poseStack, submitNodeCollector, beamRadiusScale, animationTime, startY, section.height(), color});
   }
}
