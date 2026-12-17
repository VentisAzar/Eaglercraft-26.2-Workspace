package net.fabricmc.fabric.api.client.rendering.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

@FunctionalInterface
public interface ClientTooltipComponentCallback {
	Event<ClientTooltipComponentCallback> EVENT = EventFactory.createArrayBacked(ClientTooltipComponentCallback.class, callbacks -> data -> {
		for (ClientTooltipComponentCallback callback : callbacks) {
			ClientTooltipComponent component = callback.getComponent(data);
			if (component != null) {
				return component;
			}
		}
		return null;
	});

	ClientTooltipComponent getComponent(TooltipComponent data);
}
