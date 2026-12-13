package net.fabricmc.fabric.api.object.builder.v1.entity;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.impl.object.builder.FabricEntityTypeImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public interface FabricEntityType {
   interface Builder<T extends Entity> {
      default net.minecraft.world.entity.EntityType.Builder<T> alwaysUpdateVelocity(boolean alwaysUpdateVelocity) {
         throw new AssertionError("Implemented in Mixin");
      }

      default net.minecraft.world.entity.EntityType.Builder<T> canPotentiallyExecuteCommands(boolean canPotentiallyExecuteCommands) {
         throw new AssertionError("Implemented in Mixin");
      }

      static <T extends LivingEntity> net.minecraft.world.entity.EntityType.Builder<T> createLiving(
         EntityFactory<T> factory, MobCategory mobCategory, UnaryOperator<FabricEntityType.Builder.Living<T>> livingBuilder
      ) {
         return FabricEntityTypeImpl.Builder.createLiving(factory, mobCategory, livingBuilder);
      }

      static <T extends net.minecraft.world.entity.Mob> net.minecraft.world.entity.EntityType.Builder<T> createMob(
         EntityFactory<T> factory, MobCategory mobCategory, UnaryOperator<FabricEntityType.Builder.Mob<T>> mobBuilder
      ) {
         return FabricEntityTypeImpl.Builder.createMob(factory, mobCategory, mobBuilder);
      }

      interface Living<T extends LivingEntity> {
         FabricEntityType.Builder.Living<T> defaultAttributes(Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> var1);
      }

      interface Mob<T extends net.minecraft.world.entity.Mob> extends FabricEntityType.Builder.Living<T> {
         FabricEntityType.Builder.Mob<T> spawnPlacement(SpawnPlacementType var1, Types var2, SpawnPredicate<T> var3);

         FabricEntityType.Builder.Mob<T> defaultAttributes(Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> var1);
      }
   }
}
