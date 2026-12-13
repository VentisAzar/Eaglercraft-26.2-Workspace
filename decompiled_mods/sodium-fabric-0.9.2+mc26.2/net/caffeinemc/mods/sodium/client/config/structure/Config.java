package net.caffeinemc.mods.sodium.client.config.structure;

import com.google.common.collect.UnmodifiableIterator;
import it.unimi.dsi.fastutil.objects.Object2ReferenceLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.FlagHook;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.client.config.builder.OptionBuilderImpl;
import net.caffeinemc.mods.sodium.client.config.search.BigramSearchIndex;
import net.caffeinemc.mods.sodium.client.config.search.SearchIndex;
import net.caffeinemc.mods.sodium.client.config.search.SearchQuerySession;
import net.caffeinemc.mods.sodium.client.config.value.DynamicValue;
import net.caffeinemc.mods.sodium.client.console.Console;
import net.caffeinemc.mods.sodium.client.console.message.MessageLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class Config implements ConfigState {
   private final Map<Identifier, Option> options = new Object2ReferenceLinkedOpenHashMap();
   private final Set<StorageEventHandler> pendingStorageHandlers = new ObjectOpenHashSet();
   private final List<ModOptions> modOptions;
   private final SearchIndex searchIndex = new BigramSearchIndex(this::registerSearchIndex);
   private final Collection<DynamicValue<?>> globalRebuildDependents = new ObjectArrayList();
   private final Map<Identifier, Collection<FlagHook>> flagHooks = new Object2ReferenceOpenHashMap();
   private final Set<FlagHook> triggeredHooks = new ObjectOpenHashSet();
   private static final Set<Identifier> SPECIAL_DEPENDENCIES = Set.of(ConfigState.UPDATE_ON_REBUILD, ConfigState.UPDATE_ON_APPLY);

   public Config(List<ModOptions> modOptions) {
      this.modOptions = Collections.unmodifiableList(modOptions);
      this.collectOptions();
      this.applyOptionChanges();
      this.collectApplyHooks();
      this.validateDependencies();

      for (Option option : this.options.values()) {
         option.loadValueInitial();
      }

      this.resetAllOptionsFromBindings();
   }

   private void registerSearchIndex() {
      for (ModOptions modConfig : this.modOptions) {
         modConfig.registerTextSources(this.searchIndex);
      }
   }

   public SearchQuerySession startSearchQuery() {
      return this.searchIndex.startQuery();
   }

   private void registerHook(FlagHook hook) {
      for (Identifier trigger : hook.getTriggers()) {
         this.flagHooks.computeIfAbsent(trigger, k -> new ObjectArrayList()).add(hook);
      }
   }

   private void collectOptions() {
      for (ModOptions modConfig : this.modOptions) {
         UnmodifiableIterator var3 = modConfig.pages().iterator();

         while (var3.hasNext()) {
            Page page = (Page)var3.next();
            UnmodifiableIterator var5 = page.groups().iterator();

            while (var5.hasNext()) {
               OptionGroup group = (OptionGroup)var5.next();

               for (Option option : group.options()) {
                  this.options.put(option.id, option);
                  option.setParentConfig(this);
               }
            }
         }

         if (modConfig.flagHooks() != null) {
            for (FlagHook hook : modConfig.flagHooks()) {
               this.registerHook(hook);
            }
         }
      }
   }

   private void applyOptionChanges() {
      Object2ReferenceOpenHashMap<Identifier, ObjectArrayList<OptionOverride>> overrides = new Object2ReferenceOpenHashMap();
      Object2ReferenceOpenHashMap<Identifier, ObjectArrayList<OptionOverlay>> overlays = new Object2ReferenceOpenHashMap();

      for (ModOptions modConfig : this.modOptions) {
         for (OptionOverride override : modConfig.overrides()) {
            if (override.target().getNamespace().equals(modConfig.configId())) {
               throw new IllegalArgumentException("Override by mod '" + modConfig.configId() + "' targets its own option '" + override.target() + "'");
            }

            ObjectArrayList<OptionOverride> existingOverrides = (ObjectArrayList<OptionOverride>)overrides.computeIfAbsent(
               override.target(), var0 -> new ObjectArrayList(1)
            );
            int existingOverridePriority = existingOverrides.isEmpty() ? override.priority() : ((OptionOverride)existingOverrides.getFirst()).priority();
            if (override.priority() > existingOverridePriority) {
               existingOverrides.clear();
            }

            if (override.priority() >= existingOverridePriority) {
               existingOverrides.add(override);
            }
         }

         for (OptionOverlay overlay : modConfig.overlays()) {
            if (overlay.target().getNamespace().equals(modConfig.configId())) {
               throw new IllegalArgumentException("Overlay by mod '" + modConfig.configId() + "' targets its own option '" + overlay.target() + "'");
            }

            ObjectArrayList<OptionOverlay> existingOverlays = (ObjectArrayList<OptionOverlay>)overlays.computeIfAbsent(
               overlay.target(), var0 -> new ObjectArrayList(1)
            );
            int existingOverlayPriority = existingOverlays.isEmpty() ? overlay.priority() : ((OptionOverlay)existingOverlays.getFirst()).priority();
            if (overlay.priority() > existingOverlayPriority) {
               existingOverlays.clear();
            }

            if (overlay.priority() >= existingOverlayPriority) {
               existingOverlays.add(overlay);
            }
         }
      }

      for (ModOptions modConfig : this.modOptions) {
         UnmodifiableIterator var21 = modConfig.pages().iterator();

         while (var21.hasNext()) {
            Page page = (Page)var21.next();
            UnmodifiableIterator var27 = page.groups().iterator();

            while (var27.hasNext()) {
               OptionGroup group = (OptionGroup)var27.next();
               List<Option> options = group.options();

               for (int i = 0; i < options.size(); i++) {
                  Option option = options.get(i);
                  ObjectArrayList<OptionOverride> optionOverrides = (ObjectArrayList<OptionOverride>)overrides.get(option.id);
                  if (optionOverrides != null && !optionOverrides.isEmpty()) {
                     if (optionOverrides.size() > 1) {
                        throw new IllegalArgumentException(
                           "Multiple overrides for option '"
                              + ((OptionOverride)optionOverrides.getFirst()).target()
                              + "'! Sources: "
                              + ((OptionOverride)optionOverrides.getFirst()).source()
                              + " and "
                              + ((OptionOverride)optionOverrides.getLast()).source()
                        );
                     }

                     Option replacement = ((OptionOverride)optionOverrides.getFirst()).change();
                     this.exchangeOption(options, i, replacement, option);
                  }
               }
            }
         }
      }

      for (ModOptions modConfig : this.modOptions) {
         UnmodifiableIterator var22 = modConfig.pages().iterator();

         while (var22.hasNext()) {
            Page page = (Page)var22.next();
            UnmodifiableIterator var28 = page.groups().iterator();

            while (var28.hasNext()) {
               OptionGroup group = (OptionGroup)var28.next();
               List<Option> options = group.options();

               for (int i = 0; i < options.size(); i++) {
                  Option option = options.get(i);
                  ObjectArrayList<OptionOverlay> optionOverlays = (ObjectArrayList<OptionOverlay>)overlays.get(option.id);
                  if (optionOverlays != null && !optionOverlays.isEmpty()) {
                     if (optionOverlays.size() > 1) {
                        throw new IllegalArgumentException(
                           "Multiple overlays for option '"
                              + ((OptionOverlay)optionOverlays.getFirst()).target()
                              + "'! Sources: "
                              + ((OptionOverlay)optionOverlays.getFirst()).source()
                              + " and "
                              + ((OptionOverlay)optionOverlays.getLast()).source()
                        );
                     }

                     OptionBuilderImpl<?> change = ((OptionOverlay)optionOverlays.getFirst()).change();

                     try {
                        Option overlaidOption = change.buildWithBaseOption(option);
                        this.exchangeOption(options, i, overlaidOption, option);
                     } catch (Exception e) {
                        throw new IllegalArgumentException(
                           "Failed to apply overlay from '" + ((OptionOverlay)optionOverlays.getFirst()).source() + "' to option '" + option.id + "'", e
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private void exchangeOption(List<Option> optionGroupList, int i, Option replacement, Option original) {
      optionGroupList.set(i, replacement);
      this.options.remove(original.id);
      this.options.put(replacement.id, replacement);
      replacement.setParentConfig(this);
      original.setParentConfig(null);
   }

   private void collectApplyHooks() {
      for (Option option : this.options.values()) {
         if (option instanceof StatefulOption<?> statefulOption) {
            Consumer<ConfigState> applyHook = statefulOption.getApplyHook();
            if (applyHook != null) {
               this.registerHook(new Config.ApplyHookFlagHook(statefulOption.getApplyHookId(), applyHook));
            }
         }
      }
   }

   private void validateDependencies() {
      for (Option option : this.options.values()) {
         for (Identifier dependency : option.dependencies) {
            if (!this.options.containsKey(dependency) && !SPECIAL_DEPENDENCIES.contains(dependency)) {
               throw new IllegalArgumentException("Option " + option.id + " depends on non-existent option " + dependency);
            }
         }

         option.visitDependentValues(dependent -> {
            if (dependent instanceof DynamicValue<?> dynamicValue) {
               for (Identifier dependency : dependent.getDependencies()) {
                  if (dependency.equals(ConfigState.UPDATE_ON_REBUILD)) {
                     this.globalRebuildDependents.add(dynamicValue);
                  } else if (dependency.equals(ConfigState.UPDATE_ON_APPLY) && option instanceof StatefulOption<?> statefulOption) {
                     statefulOption.registerApplyDependent(dynamicValue);
                     dynamicValue.allowReadingParentOption(option.id);
                  } else {
                     Option dependencyOption = this.options.get(dependency);
                     if (dependencyOption instanceof StatefulOption<?> statefulOption) {
                        statefulOption.registerDependent(dynamicValue);
                     }
                  }
               }
            }
         });
      }

      ObjectOpenHashSet<Identifier> stack = new ObjectOpenHashSet();
      ObjectOpenHashSet<Identifier> finished = new ObjectOpenHashSet();

      for (Option option : this.options.values()) {
         this.checkDependencyCycles(option, stack, finished);
      }
   }

   void invalidateDependents(Collection<DynamicValue<?>> dependents) {
      for (DynamicValue<?> dependent : dependents) {
         dependent.invalidateCache();
      }
   }

   private void checkDependencyCycles(Option option, ObjectOpenHashSet<Identifier> stack, ObjectOpenHashSet<Identifier> finished) {
      if (!stack.add(option.id)) {
         throw new IllegalArgumentException("Cycle detected in dependency graph starting from option " + option.id);
      }

      for (Identifier dependency : option.dependencies) {
         if (!finished.contains(dependency)) {
            Option dependencyOption = this.options.get(dependency);
            if (dependencyOption != null) {
               this.checkDependencyCycles(dependencyOption, stack, finished);
            }
         }
      }

      stack.remove(option.id);
      finished.add(option.id);
   }

   public void resetAllOptionsFromBindings() {
      for (Option option : this.options.values()) {
         option.resetFromBinding();
      }
   }

   public void applyAllOptions() {
      Set<Identifier> flags = null;

      for (Option option : this.options.values()) {
         if (option.applyChanges()) {
            Set<Identifier> optionFlags = option.getFlags();
            if (optionFlags != null && !optionFlags.isEmpty()) {
               if (flags == null) {
                  flags = new ObjectOpenHashSet();
               }

               flags.addAll(optionFlags);
            }

            if (option instanceof StatefulOption<?> statefulOption) {
               Identifier applyHookId = statefulOption.getApplyHookId();
               if (applyHookId != null) {
                  if (flags == null) {
                     flags = new ObjectOpenHashSet();
                  }

                  flags.add(applyHookId);
               }
            }
         }
      }

      this.flushStorageHandlers();
      if (flags != null) {
         this.processFlags(flags);
      }
   }

   public void applyOption(Identifier id) {
      Set<Identifier> flags = null;
      Option option = this.options.get(id);
      if (option != null && option.applyChanges()) {
         flags = option.getFlags();
      }

      this.flushStorageHandlers();
      if (flags != null) {
         this.processFlags(flags);
      }
   }

   public boolean anyOptionChanged() {
      for (Option option : this.options.values()) {
         if (option.hasChanged()) {
            return true;
         }
      }

      return false;
   }

   public void invalidateGlobalRebuildDependents() {
      this.invalidateDependents(this.globalRebuildDependents);
   }

   void notifyStorageWrite(StorageEventHandler handler) {
      this.pendingStorageHandlers.add(handler);
   }

   void flushStorageHandlers() {
      for (StorageEventHandler handler : this.pendingStorageHandlers) {
         handler.afterSave();
      }

      this.pendingStorageHandlers.clear();
   }

   public Option getOption(Identifier id) {
      return this.options.get(id);
   }

   public List<ModOptions> getModOptions() {
      return this.modOptions;
   }

   private void processFlags(Set<Identifier> flags) {
      if (flags.contains(OptionFlag.REQUIRES_RENDERER_RELOAD.getId())) {
         onRendererReload();
      } else if (flags.contains(OptionFlag.REQUIRES_RENDERER_UPDATE.getId())) {
         onRendererUpdate();
      }

      if (flags.contains(OptionFlag.REQUIRES_ASSET_RELOAD.getId())) {
         onAssetReload();
      }

      if (flags.contains(OptionFlag.REQUIRES_VIDEOMODE_RELOAD.getId())) {
         onVideoModeReload();
      }

      if (flags.contains(OptionFlag.REQUIRES_GAME_RESTART.getId())) {
         onGameNeedsRestart();
      }

      this.triggeredHooks.clear();
      Set<Identifier> immutableFlags = Collections.unmodifiableSet(flags);

      for (Identifier flag : flags) {
         Collection<FlagHook> hooks = this.flagHooks.get(flag);
         if (hooks != null) {
            for (FlagHook hook : hooks) {
               if (this.triggeredHooks.add(hook)) {
                  hook.accept(immutableFlags, this);
               }
            }
         }
      }
   }

   public static void onRendererUpdate() {
      Minecraft client = Minecraft.getInstance();
      if (client.level != null) {
         client.levelRenderer.clearVisibleSections();
      }
   }

   public static void onRendererReload() {
      Minecraft client = Minecraft.getInstance();
      if (client.level != null) {
         client.levelExtractor.allChanged();
      }
   }

   public static void onAssetReload() {
      Minecraft client = Minecraft.getInstance();
      client.updateMaxMipLevel((Integer)client.options.mipmapLevels().get());
      client.delayTextureReload();
   }

   public static void onVideoModeReload() {
      Minecraft client = Minecraft.getInstance();
      client.getWindow().changeFullscreenVideoMode();
   }

   public static void onGameNeedsRestart() {
      Console.instance().logMessage(MessageLevel.WARN, "sodium.console.game_restart", true, 10.0);
   }

   public boolean readBooleanOption(Identifier id, boolean appliedValue) {
      Option option = this.options.get(id);
      if (option instanceof BooleanOption booleanOption) {
         return appliedValue ? booleanOption.getAppliedValue() : booleanOption.getValidatedValue();
      } else {
         throw new IllegalArgumentException("Can't read boolean value from option with id " + id);
      }
   }

   public int readIntOption(Identifier id, boolean appliedValue) {
      Option option = this.options.get(id);
      if (option instanceof IntegerOption intOption) {
         return appliedValue ? intOption.getAppliedValue() : intOption.getValidatedValue();
      } else {
         throw new IllegalArgumentException("Can't read int value from option with id " + id);
      }
   }

   public <E extends Enum<E>> E readEnumOption(Identifier id, Class<E> enumClass, boolean appliedValue) {
      Option option = this.options.get(id);
      if (option instanceof EnumOption<?> enumOption) {
         if (enumOption.enumClass != enumClass) {
            throw new IllegalArgumentException(
               "Enum class mismatch for option with id " + id + ": requested " + enumClass + ", option has " + enumOption.enumClass
            );
         } else {
            return appliedValue ? enumClass.cast(enumOption.getAppliedValue()) : enumClass.cast(enumOption.getValidatedValue());
         }
      } else {
         throw new IllegalArgumentException("Can't read enum value from option with id " + id);
      }
   }

   @Override
   public boolean readBooleanOption(Identifier id) {
      return this.readBooleanOption(id, true);
   }

   @Override
   public int readIntOption(Identifier id) {
      return this.readIntOption(id, true);
   }

   @Override
   public <E extends Enum<E>> E readEnumOption(Identifier id, Class<E> enumClass) {
      return this.readEnumOption(id, enumClass, true);
   }

   private record ApplyHookFlagHook(Identifier applyHookId, Consumer<ConfigState> applyHook) implements FlagHook {
      @Override
      public Collection<Identifier> getTriggers() {
         return Set.of(this.applyHookId);
      }

      public void accept(Collection<Identifier> identifiers, ConfigState configState) {
         this.applyHook.accept(configState);
      }
   }
}
