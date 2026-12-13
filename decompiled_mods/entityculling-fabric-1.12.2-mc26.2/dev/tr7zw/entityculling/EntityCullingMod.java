package dev.tr7zw.entityculling;

import dev.tr7zw.entityculling.config.ConfigScreenProvider;
import dev.tr7zw.entityculling.debugEntries.CullTimingEntry;
import dev.tr7zw.entityculling.debugEntries.CulledBlockEntitiesEntry;
import dev.tr7zw.entityculling.debugEntries.CulledEntitiesEntry;
import dev.tr7zw.entityculling.debugEntries.TickCullingEntry;
import dev.tr7zw.entityculling.mixin.DebugScreenEntriesAccessor;
import dev.tr7zw.transition.loader.ModLoaderEventUtil;
import dev.tr7zw.transition.loader.ModLoaderUtil;
import dev.tr7zw.transition.mc.ComponentProvider;
import dev.tr7zw.transition.mc.GeneralUtil;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

public class EntityCullingMod extends EntityCullingModBase implements ClientModInitializer {
   public static final DebugEntryCategory DEBUG_CATEGORY = new DebugEntryCategory(ComponentProvider.translatable("text.entityculling.title"), 10.0F);
   public static final Identifier DEBUG_CATEGORY_ID = GeneralUtil.getResourceLocation("entityculling", "debug");

   public void onInitializeClient() {
      super.onInitialize();
   }

   @Override
   public void initModloader() {
      ModLoaderEventUtil.registerClientTickStartListener(this::clientTick);
      ModLoaderEventUtil.registerWorldTickStartListener(this::worldTick);
      KeybindHolder.INSTANCE.registerKeybinds();
      ModLoaderUtil.registerConfigScreen(ConfigScreenProvider::createConfigScreen);
      ModLoaderUtil.disableDisplayTest();
      registerDebugLine("cull_timing", new CullTimingEntry());
      registerDebugLine("culled_entities", new CulledEntitiesEntry());
      registerDebugLine("culled_block_entities", new CulledBlockEntitiesEntry());
      registerDebugLine("tick_culling", new TickCullingEntry());
   }

   @Override
   public AABB setupAABB(BlockEntity entity, BlockPos pos) {
      return entity instanceof BannerBlockEntity
         ? new AABB(pos.getX(), pos.getY() - 1, pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1)
         : BlockEntityRenderFabricExtension.tryGetRenderBoundingBox(Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity), entity);
   }

   private static void registerDebugLine(String id, DebugScreenEntry entry) {
      DebugScreenEntriesAccessor.invokeRegister(GeneralUtil.getResourceLocation("entityculling", id), entry);
   }
}
