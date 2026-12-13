package com.geckolib.loading.definition.geometry;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.model.ModelProperties;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryDescription(
   String identifier,
   @Nullable Float visibleBoundsWidth,
   @Nullable Float visibleBoundsHeight,
   @Nullable Vec3 visibleBoundsOffset,
   int textureWidth,
   int textureHeight
) {
   public static final GeometryDescription EMPTY = new GeometryDescription("geometry.unknown", null, null, null, 16, 16);

   public static JsonDeserializer<GeometryDescription> gsonDeserializer() throws JsonParseException {
      return (json, var1, var2) -> {
         JsonObject obj = json.getAsJsonObject();
         String identifier = GsonHelper.getAsString(obj, "identifier", null);
         Float visibleBoundsWidth = JsonUtil.getOptionalFloat(obj, "visible_bounds_width");
         Float visibleBoundsHeight = JsonUtil.getOptionalFloat(obj, "visible_bounds_height");
         Vec3 visibleBoundsOffset = JsonUtil.jsonToVec3(GsonHelper.getAsJsonArray(obj, "visible_bounds_offset", null));
         int textureWidth = GsonHelper.getAsInt(obj, "texture_width", 16);
         int textureHeight = GsonHelper.getAsInt(obj, "texture_height", 16);
         if (!obj.has("texture_width") || !obj.has("texture_height")) {
            GeckoLibConstants.LOGGER.warn("GeckoLib model {} does not have texture dimensions specified, likely an invalid geometry json!", identifier);
         }

         return new GeometryDescription(
            identifier == null ? String.valueOf(obj.hashCode()) : identifier,
            visibleBoundsWidth,
            visibleBoundsHeight,
            visibleBoundsOffset,
            textureWidth,
            textureHeight
         );
      };
   }

   public ModelProperties bake(Identifier resourcePath) {
      return new ModelProperties(
         resourcePath, this.identifier, this.visibleBoundsWidth, this.visibleBoundsHeight, this.visibleBoundsOffset, this.textureWidth, this.textureHeight
      );
   }
}
