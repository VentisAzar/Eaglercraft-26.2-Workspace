package net.mezzdev.config.value;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.mezzdev.config.api.schema.category.IConfigEditorCategory;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.change.IConfigValueBatchChangeListener;
import net.mezzdev.config.api.value.change.IConfigValueChangeListener;
import net.mezzdev.config.api.value.editor.ConfigValueEditMode;
import net.mezzdev.config.api.value.editor.ConfigValueRestartRequirement;
import net.mezzdev.config.api.value.editor.IConfigValueEditorInfo;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.mezzdev.config.file.ConfigFileValueAdapter;
import net.mezzdev.config.schema.ConfigEditorCategory;
import net.mezzdev.config.schema.ConfigEditorCategoryBuilder;
import net.mezzdev.config.util.ConfigNameUtil;
import net.mezzdev.config.util.ErrorUtil;
import net.mezzdev.config.util.ListenerList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public class ConfigValue<T> implements IConfigValue<T>, IConfigValueEditorInfo<T>, Supplier<T> {
   private static final Logger LOGGER = LogManager.getLogger();
   private final String name;
   private final String localizationKey;
   private final T defaultValue;
   private final IConfigValueSerializer<T> serializer;
   private final ConfigValueEditMode editMode;
   private final ConfigValueRestartRequirement restartRequirement;
   private final List<ConfigEditorCategoryBuilder> editorCategoryBuilders;
   private List<ConfigEditorCategory> editorCategories = List.of();
   private final ListenerList<IConfigValueChangeListener<T>> listeners = new ListenerList<>();
   private final ListenerList<IConfigValueBatchChangeListener> batchListeners = new ListenerList<>();
   private final ListenerList<IConfigValueChangeListener<T>> pendingListeners = new ListenerList<>();
   private final ListenerList<IConfigValueBatchChangeListener> pendingBatchListeners = new ListenerList<>();
   private volatile T effectiveValue;
   private volatile T pendingValue;
   @Nullable
   private volatile ConfigValueOwner owner;

   public ConfigValue(String localizationPath, String name, T defaultValue, IConfigValueSerializer<T> serializer) {
      this(localizationPath, name, defaultValue, serializer, ConfigValueEditMode.BATCH, ConfigValueRestartRequirement.NONE, List.of());
   }

   public ConfigValue(
      String localizationPath,
      String name,
      T defaultValue,
      IConfigValueSerializer<T> serializer,
      ConfigValueEditMode editMode,
      Iterable<ConfigEditorCategoryBuilder> editorCategoryBuilders
   ) {
      this(localizationPath, name, defaultValue, serializer, editMode, ConfigValueRestartRequirement.NONE, editorCategoryBuilders);
   }

   public ConfigValue(
      String localizationPath,
      String name,
      T defaultValue,
      IConfigValueSerializer<T> serializer,
      ConfigValueEditMode editMode,
      ConfigValueRestartRequirement restartRequirement,
      Iterable<ConfigEditorCategoryBuilder> editorCategoryBuilders
   ) {
      this.name = ConfigNameUtil.validateConfigName(name, "configValueName");
      localizationPath = ErrorUtil.checkNotNull(localizationPath, "localizationPath");
      this.localizationKey = localizationPath + "." + this.name;
      this.serializer = ErrorUtil.checkNotNull(serializer, "serializer");
      defaultValue = ErrorUtil.checkNotNull(defaultValue, "defaultValue");
      this.editMode = ErrorUtil.checkNotNull(editMode, "editMode");
      this.restartRequirement = ErrorUtil.checkNotNull(restartRequirement, "restartRequirement");
      this.editorCategoryBuilders = getEditorCategoryBuilders(editorCategoryBuilders);
      if (!isValid(this.serializer, defaultValue)) {
         throw new IllegalArgumentException("Default value for '%s' is invalid: %s".formatted(this.name, defaultValue));
      }

      this.defaultValue = snapshotValue(this.serializer, defaultValue);
      validateSerializerRoundTrip(this.serializer, this.defaultValue, this.name);
      this.effectiveValue = this.defaultValue;
      this.pendingValue = this.defaultValue;
   }

   static <T> T snapshotValue(IConfigValueSerializer<T> serializer, T value) {
      if (serializer instanceof IConfigListValueSerializer) {
         if (value instanceof List<?> list) {
            try {
               return (T)List.copyOf(list);
            } catch (NullPointerException e) {
               throw new IllegalArgumentException("List config values must not contain null elements.", e);
            }
         } else {
            throw new IllegalArgumentException("List config serializers require list values.");
         }
      } else {
         return value;
      }
   }

   private static List<ConfigEditorCategoryBuilder> getEditorCategoryBuilders(Iterable<ConfigEditorCategoryBuilder> editorCategoryBuilders) {
      ErrorUtil.checkNotNull(editorCategoryBuilders, "editorCategoryBuilders");
      Set<ConfigEditorCategoryBuilder> categoryBuilders = new LinkedHashSet<>();

      for (ConfigEditorCategoryBuilder categoryBuilder : editorCategoryBuilders) {
         categoryBuilder = ErrorUtil.checkNotNull(categoryBuilder, "editorCategoryBuilder");
         if (!categoryBuilders.add(categoryBuilder)) {
            throw new IllegalArgumentException("There is already an editor category: " + categoryBuilder.getName());
         }
      }

      return List.copyOf(categoryBuilders);
   }

   public void setOwner(ConfigValueOwner owner) {
      this.owner = owner;
   }

   public void resolveEditorCategories(
      List<ConfigEditorCategoryBuilder> categoryBuilders, Map<ConfigEditorCategoryBuilder, ? extends ConfigEditorCategory> categories
   ) {
      ErrorUtil.checkNotNull(categoryBuilders, "categoryBuilders");
      ErrorUtil.checkNotNull(categories, "categories");
      Set<ConfigEditorCategoryBuilder> unresolvedCategoryBuilders = new LinkedHashSet<>(this.editorCategoryBuilders);
      List<ConfigEditorCategory> resolvedCategories = new ArrayList<>();

      for (ConfigEditorCategoryBuilder categoryBuilder : categoryBuilders) {
         if (unresolvedCategoryBuilders.remove(categoryBuilder)) {
            ConfigEditorCategory category = categories.get(categoryBuilder);
            if (category == null) {
               throw new IllegalStateException("Editor category has not been built: " + categoryBuilder.getName());
            }

            resolvedCategories.add(category);
         }
      }

      if (!unresolvedCategoryBuilders.isEmpty()) {
         String categoryNames = String.join(", ", unresolvedCategoryBuilders.stream().map(ConfigEditorCategoryBuilder::getName).toList());
         throw new IllegalStateException("Editor categories have not been built: " + categoryNames);
      }

      this.editorCategories = List.copyOf(resolvedCategories);
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getLocalizationKey() {
      return this.localizationKey;
   }

   @Override
   public T getDefaultValue() {
      return this.defaultValue;
   }

   @Override
   public IConfigValueEditorInfo<T> getEditorInfo() {
      return this;
   }

   @Override
   public ConfigValueEditMode getEditMode() {
      return this.editMode;
   }

   @Override
   public ConfigValueRestartRequirement getRestartRequirement() {
      return this.restartRequirement;
   }

   @Override
   public List<? extends IConfigEditorCategory> getEditorCategories() {
      return this.editorCategories;
   }

   @Override
   public T get() {
      ConfigValueOwner owner = this.owner;
      return owner != null ? owner.getEffectiveValue(this) : this.getEffectiveValueWithoutLoading();
   }

   @Override
   public T getPendingValue() {
      ConfigValueOwner owner = this.owner;
      return owner != null ? owner.getPendingValue(this) : this.getPendingValueWithoutLoading();
   }

   public T getEffectiveValueWithoutLoading() {
      return this.effectiveValue;
   }

   public T getPendingValueWithoutLoading() {
      return this.pendingValue;
   }

   @Override
   public IConfigValueSerializer<T> getSerializer() {
      return this.serializer;
   }

   public List<String> setFromDeserializedValue(IDeserializeResult<T> deserializeResult, List<AppliedConfigValueChange<?>> changes) {
      ErrorUtil.checkNotNull(deserializeResult, "deserializeResult");
      ErrorUtil.checkNotNull(changes, "changes");
      deserializeResult.getResult().ifPresent(t -> {
         AppliedConfigValueChange<T> change = this.setWithoutNotifying((T)t);
         if (change != null) {
            changes.add(change);
         }
      });
      return deserializeResult.getDiagnostics();
   }

   @Override
   public boolean set(T value) {
      ConfigValueOwner owner = this.owner;
      if (owner != null) {
         return owner.setValue(this, value);
      }

      T previousEffectiveValue = this.effectiveValue;
      AppliedConfigValueChange<T> change = this.setWithoutNotifying(value);
      if (change == null) {
         return false;
      }

      this.markDirty();
      List<AppliedConfigValueChange<?>> effectiveChanges = List.of();
      if (!previousEffectiveValue.equals(this.effectiveValue)) {
         effectiveChanges = List.of(new AppliedConfigValueChange<>(this, previousEffectiveValue, this.effectiveValue));
      }

      Runnable pendingNotifications = snapshotChangedValueNotifications(List.of(change), true);
      Runnable effectiveNotifications = snapshotChangedValueNotifications(effectiveChanges, false);
      pendingNotifications.run();
      effectiveNotifications.run();
      return true;
   }

   void validateUpdateValue(T value) {
      if (value == null || !isValid(this.serializer, value)) {
         throw new IllegalArgumentException("Invalid value for '%s': %s\n%s".formatted(this.name, value, this.serializer.getValidValuesDescription()));
      }
   }

   T snapshotUpdateValue(T value) {
      this.validateUpdateValue(value);
      T snapshot = snapshotValue(this.serializer, value);
      validateSerializerRoundTrip(this.serializer, snapshot, this.name);
      return snapshot;
   }

   private static <T> boolean isValid(IConfigValueSerializer<T> serializer, T value) {
      try {
         return serializer.isValid(value);
      } catch (RuntimeException e) {
         throw new IllegalArgumentException("Config serializer failed to validate a value.", e);
      }
   }

   private static <T> void validateSerializerRoundTrip(IConfigValueSerializer<T> serializer, T value, String configValueName) {
      try {
         ConfigFileValueAdapter.validateRoundTrip(serializer, value);
      } catch (RuntimeException e) {
         throw new IllegalArgumentException(
            "Serializer for config value '%s' cannot round-trip a valid value: %s".formatted(configValueName, getExceptionMessage(e)), e
         );
      }
   }

   private static String getExceptionMessage(RuntimeException exception) {
      String message = exception.getMessage();
      return message != null && !message.isBlank() ? message : exception.getClass().getSimpleName();
   }

   @Nullable
   AppliedConfigValueChange<T> setWithoutNotifying(T value) {
      T newValue = this.snapshotUpdateValue(value);
      return this.setValidatedValueWithoutNotifying(newValue);
   }

   @Nullable
   AppliedConfigValueChange<T> setValidatedValueWithoutNotifying(T newValue) {
      if (!this.pendingValue.equals(newValue)) {
         T oldValue = this.pendingValue;
         this.pendingValue = newValue;
         if (this.restartRequirement == ConfigValueRestartRequirement.NONE) {
            this.effectiveValue = newValue;
         }

         return new AppliedConfigValueChange<>(this, oldValue, this.pendingValue);
      } else {
         return null;
      }
   }

   public void resetToDefaultWithoutNotifying() {
      this.pendingValue = this.defaultValue;
      if (this.restartRequirement == ConfigValueRestartRequirement.NONE) {
         this.effectiveValue = this.defaultValue;
      }
   }

   public void resetAllToDefaultWithoutNotifying() {
      this.effectiveValue = this.defaultValue;
      this.pendingValue = this.defaultValue;
   }

   @Nullable
   public AppliedConfigValueChange<T> promotePendingValueWithoutNotifying() {
      if (!this.effectiveValue.equals(this.pendingValue)) {
         T oldValue = this.effectiveValue;
         this.effectiveValue = this.pendingValue;
         return new AppliedConfigValueChange<>(this, oldValue, this.effectiveValue);
      } else {
         return null;
      }
   }

   @Nullable
   public AppliedConfigValueChange<T> setSynchronizedValuesWithoutNotifying(T effectiveValue, T pendingValue) {
      T newEffectiveValue = this.snapshotUpdateValue(effectiveValue);
      T newPendingValue = this.snapshotUpdateValue(pendingValue);
      T oldEffectiveValue = this.effectiveValue;
      this.effectiveValue = newEffectiveValue;
      this.pendingValue = newPendingValue;
      return !oldEffectiveValue.equals(newEffectiveValue) ? new AppliedConfigValueChange<>(this, oldEffectiveValue, newEffectiveValue) : null;
   }

   public static List<AppliedConfigValueChange<?>> notifyChangedValues(List<? extends AppliedConfigValueChange<?>> changes) {
      return notifyChangedValues(changes, false);
   }

   public static List<AppliedConfigValueChange<?>> notifyPendingChangedValues(List<? extends AppliedConfigValueChange<?>> changes) {
      return notifyChangedValues(changes, true);
   }

   private static List<AppliedConfigValueChange<?>> notifyChangedValues(List<? extends AppliedConfigValueChange<?>> changes, boolean pending) {
      List<AppliedConfigValueChange<?>> immutableChanges = List.copyOf(changes);
      snapshotChangedValueNotifications(immutableChanges, pending).run();
      return immutableChanges;
   }

   public static Runnable snapshotChangedValueNotifications(List<? extends AppliedConfigValueChange<?>> changes, boolean pending) {
      List<AppliedConfigValueChange<?>> immutableChanges = List.copyOf(changes);
      ConfigValue.BatchListenerTracker batchListenerTracker = new ConfigValue.BatchListenerTracker();
      List<ConfigValue.ValueNotifications> notifications = immutableChanges.stream()
         .map(change -> change.configValue().snapshotNotifications(immutableChanges, pending, batchListenerTracker))
         .toList();
      return () -> {
         notifications.forEach(notification -> notification.singleListeners().run());
         notifications.forEach(notification -> notification.batchListeners().run());
      };
   }

   private ConfigValue.ValueNotifications snapshotNotifications(
      List<? extends AppliedConfigValueChange<?>> changes, boolean pending, ConfigValue.BatchListenerTracker batchListenerTracker
   ) {
      AppliedConfigValueChange<T> change = this.getChange(changes);
      List<IConfigValueChangeListener<T>> listenerSnapshot;
      List<IConfigValueBatchChangeListener> batchListenerSnapshot;
      String listenerDescription;
      String batchListenerDescription;
      if (pending) {
         listenerSnapshot = this.pendingListeners.snapshot();
         batchListenerSnapshot = this.pendingBatchListeners.snapshot();
         listenerDescription = "Pending config value listener";
         batchListenerDescription = "Pending config value batch listener";
      } else {
         listenerSnapshot = this.listeners.snapshot();
         batchListenerSnapshot = this.batchListeners.snapshot();
         listenerDescription = "Config value listener";
         batchListenerDescription = "Config value batch listener";
      }

      return new ConfigValue.ValueNotifications(
         () -> this.notifySingleListeners(change, listenerSnapshot, listenerDescription),
         () -> this.notifyBatchListeners(changes, batchListenerSnapshot, batchListenerDescription, batchListenerTracker)
      );
   }

   private void notifySingleListeners(AppliedConfigValueChange<T> change, List<IConfigValueChangeListener<T>> listenerSnapshot, String listenerDescription) {
      for (IConfigValueChangeListener<T> listener : listenerSnapshot) {
         try {
            listener.onConfigValueChanged(change);
         } catch (RuntimeException e) {
            LOGGER.error("{} failed for '{}'.", listenerDescription, this.name, e);
         }
      }
   }

   private void notifyBatchListeners(
      List<? extends AppliedConfigValueChange<?>> changes,
      List<IConfigValueBatchChangeListener> batchListenerSnapshot,
      String batchListenerDescription,
      ConfigValue.BatchListenerTracker batchListenerTracker
   ) {
      for (IConfigValueBatchChangeListener listener : batchListenerSnapshot) {
         if (batchListenerTracker.shouldNotify(this, listener)) {
            try {
               listener.onConfigValuesChanged(changes);
            } catch (RuntimeException e) {
               LOGGER.error("{} failed for '{}'.", batchListenerDescription, this.name, e);
            }
         }
      }
   }

   private AppliedConfigValueChange<T> getChange(List<? extends AppliedConfigValueChange<?>> changes) {
      for (AppliedConfigValueChange<?> change : changes) {
         if (change.configValue() == this) {
            return (AppliedConfigValueChange<T>)change;
         }
      }

      throw new IllegalArgumentException("Changes do not contain this config value: " + this.name);
   }

   void markDirty() {
      ConfigValueOwner owner = this.owner;
      if (owner != null) {
         owner.markDirty();
      }
   }

   @Override
   public Runnable addListener(IConfigValueChangeListener<T> listener) {
      ErrorUtil.checkNotNull(listener, "listener");
      return this.listeners.add(listener);
   }

   @Override
   public Runnable addPendingListener(IConfigValueChangeListener<T> listener) {
      ErrorUtil.checkNotNull(listener, "listener");
      return this.pendingListeners.add(listener);
   }

   @Override
   public Runnable addBatchListener(IConfigValueBatchChangeListener listener) {
      ErrorUtil.checkNotNull(listener, "listener");
      return this.batchListeners.add(listener);
   }

   @Override
   public Runnable addPendingBatchListener(IConfigValueBatchChangeListener listener) {
      ErrorUtil.checkNotNull(listener, "listener");
      return this.pendingBatchListeners.add(listener);
   }

   private static final class BatchListenerTracker {
      private final Map<IConfigValueBatchChangeListener, ConfigValue<?>> firstOwners = new IdentityHashMap<>();

      private boolean shouldNotify(ConfigValue<?> owner, IConfigValueBatchChangeListener listener) {
         ConfigValue<?> firstOwner = this.firstOwners.get(listener);
         if (firstOwner == null) {
            this.firstOwners.put(listener, owner);
            return true;
         } else {
            return firstOwner == owner;
         }
      }
   }

   private record ValueNotifications(Runnable singleListeners, Runnable batchListeners) {
   }
}
