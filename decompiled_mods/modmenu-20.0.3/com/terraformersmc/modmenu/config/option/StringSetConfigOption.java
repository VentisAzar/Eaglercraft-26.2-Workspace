package com.terraformersmc.modmenu.config.option;

import com.terraformersmc.modmenu.util.TranslationUtil;
import java.util.Set;
import net.minecraft.network.chat.Component;

public class StringSetConfigOption {
   private final String key;
   private final String translationKey;
   private final Set<String> defaultValue;

   public StringSetConfigOption(String key, Set<String> defaultValue) {
      ConfigOptionStorage.setStringSet(key, defaultValue);
      this.key = key;
      this.translationKey = TranslationUtil.translationKeyOf("option", key);
      this.defaultValue = defaultValue;
   }

   public String getKey() {
      return this.key;
   }

   public Set<String> getValue() {
      return ConfigOptionStorage.getStringSet(this.key);
   }

   public void setValue(Set<String> value) {
      ConfigOptionStorage.setStringSet(this.key, value);
   }

   public Component getMessage() {
      return Component.translatable(this.translationKey);
   }

   public Set<String> getDefaultValue() {
      return this.defaultValue;
   }
}
