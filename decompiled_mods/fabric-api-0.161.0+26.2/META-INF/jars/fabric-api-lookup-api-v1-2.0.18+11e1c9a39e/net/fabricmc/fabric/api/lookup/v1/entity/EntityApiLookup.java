package net.fabricmc.fabric.api.lookup.v1.entity;

import java.util.function.BiFunction;
import net.fabricmc.fabric.impl.lookup.entity.EntityApiLookupImpl;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface EntityApiLookup<A, C> {
   static <A, C> EntityApiLookup<A, C> get(Identifier lookupId, Class<A> apiClass, Class<C> contextClass) {
      return EntityApiLookupImpl.get(lookupId, apiClass, contextClass);
   }

   @Nullable A find(Entity var1, C var2);

   void registerSelf(EntityType<?>... var1);

   default <T extends Entity> void registerForType(BiFunction<T, C, @Nullable A> provider, EntityType<T> entityType) {
      this.registerForTypes((entity, context) -> provider.apply((T)entity, context), entityType);
   }

   void registerForTypes(EntityApiLookup.EntityApiProvider<A, C> var1, EntityType<?>... var2);

   void registerFallback(EntityApiLookup.EntityApiProvider<A, C> var1);

   Identifier getId();

   Class<A> apiClass();

   Class<C> contextClass();

   EntityApiLookup.@Nullable EntityApiProvider<A, C> getProvider(EntityType<?> var1);

   interface EntityApiProvider<A, C> {
      @Nullable A find(Entity var1, C var2);
   }
}
