package net.fabricmc.fabric.api.client.rendering.v1.level;

import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface LevelTerrainRenderContext extends AbstractLevelRenderContext {
   @Nullable ChunkSectionsToRender sectionsToRender();
}
