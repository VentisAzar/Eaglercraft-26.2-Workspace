package biomesoplenty.init;

import biomesoplenty.api.entity.BOPEntities;
import biomesoplenty.api.item.BOPItems;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.Item;

public class ModEntities {
   public static void registerEntities(BiConsumer<Identifier, EntityType<?>> func) {
      BOPEntities.ORIGIN_OAK_BOAT = register(
         func,
         "origin_oak_boat",
         Builder.of(boatFactory(() -> BOPItems.ORIGIN_OAK_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.ORIGIN_OAK_CHEST_BOAT = register(
         func,
         "origin_oak_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.ORIGIN_OAK_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.FIR_BOAT = register(
         func,
         "fir_boat",
         Builder.of(boatFactory(() -> BOPItems.FIR_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.FIR_CHEST_BOAT = register(
         func,
         "fir_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.FIR_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.PINE_BOAT = register(
         func,
         "pine_boat",
         Builder.of(boatFactory(() -> BOPItems.PINE_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.PINE_CHEST_BOAT = register(
         func,
         "pine_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.PINE_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.MAPLE_BOAT = register(
         func,
         "maple_boat",
         Builder.of(boatFactory(() -> BOPItems.MAPLE_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.MAPLE_CHEST_BOAT = register(
         func,
         "maple_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.MAPLE_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.REDWOOD_BOAT = register(
         func,
         "redwood_boat",
         Builder.of(boatFactory(() -> BOPItems.REDWOOD_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.REDWOOD_CHEST_BOAT = register(
         func,
         "redwood_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.REDWOOD_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.MAHOGANY_BOAT = register(
         func,
         "mahogany_boat",
         Builder.of(boatFactory(() -> BOPItems.MAHOGANY_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.MAHOGANY_CHEST_BOAT = register(
         func,
         "mahogany_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.MAHOGANY_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.JACARANDA_BOAT = register(
         func,
         "jacaranda_boat",
         Builder.of(boatFactory(() -> BOPItems.JACARANDA_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.JACARANDA_CHEST_BOAT = register(
         func,
         "jacaranda_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.JACARANDA_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.PALM_BOAT = register(
         func,
         "palm_boat",
         Builder.of(boatFactory(() -> BOPItems.PALM_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.PALM_CHEST_BOAT = register(
         func,
         "palm_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.PALM_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.WILLOW_BOAT = register(
         func,
         "willow_boat",
         Builder.of(boatFactory(() -> BOPItems.WILLOW_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.WILLOW_CHEST_BOAT = register(
         func,
         "willow_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.WILLOW_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.DEAD_BOAT = register(
         func,
         "dead_boat",
         Builder.of(boatFactory(() -> BOPItems.DEAD_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.DEAD_CHEST_BOAT = register(
         func,
         "dead_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.DEAD_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.MAGIC_BOAT = register(
         func,
         "magic_boat",
         Builder.of(boatFactory(() -> BOPItems.MAGIC_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.MAGIC_CHEST_BOAT = register(
         func,
         "magic_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.MAGIC_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.UMBRAN_BOAT = register(
         func,
         "umbran_boat",
         Builder.of(boatFactory(() -> BOPItems.UMBRAN_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10)
      );
      BOPEntities.UMBRAN_CHEST_BOAT = register(
         func,
         "umbran_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.UMBRAN_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.HELLBARK_BOAT = register(
         func,
         "hellbark_boat",
         Builder.of(boatFactory(() -> BOPItems.HELLBARK_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.HELLBARK_CHEST_BOAT = register(
         func,
         "hellbark_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.HELLBARK_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.EMPYREAL_BOAT = register(
         func,
         "empyreal_boat",
         Builder.of(boatFactory(() -> BOPItems.EMPYREAL_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
      BOPEntities.EMPYREAL_CHEST_BOAT = register(
         func,
         "empyreal_chest_boat",
         Builder.of(chestBoatFactory(() -> BOPItems.EMPYREAL_CHEST_BOAT), MobCategory.MISC)
            .noLootTable()
            .sized(1.375F, 0.5625F)
            .eyeHeight(0.5625F)
            .clientTrackingRange(10)
      );
   }

   private static <T extends Entity> EntityType<T> register(BiConsumer<Identifier, EntityType<?>> func, ResourceKey<EntityType<?>> key, Builder<T> builder) {
      EntityType<T> type = builder.build(key);
      func.accept(key.identifier(), type);
      return type;
   }

   private static <T extends Entity> EntityType<T> register(BiConsumer<Identifier, EntityType<?>> func, String name, Builder<T> builder) {
      return register(func, entityId(name), builder);
   }

   private static ResourceKey<EntityType<?>> entityId(String name) {
      return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }

   private static EntityFactory<Boat> boatFactory(Supplier<Item> dropItem) {
      return (type, level) -> new Boat(type, level, dropItem);
   }

   private static EntityFactory<ChestBoat> chestBoatFactory(Supplier<Item> dropItem) {
      return (type, level) -> new ChestBoat(type, level, dropItem);
   }
}
