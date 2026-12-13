package com.mr_toad.lib.api.config.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mr_toad.lib.api.config.entry.ConfigEntry;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import com.mr_toad.lib.core.ToadLib;
import net.minecraft.network.chat.Component;

public class ConfigPage extends ConfigEntry<Component, ConfigPage> {
   private final PageSeparateLine separateLine;

   public ConfigPage(Component name, PageSeparateLine separateLine) {
      super("page", name, null, ConfigEntryTypes.PAGE);
      this.separateLine = separateLine;
   }

   public Component get() {
      String line = this.separateLine.getFormatted();
      int lineLength = line.length() / 2;
      Component lineLeft = Component.literal(line.substring(0, lineLength));
      Component lineRight = Component.literal(line.substring(lineLength));
      return lineLeft.copy().append(this.separateLine.requireSpace ? "" : " ").append(this.defaultValue).append(" ").append(lineRight);
   }

   @Override
   public boolean isDefault() {
      return true;
   }

   @Override
   public boolean drawInScreen() {
      return true;
   }

   @Override
   public Component getDescription() {
      return this.description;
   }

   public final ConfigPage dontDrawInScreen() {
      ToadLib.LOGGER.error(ToadLib.CONFIG, "Disabling drawInScreen makes ConfigPage useless!");
      return this;
   }

   public final void setValue(Component value) {
   }

   @Override
   public final void resetValue() {
   }

   @Override
   public void save(JsonObject object) {
   }

   @Override
   public final void load(JsonElement element) {
   }

   @Override
   public final Component getTitle() {
      throw new UnsupportedOperationException("Name is value");
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof ConfigPage page) ? true : this.value.equals(page.value) && this.separateLine == page.separateLine;
      }
   }
}
