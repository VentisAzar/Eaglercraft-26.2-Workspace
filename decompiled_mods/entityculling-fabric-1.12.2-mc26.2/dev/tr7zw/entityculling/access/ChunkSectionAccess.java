package dev.tr7zw.entityculling.access;

import dev.tr7zw.entityculling.versionless.occlusionculling.provider.ChunkSectionProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;

public interface ChunkSectionAccess extends ChunkSectionProvider {
   PalettedContainer<BlockState> entityCulling$getStates();
}
