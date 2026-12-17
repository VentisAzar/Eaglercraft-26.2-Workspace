package net.fabricmc.fabric.api.client.rendering.v1.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class HudElementRegistry {
	private HudElementRegistry() {}

	public static void addFirst(Identifier id, HudElement element) {
	}

	public static void addLast(Identifier id, HudElement element) {
	}

	@FunctionalInterface
	public interface HudElement {
		void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter);
	}
}
