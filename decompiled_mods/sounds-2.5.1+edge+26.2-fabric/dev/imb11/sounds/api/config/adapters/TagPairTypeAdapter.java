package dev.imb11.sounds.api.config.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.api.config.TagPair;
import java.lang.reflect.Type;

public class TagPairTypeAdapter implements JsonSerializer<TagPair>, JsonDeserializer<TagPair> {
   public TagPair deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      return (TagPair)((Pair)TagPair.CODEC.decode(JsonOps.INSTANCE, json).result().orElseThrow()).getFirst();
   }

   public JsonElement serialize(TagPair src, Type typeOfSrc, JsonSerializationContext context) {
      return (JsonElement)TagPair.CODEC.encodeStart(JsonOps.INSTANCE, src).result().orElseThrow();
   }
}
