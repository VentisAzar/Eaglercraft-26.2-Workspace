package net.countered.datagen;

import java.util.concurrent.CompletableFuture;
import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class ModLootTableProvider extends FabricBlockLootSubProvider {
   public ModLootTableProvider(FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture) {
      super(packOutput, registriesFuture);
   }

   public void generate() {
      RegistryLookup<Enchantment> enchantmentRegistryLookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
      this.add((Block)ModBlocksRegistry.DIRT_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.MUD_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.MUD));
      this.add((Block)ModBlocksRegistry.COARSE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.COARSE_DIRT));
      this.add((Block)ModBlocksRegistry.DEEPSLATE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.COBBLED_DEEPSLATE));
      this.add((Block)ModBlocksRegistry.MOSS_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.MOSS_BLOCK));
      this.add((Block)ModBlocksRegistry.CALCITE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.CALCITE));
      this.add((Block)ModBlocksRegistry.SMOOTH_BASALT_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.SMOOTH_BASALT));
      this.add((Block)ModBlocksRegistry.LIGHT_BLUE_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.lightBlue()));
      this.add((Block)ModBlocksRegistry.CYAN_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.cyan()));
      this.add((Block)ModBlocksRegistry.ICE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.ICE));
      this.add((Block)ModBlocksRegistry.ROOTED_DIRT_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.ROOTED_DIRT));
      this.add((Block)ModBlocksRegistry.PACKED_MUD_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.PACKED_MUD));
      this.add((Block)ModBlocksRegistry.BLUE_ICE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.BLUE_ICE));
      this.add((Block)ModBlocksRegistry.BLACK_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.black()));
      this.add((Block)ModBlocksRegistry.CUSTOM_PRISMARINE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.PRISMARINE));
      this.add((Block)ModBlocksRegistry.SAND_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.SAND));
      this.add((Block)ModBlocksRegistry.RED_SAND_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.RED_SAND));
      this.add((Block)ModBlocksRegistry.TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.TERRACOTTA));
      this.add((Block)ModBlocksRegistry.RED_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.red()));
      this.add((Block)ModBlocksRegistry.ORANGE_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.orange()));
      this.add((Block)ModBlocksRegistry.LIGHT_GRAY_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.lightGray()));
      this.add((Block)ModBlocksRegistry.WHITE_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.white()));
      this.add((Block)ModBlocksRegistry.BROWN_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.brown()));
      this.add((Block)ModBlocksRegistry.YELLOW_TERRACOTTA_SLAB.get(), block -> this.silkSlabDrops(block, (Block)Blocks.DYED_TERRACOTTA.yellow()));
      this.add((Block)ModBlocksRegistry.CUSTOM_STONE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.STONE_SLAB, Blocks.COBBLESTONE));
      this.add((Block)ModBlocksRegistry.CUSTOM_ANDESITE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.ANDESITE_SLAB, Blocks.ANDESITE));
      this.add((Block)ModBlocksRegistry.CUSTOM_DIORITE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.DIORITE_SLAB, Blocks.DIORITE));
      this.add((Block)ModBlocksRegistry.CUSTOM_GRANITE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.GRANITE_SLAB, Blocks.GRANITE));
      this.add((Block)ModBlocksRegistry.CUSTOM_SANDSTONE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.SANDSTONE_SLAB, Blocks.SANDSTONE));
      this.add((Block)ModBlocksRegistry.CUSTOM_RED_SANDSTONE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE));
      this.add((Block)ModBlocksRegistry.CUSTOM_COBBLESTONE_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.COBBLESTONE_SLAB, Blocks.COBBLESTONE));
      this.add(
         (Block)ModBlocksRegistry.CUSTOM_MOSSY_COBBLESTONE_SLAB.get(),
         block -> this.silkDropsVanilla(block, Blocks.MOSSY_COBBLESTONE_SLAB, Blocks.MOSSY_COBBLESTONE)
      );
      this.add(
         (Block)ModBlocksRegistry.CUSTOM_COBBLED_DEEPSLATE_SLAB.get(),
         block -> this.silkDropsVanilla(block, Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.COBBLED_DEEPSLATE)
      );
      this.add((Block)ModBlocksRegistry.CUSTOM_TUFF_SLAB.get(), block -> this.silkDropsVanilla(block, Blocks.TUFF_SLAB, Blocks.TUFF));
      this.add((Block)ModBlocksRegistry.MYCELIUM_SLAB.get(), block -> this.silkDropsOther(block, (Block)ModBlocksRegistry.DIRT_SLAB.get(), Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.PODZOL_SLAB.get(), block -> this.silkDropsOther(block, (Block)ModBlocksRegistry.DIRT_SLAB.get(), Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.GRASS_SLAB.get(), block -> this.silkDropsOther(block, (Block)ModBlocksRegistry.DIRT_SLAB.get(), Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.PATH_SLAB.get(), block -> this.silkDropsOther(block, (Block)ModBlocksRegistry.DIRT_SLAB.get(), Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.FARMLAND_SLAB.get(), block -> this.silkDropsOther(block, (Block)ModBlocksRegistry.DIRT_SLAB.get(), Blocks.DIRT));
      this.add((Block)ModBlocksRegistry.SOUL_SAND_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.SOUL_SAND));
      this.add((Block)ModBlocksRegistry.SOUL_SOIL_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.SOUL_SOIL));
      this.add((Block)ModBlocksRegistry.NETHERRACK_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.NETHERRACK));
      this.add((Block)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.NETHERRACK));
      this.add((Block)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.NETHERRACK));
      this.add((Block)ModBlocksRegistry.BASALT_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.BASALT));
      this.add((Block)ModBlocksRegistry.CUSTOM_BLACKSTONE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.BLACKSTONE));
      this.add((Block)ModBlocksRegistry.ENDSTONE_SLAB.get(), block -> this.silkSlabDrops(block, Blocks.END_STONE));
      this.add((Block)ModBlocksRegistry.PACKED_ICE_SLAB.get(), this::onlySilkSlabDrops);
      this.add((Block)ModBlocksRegistry.SNOW_SLAB.get(), block -> this.silkSlabDropsParts(block, Items.SNOWBALL));
      this.add((Block)ModBlocksRegistry.CLAY_SLAB.get(), block -> this.silkSlabDropsParts(block, Items.CLAY_BALL));
      this.add((Block)ModBlocksRegistry.GRAVEL_SLAB.get(), block -> this.gravelSlabDrops(block, Blocks.GRAVEL, Items.FLINT, enchantmentRegistryLookup));
   }

   private Builder gravelSlabDrops(Block slab, Block gravelDrop, Item flintDrop, RegistryLookup<Enchantment> enc) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(slab)
                              .when(this.hasSilkTouch()))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           ),
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(
                                    flintDrop
                                 )
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(CustomSlab.GENERATED, true)
                                       )
                                 ))
                              .when(
                                 BonusLevelTableCondition.bonusLevelFlatChance(
                                    enc.getOrThrow(Enchantments.FORTUNE), new float[]{0.1F, 0.14285715F, 0.25F, 1.0F}
                                 )
                              ))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           ),
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(gravelDrop)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                    .setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(CustomSlab.GENERATED, true)
                                    )
                              ))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           )
                     }
                  )
               )
         );
   }

   public Builder silkSlabDrops(Block artificial, Block natural) {
      return this.getBuilder(artificial, artificial, natural);
   }

   public Builder silkDropsVanilla(Block originalSlab, Block artificial, Block natural) {
      return this.getBuilder(originalSlab, artificial, natural);
   }

   private Builder getBuilder(Block originalSlab, Block artificial, Block natural) {
      return this.getBuilder(artificial, artificial, natural, LootItemBlockStatePropertyCondition.hasBlockStateProperties(originalSlab));
   }

   private Builder silkDropsOther(Block originalSlab, Block artificial, Block natural) {
      return this.getBuilder(originalSlab, artificial, natural, LootItemBlockStatePropertyCondition.hasBlockStateProperties(originalSlab));
   }

   private Builder getBuilder(
      Block originalSlab,
      Block artificial,
      Block natural,
      net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition.Builder builder
   ) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(originalSlab)
                              .when(this.hasSilkTouch()))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    builder.setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                 )
                           ),
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(natural)
                              .when(
                                 builder.setProperties(
                                    net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties().hasProperty(CustomSlab.GENERATED, true)
                                 )
                              ))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    builder.setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                 )
                           ),
                        LootItem.lootTableItem(artificial)
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    builder.setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                    )
                                 )
                           )
                     }
                  )
               )
         );
   }

   public Builder silkSlabDropsParts(Block slab, Item drop) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(slab)
                              .when(this.hasSilkTouch()))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           ),
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(drop)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                    .setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(CustomSlab.GENERATED, true)
                                    )
                              ))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(8.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           )
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.BOTTOM)
                                       )
                                 )
                           )
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.TOP)
                                       )
                                 )
                           ),
                        LootItem.lootTableItem(slab)
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           )
                     }
                  )
               )
         );
   }

   public Builder onlySilkSlabDrops(Block slab) {
      return LootTable.lootTable()
         .withPool(
            LootPool.lootPool()
               .setRolls(ConstantValue.exactly(1.0F))
               .add(
                  AlternativesEntry.alternatives(
                     new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(slab)
                              .when(this.hasSilkTouch()))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           ),
                        ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(slab)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                    .setProperties(
                                       net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                          .hasProperty(CustomSlab.GENERATED, false)
                                    )
                              ))
                           .apply(
                              SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                 .when(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(slab)
                                       .setProperties(
                                          net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                             .hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                                       )
                                 )
                           )
                     }
                  )
               )
         );
   }
}
