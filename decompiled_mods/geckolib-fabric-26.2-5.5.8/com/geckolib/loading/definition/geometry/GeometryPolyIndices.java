package com.geckolib.loading.definition.geometry;

import com.geckolib.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record GeometryPolyIndices(Either<GeometryPolyIndex[], GeometryPolyIndex[]> trisOrQuads) {
   public Optional<GeometryPolyIndex[]> tris() {
      return this.trisOrQuads.left();
   }

   public Optional<GeometryPolyIndex[]> quads() {
      return this.trisOrQuads.right();
   }

   public static JsonDeserializer<GeometryPolyIndices> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonArray array = json.getAsJsonArray();
         GeometryPolyIndex[] indices = JsonUtil.jsonArrayToObjectArray(array, context, GeometryPolyIndex.class);
         Either<GeometryPolyIndex[], GeometryPolyIndex[]> trisOrQuads = !array.isEmpty() && array.get(0).getAsJsonArray().size() != 3
            ? Either.right(indices)
            : Either.left(indices);
         return new GeometryPolyIndices(trisOrQuads);
      };
   }
}
