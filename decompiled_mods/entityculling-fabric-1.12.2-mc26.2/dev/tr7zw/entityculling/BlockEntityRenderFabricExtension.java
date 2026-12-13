package dev.tr7zw.entityculling;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

public interface BlockEntityRenderFabricExtension<T extends BlockEntity> {
   ClassValue<Optional<Method>> RENDER_BOUNDING_BOX_GETTER = new ClassValue<Optional<Method>>() {
      protected Optional<Method> computeValue(Class<?> type) {
         try {
            Method method = type.getMethod("getRenderBoundingBox", BlockEntity.class);
            int modifiers = method.getModifiers();
            if (!Modifier.isStatic(modifiers) && method.getReturnType() == AABB.class) {
               return Optional.of(method);
            }
         } catch (NoSuchMethodException var4) {
         }

         return Optional.empty();
      }
   };

   default AABB getRenderBoundingBox(T blockEntity) {
      return new AABB(blockEntity.getBlockPos());
   }

   static AABB tryGetRenderBoundingBox(BlockEntityRenderer renderer, BlockEntity blockEntity) {
      if (renderer instanceof BlockEntityRenderFabricExtension extension) {
         return extension.getRenderBoundingBox(blockEntity);
      } else {
         Optional<Method> method = RENDER_BOUNDING_BOX_GETTER.get(renderer.getClass());
         if (method.isPresent()) {
            try {
               return (AABB)method.orElseThrow().invoke(renderer, blockEntity);
            } catch (IllegalAccessException | InvocationTargetException e) {
               throw new RuntimeException(e);
            }
         } else {
            return new AABB(blockEntity.getBlockPos());
         }
      }
   }
}
