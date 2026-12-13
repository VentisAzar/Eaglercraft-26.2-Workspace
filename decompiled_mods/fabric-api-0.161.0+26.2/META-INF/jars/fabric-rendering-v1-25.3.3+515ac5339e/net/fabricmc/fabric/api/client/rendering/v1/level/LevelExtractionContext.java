package net.fabricmc.fabric.api.client.rendering.v1.level;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface LevelExtractionContext extends AbstractLevelRenderContext {
   ClientLevel level();

   Camera camera();

   DeltaTracker deltaTracker();
}
