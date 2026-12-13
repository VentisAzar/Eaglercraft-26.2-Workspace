package net.fabricmc.fabric.api.client.debug.v1.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;

@FunctionalInterface
public interface DebugRendererFactory {
   SimpleDebugRenderer create(Minecraft var1);
}
