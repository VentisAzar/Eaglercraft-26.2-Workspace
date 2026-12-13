package ca.fxco.moreculling.mixin.models.cullshape;

import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.api.model.CullShapeElement;
import ca.fxco.moreculling.api.model.ExtendedUnbakedModel;
import ca.fxco.moreculling.utils.ShapeUtils;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.math.OctahedralGroup;
import com.mojang.math.Transformation;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleModelWrapper.class)
public abstract class SimpleModelWrapper_cullShapeMixin implements BakedOpacity {
   @Unique
   @Nullable
   private VoxelShape moreculling$cullVoxelShape;
   @Unique
   private boolean moreculling$wasShapeOptimized = false;
   @Unique
   private boolean moreculling$hasAutoModelShape = true;

   @Inject(method = "bake", at = @At("RETURN"))
   private static void moreculling$onBake(
      ModelBaker modelBaker, Identifier resourceLocation, ModelState settings, CallbackInfoReturnable<SimpleModelWrapper> cir, @Local ResolvedModel model
   ) {
      UnbakedModel unbakedModel = model.wrapped();
      BlockStateModelPart bakedModel = (BlockStateModelPart)cir.getReturnValue();
      if (bakedModel != null) {
         BakedOpacity bakedOpacity = (BakedOpacity)bakedModel;
         if (bakedOpacity.moreculling$canSetCullingShape()) {
            Identifier id = unbakedModel.parent();
            ExtendedUnbakedModel extendedUnbakedModel = (ExtendedUnbakedModel)unbakedModel;
            List<CullShapeElement> cullShapeElementList = extendedUnbakedModel.moreculling$getCullShapeElements(model.parent());
            if (cullShapeElementList != null && !cullShapeElementList.isEmpty()) {
               VoxelShape voxelShape = Shapes.empty();

               for (CullShapeElement e : cullShapeElementList) {
                  VoxelShape shape = Block.box(e.from.x, e.from.y, e.from.z, e.to.x, e.to.y, e.to.z);
                  voxelShape = ShapeUtils.orUnoptimized(voxelShape, shape);
               }

               bakedOpacity.moreculling$setCullingShape(voxelShape);
               bakedOpacity.moreculling$setHasAutoModelShape(false);
            } else if (extendedUnbakedModel.moreculling$getUseModelShape(id) && model.getTopGeometry() instanceof UnbakedCuboidGeometry voxelShape) {
               UnbakedCuboidGeometry var10000 = voxelShape;

               try {
                  var25 = var10000.elements();
               } catch (Throwable var17) {
                  throw new MatchException(var17.toString(), var17);
               }

               List group = var25;
               List<CuboidModelElement> elements = group;
               if (elements != null && !elements.isEmpty()) {
                  VoxelShape voxelShapex = Shapes.empty();

                  for (CuboidModelElement e : elements) {
                     if (e.rotation() == null && e.from().x() <= e.to().x() && e.from().y() <= e.to().y() && e.from().z() <= e.to().z()) {
                        VoxelShape shape = Block.box(e.from().x(), e.from().y(), e.from().z(), e.to().x(), e.to().y(), e.to().z());
                        voxelShapex = ShapeUtils.orUnoptimized(voxelShapex, shape);
                     }
                  }

                  if (settings.transformation() != Transformation.IDENTITY) {
                     OctahedralGroup groupx = ShapeUtils.MATRIX_TO_OCTAHEDRAL.get(settings.transformation().getMatrix());
                     if (groupx != null) {
                        voxelShapex = Shapes.rotate(voxelShapex, groupx);
                     }
                  }

                  bakedOpacity.moreculling$setCullingShape(voxelShapex);
                  bakedOpacity.moreculling$setHasAutoModelShape(extendedUnbakedModel.moreculling$getHasAutoModelShape());
               }
            }
         }
      }
   }

   @Nullable
   @Override
   public VoxelShape moreculling$getCullingShape(BlockState state) {
      if (!this.moreculling$wasShapeOptimized) {
         if (this.moreculling$cullVoxelShape != null) {
            this.moreculling$cullVoxelShape = this.moreculling$cullVoxelShape.optimize();
         }

         this.moreculling$wasShapeOptimized = true;
      }

      return this.moreculling$cullVoxelShape;
   }

   @Override
   public void moreculling$setCullingShape(VoxelShape cullingShape) {
      this.moreculling$cullVoxelShape = cullingShape;
   }

   @Override
   public boolean moreculling$canSetCullingShape() {
      return true;
   }

   @Override
   public boolean moreculling$getHasAutoModelShape() {
      return this.moreculling$hasAutoModelShape;
   }

   @Override
   public void moreculling$setHasAutoModelShape(boolean hasAutoModelShape) {
      this.moreculling$hasAutoModelShape = hasAutoModelShape;
   }
}
