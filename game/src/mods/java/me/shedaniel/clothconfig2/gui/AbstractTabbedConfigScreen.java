package me.shedaniel.clothconfig2.gui;

import com.google.common.collect.Maps;
import java.util.Map;
import me.shedaniel.clothconfig2.api.TabbedConfigScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class AbstractTabbedConfigScreen extends AbstractConfigScreen implements TabbedConfigScreen {
   private final Map<String, Boolean> categoryTransparentBackground = Maps.newHashMap();
   private final Map<String, Identifier> categoryBackgroundLocation = Maps.newHashMap();

   protected AbstractTabbedConfigScreen(Screen parent, Component title, Identifier backgroundLocation) {
      super(parent, title, backgroundLocation);
   }

   @Override
   public final void registerCategoryBackground(String text, Identifier identifier) {
      this.categoryBackgroundLocation.put(text, identifier);
   }

   @Override
   public void registerCategoryTransparency(String text, boolean transparent) {
      this.categoryTransparentBackground.put(text, transparent);
   }

   @Override
   public boolean isTransparentBackground() {
      Component selectedCategory = this.getSelectedCategory();
      return this.categoryTransparentBackground.containsKey(selectedCategory.getString())
         ? this.categoryTransparentBackground.get(selectedCategory.getString())
         : super.isTransparentBackground();
   }

   @Override
   public Identifier getBackgroundLocation() {
      Component selectedCategory = this.getSelectedCategory();
      return this.categoryBackgroundLocation.containsKey(selectedCategory.getString())
         ? this.categoryBackgroundLocation.get(selectedCategory.getString())
         : super.getBackgroundLocation();
   }
}
