package net.stardustlabs.terralith.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.util.GsonHelper;
import net.stardustlabs.terralith.Terralith;

public class ConfigHandler {
   private static ConfigState LOADED_STATE = ConfigState.DEFAULT_CONFIG;
   private static Path PATH;

   public static ConfigState getState() {
      return LOADED_STATE;
   }

   public static void load(Path folder) {
      PATH = folder.resolve("terralith.json");
      if (!Files.isRegularFile(PATH)) {
         save();
      }

      try (BufferedReader reader = Files.newBufferedReader(PATH)) {
         JsonElement json = JsonParser.parseReader(reader);
         Optional<ConfigState> result = ConfigState.CODEC.parse(JsonOps.INSTANCE, json).result();
         if (!result.isPresent()) {
            throw new JsonParseException("Invalid codec");
         }

         LOADED_STATE = result.get();
      } catch (JsonParseException e) {
         Terralith.LOGGER.error("Couldn't parse config file, resetting to default config");
      } catch (Exception e) {
         throw new RuntimeException(e);
      }

      save();
   }

   public static void save() {
      try (BufferedWriter writer = Files.newBufferedWriter(PATH)) {
         JsonElement element = (JsonElement)ConfigState.CODEC.encodeStart(JsonOps.INSTANCE, LOADED_STATE).result().get();
         StringWriter stringWriter = new StringWriter();
         JsonWriter jsonWriter = new JsonWriter(stringWriter);
         jsonWriter.setIndent("  ");
         GsonHelper.writeValue(jsonWriter, element, Comparator.naturalOrder());
         writer.write(stringWriter.toString());
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }
}
