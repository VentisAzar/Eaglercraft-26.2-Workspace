package net.fabricmc.fabric.impl.client.model.loading;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;

public class UnbakedModelJsonDeserializer implements JsonDeserializer<UnbakedModel> {
   private static final String TYPE_KEY = "fabric:type";
   private static final String TYPE_ID_KEY = "id";
   private static final String TYPE_OPTIONAL_KEY = "optional";

   public UnbakedModel deserialize(JsonElement jsonElement, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      JsonObject jsonObject = jsonElement.getAsJsonObject();
      if (jsonObject.has("fabric:type")) {
         JsonElement typeElement = jsonObject.get("fabric:type");
         String idStr;
         boolean optional;
         if (typeElement.isJsonPrimitive()) {
            idStr = typeElement.getAsString();
            optional = false;
         } else {
            if (!typeElement.isJsonObject()) {
               throw new JsonSyntaxException("Expected fabric:type to be a string or object, was " + GsonHelper.getType(typeElement));
            }

            JsonObject typeObject = typeElement.getAsJsonObject();
            idStr = GsonHelper.getAsString(typeObject, "id");
            optional = GsonHelper.getAsBoolean(typeObject, "optional", false);
         }

         Identifier id = Identifier.parse(idStr);
         UnbakedModelDeserializer deserializer = UnbakedModelDeserializer.get(id);
         if (deserializer != null) {
            return deserializer.deserialize(jsonObject, context);
         }

         if (!optional) {
            throw new JsonParseException("Cannot deserialize custom unbaked model of unknown type '" + id + "'");
         }
      }

      return (UnbakedModel)context.deserialize(jsonElement, CuboidModel.class);
   }
}
