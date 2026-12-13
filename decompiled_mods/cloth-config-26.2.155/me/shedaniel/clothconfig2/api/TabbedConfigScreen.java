package me.shedaniel.clothconfig2.api;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface TabbedConfigScreen extends ConfigScreen {
   void registerCategoryBackground(String var1, Identifier var2);

   void registerCategoryTransparency(String var1, boolean var2);

   Component getSelectedCategory();
}
