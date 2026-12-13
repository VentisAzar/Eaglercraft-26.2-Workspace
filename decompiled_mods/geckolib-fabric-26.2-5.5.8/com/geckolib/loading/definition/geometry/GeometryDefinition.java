package com.geckolib.loading.definition.geometry;

import com.geckolib.GeckoLibConstants;
import com.geckolib.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record GeometryDefinition(@Nullable GeometryDescription description, @Nullable String cape, GeometryBone @Nullable [] bones) {
   public static JsonDeserializer<GeometryDefinition> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         GeometryDescription description = (GeometryDescription)GsonHelper.getAsObject(obj, "description", null, context, GeometryDescription.class);
         String cape = GsonHelper.getAsString(obj, "cape", null);
         GeometryBone[] bones = JsonUtil.jsonArrayToObjectArray(GsonHelper.getAsJsonArray(obj, "bones", new JsonArray(0)), context, GeometryBone.class);
         if (!obj.has("description")) {
            GeckoLibConstants.LOGGER.warn("No geometry description found in model file, likely an invalid geometry json!");
         }

         return new GeometryDefinition(description, cape, bones);
      };
   }
}
