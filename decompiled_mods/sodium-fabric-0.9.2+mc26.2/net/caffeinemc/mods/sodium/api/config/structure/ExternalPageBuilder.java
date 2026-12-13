package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public interface ExternalPageBuilder extends PageBuilder {
   ExternalPageBuilder setName(Component var1);

   ExternalPageBuilder setScreenConsumer(Consumer<Screen> var1);
}
