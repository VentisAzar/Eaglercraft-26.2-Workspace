package ca.fxco.moreculling.mixin.renderers;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.states.ItemRendererStates;
import ca.fxco.moreculling.utils.CullingUtils;
import ca.fxco.moreculling.utils.DirectionUtils;
import ca.fxco.moreculling.utils.TransformationUtils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LayerRenderState.class, priority = 1100)
public class ItemStackRenderState_faceCullingMixin {
   @Shadow
   private ItemTransform itemTransform;
   @Shadow
   private boolean usesBlockLight;

   @WrapOperation(
      method = "submit",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;quads:Ljava/util/List;", opcode = 180)
   )
   private List<BakedQuad> moreculling$onlySomeFaces$Vanilla(LayerRenderState instance, Operation<List<BakedQuad>> original) {
      List<BakedQuad> quads = (List<BakedQuad>)original.call(new Object[]{instance});
      ItemFrameRenderState frame = ItemRendererStates.ITEM_FRAME;
      if (frame == null) {
         ItemRendererStates.DIRECTIONS = null;
      } else {
         Vec3 cameraPos = ItemRendererStates.CAMERA.position();
         Vec3 framePos = new Vec3(frame.x, frame.y, frame.z);
         boolean isBlockItem = this.usesBlockLight;
         ItemTransform transformation = this.itemTransform;
         boolean canCull = (!isBlockItem && !frame.isInvisible || CullingUtils.shouldCullBack(frame))
            && TransformationUtils.canCullTransformation(transformation);
         double dist = ItemRendererStates.CAMERA.position().distanceTo(framePos);
         if (isBlockItem && dist <= 3.0) {
            ItemRendererStates.DIRECTIONS = null;
         } else if (MoreCulling.CONFIG.useItemFrameLOD && !isBlockItem && dist > MoreCulling.CONFIG.itemFrameLODRange) {
            if (!canCull) {
               ItemRendererStates.DIRECTIONS = DirectionUtils.SOUTH_NORTH_ARRAY;
            } else if (transformation.scale().x() < 0.0F) {
               ItemRendererStates.DIRECTIONS = DirectionUtils.NORTH_ARRAY;
            } else {
               ItemRendererStates.DIRECTIONS = DirectionUtils.SOUTH_ARRAY;
            }
         } else if (MoreCulling.CONFIG.useItemFrame3FaceCulling
            && dist > MoreCulling.CONFIG.itemFrame3FaceCullingRange
            && frame.rotation % 2 == 0
            && transformation.rotation().y() == 0.0F
            && transformation.rotation().x() == 0.0F
            && transformation.rotation().z() == 0.0F) {
            int rotation = frame.rotation * 45;
            Direction facing = frame.direction;
            Direction dirX = DirectionUtils.shiftDirection(facing, cameraPos.x > framePos.x ? Direction.EAST : Direction.WEST, rotation);
            Direction dirY = DirectionUtils.shiftDirection(facing, cameraPos.y > framePos.y ? Direction.UP : Direction.DOWN, rotation);
            Direction dirZ = DirectionUtils.shiftDirection(facing, cameraPos.z > framePos.z ? Direction.SOUTH : Direction.NORTH, rotation);
            ItemRendererStates.DIRECTIONS = new Direction[]{dirX, dirY, dirZ};
         } else if (canCull) {
            if (transformation.scale().x() < 0.0F) {
               ItemRendererStates.DIRECTIONS = DirectionUtils.getAllDirectionsExcluding(
                  DirectionUtils.changeDirectionUsingTransformation(Direction.SOUTH, transformation)
               );
            } else {
               ItemRendererStates.DIRECTIONS = DirectionUtils.getAllDirectionsExcluding(
                  DirectionUtils.changeDirectionUsingTransformation(Direction.NORTH, transformation)
               );
            }
         } else {
            ItemRendererStates.DIRECTIONS = null;
         }
      }

      if (ItemRendererStates.DIRECTIONS == null) {
         return quads;
      }

      List<BakedQuad> bakedQuads = new ArrayList<>();

      for (BakedQuad bakedQuad : quads) {
         Direction face = bakedQuad.direction();

         for (Direction dir : ItemRendererStates.DIRECTIONS) {
            if (face == dir) {
               bakedQuads.add(bakedQuad);
               break;
            }
         }
      }

      return bakedQuads;
   }
}
