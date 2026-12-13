package com.terraformersmc.cinderscapes.init.helpers;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesRegistry {
   private CinderscapesRegistry() {
   }

   public static <S extends SignBlock> S registerSignBlock(String name, Function<Properties, S> factory, Properties properties) {
      S block = (S)register(name, factory, properties);
      if (!(block instanceof StandingSignBlock) && !(block instanceof WallSignBlock)) {
         if (!(block instanceof CeilingHangingSignBlock) && !(block instanceof WallHangingSignBlock)) {
            throw new IllegalArgumentException("This method only accepts vanilla sign blocks and descendants!");
         }

         BlockEntityTypes.HANGING_SIGN.addValidBlock(block);
      } else {
         BlockEntityTypes.SIGN.addValidBlock(block);
      }

      return block;
   }

   public static <B extends Block> B register(String name, Function<Properties, B> factory, Properties properties) {
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("cinderscapes", name));
      B block = (B)factory.apply(properties.setId(key));
      return (B)Registry.register(BuiltInRegistries.BLOCK, key, block);
   }

   public static BlockItem registerBlockItem(String name, Block block) {
      return register(name, properties -> new BlockItem(block, properties), new net.minecraft.world.item.Item.Properties().useBlockDescriptionPrefix());
   }

   public static <I extends Item> I register(
      String name, Function<net.minecraft.world.item.Item.Properties, I> factory, net.minecraft.world.item.Item.Properties properties
   ) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("cinderscapes", name));
      I item = (I)factory.apply(properties.setId(key));
      if (item instanceof BlockItem blockItem) {
         blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
      }

      return (I)Registry.register(BuiltInRegistries.ITEM, key, item);
   }

   public static <T extends Feature<FC>, FC extends FeatureConfiguration> T register(String name, T feature) {
      return (T)Registry.register(BuiltInRegistries.FEATURE, Identifier.fromNamespaceAndPath("cinderscapes", name), feature);
   }

   public static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
      BootstrapContext<ConfiguredFeature<?, ?>> registerable, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC config
   ) {
      FeatureUtils.register(registerable, key, feature, config);
   }

   public static void register(
      BootstrapContext<PlacedFeature> registerable,
      ResourceKey<PlacedFeature> key,
      ResourceKey<ConfiguredFeature<?, ?>> feature,
      PlacementModifier... placementModifiers
   ) {
      register(registerable, key, feature, List.of(placementModifiers));
   }

   public static void register(
      BootstrapContext<PlacedFeature> registerable,
      ResourceKey<PlacedFeature> key,
      ResourceKey<ConfiguredFeature<?, ?>> feature,
      List<PlacementModifier> placementModifiers
   ) {
      PlacementUtils.register(registerable, key, registerable.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(feature), placementModifiers);
   }
}
