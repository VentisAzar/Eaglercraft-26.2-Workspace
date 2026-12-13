package com.finndog.moogs_structures.config;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;

public final class MslConfig {
   private static final String FILE_NAME = "moogs_structures.json";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static final MslConfig INSTANCE = new MslConfig();
   private Map<String, Map<String, Boolean>> presets = new TreeMap<>();
   private static final double MIN_FREQUENCY = 0.01;
   private static final double MAX_FREQUENCY = 100.0;
   private double universalFrequency = 1.0;
   private Map<String, Double> perModFrequency = new TreeMap<>();
   private Map<String, Double> perStructureFrequency = new TreeMap<>();
   private Set<String> disabledStructures = new TreeSet<>();
   private Set<String> hiddenButtons = new TreeSet<>();
   private volatile Set<Identifier> disabledSnapshot = Set.of();
   private int generation = 0;
   private Path file;

   public static MslConfig get() {
      return INSTANCE;
   }

   private MslConfig() {
   }

   public synchronized void loadAndSync(Path configDir, Map<String, Map<String, Boolean>> discoveredPresets) {
      this.file = configDir.resolve("moogs_structures.json");
      MslConfig.Stored stored = readStored(this.file);
      Map<String, Map<String, Boolean>> mergedPresets = new TreeMap<>();

      for (Entry<String, Map<String, Boolean>> mod : discoveredPresets.entrySet()) {
         Map<String, Boolean> storedForMod = stored.presets.getOrDefault(mod.getKey(), Map.of());
         Map<String, Boolean> out = new TreeMap<>();

         for (Entry<String, Boolean> preset : mod.getValue().entrySet()) {
            out.put(preset.getKey(), storedForMod.getOrDefault(preset.getKey(), preset.getValue()));
         }

         if (!out.isEmpty()) {
            mergedPresets.put(mod.getKey(), out);
         }
      }

      this.presets = mergedPresets;
      this.universalFrequency = stored.universalFrequency;
      this.perModFrequency = stored.perModFrequency;
      this.perStructureFrequency = stored.perStructureFrequency;
      this.disabledStructures = stored.disabledStructures;
      this.hiddenButtons = stored.hiddenButtons;
      this.disabledSnapshot = buildSnapshot(stored.disabledStructures);
      this.generation++;
      this.writeFile();
   }

   private static Set<Identifier> buildSnapshot(Set<String> ids) {
      Set<Identifier> out = new HashSet<>();

      for (String id : ids) {
         Identifier rl = Identifier.tryParse(id);
         if (rl != null) {
            out.add(rl);
         }
      }

      return Set.copyOf(out);
   }

   public boolean presetEnabled(String modid, String presetId, boolean defaultValue) {
      Map<String, Boolean> forMod = this.presets.get(modid);
      return forMod == null ? defaultValue : forMod.getOrDefault(presetId, defaultValue);
   }

   public synchronized void setAndSave(String modid, String presetId, boolean value) {
      if (this.file != null) {
         this.presets.computeIfAbsent(modid, k -> new TreeMap<>()).put(presetId, value);
         this.writeFile();
      }
   }

   public int spacingGeneration() {
      return this.generation;
   }

   public double getUniversalFrequency() {
      return this.universalFrequency;
   }

   public double getModFrequency(String modid) {
      return this.perModFrequency.getOrDefault(modid, 1.0);
   }

   public double getStructureFrequency(String structureSetId) {
      return this.perStructureFrequency.getOrDefault(structureSetId, 1.0);
   }

   public double getEffectiveFrequency(String structureSetId) {
      double f = this.universalFrequency;
      if (structureSetId != null) {
         int colon = structureSetId.indexOf(58);
         String namespace = colon > 0 ? structureSetId.substring(0, colon) : structureSetId;
         f *= this.perModFrequency.getOrDefault(namespace, 1.0);
         f *= this.perStructureFrequency.getOrDefault(structureSetId, 1.0);
      }

      return f;
   }

   public double getEffectiveSpacingMultiplier(String structureSetId) {
      return 1.0 / Math.sqrt(this.getEffectiveFrequency(structureSetId));
   }

   public synchronized void setUniversalFrequencyAndSave(double value) {
      if (this.file != null) {
         this.universalFrequency = clampFrequency(value);
         this.writeFile();
      }
   }

   public synchronized void setModFrequencyAndSave(String modid, double value) {
      if (this.file != null) {
         this.perModFrequency.put(modid, clampFrequency(value));
         this.writeFile();
      }
   }

   public synchronized void setStructureFrequencyAndSave(String structureSetId, double value) {
      if (this.file != null) {
         this.perStructureFrequency.put(structureSetId, clampFrequency(value));
         this.writeFile();
      }
   }

   private static double clampFrequency(double value) {
      return Math.max(0.01, Math.min(100.0, value));
   }

   public boolean isStructureDisabled(Identifier structureId) {
      return this.disabledSnapshot.contains(structureId);
   }

   public boolean hasAnyDisabled() {
      return !this.disabledSnapshot.isEmpty();
   }

   public boolean isDisabledForScreen(String structureId) {
      return this.disabledStructures.contains(structureId);
   }

   public synchronized void setStructureDisabledAndSave(String structureId, boolean disabled) {
      if (this.file != null) {
         if (disabled) {
            this.disabledStructures.add(structureId);
         } else {
            this.disabledStructures.remove(structureId);
         }

         this.writeFile();
      }
   }

   public boolean isButtonHidden(String buttonId) {
      return this.hiddenButtons.contains(buttonId);
   }

   public synchronized void setButtonHiddenAndSave(String buttonId, boolean hidden) {
      if (this.file != null) {
         if (hidden) {
            this.hiddenButtons.add(buttonId);
         } else {
            this.hiddenButtons.remove(buttonId);
         }

         this.writeFile();
      }
   }

   private static MslConfig.Stored readStored(Path file) {
      Map<String, Map<String, Boolean>> presets = new HashMap<>();
      double universal = 1.0;
      Map<String, Double> perMod = new TreeMap<>();
      Map<String, Double> perStructure = new TreeMap<>();
      Set<String> disabled = new TreeSet<>();
      Set<String> hiddenButtons = new TreeSet<>();
      if (Files.exists(file)) {
         try (Reader r = Files.newBufferedReader(file)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            if (root.has("disabled_structures") && root.get("disabled_structures").isJsonArray()) {
               JsonArray arr = root.getAsJsonArray("disabled_structures");

               for (int i = 0; i < arr.size(); i++) {
                  if (arr.get(i).isJsonPrimitive()) {
                     disabled.add(arr.get(i).getAsString());
                  }
               }
            }

            if (root.has("hidden_buttons") && root.get("hidden_buttons").isJsonArray()) {
               JsonArray arr = root.getAsJsonArray("hidden_buttons");

               for (int i = 0; i < arr.size(); i++) {
                  if (arr.get(i).isJsonPrimitive()) {
                     hiddenButtons.add(arr.get(i).getAsString());
                  }
               }
            }

            if (root.has("presets") && root.get("presets").isJsonObject()) {
               JsonObject presetsObj = root.getAsJsonObject("presets");

               for (String modid : presetsObj.keySet()) {
                  if (presetsObj.get(modid).isJsonObject()) {
                     JsonObject byPreset = presetsObj.getAsJsonObject(modid);
                     Map<String, Boolean> forMod = new HashMap<>();

                     for (String presetId : byPreset.keySet()) {
                        if (byPreset.get(presetId).isJsonPrimitive() && byPreset.get(presetId).getAsJsonPrimitive().isBoolean()) {
                           forMod.put(presetId, byPreset.get(presetId).getAsBoolean());
                        }
                     }

                     presets.put(modid, forMod);
                  }
               }
            }

            if (root.has("frequency") && root.get("frequency").isJsonObject()) {
               JsonObject frequency = root.getAsJsonObject("frequency");
               universal = readMultiplier(frequency, "universal_multiplier", false, universal);
               readMultiplierMap(frequency, "per_mod", false, perMod);
               readMultiplierMap(frequency, "per_structure", false, perStructure);
            } else if (root.has("spacing") && root.get("spacing").isJsonObject()) {
               JsonObject spacing = root.getAsJsonObject("spacing");
               universal = readMultiplier(spacing, "universal_multiplier", true, universal);
               readMultiplierMap(spacing, "per_mod", true, perMod);
               readMultiplierMap(spacing, "per_structure", true, perStructure);
               MoogsStructuresCommon.LOGGER.info("Moogs Structures: converted spacing multipliers in {} to frequency multipliers", file);
            }
         } catch (IOException | RuntimeException e) {
            MoogsStructuresCommon.LOGGER
               .warn("Moogs Structures: failed to read {} - defaults will be used ({}: {})", file, e.getClass().getSimpleName(), e.getMessage());
         }
      }

      return new MslConfig.Stored(presets, universal, perMod, perStructure, disabled, hiddenButtons);
   }

   private static double readMultiplier(JsonObject parent, String key, boolean legacySpacing, double fallback) {
      if (parent.has(key) && parent.get(key).isJsonPrimitive() && parent.get(key).getAsJsonPrimitive().isNumber()) {
         Double f = toFrequency(parent.get(key).getAsDouble(), legacySpacing, key);
         return f != null ? f : fallback;
      } else {
         return fallback;
      }
   }

   private static void readMultiplierMap(JsonObject parent, String key, boolean legacySpacing, Map<String, Double> out) {
      if (parent.has(key) && parent.get(key).isJsonObject()) {
         JsonObject obj = parent.getAsJsonObject(key);

         for (String k : obj.keySet()) {
            if (obj.get(k).isJsonPrimitive() && obj.get(k).getAsJsonPrimitive().isNumber()) {
               Double f = toFrequency(obj.get(k).getAsDouble(), legacySpacing, k);
               if (f != null) {
                  out.put(k, f);
               }
            }
         }
      }
   }

   private static Double toFrequency(double value, boolean legacySpacing, String key) {
      if (Double.isFinite(value) && !(value <= 0.0)) {
         return clampFrequency(legacySpacing ? 1.0 / (value * value) : value);
      }

      MoogsStructuresCommon.LOGGER
         .warn("Moogs Structures: ignoring {} multiplier {} for '{}' - it must be a positive number", legacySpacing ? "spacing" : "frequency", value, key);
      return null;
   }

   private static double forFile(double value) {
      return Double.parseDouble(String.format(Locale.ROOT, "%.6f", value));
   }

   private synchronized void writeFile() {
      try {
         Files.createDirectories(this.file.getParent());
         JsonObject root = new JsonObject();
         root.addProperty(
            "_comment",
            "Presets replace vanilla structures with Moogs ones. Frequency multipliers say how common structures are: 2.0 means about twice as many, 0.5 about half as many; effective = universal x per_mod x per_structure. Changes apply on world reload and only affect newly generated chunks."
         );
         JsonObject presetsObj = new JsonObject();

         for (Entry<String, Map<String, Boolean>> mod : this.presets.entrySet()) {
            JsonObject byPreset = new JsonObject();

            for (Entry<String, Boolean> preset : mod.getValue().entrySet()) {
               byPreset.addProperty(preset.getKey(), preset.getValue());
            }

            presetsObj.add(mod.getKey(), byPreset);
         }

         root.add("presets", presetsObj);
         JsonObject frequency = new JsonObject();
         frequency.addProperty("universal_multiplier", forFile(this.universalFrequency));
         JsonObject perMod = new JsonObject();
         this.perModFrequency.forEach((k, v) -> perMod.addProperty(k, forFile(v)));
         frequency.add("per_mod", perMod);
         JsonObject perStructure = new JsonObject();
         this.perStructureFrequency.forEach((k, v) -> perStructure.addProperty(k, forFile(v)));
         frequency.add("per_structure", perStructure);
         root.add("frequency", frequency);
         JsonArray disabled = new JsonArray();
         this.disabledStructures.forEach(disabled::add);
         root.add("disabled_structures", disabled);
         JsonArray hidden = new JsonArray();
         this.hiddenButtons.forEach(hidden::add);
         root.add("hidden_buttons", hidden);

         try (Writer w = Files.newBufferedWriter(this.file)) {
            GSON.toJson(root, w);
         }
      } catch (IOException | RuntimeException e) {
         MoogsStructuresCommon.LOGGER.warn("Moogs Structures: failed to write {} ({}: {})", this.file, e.getClass().getSimpleName(), e.getMessage());
      }
   }

   private record Stored(
      Map<String, Map<String, Boolean>> presets,
      double universalFrequency,
      Map<String, Double> perModFrequency,
      Map<String, Double> perStructureFrequency,
      Set<String> disabledStructures,
      Set<String> hiddenButtons
   ) {
   }
}
