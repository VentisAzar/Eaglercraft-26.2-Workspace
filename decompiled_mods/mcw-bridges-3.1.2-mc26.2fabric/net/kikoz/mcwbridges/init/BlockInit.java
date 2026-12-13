package net.kikoz.mcwbridges.init;

import java.util.function.ToIntFunction;
import net.kikoz.mcwbridges.objects.Bamboo_Bridge;
import net.kikoz.mcwbridges.objects.Bridge_Block;
import net.kikoz.mcwbridges.objects.Bridge_Block_Rope;
import net.kikoz.mcwbridges.objects.Bridge_Stairs;
import net.kikoz.mcwbridges.objects.Bridge_Support;
import net.kikoz.mcwbridges.objects.Iron_Bridge;
import net.kikoz.mcwbridges.objects.Log_Bridge;
import net.kikoz.mcwbridges.objects.Rail_Bridge;
import net.kikoz.mcwbridges.objects.items.Bridge_Lantern;
import net.kikoz.mcwbridges.objects.items.Bridge_Torch;
import net.kikoz.mcwbridges.util.BlockItemWithInfo;
import net.kikoz.mcwbridges.util.LightInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class BlockInit {
   public static final Block IRON_BRIDGE = registerBridgeBlock(
      "iron_bridge",
      new Iron_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "iron_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0F, 5.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL)
      )
   );
   public static final Block OAK_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "oak_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "oak_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BIRCH_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "birch_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "birch_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ACACIA_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "acacia_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "acacia_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block SPRUCE_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "spruce_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "spruce_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block JUNGLE_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "jungle_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "jungle_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block DARK_OAK_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "dark_oak_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dark_oak_log_bridge_middle")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CRIMSON_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "crimson_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "crimson_log_bridge_middle")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.5F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block WARPED_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "warped_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "warped_log_bridge_middle")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.5F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block MANGROVE_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "mangrove_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mangrove_log_bridge_middle")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CHERRY_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "cherry_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cherry_log_bridge_middle")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.5F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block ROPE_OAK_BRIDGE = registerBridgeBlock(
      "rope_oak_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_oak_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_BIRCH_BRIDGE = registerBridgeBlock(
      "rope_birch_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_birch_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_SPRUCE_BRIDGE = registerBridgeBlock(
      "rope_spruce_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_spruce_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_JUNGLE_BRIDGE = registerBridgeBlock(
      "rope_jungle_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_jungle_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_ACACIA_BRIDGE = registerBridgeBlock(
      "rope_acacia_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_acacia_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_DARK_OAK_BRIDGE = registerBridgeBlock(
      "rope_dark_oak_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_dark_oak_bridge")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_CRIMSON_BRIDGE = registerBridgeBlock(
      "rope_crimson_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_crimson_bridge")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block ROPE_WARPED_BRIDGE = registerBridgeBlock(
      "rope_warped_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_warped_bridge")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block ROPE_MANGROVE_BRIDGE = registerBridgeBlock(
      "rope_mangrove_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_mangrove_bridge")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_CHERRY_BRIDGE = registerBridgeBlock(
      "rope_cherry_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_cherry_bridge")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block BRICK_BRIDGE = registerBridgeBlock(
      "brick_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "brick_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block SANDSTONE_BRIDGE = registerBridgeBlock(
      "sandstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "sandstone_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block STONE_BRICK_BRIDGE = registerBridgeBlock(
      "stone_brick_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "stone_brick_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ORANGE_SANDSTONE_BRIDGE = registerBridgeBlock(
      "orange_sandstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "orange_sandstone_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BLACKSTONE_BRIDGE = registerBridgeBlock(
      "blackstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "blackstone_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_STONE_BRICK_BRIDGE = registerBridgeBlock(
      "mossy_stone_brick_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_stone_brick_bridge")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_BRICK_BRIDGE = registerBridgeBlock(
      "deepslate_brick_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_brick_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_TILE_BRIDGE = registerBridgeBlock(
      "deepslate_tile_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_tile_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MUD_BRICK_BRIDGE = registerBridgeBlock(
      "mud_brick_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mud_brick_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block OAK_RAIL_BRIDGE = registerBlock(
      "oak_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "oak_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block SPRUCE_RAIL_BRIDGE = registerBlock(
      "spruce_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "spruce_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BIRCH_RAIL_BRIDGE = registerBlock(
      "birch_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "birch_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block JUNGLE_RAIL_BRIDGE = registerBlock(
      "jungle_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "jungle_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ACACIA_RAIL_BRIDGE = registerBlock(
      "acacia_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "acacia_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block DARK_OAK_RAIL_BRIDGE = registerBlock(
      "dark_oak_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dark_oak_rail_bridge")))
            .mapColor(MapColor.WOOD)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CRIMSON_RAIL_BRIDGE = registerBlock(
      "crimson_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "crimson_rail_bridge")))
            .mapColor(MapColor.COLOR_RED)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block WARPED_RAIL_BRIDGE = registerBlock(
      "warped_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "warped_rail_bridge")))
            .mapColor(MapColor.COLOR_GREEN)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block MANGROVE_RAIL_BRIDGE = registerBlock(
      "mangrove_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mangrove_rail_bridge")))
            .mapColor(MapColor.COLOR_RED)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CHERRY_RAIL_BRIDGE = registerBlock(
      "cherry_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cherry_rail_bridge")))
            .mapColor(MapColor.COLOR_PINK)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block BAMBOO_BRIDGE = registerBridgeBlock(
      "bamboo_bridge",
      new Bamboo_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "bamboo_bridge")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.BAMBOO)
      )
   );
   public static final Block DRY_BAMBOO_BRIDGE = registerBridgeBlock(
      "dry_bamboo_bridge",
      new Bamboo_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dry_bamboo_bridge")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 2.0F)
            .sound(SoundType.SCAFFOLDING)
      )
   );
   public static final Block IRON_BRIDGE_PIER = registerBlock(
      "iron_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "iron_bridge_pier")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0F, 5.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL)
      )
   );
   public static final Block OAK_BRIDGE_PIER = registerBlock(
      "oak_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "oak_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block SPRUCE_BRIDGE_PIER = registerBlock(
      "spruce_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "spruce_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BIRCH_BRIDGE_PIER = registerBlock(
      "birch_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "birch_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block JUNGLE_BRIDGE_PIER = registerBlock(
      "jungle_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "jungle_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ACACIA_BRIDGE_PIER = registerBlock(
      "acacia_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "acacia_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block DARK_OAK_BRIDGE_PIER = registerBlock(
      "dark_oak_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dark_oak_bridge_pier")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CRIMSON_BRIDGE_PIER = registerBlock(
      "crimson_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "crimson_bridge_pier")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block WARPED_BRIDGE_PIER = registerBlock(
      "warped_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "warped_bridge_pier")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block MANGROVE_BRIDGE_PIER = registerBlock(
      "mangrove_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mangrove_bridge_pier")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CHERRY_BRIDGE_PIER = registerBlock(
      "cherry_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cherry_bridge_pier")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block BRICK_BRIDGE_PIER = registerBlock(
      "brick_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "brick_bridge_pier")))
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block SANDSTONE_BRIDGE_PIER = registerBlock(
      "sandstone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "sandstone_bridge_pier")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block STONE_BRIDGE_PIER = registerBlock(
      "stone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "stone_bridge_pier")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block RED_SANDSTONE_BRIDGE_PIER = registerBlock(
      "red_sandstone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "red_sandstone_bridge_pier")))
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BLACKSTONE_BRIDGE_PIER = registerBlock(
      "blackstone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "blackstone_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_STONE_BRIDGE_PIER = registerBlock(
      "mossy_stone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_stone_bridge_pier")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_BRICK_BRIDGE_PIER = registerBlock(
      "deepslate_brick_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_brick_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_TILE_BRIDGE_PIER = registerBlock(
      "deepslate_tile_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_tile_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MUD_BRICK_BRIDGE_PIER = registerBlock(
      "mud_brick_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mud_brick_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BAMBOO_BRIDGE_PIER = registerBlock(
      "bamboo_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "bamboo_bridge_pier")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.BAMBOO)
      )
   );
   public static final Block DRY_BAMBOO_BRIDGE_PIER = registerBlock(
      "dry_bamboo_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dry_bamboo_bridge_pier")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 2.0F)
            .sound(SoundType.SCAFFOLDING)
      )
   );
   public static final Block IRON_BRIDGE_STAIR = registerBlock(
      "iron_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "iron_bridge_stair")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(3.0F, 5.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL)
      )
   );
   public static final Block OAK_LOG_BRIDGE_STAIR = registerBlock(
      "oak_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "oak_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block SPRUCE_LOG_BRIDGE_STAIR = registerBlock(
      "spruce_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "spruce_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BIRCH_LOG_BRIDGE_STAIR = registerBlock(
      "birch_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "birch_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block JUNGLE_LOG_BRIDGE_STAIR = registerBlock(
      "jungle_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "jungle_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ACACIA_LOG_BRIDGE_STAIR = registerBlock(
      "acacia_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "acacia_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block DARK_OAK_LOG_BRIDGE_STAIR = registerBlock(
      "dark_oak_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dark_oak_log_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CRIMSON_LOG_BRIDGE_STAIR = registerBlock(
      "crimson_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "crimson_log_bridge_stair")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block WARPED_LOG_BRIDGE_STAIR = registerBlock(
      "warped_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "warped_log_bridge_stair")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block MANGROVE_LOG_BRIDGE_STAIR = registerBlock(
      "mangrove_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mangrove_log_bridge_stair")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CHERRY_LOG_BRIDGE_STAIR = registerBlock(
      "cherry_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cherry_log_bridge_stair")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block OAK_ROPE_BRIDGE_STAIR = registerBlock(
      "oak_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "oak_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block SPRUCE_ROPE_BRIDGE_STAIR = registerBlock(
      "spruce_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "spruce_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BIRCH_ROPE_BRIDGE_STAIR = registerBlock(
      "birch_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "birch_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block JUNGLE_ROPE_BRIDGE_STAIR = registerBlock(
      "jungle_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "jungle_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ACACIA_ROPE_BRIDGE_STAIR = registerBlock(
      "acacia_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "acacia_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block DARK_OAK_ROPE_BRIDGE_STAIR = registerBlock(
      "dark_oak_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dark_oak_rope_bridge_stair")))
            .mapColor(MapColor.WOOD)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CRIMSON_ROPE_BRIDGE_STAIR = registerBlock(
      "crimson_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "crimson_rope_bridge_stair")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block WARPED_ROPE_BRIDGE_STAIR = registerBlock(
      "warped_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "warped_rope_bridge_stair")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 2.0F)
            .sound(SoundType.NETHER_WOOD)
      )
   );
   public static final Block MANGROVE_ROPE_BRIDGE_STAIR = registerBlock(
      "mangrove_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mangrove_rope_bridge_stair")))
            .mapColor(MapColor.COLOR_RED)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block CHERRY_ROPE_BRIDGE_STAIR = registerBlock(
      "cherry_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cherry_rope_bridge_stair")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.CHERRY_WOOD)
      )
   );
   public static final Block STONE_BRICK_BRIDGE_STAIR = registerBlock(
      "stone_brick_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "stone_brick_bridge_stair")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block SANDSTONE_BRIDGE_STAIR = registerBlock(
      "sandstone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "sandstone_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BRICK_BRIDGE_STAIR = registerBlock(
      "brick_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "brick_bridge_stair")))
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block RED_SANDSTONE_BRIDGE_STAIR = registerBlock(
      "red_sandstone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "red_sandstone_bridge_stair")))
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BLACKSTONE_BRIDGE_STAIR = registerBlock(
      "blackstone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "blackstone_bridge_stair")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_STONE_BRIDGE_STAIR = registerBlock(
      "mossy_stone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_stone_bridge_stair")))
            .mapColor(MapColor.COLOR_GRAY)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_BRICK_BRIDGE_STAIR = registerBlock(
      "deepslate_brick_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_brick_bridge_stair")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DEEPSLATE_TILE_BRIDGE_STAIR = registerBlock(
      "deepslate_tile_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "deepslate_tile_bridge_stair")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MUD_BRICK_BRIDGE_STAIR = registerBlock(
      "mud_brick_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mud_brick_bridge_stair")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BAMBOO_BRIDGE_STAIR = registerBlock(
      "bamboo_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "bamboo_bridge_stair")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 6.0F)
            .sound(SoundType.BAMBOO)
      )
   );
   public static final Block DRY_BAMBOO_BRIDGE_STAIR = registerBlock(
      "dry_bamboo_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "dry_bamboo_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .sound(SoundType.SCAFFOLDING)
      )
   );
   public static final Block BRIDGE_TORCH = registerLightBlock(
      "bridge_torch",
      new Bridge_Torch(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "bridge_torch")))
            .mapColor(MapColor.COLOR_GREEN)
            .instabreak()
            .lightLevel(BridgeLight(15))
            .sound(SoundType.WOOD)
      )
   );
   public static final Block BRIDGE_LANTERN = registerLightBlock(
      "bridge_lantern",
      new Bridge_Lantern(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "bridge_lantern")))
            .mapColor(MapColor.COLOR_GREEN)
            .instabreak()
            .lightLevel(BridgeLight(15))
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ASIAN_RED_BRIDGE = registerBridgeBlock(
      "asian_red_bridge",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "asian_red_bridge")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 6.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block GLASS_BRIDGE = registerBridgeBlock(
      "glass_bridge",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "glass_bridge")))
            .mapColor(MapColor.COLOR_GREEN)
            .strength(1.0F, 6.0F)
            .sound(SoundType.GLASS)
      )
   );
   public static final Block COBBLESTONE_BRIDGE = registerBridgeBlock(
      "cobblestone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cobblestone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_COBBLESTONE_BRIDGE = registerBridgeBlock(
      "mossy_cobblestone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_cobblestone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ANDESITE_BRIDGE = registerBridgeBlock(
      "andesite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "andesite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block GRANITE_BRIDGE = registerBridgeBlock(
      "granite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "granite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DIORITE_BRIDGE = registerBridgeBlock(
      "diorite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "diorite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block PRISMARINE_BRICKS_BRIDGE = registerBridgeBlock(
      "prismarine_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "prismarine_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block NETHER_BRICKS_BRIDGE = registerBridgeBlock(
      "nether_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "nether_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block END_STONE_BRICKS_BRIDGE = registerBridgeBlock(
      "end_stone_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "end_stone_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block COBBLESTONE_BRIDGE_PIER = registerBlock(
      "cobblestone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cobblestone_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_COBBLESTONE_BRIDGE_PIER = registerBlock(
      "mossy_cobblestone_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_cobblestone_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ANDESITE_BRIDGE_PIER = registerBlock(
      "andesite_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "andesite_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block GRANITE_BRIDGE_PIER = registerBlock(
      "granite_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "granite_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DIORITE_BRIDGE_PIER = registerBlock(
      "diorite_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "diorite_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block PRISMARINE_BRICKS_BRIDGE_PIER = registerBlock(
      "prismarine_bricks_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "prismarine_bricks_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block NETHER_BRICKS_BRIDGE_PIER = registerBlock(
      "nether_bricks_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "nether_bricks_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block END_STONE_BRICKS_BRIDGE_PIER = registerBlock(
      "end_stone_bricks_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "end_stone_bricks_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block COBBLESTONE_BRIDGE_STAIR = registerBlock(
      "cobblestone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "cobblestone_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block MOSSY_COBBLESTONE_BRIDGE_STAIR = registerBlock(
      "mossy_cobblestone_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "mossy_cobblestone_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ANDESITE_BRIDGE_STAIR = registerBlock(
      "andesite_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "andesite_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block GRANITE_BRIDGE_STAIR = registerBlock(
      "granite_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "granite_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block DIORITE_BRIDGE_STAIR = registerBlock(
      "diorite_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "diorite_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block PRISMARINE_BRICKS_BRIDGE_STAIR = registerBlock(
      "prismarine_bricks_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "prismarine_bricks_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block NETHER_BRICKS_BRIDGE_STAIR = registerBlock(
      "nether_bricks_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "nether_bricks_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block END_STONE_BRICKS_BRIDGE_STAIR = registerBlock(
      "end_stone_bricks_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "end_stone_bricks_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_STONE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_stone_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_stone_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_SANDSTONE_BRIDGE = registerBridgeBlock(
      "balustrade_sandstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_sandstone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_ORANGE_SANDSTONE_BRIDGE = registerBridgeBlock(
      "balustrade_orange_sandstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_orange_sandstone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_BLACKSTONE_BRIDGE = registerBridgeBlock(
      "balustrade_blackstone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_blackstone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_MOSSY_STONE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_mossy_stone_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_mossy_stone_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_DEEPSLATE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_deepslate_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_deepslate_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_DEEPSLATE_TILES_BRIDGE = registerBridgeBlock(
      "balustrade_deepslate_tiles_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_deepslate_tiles_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_MUD_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_mud_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_mud_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_COBBLESTONE_BRIDGE = registerBridgeBlock(
      "balustrade_cobblestone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_cobblestone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_MOSSY_COBBLESTONE_BRIDGE = registerBridgeBlock(
      "balustrade_mossy_cobblestone_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_mossy_cobblestone_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_ANDESITE_BRIDGE = registerBridgeBlock(
      "balustrade_andesite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_andesite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_GRANITE_BRIDGE = registerBridgeBlock(
      "balustrade_granite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_granite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_DIORITE_BRIDGE = registerBridgeBlock(
      "balustrade_diorite_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_diorite_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_PRISMARINE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_prismarine_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_prismarine_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_NETHER_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_nether_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_nether_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block BALUSTRADE_END_STONE_BRICKS_BRIDGE = registerBridgeBlock(
      "balustrade_end_stone_bricks_bridge",
      new Bridge_Block(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "balustrade_end_stone_bricks_bridge")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ASIAN_RED_BRIDGE_PIER = registerBlock(
      "asian_red_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "asian_red_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block GLASS_BRIDGE_PIER = registerBlock(
      "glass_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "glass_bridge_pier")))
            .mapColor(MapColor.COLOR_BLACK)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block ASIAN_RED_BRIDGE_STAIR = registerBlock(
      "asian_red_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "asian_red_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block GLASS_BRIDGE_STAIR = registerBlock(
      "glass_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "glass_bridge_stair")))
            .mapColor(MapColor.COLOR_YELLOW)
            .strength(1.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE)
      )
   );
   public static final Block PALE_OAK_LOG_BRIDGE_MIDDLE = registerBridgeBlock(
      "pale_oak_log_bridge_middle",
      new Log_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "pale_oak_log_bridge_middle")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.5F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block ROPE_PALE_OAK_BRIDGE = registerBridgeBlock(
      "rope_pale_oak_bridge",
      new Bridge_Block_Rope(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "rope_pale_oak_bridge")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block PALE_OAK_RAIL_BRIDGE = registerBlock(
      "pale_oak_rail_bridge",
      new Rail_Bridge(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "pale_oak_rail_bridge")))
            .mapColor(MapColor.COLOR_PINK)
            .noOcclusion()
            .strength(1.0F, 3.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block PALE_OAK_BRIDGE_PIER = registerBlock(
      "pale_oak_bridge_pier",
      new Bridge_Support(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "pale_oak_bridge_pier")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block PALE_OAK_LOG_BRIDGE_STAIR = registerBlock(
      "pale_oak_log_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "pale_oak_log_bridge_stair")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );
   public static final Block PALE_OAK_ROPE_BRIDGE_STAIR = registerBlock(
      "pale_oak_rope_bridge_stair",
      new Bridge_Stairs(
         Properties.of()
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", "pale_oak_rope_bridge_stair")))
            .mapColor(MapColor.COLOR_PINK)
            .strength(1.0F, 2.0F)
            .sound(SoundType.WOOD)
      )
   );

   private static ToIntFunction<BlockState> BridgeLight(int num) {
      return state -> 15;
   }

   private static Block registerBlock(String name, Block block) {
      registerBlockItem(name, block);
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", name));
      return (Block)Registry.register(BuiltInRegistries.BLOCK, key, block);
   }

   private static Block registerLightBlock(String name, Block block) {
      registerLightBlockItem(name, block);
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", name));
      return (Block)Registry.register(BuiltInRegistries.BLOCK, key, block);
   }

   private static Block registerBridgeBlock(String name, Block block) {
      registerBridgeBlockItem(name, block);
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("mcwbridges", name));
      return (Block)Registry.register(BuiltInRegistries.BLOCK, key, block);
   }

   private static Item registerBlockItem(String name, Block block) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mcwbridges", name));
      Item item = new BlockItem(block, new net.minecraft.world.item.Item.Properties().setId(key));
      return (Item)Registry.register(BuiltInRegistries.ITEM, key, item);
   }

   private static Item registerLightBlockItem(String name, Block block) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mcwbridges", name));
      Item item = new LightInfo(block, new net.minecraft.world.item.Item.Properties().setId(key));
      return (Item)Registry.register(BuiltInRegistries.ITEM, key, item);
   }

   private static Item registerBridgeBlockItem(String name, Block block) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mcwbridges", name));
      Item item = new BlockItemWithInfo(block, new net.minecraft.world.item.Item.Properties().setId(key));
      return (Item)Registry.register(BuiltInRegistries.ITEM, key, item);
   }

   public static void registerModBlocks() {
   }
}
