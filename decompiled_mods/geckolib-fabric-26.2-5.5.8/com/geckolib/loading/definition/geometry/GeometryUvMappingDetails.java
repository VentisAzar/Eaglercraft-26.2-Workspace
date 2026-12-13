package com.geckolib.loading.definition.geometry;

import com.geckolib.loading.definition.geometry.object.UvFaceRotation;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import org.jspecify.annotations.Nullable;

public record GeometryUvMappingDetails(GeometryUvPair uv, @Nullable GeometryUvPair uvSize, UvFaceRotation uvRotation, @Nullable String materialInstance) {
   public static JsonDeserializer<GeometryUvMappingDetails> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         GeometryUvPair uv = (GeometryUvPair)GsonHelper.getAsObject(obj, "uv", context, GeometryUvPair.class);
         GeometryUvPair uvSize = (GeometryUvPair)GsonHelper.getAsObject(obj, "uv_size", context, GeometryUvPair.class);
         UvFaceRotation uvRotation = UvFaceRotation.fromDegrees(GsonHelper.getAsInt(obj, "uv_rotation", 0));
         String materialInstance = GsonHelper.getAsString(obj, "material_instance", null);
         return new GeometryUvMappingDetails(uv, uvSize, uvRotation, materialInstance);
      };
   }
}
