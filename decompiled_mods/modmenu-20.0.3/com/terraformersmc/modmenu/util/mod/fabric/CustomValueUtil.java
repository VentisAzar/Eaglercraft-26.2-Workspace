package com.terraformersmc.modmenu.util.mod.fabric;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.CustomValue.CvArray;
import net.fabricmc.loader.api.metadata.CustomValue.CvObject;

public class CustomValueUtil {
   public static Optional<Boolean> getBoolean(String key, ModMetadata metadata) {
      return metadata.containsCustomValue(key) ? Optional.of(metadata.getCustomValue(key).getAsBoolean()) : Optional.empty();
   }

   public static Optional<String> getString(String key, ModMetadata metadata) {
      return metadata.containsCustomValue(key) ? Optional.of(metadata.getCustomValue(key).getAsString()) : Optional.empty();
   }

   public static Optional<Set<String>> getStringSet(String key, ModMetadata metadata) {
      return metadata.containsCustomValue(key) ? getStringSet(key, metadata.getCustomValue(key).getAsObject()) : Optional.empty();
   }

   public static Optional<Boolean> getBoolean(String key, CvObject object) {
      return object.containsKey(key) ? Optional.of(object.get(key).getAsBoolean()) : Optional.empty();
   }

   public static Optional<String> getString(String key, CvObject object) {
      return object.containsKey(key) ? Optional.of(object.get(key).getAsString()) : Optional.empty();
   }

   public static Optional<String[]> getStringArray(String key, CvObject object) {
      if (!object.containsKey(key)) {
         return Optional.empty();
      }

      CvArray cvArray = object.get(key).getAsArray();
      String[] strings = new String[cvArray.size()];

      for (int i = 0; i < cvArray.size(); i++) {
         strings[i] = cvArray.get(i).getAsString();
      }

      return Optional.of(strings);
   }

   public static Optional<Set<String>> getStringSet(String key, CvObject object) {
      if (!object.containsKey(key)) {
         return Optional.empty();
      }

      Set<String> strings = new HashSet<>();

      for (CustomValue value : object.get(key).getAsArray()) {
         strings.add(value.getAsString());
      }

      return Optional.of(strings);
   }

   public static Optional<Map<String, String>> getStringMap(String key, CvObject object) {
      if (!object.containsKey(key)) {
         return Optional.empty();
      }

      Map<String, String> strings = new HashMap<>();

      for (Entry<String, CustomValue> entry : object.get(key).getAsObject()) {
         strings.put(entry.getKey(), entry.getValue().getAsString());
      }

      return Optional.of(strings);
   }
}
