package net.caffeinemc.mods.lithium.mixin.world.inline_block_access;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelHeightAccessor {
   private static final BlockState OUTSIDE_WORLD_BLOCK = Blocks.VOID_AIR.defaultBlockState();
   private static final BlockState INSIDE_WORLD_DEFAULT_BLOCK = Blocks.AIR.defaultBlockState();

   @Shadow
   public abstract LevelChunk getChunk(int var1, int var2);

   @Overwrite
   public BlockState getBlockState(BlockPos pos) {
      LevelChunk worldChunk = this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
      LevelChunkSection[] sections = worldChunk.getSections();
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      int chunkY = this.getSectionIndex(y);
      if (chunkY >= 0 && chunkY < sections.length && !worldChunk.isEmpty()) {
         LevelChunkSection section = sections[chunkY];
         return section != null && !section.hasOnlyAir() ? section.getBlockState(x & 15, y & 15, z & 15) : INSIDE_WORLD_DEFAULT_BLOCK;
      } else {
         return OUTSIDE_WORLD_BLOCK;
      }
   }
}
