package biomesoplenty.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public class ModTags {
   public static void setup() {
      ModTags.Blocks.setup();
      ModTags.Items.setup();
      ModTags.Fluids.setup();
   }

   public static class Blocks {
      public static final TagKey<Block> ORIGIN_OAK_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "origin_oak_logs"));
      public static final TagKey<Block> FIR_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "fir_logs"));
      public static final TagKey<Block> PINE_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "pine_logs"));
      public static final TagKey<Block> MAPLE_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "maple_logs"));
      public static final TagKey<Block> REDWOOD_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "redwood_logs"));
      public static final TagKey<Block> MAHOGANY_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "mahogany_logs"));
      public static final TagKey<Block> JACARANDA_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "jacaranda_logs"));
      public static final TagKey<Block> PALM_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "palm_logs"));
      public static final TagKey<Block> WILLOW_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "willow_logs"));
      public static final TagKey<Block> DEAD_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "dead_logs"));
      public static final TagKey<Block> MAGIC_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "magic_logs"));
      public static final TagKey<Block> UMBRAN_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "umbran_logs"));
      public static final TagKey<Block> HELLBARK_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "hellbark_logs"));
      public static final TagKey<Block> EMPYREAL_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "empyreal_logs"));
      public static final TagKey<Block> BLACKSTONE_DECORATION_PLACEABLE = create(
         Identifier.fromNamespaceAndPath("biomesoplenty", "blackstone_decoration_placeable")
      );
      public static final TagKey<Block> ORPIMENT_DECORATION_PLACEABLE = create(
         Identifier.fromNamespaceAndPath("biomesoplenty", "orpiment_decoration_placeable")
      );
      public static final TagKey<Block> DEAD_CORALS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "dead_corals"));
      public static final TagKey<Block> DEAD_CORAL_BLOCKS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "dead_coral_blocks"));
      public static final TagKey<Block> DEAD_WALL_CORALS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "dead_wall_corals"));
      public static final TagKey<Block> FLESH = create(Identifier.fromNamespaceAndPath("biomesoplenty", "flesh"));
      public static final TagKey<Block> FLESH_DECORATION_PLACEABLE = create(Identifier.fromNamespaceAndPath("biomesoplenty", "flesh_decoration_placeable"));
      public static final TagKey<Block> NULL_PLACEABLE = create(Identifier.fromNamespaceAndPath("biomesoplenty", "null_replaceable"));
      public static final TagKey<Block> NULL_REPLACEABLE = create(Identifier.fromNamespaceAndPath("biomesoplenty", "null_replaceable"));
      public static final TagKey<Block> TIDEPOOL_REPLACEABLE = create(Identifier.fromNamespaceAndPath("biomesoplenty", "tidepool_replaceable"));

      private static void setup() {
      }

      public static TagKey<Block> create(Identifier name) {
         return TagKey.create(Registries.BLOCK, name);
      }
   }

   public static class Fluids {
      public static final TagKey<Fluid> BLOOD = create(Identifier.fromNamespaceAndPath("biomesoplenty", "blood"));
      public static final TagKey<Fluid> NULL = create(Identifier.fromNamespaceAndPath("biomesoplenty", "null"));

      private static void setup() {
      }

      public static TagKey<Fluid> create(Identifier name) {
         return TagKey.create(Registries.FLUID, name);
      }
   }

   public static class Items {
      public static final TagKey<Item> ORIGIN_OAK_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "origin_oak_logs"));
      public static final TagKey<Item> FIR_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "fir_logs"));
      public static final TagKey<Item> PINE_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "pine_logs"));
      public static final TagKey<Item> MAPLE_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "maple_logs"));
      public static final TagKey<Item> REDWOOD_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "redwood_logs"));
      public static final TagKey<Item> MAHOGANY_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "mahogany_logs"));
      public static final TagKey<Item> JACARANDA_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "jacaranda_logs"));
      public static final TagKey<Item> PALM_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "palm_logs"));
      public static final TagKey<Item> WILLOW_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "willow_logs"));
      public static final TagKey<Item> DEAD_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "dead_logs"));
      public static final TagKey<Item> MAGIC_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "magic_logs"));
      public static final TagKey<Item> UMBRAN_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "umbran_logs"));
      public static final TagKey<Item> HELLBARK_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "hellbark_logs"));
      public static final TagKey<Item> EMPYREAL_LOGS = create(Identifier.fromNamespaceAndPath("biomesoplenty", "empyreal_logs"));
      public static final TagKey<Item> SHEARS = create(Identifier.fromNamespaceAndPath("c", "tools/shear"));

      private static void setup() {
      }

      public static TagKey<Item> create(Identifier name) {
         return TagKey.create(Registries.ITEM, name);
      }
   }
}
