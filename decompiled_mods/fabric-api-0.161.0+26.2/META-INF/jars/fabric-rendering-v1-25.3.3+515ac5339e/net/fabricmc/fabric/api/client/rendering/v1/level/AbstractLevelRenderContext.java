package net.fabricmc.fabric.api.client.rendering.v1.level;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface AbstractLevelRenderContext {
   GameRenderer gameRenderer();

   LevelRenderer levelRenderer();

   LevelRenderState levelState();
}
