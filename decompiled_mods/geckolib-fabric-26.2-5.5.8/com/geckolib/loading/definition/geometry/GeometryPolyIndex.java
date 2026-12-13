package com.geckolib.loading.definition.geometry;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record GeometryPolyIndex(float position, float normal, float scale) {
   public static JsonDeserializer<GeometryPolyIndex> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         JsonArray array = json.getAsJsonArray();
         float position = array.get(0).getAsFloat();
         float normal = array.get(1).getAsFloat();
         float scale = array.get(2).getAsFloat();
         return new GeometryPolyIndex(position, normal, scale);
      };
   }
}
