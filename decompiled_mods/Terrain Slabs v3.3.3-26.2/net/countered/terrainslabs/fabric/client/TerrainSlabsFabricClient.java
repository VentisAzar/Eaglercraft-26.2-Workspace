package net.countered.terrainslabs.fabric.client;

import java.util.List;
import net.countered.terrainslabs.fabric.model.SlabOffsetModel;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.countered.terrainslabs.util.OnTopHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier.AfterBakeBlock;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public final class TerrainSlabsFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      this.registerBlockColorProviders();
      this.registerBuiltinResourcePacks();
      this.registerOffsetModel();
   }

   private void registerBlockColorProviders() {
      BlockColorRegistry.register(List.of(BlockTintSources.grass()), new Block[]{(Block)ModBlocksRegistry.GRASS_SLAB.get()});
   }

   private void registerBuiltinResourcePacks() {
      ModContainer mod = (ModContainer)FabricLoader.getInstance().getModContainer("terrain_slabs").orElseThrow();
      ResourceManagerHelper.registerBuiltinResourcePack(
         Identifier.fromNamespaceAndPath("terrain_slabs", "better_grass_slabs"),
         mod,
         Component.literal("Better Grass Slabs"),
         ResourcePackActivationType.NORMAL
      );
   }

   private void registerOffsetModel() {
      ModelLoadingPlugin.register(
         context -> context.modifyBlockModelAfterBake()
            .register((AfterBakeBlock)(state, context1) -> OnTopHelper.terrain_slabs$isStateValidOnTop(context1.state()) ? new SlabOffsetModel(state) : state)
      );
   }
}
