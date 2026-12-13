package net.fabricmc.fabric.impl.object.builder;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.jspecify.annotations.Nullable;

public interface FabricEntityTypeImpl {
   void fabric_setAlwaysUpdateVelocity(@Nullable Boolean var1);

   void fabric_setCanPotentiallyExecuteCommands(@Nullable Boolean var1);

   interface Builder {
      void fabric_setLivingEntityBuilder(FabricEntityTypeImpl.Builder.Living<? extends LivingEntity> var1);

      void fabric_setMobEntityBuilder(FabricEntityTypeImpl.Builder.Mob<? extends net.minecraft.world.entity.Mob> var1);

      static <T extends LivingEntity> net.minecraft.world.entity.EntityType.Builder<T> createLiving(
         EntityFactory<T> factory, MobCategory mobCategory, UnaryOperator<FabricEntityType.Builder.Living<T>> livingBuilder
      ) {
         net.minecraft.world.entity.EntityType.Builder<T> builder = net.minecraft.world.entity.EntityType.Builder.of(factory, mobCategory);
         FabricEntityTypeImpl.Builder.Living<T> builderImpl = new FabricEntityTypeImpl.Builder.Living<>();
         livingBuilder.apply(builderImpl);
         ((FabricEntityTypeImpl.Builder)builder).fabric_setLivingEntityBuilder(builderImpl);
         return builder;
      }

      static <T extends net.minecraft.world.entity.Mob> net.minecraft.world.entity.EntityType.Builder<T> createMob(
         EntityFactory<T> factory, MobCategory mobCategory, UnaryOperator<FabricEntityType.Builder.Mob<T>> mobBuilder
      ) {
         net.minecraft.world.entity.EntityType.Builder<T> builder = net.minecraft.world.entity.EntityType.Builder.of(factory, mobCategory);
         FabricEntityTypeImpl.Builder.Mob<T> builderImpl = new FabricEntityTypeImpl.Builder.Mob<>();
         mobBuilder.apply(builderImpl);
         ((FabricEntityTypeImpl.Builder)builder).fabric_setMobEntityBuilder(builderImpl);
         return builder;
      }

      sealed class Living<T extends LivingEntity> implements FabricEntityType.Builder.Living<T> permits FabricEntityTypeImpl.Builder.Mob {
         private @Nullable Supplier<Builder> defaultAttributeBuilder;

         @Override
         public FabricEntityType.Builder.Living<T> defaultAttributes(
            Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> defaultAttributeBuilder
         ) {
            Objects.requireNonNull(defaultAttributeBuilder, "Cannot set null attribute builder");
            this.defaultAttributeBuilder = defaultAttributeBuilder;
            return this;
         }

         public void onBuild(EntityType<T> type) {
            if (this.defaultAttributeBuilder != null) {
               FabricDefaultAttributeRegistry.register(type, this.defaultAttributeBuilder.get());
            }
         }
      }

      final class Mob<T extends net.minecraft.world.entity.Mob> extends FabricEntityTypeImpl.Builder.Living<T> implements FabricEntityType.Builder.Mob<T> {
         private SpawnPlacementType placementType;
         private Types placementHeightmap;
         private SpawnPredicate<T> spawnPredicate;

         @Override
         public FabricEntityType.Builder.Mob<T> spawnPlacement(SpawnPlacementType placementType, Types heightmap, SpawnPredicate<T> spawnPredicate) {
            this.placementType = Objects.requireNonNull(placementType, "Placement type cannot be null.");
            this.placementHeightmap = Objects.requireNonNull(heightmap, "Heightmap type cannot be null.");
            this.spawnPredicate = Objects.requireNonNull(spawnPredicate, "Spawn predicate cannot be null.");
            return this;
         }

         @Override
         public FabricEntityType.Builder.Mob<T> defaultAttributes(
            Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> defaultAttributeBuilder
         ) {
            super.defaultAttributes(defaultAttributeBuilder);
            return this;
         }

         @Override
         public void onBuild(EntityType<T> type) {
            super.onBuild(type);
            if (this.spawnPredicate != null) {
               SpawnPlacements.register(type, this.placementType, this.placementHeightmap, this.spawnPredicate);
            }
         }
      }
   }
}
