package com.geckolib.loading.definition.geometry;

import com.geckolib.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryTextureMesh(Identifier texture, @Nullable Vec3 position, @Nullable Vec3 localPivot, @Nullable Vec3 rotation, @Nullable Vec3 scale) {
   public static JsonDeserializer<GeometryTextureMesh> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         JsonObject obj = json.getAsJsonObject();
         Identifier texture = Identifier.parse(GsonHelper.getAsString(obj, "texture"));
         JsonArray position = GsonHelper.getAsJsonArray(obj, "position", null);
         JsonArray localPivot = GsonHelper.getAsJsonArray(obj, "local_pivot", null);
         JsonArray rotation = GsonHelper.getAsJsonArray(obj, "rotation", null);
         JsonArray scale = GsonHelper.getAsJsonArray(obj, "scale", null);
         return new GeometryTextureMesh(
            texture,
            position == null ? null : JsonUtil.arrayToVec(JsonUtil.jsonArrayToDoubleArray(position)),
            localPivot == null ? null : JsonUtil.arrayToVec(JsonUtil.jsonArrayToDoubleArray(localPivot)),
            rotation == null ? null : JsonUtil.arrayToVec(JsonUtil.jsonArrayToDoubleArray(rotation)),
            scale == null ? null : JsonUtil.arrayToVec(JsonUtil.jsonArrayToDoubleArray(scale))
         );
      };
   }
}
