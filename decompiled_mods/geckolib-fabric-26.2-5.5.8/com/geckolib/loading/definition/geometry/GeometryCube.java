package com.geckolib.loading.definition.geometry;

import com.geckolib.cache.model.GeoQuad;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.loading.definition.geometry.object.VertexSet;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryCube(
   @Nullable Vec3 origin, @Nullable Vec3 size, @Nullable Vec3 rotation, @Nullable Vec3 pivot, @Nullable Float inflate, @Nullable Boolean mirror, GeometryUv uv
) {
   public static JsonDeserializer<GeometryCube> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         Vec3 origin = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "origin", null));
         Vec3 size = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "size", null));
         Vec3 rotation = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "rotation", null));
         Vec3 pivot = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "pivot", null));
         Float inflate = JsonUtil.getOptionalFloat(obj, "inflate");
         Boolean mirror = JsonUtil.getOptionalBoolean(obj, "mirror");
         GeometryUv uv = (GeometryUv)GsonHelper.getAsObject(obj, "uv", new GeometryUv(Either.left(new GeometryUvPair(0.0, 0.0))), context, GeometryUv.class);
         return new GeometryCube(origin, size, rotation, pivot, inflate, mirror, uv);
      };
   }

   public GeoCube bake(GeometryBone geometryBone, GeometryDescription geometryDescription) {
      boolean mirror = this.mirror != null ? this.mirror : geometryBone.mirror() == Boolean.TRUE;
      float inflate = (float)JsonUtil.modelToWorldUnits(
         this.inflate != null ? this.inflate.floatValue() : (geometryBone.inflate() != null ? geometryBone.inflate().floatValue() : 0.0)
      );
      double modelScale = JsonUtil.modelToWorldUnits(1.0);
      Vec3 size = this.size == null ? Vec3.ZERO : this.size;
      Vec3 origin = this.origin == null ? Vec3.ZERO : this.origin.add(size.x, 0.0, 0.0).multiply(-modelScale, modelScale, modelScale);
      Vec3 rotation = this.rotation == null
         ? Vec3.ZERO
         : this.rotation.multiply((float) (-Math.PI / 180.0), (float) (-Math.PI / 180.0), (float) (Math.PI / 180.0));
      Vec3 pivot = this.pivot == null ? Vec3.ZERO : this.pivot.multiply(-1.0, 1.0, 1.0);
      Vec3 vertSize = size.scale(modelScale);
      GeoQuad[] quads = this.bakeQuads(origin, size, vertSize, inflate, mirror, geometryDescription.textureWidth(), geometryDescription.textureHeight());
      return new GeoCube(quads, pivot, rotation, size);
   }

   private GeoQuad[] bakeQuads(Vec3 origin, Vec3 size, Vec3 vertSize, float inflate, boolean mirror, int textureWidth, int textureHeight) {
      VertexSet vertices = new VertexSet(origin, vertSize, inflate);
      return new GeoQuad[]{
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.WEST),
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.EAST),
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.NORTH),
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.SOUTH),
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.UP),
         this.buildQuad(vertices, size, textureWidth, textureHeight, mirror, Direction.DOWN)
      };
   }

   private @Nullable GeoQuad buildQuad(VertexSet vertices, Vec3 cubeSize, int textureWidth, int textureHeight, boolean mirror, Direction direction) {
      return this.isZeroSizeFace(cubeSize, direction)
         ? null
         : (GeoQuad)this.uv
            .uvData()
            .map(
               uvPair -> uvPair.bakeQuad(vertices, cubeSize, direction, mirror, textureWidth, textureHeight),
               uvMapping -> uvMapping.bakeQuad(vertices, cubeSize, direction, mirror, textureWidth, textureHeight)
            );
   }

   private boolean isZeroSizeFace(Vec3 size, Direction direction) {
      if (size.x == 0.0) {
         return direction.getAxis() != Axis.X;
      } else if (size.y == 0.0) {
         return direction.getAxis() != Axis.Y;
      } else {
         return size.z == 0.0 ? direction.getAxis() != Axis.Z : false;
      }
   }
}
