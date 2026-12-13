package dev.imb11.sounds.config.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.sound.InventoryDynamicConfiguredSound;
import java.lang.reflect.Type;

public class InventoryConfiguredSoundTypeAdapter implements JsonSerializer<InventoryDynamicConfiguredSound>, JsonDeserializer<InventoryDynamicConfiguredSound> {
   public InventoryDynamicConfiguredSound deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
      DynamicConfiguredSound sound = (DynamicConfiguredSound)((Pair)DynamicConfiguredSound.CODEC.decode(JsonOps.INSTANCE, jsonElement).result().orElseThrow())
         .getFirst();
      return new InventoryDynamicConfiguredSound(
         sound.getId(), sound.getSoundEvent(), sound.enabled, sound.getPitch(), sound.getVolume(), sound.enableDynamicSounds
      );
   }

   public JsonElement serialize(InventoryDynamicConfiguredSound configuredSound, Type type, JsonSerializationContext jsonSerializationContext) {
      return (JsonElement)DynamicConfiguredSound.CODEC.encodeStart(JsonOps.INSTANCE, configuredSound).result().orElseThrow();
   }
}
