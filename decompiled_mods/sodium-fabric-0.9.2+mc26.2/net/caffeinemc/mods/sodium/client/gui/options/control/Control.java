package net.caffeinemc.mods.sodium.client.gui.options.control;

import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.screens.Screen;

public interface Control {
   Option getOption();

   ControlElement createElement(Screen var1, AbstractOptionList var2, Dim2i var3, ColorTheme var4);

   int getMaxWidth();
}
