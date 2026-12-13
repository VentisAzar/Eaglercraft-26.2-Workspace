package com.frikinjay.letmedespawn.config;

import com.frikinjay.dungeonconfig.api.ConfigEntry;
import com.frikinjay.dungeonconfig.api.DungeonConfig;
import com.frikinjay.letmedespawn.Constants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class LetMeDespawnConfig {
   private static final String CATEGORY = "Despawning";
   public static final DungeonConfig CONFIG = DungeonConfig.builder("letmedespawn")
      .displayName("LetMeDespawn")
      .migrateFrom(new String[]{"letmedespawn.json"})
      .build();
   public static final ConfigEntry<List<String>> MOB_NAMES = CONFIG.add(
      new ConfigEntry(
            "mobNames",
            "Mobs that still become persistent when they pick up an item, as before LetMeDespawn (entity ids, e.g. corpse:corpse)",
            "Despawning",
            List.of("corpse:corpse"),
            stringList()
         )
         .withElementType(String.class)
         .withRegistry(BuiltInRegistries.ENTITY_TYPE)
   );
   public static final ConfigEntry<List<String>> PERSISTENCE_ENABLERS = CONFIG.add(
      new ConfigEntry(
            "persistenceEnablers",
            "Items that keep a mob from despawning while it holds or wears one it picked up (item ids)",
            "Despawning",
            List.of(),
            stringList()
         )
         .withElementType(String.class)
         .withRegistry(BuiltInRegistries.ITEM)
   );
   public static final ConfigEntry<Boolean> STANDARD_SPAWNER_DESPAWN = CONFIG.addBoolean(
      "enableStandardSpawnerDespawn", "Despawning", true, "Let mobs from monster spawners despawn even when something tries to make them persistent"
   );
   public static final ConfigEntry<Boolean> TRIAL_SPAWNER_DESPAWN = CONFIG.addBoolean(
      "enableTrialSpawnerDespawn", "Despawning", true, "Let mobs from trial spawners despawn even when something tries to make them persistent"
   );
   private volatile Set<Identifier> mobIds = Set.of();
   private volatile Set<Identifier> persistenceEnablerIds = Set.of();

   public static LetMeDespawnConfig load() {
      LetMeDespawnConfig config = new LetMeDespawnConfig();
      CONFIG.onSaved(config::refresh);
      CONFIG.load();
      config.refresh();
      return config;
   }

   private void refresh() {
      this.mobIds = parse((List<String>)MOB_NAMES.get());
      this.persistenceEnablerIds = parse((List<String>)PERSISTENCE_ENABLERS.get());
   }

   private static Set<Identifier> parse(List<String> ids) {
      Set<Identifier> out = new HashSet<>();

      for (String id : ids) {
         Identifier parsed = id == null ? null : Identifier.tryParse(id.trim());
         if (parsed != null) {
            out.add(parsed);
         } else {
            Constants.LOG.warn("Ignoring invalid id '{}' in the LetMeDespawn config", id);
         }
      }

      return Set.copyOf(out);
   }

   public boolean isListedMob(Identifier entityId) {
      return this.mobIds.contains(entityId);
   }

   public Set<Identifier> getPersistenceEnablerIds() {
      return this.persistenceEnablerIds;
   }

   public List<String> getMobNames() {
      return (List<String>)MOB_NAMES.get();
   }

   public boolean addMobName(String mobName) {
      return this.addTo(MOB_NAMES, mobName);
   }

   public boolean removeMobName(String mobName) {
      return this.removeFrom(MOB_NAMES, mobName);
   }

   public List<String> getPersistenceEnablers() {
      return (List<String>)PERSISTENCE_ENABLERS.get();
   }

   public boolean addPersistenceEnabler(String persistenceEnabler) {
      return this.addTo(PERSISTENCE_ENABLERS, persistenceEnabler);
   }

   public boolean removePersistenceEnabler(String persistenceEnabler) {
      return this.removeFrom(PERSISTENCE_ENABLERS, persistenceEnabler);
   }

   public boolean isStandardSpawnerDespawnEnabled() {
      return (Boolean)STANDARD_SPAWNER_DESPAWN.get();
   }

   public void setStandardSpawnerDespawnEnabled(boolean value) {
      STANDARD_SPAWNER_DESPAWN.set(value);
      this.save();
   }

   public boolean isTrialSpawnerDespawnEnabled() {
      return (Boolean)TRIAL_SPAWNER_DESPAWN.get();
   }

   public void setTrialSpawnerDespawnEnabled(boolean value) {
      TRIAL_SPAWNER_DESPAWN.set(value);
      this.save();
   }

   public void save() {
      if (CONFIG.save()) {
         CONFIG.notifySaved();
      }
   }

   private boolean addTo(ConfigEntry<List<String>> entry, String value) {
      Set<String> values = new LinkedHashSet<>((Collection<? extends String>)entry.getLocalValue());
      if (!values.add(value)) {
         return false;
      }

      entry.set(new ArrayList<>(values));
      this.save();
      return true;
   }

   private boolean removeFrom(ConfigEntry<List<String>> entry, String value) {
      List<String> values = new ArrayList<>((Collection<? extends String>)entry.getLocalValue());
      if (!values.remove(value)) {
         return false;
      }

      entry.set(values);
      this.save();
      return true;
   }

   private static Class<List<String>> stringList() {
      return List.class;
   }
}
