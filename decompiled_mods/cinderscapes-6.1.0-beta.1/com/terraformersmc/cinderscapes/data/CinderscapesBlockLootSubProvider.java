package com.terraformersmc.cinderscapes.data;

import com.terraformersmc.cinderscapes.block.AshLayerBlock;
import com.terraformersmc.cinderscapes.block.BrambleBerryBushBlock;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import com.terraformersmc.cinderscapes.init.CinderscapesItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootContext.EntityTarget;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesBlockLootSubProvider extends FabricBlockLootSubProvider {
   protected CinderscapesBlockLootSubProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
   }

   public void generate() {
      RegistryLookup<Enchantment> enchantmentRegistry = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
      this.dropSelf(CinderscapesBlocks.ASH_BLOCK);
      this.dropSelf(CinderscapesBlocks.CHISELED_ROSE_QUARTZ_BLOCK);
      this.dropSelf(CinderscapesBlocks.CHISELED_SMOKY_QUARTZ_BLOCK);
      this.dropSelf(CinderscapesBlocks.CHISELED_SULFUR_QUARTZ_BLOCK);
      this.add(CinderscapesBlocks.CRYSTALLINE_QUARTZ, block -> this.createOreDrop(block, Items.QUARTZ));
      this.add(CinderscapesBlocks.CRYSTALLINE_ROSE_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.ROSE_QUARTZ));
      this.add(CinderscapesBlocks.CRYSTALLINE_SMOKY_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.SMOKY_QUARTZ));
      this.add(CinderscapesBlocks.CRYSTALLINE_SULFUR_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.SULFUR_QUARTZ));
      this.dropSelf(CinderscapesBlocks.CRYSTINIUM);
      this.add(CinderscapesBlocks.GHASTLY_ECTOPLASM, this::createShearsOnlyDrop);
      this.add(CinderscapesBlocks.PHOTOFERN, this::createShearsOnlyDrop);
      this.add(CinderscapesBlocks.POLYPITE_QUARTZ, block -> this.createOreDrop(block, Items.QUARTZ));
      this.add(CinderscapesBlocks.POLYPITE_ROSE_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.ROSE_QUARTZ));
      this.add(CinderscapesBlocks.POLYPITE_SMOKY_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.SMOKY_QUARTZ));
      this.add(CinderscapesBlocks.POLYPITE_SULFUR_QUARTZ, block -> this.createOreDrop(block, CinderscapesItems.SULFUR_QUARTZ));
      this.dropSelf(CinderscapesBlocks.PYRACINTH);
      this.dropSelf(CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
      this.dropSelf(CinderscapesBlocks.ROSE_QUARTZ_BRICKS);
      this.add(CinderscapesBlocks.ROSE_QUARTZ_ORE, block -> this.createOreDrop(block, CinderscapesItems.ROSE_QUARTZ));
      this.dropSelf(CinderscapesBlocks.ROSE_QUARTZ_PILLAR);
      this.add(CinderscapesBlocks.ROSE_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.ROSE_QUARTZ_STAIRS);
      this.add(CinderscapesBlocks.SCORCHED_SHRUB, this::createShearsOnlyDrop);
      this.add(CinderscapesBlocks.SCORCHED_SPROUTS, this::createShearsOnlyDrop);
      this.dropSelf(CinderscapesBlocks.SCORCHED_TENDRILS);
      this.dropSelf(CinderscapesBlocks.SMOKY_QUARTZ_BLOCK);
      this.dropSelf(CinderscapesBlocks.SMOKY_QUARTZ_BRICKS);
      this.add(CinderscapesBlocks.SMOKY_QUARTZ_ORE, block -> this.createOreDrop(block, CinderscapesItems.SMOKY_QUARTZ));
      this.dropSelf(CinderscapesBlocks.SMOKY_QUARTZ_PILLAR);
      this.add(CinderscapesBlocks.SMOKY_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SMOKY_QUARTZ_STAIRS);
      this.dropSelf(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ);
      this.add(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_STAIRS);
      this.dropSelf(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ);
      this.add(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_STAIRS);
      this.dropSelf(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ);
      this.add(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_STAIRS);
      this.dropSelf(CinderscapesBlocks.SULFUR_BLOCK);
      this.add(CinderscapesBlocks.SULFUR_ORE, block -> this.createOreDrop(block, CinderscapesItems.SULFUR));
      this.dropSelf(CinderscapesBlocks.SULFUR_QUARTZ_BLOCK);
      this.dropSelf(CinderscapesBlocks.SULFUR_QUARTZ_BRICKS);
      this.add(CinderscapesBlocks.SULFUR_QUARTZ_ORE, block -> this.createOreDrop(block, CinderscapesItems.SULFUR_QUARTZ));
      this.dropSelf(CinderscapesBlocks.SULFUR_QUARTZ_PILLAR);
      this.add(CinderscapesBlocks.SULFUR_QUARTZ_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SULFUR_QUARTZ_STAIRS);
      this.add(CinderscapesBlocks.TWILIGHT_FESCUES, this::createShearsOnlyDrop);
      this.dropSelf(CinderscapesBlocks.TWILIGHT_TENDRILS);
      this.dropSelf(CinderscapesBlocks.TWILIGHT_VINE_BLOCK);
      this.dropSelf(CinderscapesBlocks.UMBRAL_FLESH_BLOCK);
      this.otherWhenSilkTouch(CinderscapesBlocks.UMBRAL_NYLIUM, Blocks.NETHERRACK);
      this.add(CinderscapesBlocks.UMBRAL_NYLIUM, block -> this.createSingleItemTableWithSilkTouch(block, Items.NETHERRACK));
      this.dropSelf(CinderscapesBlocks.UMBRAL_WART_BLOCK);
      this.dropSelf(CinderscapesBlocks.SCORCHED_BUTTON);
      this.add(CinderscapesBlocks.SCORCHED_DOOR, this::createDoorTable);
      this.dropSelf(CinderscapesBlocks.SCORCHED_FENCE);
      this.dropSelf(CinderscapesBlocks.SCORCHED_FENCE_GATE);
      this.dropSelf(CinderscapesBlocks.SCORCHED_HANGING_SIGN);
      this.dropSelf(CinderscapesBlocks.SCORCHED_HYPHAE);
      this.dropSelf(CinderscapesBlocks.SCORCHED_PLANKS);
      this.dropSelf(CinderscapesBlocks.SCORCHED_PRESSURE_PLATE);
      this.dropSelf(CinderscapesBlocks.SCORCHED_SHELF);
      this.dropSelf(CinderscapesBlocks.SCORCHED_SIGN);
      this.add(CinderscapesBlocks.SCORCHED_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.SCORCHED_STAIRS);
      this.dropSelf(CinderscapesBlocks.SCORCHED_STEM);
      this.dropSelf(CinderscapesBlocks.SCORCHED_TRAPDOOR);
      this.dropSelf(CinderscapesBlocks.SCORCHED_WALL_HANGING_SIGN);
      this.dropSelf(CinderscapesBlocks.SCORCHED_WALL_SIGN);
      this.dropSelf(CinderscapesBlocks.STRIPPED_SCORCHED_STEM);
      this.dropSelf(CinderscapesBlocks.STRIPPED_SCORCHED_HYPHAE);
      this.dropSelf(CinderscapesBlocks.UMBRAL_BUTTON);
      this.add(CinderscapesBlocks.UMBRAL_DOOR, this::createDoorTable);
      this.dropSelf(CinderscapesBlocks.UMBRAL_FENCE);
      this.dropSelf(CinderscapesBlocks.UMBRAL_FENCE_GATE);
      this.dropSelf(CinderscapesBlocks.UMBRAL_FUNGUS);
      this.dropSelf(CinderscapesBlocks.UMBRAL_HANGING_SIGN);
      this.dropSelf(CinderscapesBlocks.UMBRAL_HYPHAE);
      this.dropSelf(CinderscapesBlocks.UMBRAL_PLANKS);
      this.dropSelf(CinderscapesBlocks.UMBRAL_PRESSURE_PLATE);
      this.dropSelf(CinderscapesBlocks.UMBRAL_SHELF);
      this.dropSelf(CinderscapesBlocks.UMBRAL_SIGN);
      this.add(CinderscapesBlocks.UMBRAL_SLAB, this::createSlabItemTable);
      this.dropSelf(CinderscapesBlocks.UMBRAL_STAIRS);
      this.dropSelf(CinderscapesBlocks.UMBRAL_STEM);
      this.dropSelf(CinderscapesBlocks.UMBRAL_TRAPDOOR);
      this.dropSelf(CinderscapesBlocks.UMBRAL_WALL_HANGING_SIGN);
      this.dropSelf(CinderscapesBlocks.UMBRAL_WALL_SIGN);
      this.dropSelf(CinderscapesBlocks.STRIPPED_UMBRAL_STEM);
      this.dropSelf(CinderscapesBlocks.STRIPPED_UMBRAL_HYPHAE);
      this.dropPottedContents(CinderscapesBlocks.POTTED_CRYSTINIUM);
      this.dropPottedContents(CinderscapesBlocks.POTTED_LUMINOUS_POD);
      this.dropPottedContents(CinderscapesBlocks.POTTED_PHOTOFERN);
      this.dropPottedContents(CinderscapesBlocks.POTTED_POLYPITE_QUARTZ);
      this.dropPottedContents(CinderscapesBlocks.POTTED_POLYPITE_ROSE_QUARTZ);
      this.dropPottedContents(CinderscapesBlocks.POTTED_POLYPITE_SMOKY_QUARTZ);
      this.dropPottedContents(CinderscapesBlocks.POTTED_POLYPITE_SULFUR_QUARTZ);
      this.dropPottedContents(CinderscapesBlocks.POTTED_PYRACINTH);
      this.dropPottedContents(CinderscapesBlocks.POTTED_SCORCHED_SHRUB);
      this.dropPottedContents(CinderscapesBlocks.POTTED_SCORCHED_TENDRILS);
      this.dropPottedContents(CinderscapesBlocks.POTTED_TWILIGHT_TENDRILS);
      this.dropPottedContents(CinderscapesBlocks.POTTED_UMBRAL_FUNGUS);
      this.add(CinderscapesBlocks.LUMINOUS_POD, block -> this.createShearsOnlyDrop(block).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))));
      this.add(
         CinderscapesBlocks.TALL_PHOTOFERN,
         this.createShearsOnlyDrop(CinderscapesBlocks.PHOTOFERN).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F)))
      );
      this.add(
         CinderscapesBlocks.BRAMBLE_BERRY_BUSH,
         block -> (Builder)this.applyExplosionDecay(
            block,
            LootTable.lootTable()
               .withPool(
                  LootPool.lootPool()
                     .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(CinderscapesBlocks.BRAMBLE_BERRY_BUSH)
                           .setProperties(
                              net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties().hasProperty(BrambleBerryBushBlock.AGE, 3)
                           )
                     )
                     .add(LootItem.lootTableItem(CinderscapesItems.BRAMBLE_BERRIES))
                     .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F)))
                     .apply(ApplyBonusCount.addUniformBonusCount(enchantmentRegistry.getOrThrow(Enchantments.FORTUNE)))
               )
               .withPool(
                  LootPool.lootPool()
                     .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(CinderscapesBlocks.BRAMBLE_BERRY_BUSH)
                           .setProperties(
                              net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties().hasProperty(BrambleBerryBushBlock.AGE, 2)
                           )
                     )
                     .add(LootItem.lootTableItem(CinderscapesItems.BRAMBLE_BERRIES))
                     .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                     .apply(ApplyBonusCount.addUniformBonusCount(enchantmentRegistry.getOrThrow(Enchantments.FORTUNE)))
               )
         )
      );
      this.add(
         CinderscapesBlocks.ASH,
         block -> LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .when(LootItemEntityPropertyCondition.entityPresent(EntityTarget.THIS))
                  .add(
                     AlternativesEntry.alternatives(
                        new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder[]{
                           AlternativesEntry.alternatives(
                                 AshLayerBlock.LAYERS.getPossibleValues(),
                                 layers -> ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(
                                          CinderscapesItems.ASH_PILE
                                       )
                                       .when(
                                          LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                             .setProperties(
                                                net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                                   .hasProperty(AshLayerBlock.LAYERS, layers)
                                             )
                                       ))
                                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(layers.intValue())))
                              )
                              .when(this.doesNotHaveSilkTouch()),
                           AlternativesEntry.alternatives(
                              AshLayerBlock.LAYERS.getPossibleValues(),
                              layers -> layers == 8
                                 ? LootItem.lootTableItem(CinderscapesBlocks.ASH_BLOCK)
                                 : ((net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)LootItem.lootTableItem(
                                          CinderscapesBlocks.ASH
                                       )
                                       .when(
                                          LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                             .setProperties(
                                                net.minecraft.advancements.predicates.StatePropertiesPredicate.Builder.properties()
                                                   .hasProperty(AshLayerBlock.LAYERS, layers)
                                             )
                                       ))
                                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(layers.intValue())))
                           )
                        }
                     )
                  )
            )
      );
   }

   public String getName() {
      return "Cinderscapes Block Loot Tables";
   }
}
