package net.fabricmc.fabric.api.client.model.loading.v1;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import net.fabricmc.fabric.impl.client.model.loading.UnbakedModelDeserializerRegistry;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface UnbakedModelDeserializer {
   static void register(Identifier id, UnbakedModelDeserializer deserializer) {
      UnbakedModelDeserializerRegistry.register(id, deserializer);
   }

   static @Nullable UnbakedModelDeserializer get(Identifier id) {
      return UnbakedModelDeserializerRegistry.get(id);
   }

   static UnbakedModel deserialize(Reader reader) throws JsonParseException {
      return UnbakedModelDeserializerRegistry.deserialize(reader);
   }

   UnbakedModel deserialize(JsonObject var1, JsonDeserializationContext var2);
}
