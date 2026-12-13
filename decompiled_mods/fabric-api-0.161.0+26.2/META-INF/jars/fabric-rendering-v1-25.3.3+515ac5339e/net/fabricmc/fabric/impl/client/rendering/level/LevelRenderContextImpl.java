package net.fabricmc.fabric.impl.client.rendering.level;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.AbstractLevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jspecify.annotations.Nullable;

public final class LevelRenderContextImpl implements AbstractLevelRenderContext, LevelTerrainRenderContext, LevelRenderContext {
   private GameRenderer gameRenderer;
   private LevelRenderer levelRenderer;
   private LevelRenderState levelRenderState;
   private SubmitNodeCollector nodeCollector;
   private @Nullable ChunkSectionsToRender sectionsToRender;
   private @Nullable PoseStack poseStack;

   public void prepare(GameRenderer gameRenderer, LevelRenderer levelRenderer, LevelRenderState levelRenderState, SubmitNodeCollector nodeCollector) {
      this.gameRenderer = gameRenderer;
      this.levelRenderer = levelRenderer;
      this.levelRenderState = levelRenderState;
      this.nodeCollector = nodeCollector;
      this.sectionsToRender = null;
      this.poseStack = null;
   }

   public void setSectionsToRender(ChunkSectionsToRender sectionsToRender) {
      this.sectionsToRender = sectionsToRender;
   }

   public void setPoseStack(@Nullable PoseStack poseStack) {
      this.poseStack = poseStack;
   }

   @Override
   public GameRenderer gameRenderer() {
      return this.gameRenderer;
   }

   @Override
   public LevelRenderer levelRenderer() {
      return this.levelRenderer;
   }

   @Override
   public LevelRenderState levelState() {
      return this.levelRenderState;
   }

   @Override
   public ChunkSectionsToRender sectionsToRender() {
      return this.sectionsToRender;
   }

   @Override
   public SubmitNodeCollector submitNodeCollector() {
      return this.nodeCollector;
   }

   @Override
   public @Nullable PoseStack poseStack() {
      return this.poseStack;
   }
}
