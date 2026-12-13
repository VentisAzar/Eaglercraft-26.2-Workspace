package com.geckolib.loading.definition.geometry;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoLocator;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryBone(
   String name,
   @Nullable String parent,
   @Nullable Vec3 pivot,
   @Nullable Vec3 rotation,
   boolean debug,
   @Nullable Boolean mirror,
   @Nullable Float inflate,
   int renderGroupId,
   GeometryCube @Nullable [] cubes,
   @Nullable String binding,
   @Nullable Map<String, GeometryLocator> locators,
   @Nullable GeometryPolyMesh polyMesh,
   GeometryTextureMesh @Nullable [] textureMeshes
) {
   public static JsonDeserializer<GeometryBone> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         String name = GsonHelper.getAsString(obj, "name");
         String parent = GsonHelper.getAsString(obj, "parent", null);
         Vec3 pivot = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "pivot", null));
         Vec3 rotation = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "rotation", null));
         boolean debug = GsonHelper.getAsBoolean(obj, "debug", false);
         Boolean mirror = JsonUtil.getOptionalBoolean(obj, "mirror");
         Float inflate = JsonUtil.getOptionalFloat(obj, "inflate");
         int renderGroupId = GsonHelper.getAsInt(obj, "render_group_id", 0);
         GeometryCube[] cubes = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "cubes", new JsonArray()), context, GeometryCube.class);
         String binding = GsonHelper.getAsString(obj, "binding", null);
         Map<String, GeometryLocator> locators = JsonUtil.jsonObjToMap(GsonHelper.getAsJsonObject(obj, "locators", null), context, GeometryLocator.class);
         GeometryPolyMesh polyMesh = (GeometryPolyMesh)GsonHelper.getAsObject(obj, "poly_mesh", null, context, GeometryPolyMesh.class);
         GeometryTextureMesh[] textureMeshes = JsonUtil.jsonArrayToObjectArray(
            GsonHelper.getAsJsonArray(obj, "texture_meshes", null), context, GeometryTextureMesh.class
         );
         return new GeometryBone(name, parent, pivot, rotation, debug, mirror, inflate, renderGroupId, cubes, binding, locators, polyMesh, textureMeshes);
      };
   }

   public GeoBone bake(
      @Nullable GeoBone parentBone,
      GeometryDescription geometryDescription,
      Map<String, List<GeometryBone>> childBonesMap,
      BiConsumer<GeoBone, GeoLocator> locatorConsumer
   ) {
      Vec3 pivot = this.pivot == null ? Vec3.ZERO : this.pivot;
      Vec3 rotation = this.rotation == null ? Vec3.ZERO : this.rotation;
      List<GeometryBone> children = childBonesMap.getOrDefault(this.name, List.of());
      GeoBone[] childBones = new GeoBone[children.size()];
      GeoCube[] cubes = new GeoCube[this.cubes == null ? 0 : this.cubes.length];
      GeoLocator[] locators = new GeoLocator[this.locators == null ? 0 : this.locators.size()];
      GeoBone bone = new CuboidGeoBone(
         parentBone,
         this.name,
         childBones,
         cubes,
         locators,
         (float)(-pivot.x),
         (float)pivot.y,
         (float)pivot.z,
         (float)Math.toRadians(-rotation.x),
         (float)Math.toRadians(-rotation.y),
         (float)Math.toRadians(rotation.z)
      );
      this.fillLocators(bone, locators, locatorConsumer);
      this.fillCubes(cubes, geometryDescription);
      this.fillChildBones(bone, geometryDescription, children, childBonesMap, childBones, locatorConsumer);
      return bone;
   }

   private void fillLocators(GeoBone bone, GeoLocator[] locatorsArray, BiConsumer<GeoBone, GeoLocator> locatorConsumer) {
      if (this.locators != null && locatorsArray.length != 0) {
         int locatorIndex = 0;

         for (Entry<String, GeometryLocator> locatorEntry : this.locators.entrySet()) {
            GeoLocator locator = locatorEntry.getValue().bake(locatorEntry.getKey(), bone);
            locatorsArray[locatorIndex++] = locator;
            locatorConsumer.accept(bone, locator);
         }
      }
   }

   private void fillCubes(GeoCube[] cubesArray, GeometryDescription geometryDescription) {
      if (this.cubes != null && cubesArray.length != 0) {
         for (int i = 0; i < cubesArray.length && i < this.cubes.length; i++) {
            cubesArray[i] = this.cubes[i].bake(this, geometryDescription);
         }
      }
   }

   private void fillChildBones(
      GeoBone bone,
      GeometryDescription geometryDescription,
      List<GeometryBone> children,
      Map<String, List<GeometryBone>> childBonesMap,
      GeoBone[] childBones,
      BiConsumer<GeoBone, GeoLocator> locatorConsumer
   ) {
      int i = 0;

      for (GeometryBone child : children) {
         childBones[i++] = child.bake(bone, geometryDescription, childBonesMap, locatorConsumer);
      }
   }
}
