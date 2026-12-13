package com.geckolib.loading.definition.geometry;

import com.geckolib.cache.model.GeoQuad;
import com.geckolib.loading.definition.geometry.object.GeometryQuadUvs;
import com.geckolib.loading.definition.geometry.object.UvFaceRotation;
import com.geckolib.loading.definition.geometry.object.VertexSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record GeometryUvPair(double u, double v) {
   public static JsonDeserializer<GeometryUvPair> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         JsonArray uv = json.getAsJsonArray();
         double u = uv.get(0).getAsDouble();
         double v = uv.get(1).getAsDouble();
         return new GeometryUvPair(u, v);
      };
   }

   public GeoQuad bakeQuad(VertexSet vertices, Vec3 cubeSize, Direction direction, boolean mirror, int textureWidth, int textureHeight) {
      Vec3 uvSize = new Vec3(Mth.floor(cubeSize.x), Mth.floor(cubeSize.y), Mth.floor(cubeSize.z));
      GeometryQuadUvs uvData = GeometryQuadUvs.ofBoxUv(direction, this.u, this.v, uvSize);
      return uvData.bakeQuad(vertices, UvFaceRotation.NONE, true, textureWidth, textureHeight, mirror, direction);
   }
}
