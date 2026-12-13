package com.geckolib.loading.definition.geometry;

import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryPolyMesh(
   boolean normalizedUvs, Vec3 @Nullable [] positions, Vec3 @Nullable [] normals, GeometryUv @Nullable [] uvs, GeometryPolyIndices polys, String polysFormat
) {
   public static JsonDeserializer<GeometryPolyMesh> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         boolean normalizedUvs = GsonHelper.getAsBoolean(obj, "normalized_uvs", true);
         Vec3[] positions = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "positions", null), Vec3[]::new, JsonUtil::jsonToVec3);
         Vec3[] normals = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "normals", null), Vec3[]::new, JsonUtil::jsonToVec3);
         GeometryUv[] uvs = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "uvs", null), context, GeometryUv.class);
         GeometryPolyIndices polys = (GeometryPolyIndices)GsonHelper.getAsObject(obj, "polys", context, GeometryPolyIndices.class);
         String polysFormat = GsonHelper.getAsString(obj, "polys_format", "polys");
         return new GeometryPolyMesh(normalizedUvs, positions, normals, uvs, polys, polysFormat);
      };
   }
}
