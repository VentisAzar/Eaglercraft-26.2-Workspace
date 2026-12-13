package net.countered.terrainslabs.registries;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.function.Function;
import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.block.customslabs.GravityAffectedSlab;
import net.countered.terrainslabs.block.customslabs.netherslabs.NetherrackSlab;
import net.countered.terrainslabs.block.customslabs.netherslabs.NyliumSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.FarmlandSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.MudSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.PathSlab;
import net.countered.terrainslabs.block.customslabs.nonfullslabs.SoulSandSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.GrassSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.MyceliumSlab;
import net.countered.terrainslabs.block.customslabs.soilslabs.SoilSlab;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModBlocksRegistry {
   private static final Logger LOGGER = LoggerFactory.getLogger("terrain_slabs");
   private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create("terrain_slabs", Registries.BLOCK);
   public static final RegistrySupplier<Block> DIRT_SLAB = registerBlock("dirt_slab", Properties.ofFullCopy(Blocks.DIRT), CustomSlab::new);
   public static final RegistrySupplier<Block> MUD_SLAB = registerBlock("mud_slab", Properties.ofFullCopy(Blocks.MUD).noOcclusion(), MudSlab::new);
   public static final RegistrySupplier<Block> FARMLAND_SLAB = registerBlock("farmland_slab", Properties.ofFullCopy(Blocks.FARMLAND), FarmlandSlab::new);
   public static final RegistrySupplier<Block> COARSE_SLAB = registerBlock("coarse_slab", Properties.ofFullCopy(Blocks.COARSE_DIRT), CustomSlab::new);
   public static final RegistrySupplier<Block> SNOW_SLAB = registerBlock("snow_slab", Properties.ofFullCopy(Blocks.SNOW_BLOCK), CustomSlab::new);
   public static final RegistrySupplier<Block> PACKED_ICE_SLAB = registerBlock("packed_ice_slab", Properties.ofFullCopy(Blocks.PACKED_ICE), CustomSlab::new);
   public static final RegistrySupplier<Block> DEEPSLATE_SLAB = registerBlock("deepslate_slab", Properties.ofFullCopy(Blocks.DEEPSLATE), CustomSlab::new);
   public static final RegistrySupplier<Block> CLAY_SLAB = registerBlock("clay_slab", Properties.ofFullCopy(Blocks.CLAY), CustomSlab::new);
   public static final RegistrySupplier<Block> MOSS_SLAB = registerBlock("moss_slab", Properties.ofFullCopy(Blocks.MOSS_BLOCK), CustomSlab::new);
   public static final RegistrySupplier<Block> CUSTOM_TUFF_SLAB = registerBlock("terrain_tuff_slab", Properties.ofFullCopy(Blocks.TUFF), CustomSlab::new);
   public static final RegistrySupplier<Block> GRASS_SLAB = registerBlock("grass_slab", Properties.ofFullCopy(Blocks.GRASS_BLOCK), GrassSlab::new);
   public static final RegistrySupplier<Block> MYCELIUM_SLAB = registerBlock("mycelium_slab", Properties.ofFullCopy(Blocks.MYCELIUM), MyceliumSlab::new);
   public static final RegistrySupplier<Block> PODZOL_SLAB = registerBlock("podzol_slab", Properties.ofFullCopy(Blocks.PODZOL), SoilSlab::new);
   public static final RegistrySupplier<Block> PATH_SLAB = registerBlock("path_slab", Properties.ofFullCopy(Blocks.DIRT_PATH).noOcclusion(), PathSlab::new);
   public static final RegistrySupplier<Block> GRAVEL_SLAB = registerBlock("gravel_slab", Properties.ofFullCopy(Blocks.GRAVEL), GravityAffectedSlab::new);
   public static final RegistrySupplier<Block> SAND_SLAB = registerBlock("sand_slab", Properties.ofFullCopy(Blocks.SAND), GravityAffectedSlab::new);
   public static final RegistrySupplier<Block> RED_SAND_SLAB = registerBlock("red_sand_slab", Properties.ofFullCopy(Blocks.RED_SAND), GravityAffectedSlab::new);
   public static final RegistrySupplier<Block> TERRACOTTA_SLAB = registerBlock("terracotta_slab", Properties.ofFullCopy(Blocks.TERRACOTTA), CustomSlab::new);
   public static final RegistrySupplier<Block> RED_TERRACOTTA_SLAB = registerBlock(
      "red_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.red()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> ORANGE_TERRACOTTA_SLAB = registerBlock(
      "orange_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.orange()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> LIGHT_GRAY_TERRACOTTA_SLAB = registerBlock(
      "light_gray_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.lightGray()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> WHITE_TERRACOTTA_SLAB = registerBlock(
      "white_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.white()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> BROWN_TERRACOTTA_SLAB = registerBlock(
      "brown_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.brown()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> YELLOW_TERRACOTTA_SLAB = registerBlock(
      "yellow_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.yellow()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_STONE_SLAB = registerBlock(
      "terrain_stone_slab", Properties.ofFullCopy(Blocks.STONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_SANDSTONE_SLAB = registerBlock(
      "terrain_sandstone_slab", Properties.ofFullCopy(Blocks.SANDSTONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_RED_SANDSTONE_SLAB = registerBlock(
      "terrain_red_sandstone_slab", Properties.ofFullCopy(Blocks.RED_SANDSTONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_ANDESITE_SLAB = registerBlock(
      "terrain_andesite_slab", Properties.ofFullCopy(Blocks.ANDESITE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_DIORITE_SLAB = registerBlock(
      "terrain_diorite_slab", Properties.ofFullCopy(Blocks.DIORITE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_GRANITE_SLAB = registerBlock(
      "terrain_granite_slab", Properties.ofFullCopy(Blocks.GRANITE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> SOUL_SAND_SLAB = registerBlock(
      "soul_sand_slab", Properties.ofFullCopy(Blocks.SOUL_SAND).noOcclusion(), SoulSandSlab::new
   );
   public static final RegistrySupplier<Block> SOUL_SOIL_SLAB = registerBlock("soul_soil_slab", Properties.ofFullCopy(Blocks.SOUL_SOIL), CustomSlab::new);
   public static final RegistrySupplier<Block> NETHERRACK_SLAB = registerBlock("netherrack_slab", Properties.ofFullCopy(Blocks.NETHERRACK), NetherrackSlab::new);
   public static final RegistrySupplier<Block> WARPED_NYLIUM_SLAB = registerBlock(
      "warped_nylium_slab", Properties.ofFullCopy(Blocks.WARPED_NYLIUM), NyliumSlab::new
   );
   public static final RegistrySupplier<Block> CRIMSON_NYLIUM_SLAB = registerBlock(
      "crimson_nylium_slab", Properties.ofFullCopy(Blocks.CRIMSON_NYLIUM), NyliumSlab::new
   );
   public static final RegistrySupplier<Block> BASALT_SLAB = registerBlock("basalt_slab", Properties.ofFullCopy(Blocks.BASALT), CustomSlab::new);
   public static final RegistrySupplier<Block> CUSTOM_BLACKSTONE_SLAB = registerBlock(
      "terrain_blackstone_slab", Properties.ofFullCopy(Blocks.BLACKSTONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> ENDSTONE_SLAB = registerBlock("endstone_slab", Properties.ofFullCopy(Blocks.END_STONE), CustomSlab::new);
   public static final RegistrySupplier<Block> CALCITE_SLAB = registerBlock("calcite_slab", Properties.ofFullCopy(Blocks.CALCITE), CustomSlab::new);
   public static final RegistrySupplier<Block> SMOOTH_BASALT_SLAB = registerBlock(
      "smooth_basalt_slab", Properties.ofFullCopy(Blocks.SMOOTH_BASALT), CustomSlab::new
   );
   public static final RegistrySupplier<Block> LIGHT_BLUE_TERRACOTTA_SLAB = registerBlock(
      "light_blue_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.lightBlue()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CYAN_TERRACOTTA_SLAB = registerBlock(
      "cyan_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.cyan()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_COBBLESTONE_SLAB = registerBlock(
      "terrain_cobblestone_slab", Properties.ofFullCopy(Blocks.COBBLESTONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_MOSSY_COBBLESTONE_SLAB = registerBlock(
      "terrain_mossy_cobblestone_slab", Properties.ofFullCopy(Blocks.MOSSY_COBBLESTONE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_COBBLED_DEEPSLATE_SLAB = registerBlock(
      "terrain_cobbled_deepslate_slab", Properties.ofFullCopy(Blocks.COBBLED_DEEPSLATE_SLAB), CustomSlab::new
   );
   public static final RegistrySupplier<Block> ICE_SLAB = registerBlock("ice_slab", Properties.ofFullCopy(Blocks.ICE), CustomSlab::new);
   public static final RegistrySupplier<Block> ROOTED_DIRT_SLAB = registerBlock("rooted_dirt_slab", Properties.ofFullCopy(Blocks.ROOTED_DIRT), CustomSlab::new);
   public static final RegistrySupplier<Block> PACKED_MUD_SLAB = registerBlock("packed_mud_slab", Properties.ofFullCopy(Blocks.PACKED_MUD), CustomSlab::new);
   public static final RegistrySupplier<Block> BLUE_ICE_SLAB = registerBlock("blue_ice_slab", Properties.ofFullCopy(Blocks.BLUE_ICE), CustomSlab::new);
   public static final RegistrySupplier<Block> BLACK_TERRACOTTA_SLAB = registerBlock(
      "black_terracotta_slab", Properties.ofFullCopy((BlockBehaviour)Blocks.DYED_TERRACOTTA.black()), CustomSlab::new
   );
   public static final RegistrySupplier<Block> CUSTOM_PRISMARINE_SLAB = registerBlock(
      "terrain_prismarine_slab", Properties.ofFullCopy(Blocks.PRISMARINE_SLAB), CustomSlab::new
   );

   private static <T extends Block> RegistrySupplier<T> registerBlock(String name, Properties props, Function<Properties, T> factory) {
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.parse("terrain_slabs:" + name));
      return BLOCKS.register(name, () -> factory.apply(props.setId(key)));
   }

   public static void registerModBlocks() {
      LOGGER.info("Registering Mod Blocks & Items for terrain_slabs");
      BLOCKS.register();
   }
}
