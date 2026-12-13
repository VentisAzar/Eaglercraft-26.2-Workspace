package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.entity.BOPEntities;
import biomesoplenty.api.item.BOPItems;
import biomesoplenty.item.StringyCobwebBlockItem;
import biomesoplenty.worldgen.BOPSurfaceRuleData;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.SurfaceRuleManager.RuleCategory;

public class ModItems {
   public static void setup(BiConsumer<Identifier, Item> func) {
      registerItems(func);
      ModVanillaCompat.setup();
   }

   private static void registerItems(BiConsumer<Identifier, Item> func) {
      registerBlockItems(func);
      BOPItems.BOP_ICON = registerItem(func, "bop_icon", Item::new, new Properties());
      BOPItems.ROSE_QUARTZ_CHUNK = registerItem(func, "rose_quartz_chunk", Item::new, new Properties());
      BOPItems.MUSIC_DISC_WANDERER = registerItem(
         func, "music_disc_wanderer", Item::new, new Properties().stacksTo(1).rarity(Rarity.EPIC).jukeboxPlayable(ModJukeboxSongs.WANDERER)
      );
      BOPItems.BLOOD_BUCKET = registerItem(
         func, "blood_bucket", properties -> new BucketItem(BOPFluids.BLOOD, properties), new Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      );
      BOPItems.LIQUID_NULL_BUCKET = registerItem(
         func, "liquid_null_bucket", properties -> new BucketItem(BOPFluids.LIQUID_NULL, properties), new Properties().craftRemainder(Items.BUCKET).stacksTo(1)
      );
      BOPItems.ORIGIN_OAK_SIGN = registerBlock(
         func, BOPBlocks.ORIGIN_OAK_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.ORIGIN_OAK_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.ORIGIN_OAK_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.ORIGIN_OAK_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.ORIGIN_OAK_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.FIR_SIGN = registerBlock(
         func, BOPBlocks.FIR_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.FIR_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.FIR_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.FIR_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.FIR_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.PINE_SIGN = registerBlock(
         func, BOPBlocks.PINE_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.PINE_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.PINE_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.PINE_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.PINE_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.MAPLE_SIGN = registerBlock(
         func, BOPBlocks.MAPLE_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.MAPLE_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.MAPLE_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.MAPLE_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.MAPLE_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.REDWOOD_SIGN = registerBlock(
         func, BOPBlocks.REDWOOD_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.REDWOOD_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.REDWOOD_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.REDWOOD_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.REDWOOD_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.MAHOGANY_SIGN = registerBlock(
         func, BOPBlocks.MAHOGANY_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.MAHOGANY_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.MAHOGANY_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.MAHOGANY_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.MAHOGANY_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.JACARANDA_SIGN = registerBlock(
         func, BOPBlocks.JACARANDA_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.JACARANDA_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.JACARANDA_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.JACARANDA_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.JACARANDA_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.PALM_SIGN = registerBlock(
         func, BOPBlocks.PALM_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.PALM_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.PALM_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.PALM_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.PALM_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.WILLOW_SIGN = registerBlock(
         func, BOPBlocks.WILLOW_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.WILLOW_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.WILLOW_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.WILLOW_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.WILLOW_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.DEAD_SIGN = registerBlock(
         func, BOPBlocks.DEAD_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.DEAD_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.DEAD_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.DEAD_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.DEAD_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.MAGIC_SIGN = registerBlock(
         func, BOPBlocks.MAGIC_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.MAGIC_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.MAGIC_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.MAGIC_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.MAGIC_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.UMBRAN_SIGN = registerBlock(
         func, BOPBlocks.UMBRAN_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.UMBRAN_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.UMBRAN_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.UMBRAN_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.UMBRAN_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.HELLBARK_SIGN = registerBlock(
         func, BOPBlocks.HELLBARK_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.HELLBARK_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.HELLBARK_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.HELLBARK_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.HELLBARK_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.EMPYREAL_SIGN = registerBlock(
         func, BOPBlocks.EMPYREAL_SIGN, (block, properties) -> new SignItem(block, BOPBlocks.EMPYREAL_WALL_SIGN, properties), new Properties().stacksTo(16)
      );
      BOPItems.EMPYREAL_HANGING_SIGN = registerBlock(
         func,
         BOPBlocks.EMPYREAL_HANGING_SIGN,
         (block, properties) -> new SignItem(block, BOPBlocks.EMPYREAL_WALL_HANGING_SIGN, properties),
         new Properties().stacksTo(16)
      );
      BOPItems.ORIGIN_OAK_BOAT = registerItem(
         func, "origin_oak_boat", properties -> new BoatItem(BOPEntities.ORIGIN_OAK_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.ORIGIN_OAK_CHEST_BOAT = registerItem(
         func, "origin_oak_chest_boat", properties -> new BoatItem(BOPEntities.ORIGIN_OAK_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.FIR_BOAT = registerItem(func, "fir_boat", properties -> new BoatItem(BOPEntities.FIR_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.FIR_CHEST_BOAT = registerItem(
         func, "fir_chest_boat", properties -> new BoatItem(BOPEntities.FIR_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.PINE_BOAT = registerItem(func, "pine_boat", properties -> new BoatItem(BOPEntities.PINE_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.PINE_CHEST_BOAT = registerItem(
         func, "pine_chest_boat", properties -> new BoatItem(BOPEntities.PINE_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.MAPLE_BOAT = registerItem(func, "maple_boat", properties -> new BoatItem(BOPEntities.MAPLE_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.MAPLE_CHEST_BOAT = registerItem(
         func, "maple_chest_boat", properties -> new BoatItem(BOPEntities.MAPLE_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.REDWOOD_BOAT = registerItem(func, "redwood_boat", properties -> new BoatItem(BOPEntities.REDWOOD_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.REDWOOD_CHEST_BOAT = registerItem(
         func, "redwood_chest_boat", properties -> new BoatItem(BOPEntities.REDWOOD_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.MAHOGANY_BOAT = registerItem(
         func, "mahogany_boat", properties -> new BoatItem(BOPEntities.MAHOGANY_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.MAHOGANY_CHEST_BOAT = registerItem(
         func, "mahogany_chest_boat", properties -> new BoatItem(BOPEntities.MAHOGANY_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.JACARANDA_BOAT = registerItem(
         func, "jacaranda_boat", properties -> new BoatItem(BOPEntities.JACARANDA_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.JACARANDA_CHEST_BOAT = registerItem(
         func, "jacaranda_chest_boat", properties -> new BoatItem(BOPEntities.JACARANDA_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.PALM_BOAT = registerItem(func, "palm_boat", properties -> new BoatItem(BOPEntities.PALM_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.PALM_CHEST_BOAT = registerItem(
         func, "palm_chest_boat", properties -> new BoatItem(BOPEntities.PALM_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.WILLOW_BOAT = registerItem(func, "willow_boat", properties -> new BoatItem(BOPEntities.WILLOW_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.WILLOW_CHEST_BOAT = registerItem(
         func, "willow_chest_boat", properties -> new BoatItem(BOPEntities.WILLOW_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.DEAD_BOAT = registerItem(func, "dead_boat", properties -> new BoatItem(BOPEntities.DEAD_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.DEAD_CHEST_BOAT = registerItem(
         func, "dead_chest_boat", properties -> new BoatItem(BOPEntities.DEAD_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.MAGIC_BOAT = registerItem(func, "magic_boat", properties -> new BoatItem(BOPEntities.MAGIC_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.MAGIC_CHEST_BOAT = registerItem(
         func, "magic_chest_boat", properties -> new BoatItem(BOPEntities.MAGIC_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.UMBRAN_BOAT = registerItem(func, "umbran_boat", properties -> new BoatItem(BOPEntities.UMBRAN_BOAT, properties), new Properties().stacksTo(1));
      BOPItems.UMBRAN_CHEST_BOAT = registerItem(
         func, "umbran_chest_boat", properties -> new BoatItem(BOPEntities.UMBRAN_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.HELLBARK_BOAT = registerItem(
         func, "hellbark_boat", properties -> new BoatItem(BOPEntities.HELLBARK_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.HELLBARK_CHEST_BOAT = registerItem(
         func, "hellbark_chest_boat", properties -> new BoatItem(BOPEntities.HELLBARK_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.EMPYREAL_BOAT = registerItem(
         func, "empyreal_boat", properties -> new BoatItem(BOPEntities.EMPYREAL_BOAT, properties), new Properties().stacksTo(1)
      );
      BOPItems.EMPYREAL_CHEST_BOAT = registerItem(
         func, "empyreal_chest_boat", properties -> new BoatItem(BOPEntities.EMPYREAL_CHEST_BOAT, properties), new Properties().stacksTo(1)
      );
      SurfaceRuleManager.addSurfaceRules(RuleCategory.OVERWORLD, "biomesoplenty", BOPSurfaceRuleData::overworld);
      SurfaceRuleManager.addSurfaceRules(RuleCategory.NETHER, "biomesoplenty", BOPSurfaceRuleData::nether);
      SurfaceRuleManager.addSurfaceRules(RuleCategory.END, "biomesoplenty", BOPSurfaceRuleData::end);
   }

   public static void registerBlockItems(BiConsumer<Identifier, Item> func) {
      BOPItems.BLOOD = registerBlock(func, BOPBlocks.BLOOD);
      BOPItems.LIQUID_NULL = registerBlock(func, BOPBlocks.LIQUID_NULL);
      BOPItems.WHITE_SAND = registerBlock(func, BOPBlocks.WHITE_SAND);
      BOPItems.WHITE_SANDSTONE = registerBlock(func, BOPBlocks.WHITE_SANDSTONE);
      BOPItems.WHITE_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.WHITE_SANDSTONE_STAIRS);
      BOPItems.WHITE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.WHITE_SANDSTONE_SLAB);
      BOPItems.WHITE_SANDSTONE_WALL = registerBlock(func, BOPBlocks.WHITE_SANDSTONE_WALL);
      BOPItems.SMOOTH_WHITE_SANDSTONE = registerBlock(func, BOPBlocks.SMOOTH_WHITE_SANDSTONE);
      BOPItems.SMOOTH_WHITE_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS);
      BOPItems.SMOOTH_WHITE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.SMOOTH_WHITE_SANDSTONE_SLAB);
      BOPItems.CUT_WHITE_SANDSTONE = registerBlock(func, BOPBlocks.CUT_WHITE_SANDSTONE);
      BOPItems.CUT_WHITE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.CUT_WHITE_SANDSTONE_SLAB);
      BOPItems.CHISELED_WHITE_SANDSTONE = registerBlock(func, BOPBlocks.CHISELED_WHITE_SANDSTONE);
      BOPItems.ORANGE_SAND = registerBlock(func, BOPBlocks.ORANGE_SAND);
      BOPItems.ORANGE_SANDSTONE = registerBlock(func, BOPBlocks.ORANGE_SANDSTONE);
      BOPItems.ORANGE_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.ORANGE_SANDSTONE_STAIRS);
      BOPItems.ORANGE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.ORANGE_SANDSTONE_SLAB);
      BOPItems.ORANGE_SANDSTONE_WALL = registerBlock(func, BOPBlocks.ORANGE_SANDSTONE_WALL);
      BOPItems.SMOOTH_ORANGE_SANDSTONE = registerBlock(func, BOPBlocks.SMOOTH_ORANGE_SANDSTONE);
      BOPItems.SMOOTH_ORANGE_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS);
      BOPItems.SMOOTH_ORANGE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB);
      BOPItems.CUT_ORANGE_SANDSTONE = registerBlock(func, BOPBlocks.CUT_ORANGE_SANDSTONE);
      BOPItems.CUT_ORANGE_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.CUT_ORANGE_SANDSTONE_SLAB);
      BOPItems.CHISELED_ORANGE_SANDSTONE = registerBlock(func, BOPBlocks.CHISELED_ORANGE_SANDSTONE);
      BOPItems.MOSSY_BLACK_SAND = registerBlock(func, BOPBlocks.MOSSY_BLACK_SAND);
      BOPItems.BLACK_SAND = registerBlock(func, BOPBlocks.BLACK_SAND);
      BOPItems.BLACK_SANDSTONE = registerBlock(func, BOPBlocks.BLACK_SANDSTONE);
      BOPItems.BLACK_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.BLACK_SANDSTONE_STAIRS);
      BOPItems.BLACK_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.BLACK_SANDSTONE_SLAB);
      BOPItems.BLACK_SANDSTONE_WALL = registerBlock(func, BOPBlocks.BLACK_SANDSTONE_WALL);
      BOPItems.SMOOTH_BLACK_SANDSTONE = registerBlock(func, BOPBlocks.SMOOTH_BLACK_SANDSTONE);
      BOPItems.SMOOTH_BLACK_SANDSTONE_STAIRS = registerBlock(func, BOPBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS);
      BOPItems.SMOOTH_BLACK_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.SMOOTH_BLACK_SANDSTONE_SLAB);
      BOPItems.CUT_BLACK_SANDSTONE = registerBlock(func, BOPBlocks.CUT_BLACK_SANDSTONE);
      BOPItems.CUT_BLACK_SANDSTONE_SLAB = registerBlock(func, BOPBlocks.CUT_BLACK_SANDSTONE_SLAB);
      BOPItems.CHISELED_BLACK_SANDSTONE = registerBlock(func, BOPBlocks.CHISELED_BLACK_SANDSTONE);
      BOPItems.DRIED_SALT = registerBlock(func, BOPBlocks.DRIED_SALT);
      BOPItems.SPHALERITE = registerBlock(func, BOPBlocks.SPHALERITE);
      BOPItems.SPHALERITE_SLAB = registerBlock(func, BOPBlocks.SPHALERITE_SLAB);
      BOPItems.SPHALERITE_STAIRS = registerBlock(func, BOPBlocks.SPHALERITE_STAIRS);
      BOPItems.SPHALERITE_WALL = registerBlock(func, BOPBlocks.SPHALERITE_WALL);
      BOPItems.POLISHED_SPHALERITE = registerBlock(func, BOPBlocks.POLISHED_SPHALERITE);
      BOPItems.POLISHED_SPHALERITE_SLAB = registerBlock(func, BOPBlocks.POLISHED_SPHALERITE_SLAB);
      BOPItems.POLISHED_SPHALERITE_STAIRS = registerBlock(func, BOPBlocks.POLISHED_SPHALERITE_STAIRS);
      BOPItems.POLISHED_SPHALERITE_WALL = registerBlock(func, BOPBlocks.POLISHED_SPHALERITE_WALL);
      BOPItems.SPHALERITE_BRICKS = registerBlock(func, BOPBlocks.SPHALERITE_BRICKS);
      BOPItems.SPHALERITE_BRICK_SLAB = registerBlock(func, BOPBlocks.SPHALERITE_BRICK_SLAB);
      BOPItems.SPHALERITE_BRICK_STAIRS = registerBlock(func, BOPBlocks.SPHALERITE_BRICK_STAIRS);
      BOPItems.SPHALERITE_BRICK_WALL = registerBlock(func, BOPBlocks.SPHALERITE_BRICK_WALL);
      BOPItems.CHISELED_SPHALERITE = registerBlock(func, BOPBlocks.CHISELED_SPHALERITE);
      BOPItems.POTENT_SPHALERITE = registerBlock(func, BOPBlocks.POTENT_SPHALERITE);
      BOPItems.ORPIMENT = registerBlock(func, BOPBlocks.ORPIMENT);
      BOPItems.ORPIMENT_SLAB = registerBlock(func, BOPBlocks.ORPIMENT_SLAB);
      BOPItems.ORPIMENT_STAIRS = registerBlock(func, BOPBlocks.ORPIMENT_STAIRS);
      BOPItems.ORPIMENT_WALL = registerBlock(func, BOPBlocks.ORPIMENT_WALL);
      BOPItems.POLISHED_ORPIMENT = registerBlock(func, BOPBlocks.POLISHED_ORPIMENT);
      BOPItems.POLISHED_ORPIMENT_SLAB = registerBlock(func, BOPBlocks.POLISHED_ORPIMENT_SLAB);
      BOPItems.POLISHED_ORPIMENT_STAIRS = registerBlock(func, BOPBlocks.POLISHED_ORPIMENT_STAIRS);
      BOPItems.POLISHED_ORPIMENT_WALL = registerBlock(func, BOPBlocks.POLISHED_ORPIMENT_WALL);
      BOPItems.ORPIMENT_BRICKS = registerBlock(func, BOPBlocks.ORPIMENT_BRICKS);
      BOPItems.ORPIMENT_BRICK_SLAB = registerBlock(func, BOPBlocks.ORPIMENT_BRICK_SLAB);
      BOPItems.ORPIMENT_BRICK_STAIRS = registerBlock(func, BOPBlocks.ORPIMENT_BRICK_STAIRS);
      BOPItems.ORPIMENT_BRICK_WALL = registerBlock(func, BOPBlocks.ORPIMENT_BRICK_WALL);
      BOPItems.CHISELED_ORPIMENT = registerBlock(func, BOPBlocks.CHISELED_ORPIMENT);
      BOPItems.ORPIMENT_FUMAROLE = registerBlock(func, BOPBlocks.ORPIMENT_FUMAROLE);
      BOPItems.ORPIMENT_CLUSTER = registerBlock(func, BOPBlocks.ORPIMENT_CLUSTER);
      BOPItems.ORPIMENT_BUD = registerBlock(func, BOPBlocks.ORPIMENT_BUD);
      BOPItems.FLESH = registerBlock(func, BOPBlocks.FLESH);
      BOPItems.POROUS_FLESH = registerBlock(func, BOPBlocks.POROUS_FLESH);
      BOPItems.FLESH_TENDONS = registerBlock(func, BOPBlocks.FLESH_TENDONS);
      BOPItems.FLESH_TENDONS_STRAND = registerBlock(func, BOPBlocks.FLESH_TENDONS_STRAND);
      BOPItems.EYEBULB = registerBlock(func, BOPBlocks.EYEBULB);
      BOPItems.HAIR = registerBlock(func, BOPBlocks.HAIR);
      BOPItems.PUS_BUBBLE = registerBlock(func, BOPBlocks.PUS_BUBBLE);
      BOPItems.BLACKSTONE_SPINES = registerBlock(func, BOPBlocks.BLACKSTONE_SPINES);
      BOPItems.BLACKSTONE_BULB = registerBlock(func, BOPBlocks.BLACKSTONE_BULB);
      BOPItems.ROSE_QUARTZ_BLOCK = registerBlock(func, BOPBlocks.ROSE_QUARTZ_BLOCK);
      BOPItems.ROSE_QUARTZ_CLUSTER = registerBlock(func, BOPBlocks.ROSE_QUARTZ_CLUSTER);
      BOPItems.LARGE_ROSE_QUARTZ_BUD = registerBlock(func, BOPBlocks.LARGE_ROSE_QUARTZ_BUD);
      BOPItems.MEDIUM_ROSE_QUARTZ_BUD = registerBlock(func, BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD);
      BOPItems.SMALL_ROSE_QUARTZ_BUD = registerBlock(func, BOPBlocks.SMALL_ROSE_QUARTZ_BUD);
      BOPItems.BARNACLES = registerBlock(func, BOPBlocks.BARNACLES);
      BOPItems.WISPJELLY = registerBlock(func, BOPBlocks.WISPJELLY);
      BOPItems.ALGAL_END_STONE = registerBlock(func, BOPBlocks.ALGAL_END_STONE);
      BOPItems.UNMAPPED_END_STONE = registerBlock(func, BOPBlocks.UNMAPPED_END_STONE);
      BOPItems.NULL_END_STONE = registerBlock(func, BOPBlocks.NULL_END_STONE);
      BOPItems.NULL_BLOCK = registerBlock(func, BOPBlocks.NULL_BLOCK);
      BOPItems.NULL_LEAVES = registerBlock(func, BOPBlocks.NULL_LEAVES);
      BOPItems.NULL_PLANT = registerBlock(func, BOPBlocks.NULL_PLANT);
      BOPItems.ANOMALY = registerBlock(func, BOPBlocks.ANOMALY);
      BOPItems.TOADSTOOL = registerBlock(func, BOPBlocks.TOADSTOOL);
      BOPItems.TOADSTOOL_BLOCK = registerBlock(func, BOPBlocks.TOADSTOOL_BLOCK);
      BOPItems.GLOWSHROOM = registerBlock(func, BOPBlocks.GLOWSHROOM);
      BOPItems.GLOWSHROOM_BLOCK = registerBlock(func, BOPBlocks.GLOWSHROOM_BLOCK);
      BOPItems.GLOWING_MOSS_BLOCK = registerBlock(func, BOPBlocks.GLOWING_MOSS_BLOCK);
      BOPItems.GLOWING_MOSS_CARPET = registerBlock(func, BOPBlocks.GLOWING_MOSS_CARPET);
      BOPItems.GLOWWORM_SILK = registerBlock(func, BOPBlocks.GLOWWORM_SILK);
      BOPItems.GLOWWORM_SILK_STRAND = registerBlock(func, BOPBlocks.GLOWWORM_SILK_STRAND);
      BOPItems.SPIDER_EGG = registerBlock(func, BOPBlocks.SPIDER_EGG);
      BOPItems.HANGING_COBWEB = registerBlock(func, BOPBlocks.HANGING_COBWEB);
      BOPItems.HANGING_COBWEB_STRAND = registerBlock(func, BOPBlocks.HANGING_COBWEB_STRAND);
      BOPItems.STRINGY_COBWEB = registerBlock(func, BOPBlocks.STRINGY_COBWEB, StringyCobwebBlockItem::new);
      BOPItems.WEBBING = registerBlock(func, BOPBlocks.WEBBING);
      BOPItems.WHITE_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.WHITE_FLOWER_PETAL_BLOCK);
      BOPItems.LIGHT_GRAY_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.LIGHT_GRAY_FLOWER_PETAL_BLOCK);
      BOPItems.GRAY_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.GRAY_FLOWER_PETAL_BLOCK);
      BOPItems.BLACK_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.BLACK_FLOWER_PETAL_BLOCK);
      BOPItems.BROWN_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.BROWN_FLOWER_PETAL_BLOCK);
      BOPItems.RED_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.RED_FLOWER_PETAL_BLOCK);
      BOPItems.ORANGE_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.ORANGE_FLOWER_PETAL_BLOCK);
      BOPItems.YELLOW_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.YELLOW_FLOWER_PETAL_BLOCK);
      BOPItems.LIME_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.LIME_FLOWER_PETAL_BLOCK);
      BOPItems.GREEN_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.GREEN_FLOWER_PETAL_BLOCK);
      BOPItems.CYAN_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.CYAN_FLOWER_PETAL_BLOCK);
      BOPItems.LIGHT_BLUE_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.LIGHT_BLUE_FLOWER_PETAL_BLOCK);
      BOPItems.BLUE_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.BLUE_FLOWER_PETAL_BLOCK);
      BOPItems.PURPLE_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.PURPLE_FLOWER_PETAL_BLOCK);
      BOPItems.MAGENTA_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.MAGENTA_FLOWER_PETAL_BLOCK);
      BOPItems.PINK_FLOWER_PETAL_BLOCK = registerBlock(func, BOPBlocks.PINK_FLOWER_PETAL_BLOCK);
      BOPItems.FLOWER_STEM = registerBlock(func, BOPBlocks.FLOWER_STEM);
      BOPItems.ORIGIN_GRASS_BLOCK = registerBlock(func, BOPBlocks.ORIGIN_GRASS_BLOCK);
      BOPItems.FLOWERING_OAK_SAPLING = registerBlock(func, BOPBlocks.FLOWERING_OAK_SAPLING);
      BOPItems.FLOWERING_OAK_LEAVES = registerBlock(func, BOPBlocks.FLOWERING_OAK_LEAVES);
      BOPItems.CYPRESS_SAPLING = registerBlock(func, BOPBlocks.CYPRESS_SAPLING);
      BOPItems.CYPRESS_LEAVES = registerBlock(func, BOPBlocks.CYPRESS_LEAVES);
      BOPItems.SNOWBLOSSOM_SAPLING = registerBlock(func, BOPBlocks.SNOWBLOSSOM_SAPLING);
      BOPItems.SNOWBLOSSOM_LEAVES = registerBlock(func, BOPBlocks.SNOWBLOSSOM_LEAVES);
      BOPItems.ORIGIN_OAK_SAPLING = registerBlock(func, BOPBlocks.ORIGIN_OAK_SAPLING);
      BOPItems.ORIGIN_OAK_LEAVES = registerBlock(func, BOPBlocks.ORIGIN_OAK_LEAVES);
      BOPItems.ORIGIN_OAK_LOG = registerBlock(func, BOPBlocks.ORIGIN_OAK_LOG);
      BOPItems.ORIGIN_OAK_WOOD = registerBlock(func, BOPBlocks.ORIGIN_OAK_WOOD);
      BOPItems.STRIPPED_ORIGIN_OAK_LOG = registerBlock(func, BOPBlocks.STRIPPED_ORIGIN_OAK_LOG);
      BOPItems.STRIPPED_ORIGIN_OAK_WOOD = registerBlock(func, BOPBlocks.STRIPPED_ORIGIN_OAK_WOOD);
      BOPItems.ORIGIN_OAK_PLANKS = registerBlock(func, BOPBlocks.ORIGIN_OAK_PLANKS);
      BOPItems.ORIGIN_OAK_STAIRS = registerBlock(func, BOPBlocks.ORIGIN_OAK_STAIRS);
      BOPItems.ORIGIN_OAK_SLAB = registerBlock(func, BOPBlocks.ORIGIN_OAK_SLAB);
      BOPItems.ORIGIN_OAK_FENCE = registerBlock(func, BOPBlocks.ORIGIN_OAK_FENCE);
      BOPItems.ORIGIN_OAK_FENCE_GATE = registerBlock(func, BOPBlocks.ORIGIN_OAK_FENCE_GATE);
      BOPItems.ORIGIN_OAK_DOOR = registerBlock(func, BOPBlocks.ORIGIN_OAK_DOOR);
      BOPItems.ORIGIN_OAK_TRAPDOOR = registerBlock(func, BOPBlocks.ORIGIN_OAK_TRAPDOOR);
      BOPItems.ORIGIN_OAK_PRESSURE_PLATE = registerBlock(func, BOPBlocks.ORIGIN_OAK_PRESSURE_PLATE);
      BOPItems.ORIGIN_OAK_BUTTON = registerBlock(func, BOPBlocks.ORIGIN_OAK_BUTTON);
      BOPItems.ORIGIN_OAK_SHELF = registerBlock(
         func, BOPBlocks.ORIGIN_OAK_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.FIR_SAPLING = registerBlock(func, BOPBlocks.FIR_SAPLING);
      BOPItems.FIR_LEAVES = registerBlock(func, BOPBlocks.FIR_LEAVES);
      BOPItems.FIR_LOG = registerBlock(func, BOPBlocks.FIR_LOG);
      BOPItems.FIR_WOOD = registerBlock(func, BOPBlocks.FIR_WOOD);
      BOPItems.STRIPPED_FIR_LOG = registerBlock(func, BOPBlocks.STRIPPED_FIR_LOG);
      BOPItems.STRIPPED_FIR_WOOD = registerBlock(func, BOPBlocks.STRIPPED_FIR_WOOD);
      BOPItems.FIR_PLANKS = registerBlock(func, BOPBlocks.FIR_PLANKS);
      BOPItems.FIR_STAIRS = registerBlock(func, BOPBlocks.FIR_STAIRS);
      BOPItems.FIR_SLAB = registerBlock(func, BOPBlocks.FIR_SLAB);
      BOPItems.FIR_FENCE = registerBlock(func, BOPBlocks.FIR_FENCE);
      BOPItems.FIR_FENCE_GATE = registerBlock(func, BOPBlocks.FIR_FENCE_GATE);
      BOPItems.FIR_DOOR = registerBlock(func, BOPBlocks.FIR_DOOR);
      BOPItems.FIR_TRAPDOOR = registerBlock(func, BOPBlocks.FIR_TRAPDOOR);
      BOPItems.FIR_PRESSURE_PLATE = registerBlock(func, BOPBlocks.FIR_PRESSURE_PLATE);
      BOPItems.FIR_BUTTON = registerBlock(func, BOPBlocks.FIR_BUTTON);
      BOPItems.FIR_SHELF = registerBlock(func, BOPBlocks.FIR_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.PINE_SAPLING = registerBlock(func, BOPBlocks.PINE_SAPLING);
      BOPItems.PINE_LEAVES = registerBlock(func, BOPBlocks.PINE_LEAVES);
      BOPItems.PINE_LOG = registerBlock(func, BOPBlocks.PINE_LOG);
      BOPItems.PINE_WOOD = registerBlock(func, BOPBlocks.PINE_WOOD);
      BOPItems.STRIPPED_PINE_LOG = registerBlock(func, BOPBlocks.STRIPPED_PINE_LOG);
      BOPItems.STRIPPED_PINE_WOOD = registerBlock(func, BOPBlocks.STRIPPED_PINE_WOOD);
      BOPItems.PINE_PLANKS = registerBlock(func, BOPBlocks.PINE_PLANKS);
      BOPItems.PINE_STAIRS = registerBlock(func, BOPBlocks.PINE_STAIRS);
      BOPItems.PINE_SLAB = registerBlock(func, BOPBlocks.PINE_SLAB);
      BOPItems.PINE_FENCE = registerBlock(func, BOPBlocks.PINE_FENCE);
      BOPItems.PINE_FENCE_GATE = registerBlock(func, BOPBlocks.PINE_FENCE_GATE);
      BOPItems.PINE_DOOR = registerBlock(func, BOPBlocks.PINE_DOOR);
      BOPItems.PINE_TRAPDOOR = registerBlock(func, BOPBlocks.PINE_TRAPDOOR);
      BOPItems.PINE_PRESSURE_PLATE = registerBlock(func, BOPBlocks.PINE_PRESSURE_PLATE);
      BOPItems.PINE_BUTTON = registerBlock(func, BOPBlocks.PINE_BUTTON);
      BOPItems.PINE_SHELF = registerBlock(func, BOPBlocks.PINE_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.RED_MAPLE_SAPLING = registerBlock(func, BOPBlocks.RED_MAPLE_SAPLING);
      BOPItems.RED_MAPLE_LEAF_LITTER = registerBlock(func, BOPBlocks.RED_MAPLE_LEAF_LITTER);
      BOPItems.RED_MAPLE_LEAVES = registerBlock(func, BOPBlocks.RED_MAPLE_LEAVES);
      BOPItems.ORANGE_MAPLE_SAPLING = registerBlock(func, BOPBlocks.ORANGE_MAPLE_SAPLING);
      BOPItems.ORANGE_MAPLE_LEAF_LITTER = registerBlock(func, BOPBlocks.ORANGE_MAPLE_LEAF_LITTER);
      BOPItems.ORANGE_MAPLE_LEAVES = registerBlock(func, BOPBlocks.ORANGE_MAPLE_LEAVES);
      BOPItems.YELLOW_MAPLE_SAPLING = registerBlock(func, BOPBlocks.YELLOW_MAPLE_SAPLING);
      BOPItems.YELLOW_MAPLE_LEAF_LITTER = registerBlock(func, BOPBlocks.YELLOW_MAPLE_LEAF_LITTER);
      BOPItems.YELLOW_MAPLE_LEAVES = registerBlock(func, BOPBlocks.YELLOW_MAPLE_LEAVES);
      BOPItems.MAPLE_LOG = registerBlock(func, BOPBlocks.MAPLE_LOG);
      BOPItems.MAPLE_WOOD = registerBlock(func, BOPBlocks.MAPLE_WOOD);
      BOPItems.STRIPPED_MAPLE_LOG = registerBlock(func, BOPBlocks.STRIPPED_MAPLE_LOG);
      BOPItems.STRIPPED_MAPLE_WOOD = registerBlock(func, BOPBlocks.STRIPPED_MAPLE_WOOD);
      BOPItems.MAPLE_PLANKS = registerBlock(func, BOPBlocks.MAPLE_PLANKS);
      BOPItems.MAPLE_STAIRS = registerBlock(func, BOPBlocks.MAPLE_STAIRS);
      BOPItems.MAPLE_SLAB = registerBlock(func, BOPBlocks.MAPLE_SLAB);
      BOPItems.MAPLE_FENCE = registerBlock(func, BOPBlocks.MAPLE_FENCE);
      BOPItems.MAPLE_FENCE_GATE = registerBlock(func, BOPBlocks.MAPLE_FENCE_GATE);
      BOPItems.MAPLE_DOOR = registerBlock(func, BOPBlocks.MAPLE_DOOR);
      BOPItems.MAPLE_TRAPDOOR = registerBlock(func, BOPBlocks.MAPLE_TRAPDOOR);
      BOPItems.MAPLE_PRESSURE_PLATE = registerBlock(func, BOPBlocks.MAPLE_PRESSURE_PLATE);
      BOPItems.MAPLE_BUTTON = registerBlock(func, BOPBlocks.MAPLE_BUTTON);
      BOPItems.MAPLE_SHELF = registerBlock(func, BOPBlocks.MAPLE_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.REDWOOD_SAPLING = registerBlock(func, BOPBlocks.REDWOOD_SAPLING);
      BOPItems.REDWOOD_LEAVES = registerBlock(func, BOPBlocks.REDWOOD_LEAVES);
      BOPItems.REDWOOD_LOG = registerBlock(func, BOPBlocks.REDWOOD_LOG);
      BOPItems.REDWOOD_WOOD = registerBlock(func, BOPBlocks.REDWOOD_WOOD);
      BOPItems.STRIPPED_REDWOOD_LOG = registerBlock(func, BOPBlocks.STRIPPED_REDWOOD_LOG);
      BOPItems.STRIPPED_REDWOOD_WOOD = registerBlock(func, BOPBlocks.STRIPPED_REDWOOD_WOOD);
      BOPItems.REDWOOD_PLANKS = registerBlock(func, BOPBlocks.REDWOOD_PLANKS);
      BOPItems.REDWOOD_STAIRS = registerBlock(func, BOPBlocks.REDWOOD_STAIRS);
      BOPItems.REDWOOD_SLAB = registerBlock(func, BOPBlocks.REDWOOD_SLAB);
      BOPItems.REDWOOD_FENCE = registerBlock(func, BOPBlocks.REDWOOD_FENCE);
      BOPItems.REDWOOD_FENCE_GATE = registerBlock(func, BOPBlocks.REDWOOD_FENCE_GATE);
      BOPItems.REDWOOD_DOOR = registerBlock(func, BOPBlocks.REDWOOD_DOOR);
      BOPItems.REDWOOD_TRAPDOOR = registerBlock(func, BOPBlocks.REDWOOD_TRAPDOOR);
      BOPItems.REDWOOD_PRESSURE_PLATE = registerBlock(func, BOPBlocks.REDWOOD_PRESSURE_PLATE);
      BOPItems.REDWOOD_BUTTON = registerBlock(func, BOPBlocks.REDWOOD_BUTTON);
      BOPItems.REDWOOD_SHELF = registerBlock(
         func, BOPBlocks.REDWOOD_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.MAHOGANY_SAPLING = registerBlock(func, BOPBlocks.MAHOGANY_SAPLING);
      BOPItems.MAHOGANY_LEAVES = registerBlock(func, BOPBlocks.MAHOGANY_LEAVES);
      BOPItems.MAHOGANY_LOG = registerBlock(func, BOPBlocks.MAHOGANY_LOG);
      BOPItems.MAHOGANY_WOOD = registerBlock(func, BOPBlocks.MAHOGANY_WOOD);
      BOPItems.STRIPPED_MAHOGANY_LOG = registerBlock(func, BOPBlocks.STRIPPED_MAHOGANY_LOG);
      BOPItems.STRIPPED_MAHOGANY_WOOD = registerBlock(func, BOPBlocks.STRIPPED_MAHOGANY_WOOD);
      BOPItems.MAHOGANY_PLANKS = registerBlock(func, BOPBlocks.MAHOGANY_PLANKS);
      BOPItems.MAHOGANY_STAIRS = registerBlock(func, BOPBlocks.MAHOGANY_STAIRS);
      BOPItems.MAHOGANY_SLAB = registerBlock(func, BOPBlocks.MAHOGANY_SLAB);
      BOPItems.MAHOGANY_FENCE = registerBlock(func, BOPBlocks.MAHOGANY_FENCE);
      BOPItems.MAHOGANY_FENCE_GATE = registerBlock(func, BOPBlocks.MAHOGANY_FENCE_GATE);
      BOPItems.MAHOGANY_DOOR = registerBlock(func, BOPBlocks.MAHOGANY_DOOR);
      BOPItems.MAHOGANY_TRAPDOOR = registerBlock(func, BOPBlocks.MAHOGANY_TRAPDOOR);
      BOPItems.MAHOGANY_PRESSURE_PLATE = registerBlock(func, BOPBlocks.MAHOGANY_PRESSURE_PLATE);
      BOPItems.MAHOGANY_BUTTON = registerBlock(func, BOPBlocks.MAHOGANY_BUTTON);
      BOPItems.MAHOGANY_SHELF = registerBlock(
         func, BOPBlocks.MAHOGANY_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.JACARANDA_SAPLING = registerBlock(func, BOPBlocks.JACARANDA_SAPLING);
      BOPItems.JACARANDA_LEAVES = registerBlock(func, BOPBlocks.JACARANDA_LEAVES);
      BOPItems.JACARANDA_LOG = registerBlock(func, BOPBlocks.JACARANDA_LOG);
      BOPItems.JACARANDA_WOOD = registerBlock(func, BOPBlocks.JACARANDA_WOOD);
      BOPItems.STRIPPED_JACARANDA_LOG = registerBlock(func, BOPBlocks.STRIPPED_JACARANDA_LOG);
      BOPItems.STRIPPED_JACARANDA_WOOD = registerBlock(func, BOPBlocks.STRIPPED_JACARANDA_WOOD);
      BOPItems.JACARANDA_PLANKS = registerBlock(func, BOPBlocks.JACARANDA_PLANKS);
      BOPItems.JACARANDA_STAIRS = registerBlock(func, BOPBlocks.JACARANDA_STAIRS);
      BOPItems.JACARANDA_SLAB = registerBlock(func, BOPBlocks.JACARANDA_SLAB);
      BOPItems.JACARANDA_FENCE = registerBlock(func, BOPBlocks.JACARANDA_FENCE);
      BOPItems.JACARANDA_FENCE_GATE = registerBlock(func, BOPBlocks.JACARANDA_FENCE_GATE);
      BOPItems.JACARANDA_DOOR = registerBlock(func, BOPBlocks.JACARANDA_DOOR);
      BOPItems.JACARANDA_TRAPDOOR = registerBlock(func, BOPBlocks.JACARANDA_TRAPDOOR);
      BOPItems.JACARANDA_PRESSURE_PLATE = registerBlock(func, BOPBlocks.JACARANDA_PRESSURE_PLATE);
      BOPItems.JACARANDA_BUTTON = registerBlock(func, BOPBlocks.JACARANDA_BUTTON);
      BOPItems.JACARANDA_SHELF = registerBlock(
         func, BOPBlocks.JACARANDA_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.PALM_SAPLING = registerBlock(func, BOPBlocks.PALM_SAPLING);
      BOPItems.PALM_LEAVES = registerBlock(func, BOPBlocks.PALM_LEAVES);
      BOPItems.PALM_LOG = registerBlock(func, BOPBlocks.PALM_LOG);
      BOPItems.PALM_WOOD = registerBlock(func, BOPBlocks.PALM_WOOD);
      BOPItems.STRIPPED_PALM_LOG = registerBlock(func, BOPBlocks.STRIPPED_PALM_LOG);
      BOPItems.STRIPPED_PALM_WOOD = registerBlock(func, BOPBlocks.STRIPPED_PALM_WOOD);
      BOPItems.PALM_PLANKS = registerBlock(func, BOPBlocks.PALM_PLANKS);
      BOPItems.PALM_STAIRS = registerBlock(func, BOPBlocks.PALM_STAIRS);
      BOPItems.PALM_SLAB = registerBlock(func, BOPBlocks.PALM_SLAB);
      BOPItems.PALM_FENCE = registerBlock(func, BOPBlocks.PALM_FENCE);
      BOPItems.PALM_FENCE_GATE = registerBlock(func, BOPBlocks.PALM_FENCE_GATE);
      BOPItems.PALM_DOOR = registerBlock(func, BOPBlocks.PALM_DOOR);
      BOPItems.PALM_TRAPDOOR = registerBlock(func, BOPBlocks.PALM_TRAPDOOR);
      BOPItems.PALM_PRESSURE_PLATE = registerBlock(func, BOPBlocks.PALM_PRESSURE_PLATE);
      BOPItems.PALM_BUTTON = registerBlock(func, BOPBlocks.PALM_BUTTON);
      BOPItems.PALM_SHELF = registerBlock(func, BOPBlocks.PALM_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.WILLOW_SAPLING = registerBlock(func, BOPBlocks.WILLOW_SAPLING);
      BOPItems.WILLOW_VINE = registerBlock(func, BOPBlocks.WILLOW_VINE);
      BOPItems.SPANISH_MOSS = registerBlock(func, BOPBlocks.SPANISH_MOSS);
      BOPItems.SPANISH_MOSS_PLANT = registerBlock(func, BOPBlocks.SPANISH_MOSS_PLANT);
      BOPItems.WILLOW_LEAVES = registerBlock(func, BOPBlocks.WILLOW_LEAVES);
      BOPItems.WILLOW_LOG = registerBlock(func, BOPBlocks.WILLOW_LOG);
      BOPItems.WILLOW_WOOD = registerBlock(func, BOPBlocks.WILLOW_WOOD);
      BOPItems.STRIPPED_WILLOW_LOG = registerBlock(func, BOPBlocks.STRIPPED_WILLOW_LOG);
      BOPItems.STRIPPED_WILLOW_WOOD = registerBlock(func, BOPBlocks.STRIPPED_WILLOW_WOOD);
      BOPItems.WILLOW_PLANKS = registerBlock(func, BOPBlocks.WILLOW_PLANKS);
      BOPItems.WILLOW_STAIRS = registerBlock(func, BOPBlocks.WILLOW_STAIRS);
      BOPItems.WILLOW_SLAB = registerBlock(func, BOPBlocks.WILLOW_SLAB);
      BOPItems.WILLOW_FENCE = registerBlock(func, BOPBlocks.WILLOW_FENCE);
      BOPItems.WILLOW_FENCE_GATE = registerBlock(func, BOPBlocks.WILLOW_FENCE_GATE);
      BOPItems.WILLOW_DOOR = registerBlock(func, BOPBlocks.WILLOW_DOOR);
      BOPItems.WILLOW_TRAPDOOR = registerBlock(func, BOPBlocks.WILLOW_TRAPDOOR);
      BOPItems.WILLOW_PRESSURE_PLATE = registerBlock(func, BOPBlocks.WILLOW_PRESSURE_PLATE);
      BOPItems.WILLOW_BUTTON = registerBlock(func, BOPBlocks.WILLOW_BUTTON);
      BOPItems.WILLOW_SHELF = registerBlock(
         func, BOPBlocks.WILLOW_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.DEAD_SAPLING = registerBlock(func, BOPBlocks.DEAD_SAPLING);
      BOPItems.DEAD_BRANCH = registerBlock(func, BOPBlocks.DEAD_BRANCH);
      BOPItems.DEAD_LEAVES = registerBlock(func, BOPBlocks.DEAD_LEAVES);
      BOPItems.DEAD_LOG = registerBlock(func, BOPBlocks.DEAD_LOG);
      BOPItems.DEAD_WOOD = registerBlock(func, BOPBlocks.DEAD_WOOD);
      BOPItems.STRIPPED_DEAD_LOG = registerBlock(func, BOPBlocks.STRIPPED_DEAD_LOG);
      BOPItems.STRIPPED_DEAD_WOOD = registerBlock(func, BOPBlocks.STRIPPED_DEAD_WOOD);
      BOPItems.DEAD_PLANKS = registerBlock(func, BOPBlocks.DEAD_PLANKS);
      BOPItems.DEAD_STAIRS = registerBlock(func, BOPBlocks.DEAD_STAIRS);
      BOPItems.DEAD_SLAB = registerBlock(func, BOPBlocks.DEAD_SLAB);
      BOPItems.DEAD_FENCE = registerBlock(func, BOPBlocks.DEAD_FENCE);
      BOPItems.DEAD_FENCE_GATE = registerBlock(func, BOPBlocks.DEAD_FENCE_GATE);
      BOPItems.DEAD_DOOR = registerBlock(func, BOPBlocks.DEAD_DOOR);
      BOPItems.DEAD_TRAPDOOR = registerBlock(func, BOPBlocks.DEAD_TRAPDOOR);
      BOPItems.DEAD_PRESSURE_PLATE = registerBlock(func, BOPBlocks.DEAD_PRESSURE_PLATE);
      BOPItems.DEAD_BUTTON = registerBlock(func, BOPBlocks.DEAD_BUTTON);
      BOPItems.DEAD_SHELF = registerBlock(func, BOPBlocks.DEAD_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.MAGIC_SAPLING = registerBlock(func, BOPBlocks.MAGIC_SAPLING);
      BOPItems.MAGIC_LEAVES = registerBlock(func, BOPBlocks.MAGIC_LEAVES);
      BOPItems.MAGIC_LOG = registerBlock(func, BOPBlocks.MAGIC_LOG);
      BOPItems.MAGIC_WOOD = registerBlock(func, BOPBlocks.MAGIC_WOOD);
      BOPItems.STRIPPED_MAGIC_LOG = registerBlock(func, BOPBlocks.STRIPPED_MAGIC_LOG);
      BOPItems.STRIPPED_MAGIC_WOOD = registerBlock(func, BOPBlocks.STRIPPED_MAGIC_WOOD);
      BOPItems.MAGIC_PLANKS = registerBlock(func, BOPBlocks.MAGIC_PLANKS);
      BOPItems.MAGIC_STAIRS = registerBlock(func, BOPBlocks.MAGIC_STAIRS);
      BOPItems.MAGIC_SLAB = registerBlock(func, BOPBlocks.MAGIC_SLAB);
      BOPItems.MAGIC_FENCE = registerBlock(func, BOPBlocks.MAGIC_FENCE);
      BOPItems.MAGIC_FENCE_GATE = registerBlock(func, BOPBlocks.MAGIC_FENCE_GATE);
      BOPItems.MAGIC_DOOR = registerBlock(func, BOPBlocks.MAGIC_DOOR);
      BOPItems.MAGIC_TRAPDOOR = registerBlock(func, BOPBlocks.MAGIC_TRAPDOOR);
      BOPItems.MAGIC_PRESSURE_PLATE = registerBlock(func, BOPBlocks.MAGIC_PRESSURE_PLATE);
      BOPItems.MAGIC_BUTTON = registerBlock(func, BOPBlocks.MAGIC_BUTTON);
      BOPItems.MAGIC_SHELF = registerBlock(func, BOPBlocks.MAGIC_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
      BOPItems.UMBRAN_SAPLING = registerBlock(func, BOPBlocks.UMBRAN_SAPLING);
      BOPItems.UMBRAN_LEAVES = registerBlock(func, BOPBlocks.UMBRAN_LEAVES);
      BOPItems.UMBRAN_LOG = registerBlock(func, BOPBlocks.UMBRAN_LOG);
      BOPItems.UMBRAN_WOOD = registerBlock(func, BOPBlocks.UMBRAN_WOOD);
      BOPItems.STRIPPED_UMBRAN_LOG = registerBlock(func, BOPBlocks.STRIPPED_UMBRAN_LOG);
      BOPItems.STRIPPED_UMBRAN_WOOD = registerBlock(func, BOPBlocks.STRIPPED_UMBRAN_WOOD);
      BOPItems.UMBRAN_PLANKS = registerBlock(func, BOPBlocks.UMBRAN_PLANKS);
      BOPItems.UMBRAN_STAIRS = registerBlock(func, BOPBlocks.UMBRAN_STAIRS);
      BOPItems.UMBRAN_SLAB = registerBlock(func, BOPBlocks.UMBRAN_SLAB);
      BOPItems.UMBRAN_FENCE = registerBlock(func, BOPBlocks.UMBRAN_FENCE);
      BOPItems.UMBRAN_FENCE_GATE = registerBlock(func, BOPBlocks.UMBRAN_FENCE_GATE);
      BOPItems.UMBRAN_DOOR = registerBlock(func, BOPBlocks.UMBRAN_DOOR);
      BOPItems.UMBRAN_TRAPDOOR = registerBlock(func, BOPBlocks.UMBRAN_TRAPDOOR);
      BOPItems.UMBRAN_PRESSURE_PLATE = registerBlock(func, BOPBlocks.UMBRAN_PRESSURE_PLATE);
      BOPItems.UMBRAN_BUTTON = registerBlock(func, BOPBlocks.UMBRAN_BUTTON);
      BOPItems.UMBRAN_SHELF = registerBlock(
         func, BOPBlocks.UMBRAN_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.HELLBARK_SAPLING = registerBlock(func, BOPBlocks.HELLBARK_SAPLING);
      BOPItems.HELLBARK_LEAVES = registerBlock(func, BOPBlocks.HELLBARK_LEAVES);
      BOPItems.HELLBARK_LOG = registerBlock(func, BOPBlocks.HELLBARK_LOG);
      BOPItems.HELLBARK_WOOD = registerBlock(func, BOPBlocks.HELLBARK_WOOD);
      BOPItems.STRIPPED_HELLBARK_LOG = registerBlock(func, BOPBlocks.STRIPPED_HELLBARK_LOG);
      BOPItems.STRIPPED_HELLBARK_WOOD = registerBlock(func, BOPBlocks.STRIPPED_HELLBARK_WOOD);
      BOPItems.HELLBARK_PLANKS = registerBlock(func, BOPBlocks.HELLBARK_PLANKS);
      BOPItems.HELLBARK_STAIRS = registerBlock(func, BOPBlocks.HELLBARK_STAIRS);
      BOPItems.HELLBARK_SLAB = registerBlock(func, BOPBlocks.HELLBARK_SLAB);
      BOPItems.HELLBARK_FENCE = registerBlock(func, BOPBlocks.HELLBARK_FENCE);
      BOPItems.HELLBARK_FENCE_GATE = registerBlock(func, BOPBlocks.HELLBARK_FENCE_GATE);
      BOPItems.HELLBARK_DOOR = registerBlock(func, BOPBlocks.HELLBARK_DOOR);
      BOPItems.HELLBARK_TRAPDOOR = registerBlock(func, BOPBlocks.HELLBARK_TRAPDOOR);
      BOPItems.HELLBARK_PRESSURE_PLATE = registerBlock(func, BOPBlocks.HELLBARK_PRESSURE_PLATE);
      BOPItems.HELLBARK_BUTTON = registerBlock(func, BOPBlocks.HELLBARK_BUTTON);
      BOPItems.HELLBARK_SHELF = registerBlock(
         func, BOPBlocks.HELLBARK_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.EMPYREAL_SAPLING = registerBlock(func, BOPBlocks.EMPYREAL_SAPLING);
      BOPItems.EMPYREAL_LEAVES = registerBlock(func, BOPBlocks.EMPYREAL_LEAVES);
      BOPItems.EMPYREAL_LOG = registerBlock(func, BOPBlocks.EMPYREAL_LOG);
      BOPItems.EMPYREAL_WOOD = registerBlock(func, BOPBlocks.EMPYREAL_WOOD);
      BOPItems.STRIPPED_EMPYREAL_LOG = registerBlock(func, BOPBlocks.STRIPPED_EMPYREAL_LOG);
      BOPItems.STRIPPED_EMPYREAL_WOOD = registerBlock(func, BOPBlocks.STRIPPED_EMPYREAL_WOOD);
      BOPItems.EMPYREAL_PLANKS = registerBlock(func, BOPBlocks.EMPYREAL_PLANKS);
      BOPItems.EMPYREAL_STAIRS = registerBlock(func, BOPBlocks.EMPYREAL_STAIRS);
      BOPItems.EMPYREAL_SLAB = registerBlock(func, BOPBlocks.EMPYREAL_SLAB);
      BOPItems.EMPYREAL_FENCE = registerBlock(func, BOPBlocks.EMPYREAL_FENCE);
      BOPItems.EMPYREAL_FENCE_GATE = registerBlock(func, BOPBlocks.EMPYREAL_FENCE_GATE);
      BOPItems.EMPYREAL_DOOR = registerBlock(func, BOPBlocks.EMPYREAL_DOOR);
      BOPItems.EMPYREAL_TRAPDOOR = registerBlock(func, BOPBlocks.EMPYREAL_TRAPDOOR);
      BOPItems.EMPYREAL_PRESSURE_PLATE = registerBlock(func, BOPBlocks.EMPYREAL_PRESSURE_PLATE);
      BOPItems.EMPYREAL_BUTTON = registerBlock(func, BOPBlocks.EMPYREAL_BUTTON);
      BOPItems.EMPYREAL_SHELF = registerBlock(
         func, BOPBlocks.EMPYREAL_SHELF, p_432579_ -> p_432579_.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
      );
      BOPItems.FLOWER_BUD = registerBlock(func, BOPBlocks.FLOWER_BUD);
      BOPItems.ORIGIN_DANDELION = registerBlock(func, BOPBlocks.ORIGIN_DANDELION);
      BOPItems.ORIGIN_ROSE = registerBlock(func, BOPBlocks.ORIGIN_ROSE);
      BOPItems.MARIGOLD = registerBlock(func, BOPBlocks.MARIGOLD);
      BOPItems.VIOLET = registerBlock(func, BOPBlocks.VIOLET);
      BOPItems.LAVENDER = registerBlock(func, BOPBlocks.LAVENDER);
      BOPItems.TALL_LAVENDER = registerBlock(func, BOPBlocks.TALL_LAVENDER);
      BOPItems.WHITE_LAVENDER = registerBlock(func, BOPBlocks.WHITE_LAVENDER);
      BOPItems.TALL_WHITE_LAVENDER = registerBlock(func, BOPBlocks.TALL_WHITE_LAVENDER);
      BOPItems.BLUE_HYDRANGEA = registerBlock(func, BOPBlocks.BLUE_HYDRANGEA);
      BOPItems.PURPLE_WILDFLOWERS = registerBlock(func, BOPBlocks.PURPLE_WILDFLOWERS);
      BOPItems.GOLDENROD = registerBlock(func, BOPBlocks.GOLDENROD);
      BOPItems.ORANGE_COSMOS = registerBlock(func, BOPBlocks.ORANGE_COSMOS);
      BOPItems.PINK_DAFFODIL = registerBlock(func, BOPBlocks.PINK_DAFFODIL);
      BOPItems.PINK_HIBISCUS = registerBlock(func, BOPBlocks.PINK_HIBISCUS);
      BOPItems.WHITE_PETALS = registerBlock(func, BOPBlocks.WHITE_PETALS);
      BOPItems.ICY_IRIS = registerBlock(func, BOPBlocks.ICY_IRIS);
      BOPItems.GLOWFLOWER = registerBlock(func, BOPBlocks.GLOWFLOWER);
      BOPItems.WILTED_LILY = registerBlock(func, BOPBlocks.WILTED_LILY);
      BOPItems.BURNING_BLOSSOM = registerBlock(func, BOPBlocks.BURNING_BLOSSOM);
      BOPItems.ENDBLOOM = registerBlock(func, BOPBlocks.ENDBLOOM);
      BOPItems.SPROUT = registerBlock(func, BOPBlocks.SPROUT);
      BOPItems.HIGH_GRASS = registerBlock(func, BOPBlocks.HIGH_GRASS);
      BOPItems.HIGH_GRASS_PLANT = registerBlock(func, BOPBlocks.HIGH_GRASS_PLANT);
      BOPItems.CLOVER = registerBlock(func, BOPBlocks.CLOVER);
      BOPItems.HUGE_CLOVER_PETAL = registerBlock(func, BOPBlocks.HUGE_CLOVER_PETAL);
      BOPItems.HUGE_LILY_PAD = registerBlock(func, BOPBlocks.HUGE_LILY_PAD, PlaceOnWaterBlockItem::new);
      BOPItems.WATERLILY = registerBlock(func, BOPBlocks.WATERLILY, PlaceOnWaterBlockItem::new);
      BOPItems.DUNE_GRASS = registerBlock(func, BOPBlocks.DUNE_GRASS);
      BOPItems.DESERT_GRASS = registerBlock(func, BOPBlocks.DESERT_GRASS);
      BOPItems.DEAD_GRASS = registerBlock(func, BOPBlocks.DEAD_GRASS);
      BOPItems.TUNDRA_SHRUB = registerBlock(func, BOPBlocks.TUNDRA_SHRUB);
      BOPItems.ENDERPHYTE = registerBlock(func, BOPBlocks.ENDERPHYTE);
      BOPItems.LUMALOOP = registerBlock(func, BOPBlocks.LUMALOOP);
      BOPItems.LUMALOOP_PLANT = registerBlock(func, BOPBlocks.LUMALOOP_PLANT);
      BOPItems.BARLEY = registerBlock(func, BOPBlocks.BARLEY);
      BOPItems.SEA_OATS = registerBlock(func, BOPBlocks.SEA_OATS);
      BOPItems.CATTAIL = registerBlock(func, BOPBlocks.CATTAIL);
      BOPItems.REED = registerBlock(func, BOPBlocks.REED);
      BOPItems.WATERGRASS = registerBlock(func, BOPBlocks.WATERGRASS);
      BOPItems.TINY_CACTUS = registerBlock(func, BOPBlocks.TINY_CACTUS);
      BOPItems.BRAMBLE = registerBlock(func, BOPBlocks.BRAMBLE);
      BOPItems.BRAMBLE_LEAVES = registerBlock(func, BOPBlocks.BRAMBLE_LEAVES);
      BOPItems.POTTED_FLOWERING_OAK_SAPLING = registerBlock(func, BOPBlocks.POTTED_FLOWERING_OAK_SAPLING);
      BOPItems.POTTED_CYPRESS_SAPLING = registerBlock(func, BOPBlocks.POTTED_CYPRESS_SAPLING);
      BOPItems.POTTED_SNOWBLOSSOM_SAPLING = registerBlock(func, BOPBlocks.POTTED_SNOWBLOSSOM_SAPLING);
      BOPItems.POTTED_ORIGIN_OAK_SAPLING = registerBlock(func, BOPBlocks.POTTED_ORIGIN_OAK_SAPLING);
      BOPItems.POTTED_FIR_SAPLING = registerBlock(func, BOPBlocks.POTTED_FIR_SAPLING);
      BOPItems.POTTED_PINE_SAPLING = registerBlock(func, BOPBlocks.POTTED_PINE_SAPLING);
      BOPItems.POTTED_RED_MAPLE_SAPLING = registerBlock(func, BOPBlocks.POTTED_RED_MAPLE_SAPLING);
      BOPItems.POTTED_ORANGE_MAPLE_SAPLING = registerBlock(func, BOPBlocks.POTTED_ORANGE_MAPLE_SAPLING);
      BOPItems.POTTED_YELLOW_MAPLE_SAPLING = registerBlock(func, BOPBlocks.POTTED_YELLOW_MAPLE_SAPLING);
      BOPItems.POTTED_REDWOOD_SAPLING = registerBlock(func, BOPBlocks.POTTED_REDWOOD_SAPLING);
      BOPItems.POTTED_MAHOGANY_SAPLING = registerBlock(func, BOPBlocks.POTTED_MAHOGANY_SAPLING);
      BOPItems.POTTED_JACARANDA_SAPLING = registerBlock(func, BOPBlocks.POTTED_JACARANDA_SAPLING);
      BOPItems.POTTED_PALM_SAPLING = registerBlock(func, BOPBlocks.POTTED_PALM_SAPLING);
      BOPItems.POTTED_WILLOW_SAPLING = registerBlock(func, BOPBlocks.POTTED_WILLOW_SAPLING);
      BOPItems.POTTED_DEAD_SAPLING = registerBlock(func, BOPBlocks.POTTED_DEAD_SAPLING);
      BOPItems.POTTED_MAGIC_SAPLING = registerBlock(func, BOPBlocks.POTTED_MAGIC_SAPLING);
      BOPItems.POTTED_UMBRAN_SAPLING = registerBlock(func, BOPBlocks.POTTED_UMBRAN_SAPLING);
      BOPItems.POTTED_HELLBARK_SAPLING = registerBlock(func, BOPBlocks.POTTED_HELLBARK_SAPLING);
      BOPItems.POTTED_EMPYREAL_SAPLING = registerBlock(func, BOPBlocks.POTTED_EMPYREAL_SAPLING);
      BOPItems.POTTED_FLOWER_BUD = registerBlock(func, BOPBlocks.POTTED_FLOWER_BUD);
      BOPItems.POTTED_ORIGIN_DANDELION = registerBlock(func, BOPBlocks.POTTED_ORIGIN_DANDELION);
      BOPItems.POTTED_ORIGIN_ROSE = registerBlock(func, BOPBlocks.POTTED_ORIGIN_ROSE);
      BOPItems.POTTED_MARIGOLD = registerBlock(func, BOPBlocks.POTTED_MARIGOLD);
      BOPItems.POTTED_VIOLET = registerBlock(func, BOPBlocks.POTTED_VIOLET);
      BOPItems.POTTED_LAVENDER = registerBlock(func, BOPBlocks.POTTED_LAVENDER);
      BOPItems.POTTED_WHITE_LAVENDER = registerBlock(func, BOPBlocks.POTTED_WHITE_LAVENDER);
      BOPItems.POTTED_ORANGE_COSMOS = registerBlock(func, BOPBlocks.POTTED_ORANGE_COSMOS);
      BOPItems.POTTED_PINK_DAFFODIL = registerBlock(func, BOPBlocks.POTTED_PINK_DAFFODIL);
      BOPItems.POTTED_PINK_HIBISCUS = registerBlock(func, BOPBlocks.POTTED_PINK_HIBISCUS);
      BOPItems.POTTED_GLOWFLOWER = registerBlock(func, BOPBlocks.POTTED_GLOWFLOWER);
      BOPItems.POTTED_WILTED_LILY = registerBlock(func, BOPBlocks.POTTED_WILTED_LILY);
      BOPItems.POTTED_BURNING_BLOSSOM = registerBlock(func, BOPBlocks.POTTED_BURNING_BLOSSOM);
      BOPItems.POTTED_ENDBLOOM = registerBlock(func, BOPBlocks.POTTED_ENDBLOOM);
      BOPItems.POTTED_SPROUT = registerBlock(func, BOPBlocks.POTTED_SPROUT);
      BOPItems.POTTED_TINY_CACTUS = registerBlock(func, BOPBlocks.POTTED_TINY_CACTUS);
      BOPItems.POTTED_TOADSTOOL = registerBlock(func, BOPBlocks.POTTED_TOADSTOOL);
      BOPItems.POTTED_GLOWSHROOM = registerBlock(func, BOPBlocks.POTTED_GLOWSHROOM);
      ModLegacy.setupItems();
   }

   public static Item registerBlock(BiConsumer<Identifier, Item> func, Block block) {
      return registerBlock(func, block, BlockItem::new);
   }

   public static Item registerBlock(BiConsumer<Identifier, Item> func, Block block, BiFunction<Block, Properties, Item> factory) {
      return registerBlock(func, block, factory, new Properties());
   }

   public static Item registerBlock(BiConsumer<Identifier, Item> func, Block block, UnaryOperator<Properties> operator) {
      return registerBlock(func, block, (p_371022_, p_371023_) -> new BlockItem(p_371022_, operator.apply(p_371023_)), new Properties());
   }

   public static Item registerBlock(BiConsumer<Identifier, Item> func, Block block, BiFunction<Block, Properties, Item> factory, Properties properties) {
      return registerItem(
         func, blockIdToItemId(block.builtInRegistryHolder().key()), p_370785_ -> factory.apply(block, p_370785_), properties.useBlockDescriptionPrefix()
      );
   }

   private static Item registerItem(BiConsumer<Identifier, Item> func, ResourceKey<Item> key, Function<Properties, Item> factory, Properties properties) {
      Item item = factory.apply(properties.setId(key));
      func.accept(key.identifier(), item);
      return item;
   }

   private static Item registerItem(BiConsumer<Identifier, Item> func, String name, Function<Properties, Item> factory, Properties properties) {
      return registerItem(func, itemId(name), factory, properties);
   }

   private static Item registerItem(BiConsumer<Identifier, Item> func, String name, Properties properties) {
      return registerItem(func, itemId(name), Item::new, properties);
   }

   private static ResourceKey<Item> blockIdToItemId(ResourceKey<Block> key) {
      return ResourceKey.create(Registries.ITEM, key.identifier());
   }

   private static ResourceKey<Item> itemId(String name) {
      return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }
}
