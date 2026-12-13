package net.countered.terrainslabs.registries;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModItemsRegistry {
   private static final Logger LOGGER = LoggerFactory.getLogger("terrain_slabs");
   private static final DeferredRegister<Item> ITEMS = DeferredRegister.create("terrain_slabs", Registries.ITEM);
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create("terrain_slabs", Registries.CREATIVE_MODE_TAB);
   public static final RegistrySupplier<CreativeModeTab> TERRAIN_SLABS_TAB = TABS.register(
      "terrain_slabs",
      () -> CreativeTabRegistry.create(Component.translatable("itemGroup.terrain_slabs"), () -> new ItemStack((ItemLike)ModItemsRegistry.GRASS_SLAB_ITEM.get()))
   );
   public static final RegistrySupplier<Item> DIRT_SLAB_ITEM = registerItem(
      "dirt_slab", props -> new BlockItem((Block)ModBlocksRegistry.DIRT_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> MUD_SLAB_ITEM = registerItem("mud_slab", props -> new BlockItem((Block)ModBlocksRegistry.MUD_SLAB.get(), props));
   public static final RegistrySupplier<Item> FARMLAND_SLAB_ITEM = registerItem(
      "farmland_slab", props -> new BlockItem((Block)ModBlocksRegistry.FARMLAND_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> COARSE_SLAB_ITEM = registerItem(
      "coarse_slab", props -> new BlockItem((Block)ModBlocksRegistry.COARSE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> SNOW_SLAB_ITEM = registerItem(
      "snow_slab", props -> new BlockItem((Block)ModBlocksRegistry.SNOW_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> PACKED_ICE_SLAB_ITEM = registerItem(
      "packed_ice_slab", props -> new BlockItem((Block)ModBlocksRegistry.PACKED_ICE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> DEEPSLATE_SLAB_ITEM = registerItem(
      "deepslate_slab", props -> new BlockItem((Block)ModBlocksRegistry.DEEPSLATE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CLAY_SLAB_ITEM = registerItem(
      "clay_slab", props -> new BlockItem((Block)ModBlocksRegistry.CLAY_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> MOSS_SLAB_ITEM = registerItem(
      "moss_slab", props -> new BlockItem((Block)ModBlocksRegistry.MOSS_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_TUFF_SLAB_ITEM = registerItem(
      "terrain_tuff_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_TUFF_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> GRASS_SLAB_ITEM = registerItem(
      "grass_slab", props -> new BlockItem((Block)ModBlocksRegistry.GRASS_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> MYCELIUM_SLAB_ITEM = registerItem(
      "mycelium_slab", props -> new BlockItem((Block)ModBlocksRegistry.MYCELIUM_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> PODZOL_SLAB_ITEM = registerItem(
      "podzol_slab", props -> new BlockItem((Block)ModBlocksRegistry.PODZOL_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> PATH_SLAB_ITEM = registerItem(
      "path_slab", props -> new BlockItem((Block)ModBlocksRegistry.PATH_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> GRAVEL_SLAB_ITEM = registerItem(
      "gravel_slab", props -> new BlockItem((Block)ModBlocksRegistry.GRAVEL_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> SAND_SLAB_ITEM = registerItem(
      "sand_slab", props -> new BlockItem((Block)ModBlocksRegistry.SAND_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> RED_SAND_SLAB_ITEM = registerItem(
      "red_sand_slab", props -> new BlockItem((Block)ModBlocksRegistry.RED_SAND_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> TERRACOTTA_SLAB_ITEM = registerItem(
      "terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> RED_TERRACOTTA_SLAB_ITEM = registerItem(
      "red_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.RED_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> ORANGE_TERRACOTTA_SLAB_ITEM = registerItem(
      "orange_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.ORANGE_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> LIGHT_GRAY_TERRACOTTA_SLAB_ITEM = registerItem(
      "light_gray_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.LIGHT_GRAY_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> WHITE_TERRACOTTA_SLAB_ITEM = registerItem(
      "white_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.WHITE_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> BROWN_TERRACOTTA_SLAB_ITEM = registerItem(
      "brown_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.BROWN_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> YELLOW_TERRACOTTA_SLAB_ITEM = registerItem(
      "yellow_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.YELLOW_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_STONE_SLAB_ITEM = registerItem(
      "terrain_stone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_STONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_SANDSTONE_SLAB_ITEM = registerItem(
      "terrain_sandstone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_SANDSTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_RED_SANDSTONE_SLAB_ITEM = registerItem(
      "terrain_red_sandstone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_RED_SANDSTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_ANDESITE_SLAB_ITEM = registerItem(
      "terrain_andesite_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_ANDESITE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_DIORITE_SLAB_ITEM = registerItem(
      "terrain_diorite_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_DIORITE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_GRANITE_SLAB_ITEM = registerItem(
      "terrain_granite_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_GRANITE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> SOUL_SAND_SLAB_ITEM = registerItem(
      "soul_sand_slab", props -> new BlockItem((Block)ModBlocksRegistry.SOUL_SAND_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> SOUL_SOIL_SLAB_ITEM = registerItem(
      "soul_soil_slab", props -> new BlockItem((Block)ModBlocksRegistry.SOUL_SOIL_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> NETHERRACK_SLAB_ITEM = registerItem(
      "netherrack_slab", props -> new BlockItem((Block)ModBlocksRegistry.NETHERRACK_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> WARPED_NYLIUM_SLAB_ITEM = registerItem(
      "warped_nylium_slab", props -> new BlockItem((Block)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CRIMSON_NYLIUM_SLAB_ITEM = registerItem(
      "crimson_nylium_slab", props -> new BlockItem((Block)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> BASALT_SLAB_ITEM = registerItem(
      "basalt_slab", props -> new BlockItem((Block)ModBlocksRegistry.BASALT_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_BLACKSTONE_SLAB_ITEM = registerItem(
      "terrain_blackstone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_BLACKSTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> ENDSTONE_SLAB_ITEM = registerItem(
      "endstone_slab", props -> new BlockItem((Block)ModBlocksRegistry.ENDSTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CALCITE_SLAB_ITEM = registerItem(
      "calcite_slab", props -> new BlockItem((Block)ModBlocksRegistry.CALCITE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> SMOOTH_BASALT_SLAB_ITEM = registerItem(
      "smooth_basalt_slab", props -> new BlockItem((Block)ModBlocksRegistry.SMOOTH_BASALT_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> LIGHT_BLUE_TERRACOTTA_SLAB_ITEM = registerItem(
      "light_blue_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.LIGHT_BLUE_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CYAN_TERRACOTTA_SLAB_ITEM = registerItem(
      "cyan_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.CYAN_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_COBBLESTONE_SLAB_ITEM = registerItem(
      "terrain_cobblestone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_COBBLESTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_MOSSY_COBBLESTONE_SLAB_ITEM = registerItem(
      "terrain_mossy_cobblestone_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_MOSSY_COBBLESTONE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_COBBLED_DEEPSLATE_SLAB_ITEM = registerItem(
      "terrain_cobbled_deepslate_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_COBBLED_DEEPSLATE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> ICE_SLAB_ITEM = registerItem("ice_slab", props -> new BlockItem((Block)ModBlocksRegistry.ICE_SLAB.get(), props));
   public static final RegistrySupplier<Item> ROOTED_DIRT_SLAB_ITEM = registerItem(
      "rooted_dirt_slab", props -> new BlockItem((Block)ModBlocksRegistry.ROOTED_DIRT_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> PACKED_MUD_SLAB_ITEM = registerItem(
      "packed_mud_slab", props -> new BlockItem((Block)ModBlocksRegistry.PACKED_MUD_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> BLUE_ICE_SLAB_ITEM = registerItem(
      "blue_ice_slab", props -> new BlockItem((Block)ModBlocksRegistry.BLUE_ICE_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> BLACK_TERRACOTTA_SLAB_ITEM = registerItem(
      "black_terracotta_slab", props -> new BlockItem((Block)ModBlocksRegistry.BLACK_TERRACOTTA_SLAB.get(), props)
   );
   public static final RegistrySupplier<Item> CUSTOM_PRISMARINE_SLAB_ITEM = registerItem(
      "terrain_prismarine_slab", props -> new BlockItem((Block)ModBlocksRegistry.CUSTOM_PRISMARINE_SLAB.get(), props)
   );

   private static <T extends Item> RegistrySupplier<T> registerItem(String name, Function<Properties, T> factory) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.parse("terrain_slabs:" + name));
      RegistrySupplier<T> item = ITEMS.register(name, () -> factory.apply(new Properties().setId(key)));
      CreativeTabRegistry.append(TERRAIN_SLABS_TAB, new RegistrySupplier[]{item});
      return item;
   }

   public static void registerModItems() {
      LOGGER.info("Registering Mod Blocks & Items for terrain_slabs");
      TABS.register();
      ITEMS.register();
   }
}
