package net.countered.datagen;

import java.util.Map;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ModModelProvider extends FabricModelProvider {
   private static final Map<Block, Block> cubedSlabs = Map.ofEntries(
      Map.entry(Blocks.STONE, (Block)ModBlocksRegistry.CUSTOM_STONE_SLAB.get()),
      Map.entry(Blocks.TUFF, (Block)ModBlocksRegistry.CUSTOM_TUFF_SLAB.get()),
      Map.entry(Blocks.ANDESITE, (Block)ModBlocksRegistry.CUSTOM_ANDESITE_SLAB.get()),
      Map.entry(Blocks.DIORITE, (Block)ModBlocksRegistry.CUSTOM_DIORITE_SLAB.get()),
      Map.entry(Blocks.GRANITE, (Block)ModBlocksRegistry.CUSTOM_GRANITE_SLAB.get()),
      Map.entry(Blocks.GRAVEL, (Block)ModBlocksRegistry.GRAVEL_SLAB.get()),
      Map.entry(Blocks.SAND, (Block)ModBlocksRegistry.SAND_SLAB.get()),
      Map.entry(Blocks.RED_SAND, (Block)ModBlocksRegistry.RED_SAND_SLAB.get()),
      Map.entry(Blocks.DIRT, (Block)ModBlocksRegistry.DIRT_SLAB.get()),
      Map.entry(Blocks.MUD, (Block)ModBlocksRegistry.MUD_SLAB.get()),
      Map.entry(Blocks.COARSE_DIRT, (Block)ModBlocksRegistry.COARSE_SLAB.get()),
      Map.entry(Blocks.PACKED_ICE, (Block)ModBlocksRegistry.PACKED_ICE_SLAB.get()),
      Map.entry(Blocks.CLAY, (Block)ModBlocksRegistry.CLAY_SLAB.get()),
      Map.entry(Blocks.MOSS_BLOCK, (Block)ModBlocksRegistry.MOSS_SLAB.get()),
      Map.entry(Blocks.CALCITE, (Block)ModBlocksRegistry.CALCITE_SLAB.get()),
      Map.entry(Blocks.SMOOTH_BASALT, (Block)ModBlocksRegistry.SMOOTH_BASALT_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.lightBlue(), (Block)ModBlocksRegistry.LIGHT_BLUE_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.cyan(), (Block)ModBlocksRegistry.CYAN_TERRACOTTA_SLAB.get()),
      Map.entry(Blocks.COBBLESTONE, (Block)ModBlocksRegistry.CUSTOM_COBBLESTONE_SLAB.get()),
      Map.entry(Blocks.MOSSY_COBBLESTONE, (Block)ModBlocksRegistry.CUSTOM_MOSSY_COBBLESTONE_SLAB.get()),
      Map.entry(Blocks.COBBLED_DEEPSLATE, (Block)ModBlocksRegistry.CUSTOM_COBBLED_DEEPSLATE_SLAB.get()),
      Map.entry(Blocks.ICE, (Block)ModBlocksRegistry.ICE_SLAB.get()),
      Map.entry(Blocks.ROOTED_DIRT, (Block)ModBlocksRegistry.ROOTED_DIRT_SLAB.get()),
      Map.entry(Blocks.PACKED_MUD, (Block)ModBlocksRegistry.PACKED_MUD_SLAB.get()),
      Map.entry(Blocks.BLUE_ICE, (Block)ModBlocksRegistry.BLUE_ICE_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.black(), (Block)ModBlocksRegistry.BLACK_TERRACOTTA_SLAB.get()),
      Map.entry(Blocks.PRISMARINE, (Block)ModBlocksRegistry.CUSTOM_PRISMARINE_SLAB.get()),
      Map.entry(Blocks.TERRACOTTA, (Block)ModBlocksRegistry.TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.red(), (Block)ModBlocksRegistry.RED_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.orange(), (Block)ModBlocksRegistry.ORANGE_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.lightGray(), (Block)ModBlocksRegistry.LIGHT_GRAY_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.white(), (Block)ModBlocksRegistry.WHITE_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.brown(), (Block)ModBlocksRegistry.BROWN_TERRACOTTA_SLAB.get()),
      Map.entry((Block)Blocks.DYED_TERRACOTTA.yellow(), (Block)ModBlocksRegistry.YELLOW_TERRACOTTA_SLAB.get()),
      Map.entry(Blocks.SOUL_SAND, (Block)ModBlocksRegistry.SOUL_SAND_SLAB.get()),
      Map.entry(Blocks.SOUL_SOIL, (Block)ModBlocksRegistry.SOUL_SOIL_SLAB.get()),
      Map.entry(Blocks.NETHERRACK, (Block)ModBlocksRegistry.NETHERRACK_SLAB.get()),
      Map.entry(Blocks.BLACKSTONE, (Block)ModBlocksRegistry.CUSTOM_BLACKSTONE_SLAB.get()),
      Map.entry(Blocks.END_STONE, (Block)ModBlocksRegistry.ENDSTONE_SLAB.get())
   );

   public ModModelProvider(FabricPackOutput output) {
      super(output);
   }

   public void generateBlockStateModels(BlockModelGenerators generators) {
      cubedSlabs.forEach((base, slab) -> this.createSimpleSlab(generators, base, slab));
   }

   private void createSimpleSlab(BlockModelGenerators generator, Block base, Block slab) {
      TextureMapping textureMapping = TextureMapping.cube(base);
      Identifier bottomId = ModelTemplates.SLAB_BOTTOM.create(slab, textureMapping, generator.modelOutput);
      Identifier topId = ModelTemplates.SLAB_TOP.create(slab, textureMapping, generator.modelOutput);
      Identifier fullBlockId = ModelLocationUtils.getModelLocation(base);
      this.registerSlabBlockState(generator, slab, bottomId, topId, fullBlockId);
      generator.registerSimpleItemModel(slab, bottomId);
   }

   private void registerSlabBlockState(BlockModelGenerators generator, Block slab, Identifier bottom, Identifier top, Identifier doubleBlock) {
      generator.blockStateOutput
         .accept(
            BlockModelGenerators.createSlab(
               slab, BlockModelGenerators.plainVariant(bottom), BlockModelGenerators.plainVariant(top), BlockModelGenerators.plainVariant(doubleBlock)
            )
         );
   }

   public void generateItemModels(ItemModelGenerators itemModelGenerator) {
   }
}
