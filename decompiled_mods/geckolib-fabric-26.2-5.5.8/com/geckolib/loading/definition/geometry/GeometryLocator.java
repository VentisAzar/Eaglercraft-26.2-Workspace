package com.geckolib.loading.definition.geometry;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoLocator;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryLocator(@Nullable Vec3 offset, @Nullable Vec3 rotation) {
   public static JsonDeserializer<GeometryLocator> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         boolean isArray = json.isJsonArray();
         Vec3 offset = JsonUtil.jsonToVec3(isArray ? json.getAsJsonArray() : GsonHelper.getAsJsonArray(json.getAsJsonObject(), "offset"));
         Vec3 rotation = isArray ? null : JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(json.getAsJsonObject(), "rotation"));
         return new GeometryLocator(offset, rotation);
      };
   }

   public GeoLocator bake(String name, GeoBone parentBone) {
      Vec3 offset = this.offset == null ? Vec3.ZERO : this.offset;
      Vec3 rotation = this.rotation == null
         ? Vec3.ZERO
         : this.rotation.multiply((float) (-Math.PI / 180.0), (float) (-Math.PI / 180.0), (float) (Math.PI / 180.0));
      return new GeoLocator(parentBone, name, (float)(-offset.x), (float)offset.y, (float)offset.z, (float)rotation.x, (float)rotation.y, (float)rotation.z);
   }
}
