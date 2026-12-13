package dev.architectury.registry.client.gui.fabric;

import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.ApiStatus.Internal;

@Environment(EnvType.CLIENT)
@Internal
public class ClientTooltipComponentRegistryImpl {
   public static <T extends TooltipComponent> void register(Class<T> clazz, Function<? super T, ? extends ClientTooltipComponent> factory) {
      ClientTooltipComponentCallback.EVENT
         .register((ClientTooltipComponentCallback)tooltipComponent -> clazz.isInstance(tooltipComponent) ? factory.apply(clazz.cast(tooltipComponent)) : null);
   }
}
