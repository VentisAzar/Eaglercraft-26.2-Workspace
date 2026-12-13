package com.geckolib.loading.definition.geometry;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import java.util.Optional;

public record GeometryUv(Either<GeometryUvPair, GeometryUvMapping> uvData) {
   public Optional<GeometryUvPair> uv() {
      return this.uvData.left();
   }

   public Optional<GeometryUvMapping> uvFaceMapping() {
      return this.uvData.right();
   }

   public static JsonDeserializer<GeometryUv> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         Either<GeometryUvPair, GeometryUvMapping> pair = json.isJsonArray()
            ? Either.left((GeometryUvPair)context.deserialize(json, GeometryUvPair.class))
            : Either.right((GeometryUvMapping)context.deserialize(json, GeometryUvMapping.class));
         return new GeometryUv(pair);
      };
   }
}
