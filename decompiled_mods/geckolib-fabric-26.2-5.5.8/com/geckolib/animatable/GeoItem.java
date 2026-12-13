package com.geckolib.animatable;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animatable.manager.ContextAwareAnimatableManager;
import com.geckolib.cache.AnimatableIdCache;
import com.geckolib.constant.DataTickets;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public interface GeoItem extends SingletonGeoAnimatable {
   static void registerSyncedAnimatable(SingletonGeoAnimatable animatable) {
      SingletonGeoAnimatable.registerSyncedAnimatable(animatable);
   }

   static long getId(ItemStack stack) {
      Long id = (Long)stack.get(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get());
      return id == null ? stack.hashCode() : id;
   }

   static long getOrAssignId(ItemStack stack, ServerLevel level) {
      if (stack.getComponents() instanceof PatchedDataComponentMap components) {
         Long id = (Long)components.get(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get());
         if (id == null) {
            components.set(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get(), id = AnimatableIdCache.getFreeId(level));
         }

         return id;
      } else {
         return stack.hashCode();
      }
   }

   default boolean isPerspectiveAware() {
      return false;
   }

   @Override
   default @Nullable AnimatableInstanceCache animatableCacheOverride() {
      return this.isPerspectiveAware() ? new GeoItem.ContextBasedAnimatableInstanceCache(this) : SingletonGeoAnimatable.super.animatableCacheOverride();
   }

   class ContextBasedAnimatableInstanceCache extends SingletonAnimatableInstanceCache {
      public ContextBasedAnimatableInstanceCache(GeoAnimatable animatable) {
         super(animatable);
      }

      @Override
      protected <T extends GeoAnimatable> AnimatableManager<T> createManagerForId(long uniqueId) {
         return new ContextAwareAnimatableManager<GeoItem, ItemDisplayContext>(this.animatable) {
            @Override
            protected Map<ItemDisplayContext, AnimatableManager<GeoItem>> buildContextOptions(GeoAnimatable animatable) {
               Map<ItemDisplayContext, AnimatableManager<GeoItem>> map = new EnumMap<>(ItemDisplayContext.class);

               for (ItemDisplayContext context : ItemDisplayContext.values()) {
                  map.put(context, new AnimatableManager<>(animatable));
               }

               return map;
            }

            public ItemDisplayContext getCurrentContext() {
               ItemDisplayContext context = this.getAnimatableData(DataTickets.ITEM_RENDER_PERSPECTIVE);
               return context == null ? ItemDisplayContext.NONE : context;
            }
         };
      }
   }
}
