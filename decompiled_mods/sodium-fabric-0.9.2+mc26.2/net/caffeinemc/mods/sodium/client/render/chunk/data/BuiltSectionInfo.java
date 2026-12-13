package net.caffeinemc.mods.sodium.client.render.chunk.data;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.caffeinemc.mods.sodium.client.render.chunk.occlusion.VisibilityEncoding;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.client.renderer.chunk.VisibilitySet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class BuiltSectionInfo {
   public static final BuiltSectionInfo EMPTY = createEmptyData();
   public final int flags;
   public final long[] visibilityData;
   public final BlockEntity @Nullable [] globalBlockEntities;
   public final BlockEntity @Nullable [] culledBlockEntities;
   public final TextureAtlasSprite @Nullable [] animatedSprites;

   private BuiltSectionInfo(
      @NonNull Collection<TerrainRenderPass> blockRenderPasses,
      @NonNull Collection<BlockEntity> globalBlockEntities,
      @NonNull Collection<BlockEntity> culledBlockEntities,
      @NonNull Collection<TextureAtlasSprite> animatedSprites,
      @NonNull VisibilitySet[] occlusionData
   ) {
      this.globalBlockEntities = toArray(globalBlockEntities, BlockEntity[]::new);
      this.culledBlockEntities = toArray(culledBlockEntities, BlockEntity[]::new);
      this.animatedSprites = toArray(animatedSprites, TextureAtlasSprite[]::new);
      int flags = 0;
      if (!blockRenderPasses.isEmpty()) {
         flags |= 1;
      }

      if (!culledBlockEntities.isEmpty()) {
         flags |= 2;
      }

      if (!animatedSprites.isEmpty()) {
         flags |= 4;
      }

      this.flags = flags;
      this.visibilityData = new long[occlusionData.length];

      for (int i = 0; i < occlusionData.length; i++) {
         this.visibilityData[i] = VisibilityEncoding.encode(occlusionData[i]);
      }
   }

   private static BuiltSectionInfo createEmptyData() {
      VisibilitySet fullyVisible = new VisibilitySet();
      fullyVisible.add(EnumSet.allOf(Direction.class));
      BuiltSectionInfo.Builder meshInfo = new BuiltSectionInfo.Builder();
      meshInfo.setOcclusionData(new VisibilitySet[]{fullyVisible});
      return meshInfo.build();
   }

   private static <T> T[] toArray(Collection<T> collection, IntFunction<T[]> allocator) {
      return collection.isEmpty() ? null : collection.toArray(allocator);
   }

   public static class Builder {
      private final List<TerrainRenderPass> blockRenderPasses = new ArrayList<>();
      private final List<BlockEntity> globalBlockEntities = new ArrayList<>();
      private final List<BlockEntity> culledBlockEntities = new ArrayList<>();
      private final Set<TextureAtlasSprite> animatedSprites = new ObjectOpenHashSet();
      private VisibilitySet[] occlusionData;

      public void addRenderPass(TerrainRenderPass pass) {
         this.blockRenderPasses.add(pass);
      }

      public void setOcclusionData(VisibilitySet[] data) {
         this.occlusionData = data;
      }

      public void addSprite(@NonNull TextureAtlasSprite sprite) {
         if (SpriteUtil.INSTANCE.hasAnimation(sprite)) {
            this.animatedSprites.add(sprite);
         }
      }

      public void addBlockEntity(BlockEntity entity, boolean cull) {
         (cull ? this.culledBlockEntities : this.globalBlockEntities).add(entity);
      }

      public BuiltSectionInfo build() {
         return new BuiltSectionInfo(this.blockRenderPasses, this.globalBlockEntities, this.culledBlockEntities, this.animatedSprites, this.occlusionData);
      }
   }
}
