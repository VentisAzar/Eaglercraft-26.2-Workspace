package net.caffeinemc.mods.sodium.client.services;

import net.caffeinemc.mods.sodium.client.world.SodiumAuxiliaryLightManager;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public interface PlatformLevelAccess {
   PlatformLevelAccess INSTANCE = Services.load(PlatformLevelAccess.class);

   static PlatformLevelAccess getInstance() {
      return INSTANCE;
   }

   @Nullable Object getBlockEntityData(BlockEntity var1);

   @Nullable SodiumAuxiliaryLightManager getLightManager(LevelChunk var1, SectionPos var2);
}
