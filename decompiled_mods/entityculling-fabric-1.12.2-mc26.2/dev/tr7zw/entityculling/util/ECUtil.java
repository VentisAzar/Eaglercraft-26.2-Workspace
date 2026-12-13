package dev.tr7zw.entityculling.util;

import dev.tr7zw.entityculling.EntityCullingModBase;
import dev.tr7zw.entityculling.access.ChunkSectionAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class ECUtil {
   public static ChunkSectionAccess resolveSection(ClientLevel world, int subChunkX, int subChunkY, int subChunkZ) {
      LevelChunk chunk;
      try {
         chunk = world.getChunk(subChunkX, subChunkZ);
      } catch (Throwable ex) {
         return null;
      }

      int sectionIndex = world.getSectionIndexFromSectionY(subChunkY);
      LevelChunkSection[] sections = chunk.getSections();
      if (sectionIndex >= 0 && sectionIndex < sections.length) {
         return sections[sectionIndex] instanceof ChunkSectionAccess access ? access : null;
      } else {
         return null;
      }
   }

   public static boolean isOpaqueFullCube(BlockState state) {
      return EntityCullingModBase.instance.config.solidLeaves && state.getBlock() instanceof LeavesBlock ? true : state.isSolidRender();
   }
}
