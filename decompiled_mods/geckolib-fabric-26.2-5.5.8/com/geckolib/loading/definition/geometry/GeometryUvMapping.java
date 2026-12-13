package com.geckolib.loading.definition.geometry;

import com.geckolib.cache.model.GeoQuad;
import com.geckolib.loading.definition.geometry.object.GeometryQuadUvs;
import com.geckolib.loading.definition.geometry.object.VertexSet;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public record GeometryUvMapping(EnumMap<Direction, GeometryUvMappingDetails> uvFaces) {
   public @Nullable GeometryUvMappingDetails fromDirection(Direction direction) {
      return this.uvFaces.get(direction);
   }

   public static JsonDeserializer<GeometryUvMapping> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         EnumMap<Direction, GeometryUvMappingDetails> uvFaces = new EnumMap<>(Direction.class);

         for (Entry<String, JsonElement> face : obj.entrySet()) {
            Direction direction = Direction.byName(face.getKey());
            if (direction == null) {
               throw new JsonParseException(
                  "Error while parsing UV values. Expected Direction value: (" + Arrays.toString(Direction.values()) + "), found " + face.getKey()
               );
            }

            uvFaces.put(direction, (GeometryUvMappingDetails)context.deserialize(face.getValue(), GeometryUvMappingDetails.class));
         }

         return new GeometryUvMapping(uvFaces);
      };
   }

   public @Nullable GeoQuad bakeQuad(VertexSet vertices, Vec3 cubeSize, Direction direction, boolean mirror, int textureWidth, int textureHeight) {
      GeometryUvMappingDetails faceUV = this.fromDirection(direction);
      return faceUV == null
         ? null
         : new GeometryQuadUvs(faceUV.uv(), faceUV.uvSize()).bakeQuad(vertices, faceUV.uvRotation(), false, textureWidth, textureHeight, mirror, direction);
   }
}
