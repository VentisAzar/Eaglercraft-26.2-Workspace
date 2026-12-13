package net.fabricmc.fabric.impl.client.screen;

import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public interface GuiExtensions {
   @Nullable Screen getTickingScreen();

   void setTickingScreen(@Nullable Screen var1);
}
