package net.fabricmc.fabric.api.client.rendering.v1.level;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface LevelRenderContext extends LevelTerrainRenderContext {
   SubmitNodeCollector submitNodeCollector();

   PoseStack poseStack();
}
