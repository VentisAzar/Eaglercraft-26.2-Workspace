package com.mr_toad.lib.api.config.entry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryType;
import com.mr_toad.lib.api.config.util.DeprecationRule;
import com.mr_toad.lib.api.config.util.TooltipSuffix;
import com.mr_toad.lib.api.config.util.TooltipSuffixV2;
import com.mr_toad.lib.core.ToadLib;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public abstract class ConfigEntry<T, E extends ConfigEntry<T, E>> {
   private static final TooltipSuffixV2 RESOURCE_RELOAD = new TooltipSuffixV2(Component.translatable("toadconfig.auto_resource_reload"), 1);
   protected final ObjectList<ConfigEntry.Callback<ConfigEntry<T, E>, T>> changeCallbacks = new ObjectArrayList();
   protected final ObjectList<ConfigEntry.Callback<ConfigEntry<T, E>, T>> loadCallbacks = new ObjectArrayList();
   protected final ObjectList<ConfigEntry.Callback<ConfigEntry<T, E>, T>> resetCallbacks = new ObjectArrayList();
   protected final ObjectList<DeprecationRule<T>> deprecations = new ObjectArrayList();
   protected final ObjectList<TooltipSuffix> suffixes = new ObjectArrayList();
   protected Component title = CommonComponents.EMPTY;
   protected Component description = CommonComponents.EMPTY;
   private boolean drawInScreen = true;
   public T value;
   protected final T defaultValue;
   protected final String name;
   private final ConfigEntryType<T> type;
   private final Codec<T> codec;

   protected ConfigEntry(String name, T defaultValue, Codec<T> codec, ConfigEntryType<T> type) {
      this.defaultValue = defaultValue;
      this.name = name;
      this.type = type;
      this.codec = codec;
      this.value = this.defaultValue;
   }

   public E dontDrawInScreen() {
      this.drawInScreen = false;
      return (E)this;
   }

   public E reloadResource() {
      this.suffixes.add(RESOURCE_RELOAD);
      return (E)this;
   }

   public E addTitle(Component component) {
      this.title = component;
      return (E)this;
   }

   public E addDescription(Component component) {
      this.description = component;
      return (E)this;
   }

   public E withTooltipSuffix(TooltipSuffix suffix) {
      this.suffixes.add(suffix);
      return (E)this;
   }

   public E addDeprecationRule(DeprecationRule<T> rule) {
      this.deprecations.add(rule);
      return (E)this;
   }

   public E addDeprecationRule(DeprecationRule<T>... rules) {
      Collections.addAll(this.deprecations, rules);
      return (E)this;
   }

   public E addChangeCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T> callback) {
      this.changeCallbacks.add(callback);
      return (E)this;
   }

   public E addChangeCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T>... callbacks) {
      Collections.addAll(this.changeCallbacks, callbacks);
      return (E)this;
   }

   public E addLoadCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T> callback) {
      this.loadCallbacks.add(callback);
      return (E)this;
   }

   public E addLoadCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T>... callbacks) {
      Collections.addAll(this.loadCallbacks, callbacks);
      return (E)this;
   }

   public E addResetCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T> callback) {
      this.resetCallbacks.add(callback);
      return (E)this;
   }

   public E addResetCallback(ConfigEntry.Callback<ConfigEntry<T, E>, T>... callbacks) {
      Collections.addAll(this.resetCallbacks, callbacks);
      return (E)this;
   }

   public void save(JsonObject object) {
      DataResult<JsonElement> result = this.codec.encodeStart(JsonOps.INSTANCE, this.get());
      result.error().ifPresent(r -> ToadLib.LOGGER.error(ToadLib.CONFIG, "Failed to save '{}':{}", this.name, r.message()));
      result.result().ifPresent(r -> {
         object.add(this.name, r);
         if (ToadLib.printDebug()) {
            ToadLib.LOGGER.info(ToadLib.CONFIG, "Saved '{}', '{}'", this, this.get());
         }
      });
   }

   public void load(JsonElement element) {
      DataResult<T> result = this.codec.parse(JsonOps.INSTANCE, element);
      result.error().ifPresent(r -> ToadLib.LOGGER.error(ToadLib.CONFIG, "Error parsing '{}':{}", this.name, r.message()));
      result.result().ifPresent(this::loadValue);
   }

   public T get() {
      return this.value;
   }

   public T getDisplayValue() {
      Optional<DeprecationRule<T>> opt = this.deprecations.stream().filter(d -> d.hasDisplayValue() && d.isActive()).findFirst();
      return opt.isPresent() ? opt.get().getDisplayValue() : this.value;
   }

   public void setValue(T value) {
      ObjectListIterator var2 = this.changeCallbacks.iterator();

      while (var2.hasNext()) {
         ConfigEntry.Callback<ConfigEntry<T, E>, T> callback = (ConfigEntry.Callback<ConfigEntry<T, E>, T>)var2.next();
         callback.call(this, this.value, value);
      }

      this.value = value;
   }

   public void resetValue() {
      ObjectListIterator var1 = this.resetCallbacks.iterator();

      while (var1.hasNext()) {
         ConfigEntry.Callback<ConfigEntry<T, E>, T> callback = (ConfigEntry.Callback<ConfigEntry<T, E>, T>)var1.next();
         callback.call(this, this.value, this.defaultValue);
      }

      this.setValue(this.defaultValue);
   }

   protected void loadValue(T value) {
      ObjectListIterator var2 = this.loadCallbacks.iterator();

      while (var2.hasNext()) {
         ConfigEntry.Callback<ConfigEntry<T, E>, T> callback = (ConfigEntry.Callback<ConfigEntry<T, E>, T>)var2.next();
         callback.call(this, this.value, value);
      }

      this.value = value;
   }

   public ConfigEntryType<T> getType() {
      return this.type;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public boolean drawInScreen() {
      return this.drawInScreen;
   }

   public boolean isDefault() {
      return this.get().equals(this.getDefaultValue());
   }

   public boolean isDeprecated() {
      return !this.deprecations.isEmpty() && this.deprecations.stream().anyMatch(DeprecationRule::isActive);
   }

   public Component getTitle() {
      return (Component)(Objects.equals(this.title, Component.empty()) ? Component.literal(this.name) : this.title);
   }

   @Nullable
   public Component getDescription() {
      Optional<Component> text = this.deprecations
         .stream()
         .filter(DeprecationRule::isActive)
         .map(DeprecationRule::getTooltip)
         .filter(tx -> tx != CommonComponents.EMPTY)
         .findFirst();
      if (text.isPresent()) {
         return text.get();
      }

      Component c = this.getBaseTooltip();
      if (c == CommonComponents.EMPTY) {
         if (this.suffixes.isEmpty()) {
            return null;
         } else {
            return this.suffixes.size() == 1
               ? ((TooltipSuffix)this.suffixes.getFirst()).tooltip()
               : CommonComponents.joinLines(this.suffixes.stream().map(TooltipSuffix::tooltip).toList());
         }
      } else {
         if (this.suffixes.isEmpty()) {
            return c;
         }

         c = CommonComponents.joinLines(new Component[]{c, CommonComponents.NEW_LINE});
         ObjectListIterator var3 = this.suffixes.iterator();

         while (var3.hasNext()) {
            TooltipSuffix t = (TooltipSuffix)var3.next();
            c = CommonComponents.joinLines(new Component[]{c, t.tooltip()});
         }

         return c;
      }
   }

   protected Component getBaseTooltip() {
      return this.description;
   }

   public boolean mustReloadResource() {
      return this.suffixes.contains(RESOURCE_RELOAD);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof ConfigEntry<?, ?> other) {
         return this == obj ? true : Objects.equals(this.name, other.name);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.value.hashCode();
   }

   @Override
   public String toString() {
      return this.name;
   }

   @FunctionalInterface
   public interface Callback<E, T> {
      void call(E var1, T var2, T var3);
   }
}
